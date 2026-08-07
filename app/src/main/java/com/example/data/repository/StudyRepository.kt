package com.example.data.repository

import android.graphics.Bitmap
import com.example.data.local.*
import com.example.data.remote.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class StudyRepository(private val db: AppDatabase) {

    val notesDao = db.noteDao()
    val subjectDao = db.subjectDao()
    val plannerDao = db.plannerDao()
    val flashcardDao = db.flashcardDao()
    val quizDao = db.quizDao()
    val aiChatDao = db.aiChatDao()
    val sessionDao = db.studySessionDao()
    val profileDao = db.userProfileDao()

    // Notes
    val allNotes: Flow<List<NoteEntity>> = notesDao.getAllNotes()
    val favoriteNotes: Flow<List<NoteEntity>> = notesDao.getFavoriteNotes()
    val trashNotes: Flow<List<NoteEntity>> = notesDao.getTrashNotes()

    suspend fun saveNote(note: NoteEntity): Long = notesDao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = notesDao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = notesDao.deleteNote(note)
    suspend fun deleteNoteById(id: Long) = notesDao.deleteNoteById(id)

    // Subjects
    val allSubjects: Flow<List<SubjectEntity>> = subjectDao.getAllSubjects()
    suspend fun addSubject(subject: SubjectEntity) = subjectDao.insertSubject(subject)
    suspend fun deleteSubject(subject: SubjectEntity) = subjectDao.deleteSubject(subject)

    // Planner & Timetable
    val allTasks: Flow<List<PlannerTaskEntity>> = plannerDao.getAllTasks()
    val allTimetableSlots: Flow<List<TimetableSlotEntity>> = plannerDao.getAllTimetableSlots()
    val allExams: Flow<List<ExamEntity>> = plannerDao.getAllExams()

    suspend fun saveTask(task: PlannerTaskEntity): Long = plannerDao.insertTask(task)
    suspend fun updateTask(task: PlannerTaskEntity) = plannerDao.updateTask(task)
    suspend fun deleteTask(task: PlannerTaskEntity) = plannerDao.deleteTask(task)

    suspend fun saveTimetableSlot(slot: TimetableSlotEntity) = plannerDao.insertTimetableSlot(slot)
    suspend fun deleteTimetableSlot(slot: TimetableSlotEntity) = plannerDao.deleteTimetableSlot(slot)

    suspend fun saveExam(exam: ExamEntity) = plannerDao.insertExam(exam)
    suspend fun deleteExam(exam: ExamEntity) = plannerDao.deleteExam(exam)

    // Flashcards
    val allFlashcards: Flow<List<FlashcardEntity>> = flashcardDao.getAllFlashcards()
    suspend fun saveFlashcard(flashcard: FlashcardEntity): Long = flashcardDao.insertFlashcard(flashcard)
    suspend fun saveAllFlashcards(flashcards: List<FlashcardEntity>) = flashcardDao.insertAll(flashcards)
    suspend fun updateFlashcard(flashcard: FlashcardEntity) = flashcardDao.updateFlashcard(flashcard)
    suspend fun deleteFlashcard(flashcard: FlashcardEntity) = flashcardDao.deleteFlashcard(flashcard)

    // Quizzes
    val allQuizzes: Flow<List<QuizEntity>> = quizDao.getAllQuizzes()
    suspend fun saveQuiz(quiz: QuizEntity): Long = quizDao.insertQuiz(quiz)
    suspend fun updateQuiz(quiz: QuizEntity) = quizDao.updateQuiz(quiz)
    suspend fun deleteQuizById(id: Long) = quizDao.deleteQuizById(id)

    // AI Chat Messages
    fun getChatMessages(convoId: String = "default"): Flow<List<AIChatMessageEntity>> =
        aiChatDao.getMessagesForConversation(convoId)

    suspend fun saveChatMessage(msg: AIChatMessageEntity) = aiChatDao.insertMessage(msg)
    suspend fun clearChatHistory(convoId: String = "default") = aiChatDao.clearConversation(convoId)

    // Study Sessions & Profile
    val allSessions: Flow<List<StudySessionEntity>> = sessionDao.getAllSessions()
    suspend fun recordStudySession(session: StudySessionEntity) = sessionDao.insertSession(session)

    val userProfile: Flow<UserProfileEntity?> = profileDao.getUserProfile()
    suspend fun updateProfile(profile: UserProfileEntity) = profileDao.insertOrUpdateProfile(profile)

    // AI Services
    suspend fun askAi(prompt: String, systemInstruction: String? = null): String {
        return GeminiClient.generateText(prompt, systemInstruction)
    }

    suspend fun performOcr(bitmap: Bitmap, prompt: String? = null): String {
        return GeminiClient.analyzeImage(
            bitmap,
            prompt ?: "Extract all text from this image cleanly. Correct OCR spelling errors. Provide a structured summary with key study definitions and formulas."
        )
    }

    // Seed default data if database is empty
    suspend fun seedInitialDataIfEmpty() {
        val existingProfile = userProfile.firstOrNull()
        if (existingProfile == null) {
            profileDao.insertOrUpdateProfile(
                UserProfileEntity(
                    id = 1,
                    username = "Aayush Student",
                    avatarName = "Graduate",
                    themeMode = "AMOLED",
                    dailyGoalMinutes = 120,
                    currentStreakDays = 5,
                    longestStreakDays = 12,
                    isPremium = false
                )
            )
        }

        val existingSubjects = allSubjects.firstOrNull()
        if (existingSubjects.isNullOrEmpty()) {
            val defaults = listOf(
                SubjectEntity(name = "Mathematics", colorHex = "#3B82F6", iconName = "Functions"),
                SubjectEntity(name = "Physics", colorHex = "#8B5CF6", iconName = "Speed"),
                SubjectEntity(name = "Chemistry", colorHex = "#EC4899", iconName = "Science"),
                SubjectEntity(name = "Biology", colorHex = "#10B981", iconName = "Biotech"),
                SubjectEntity(name = "English", colorHex = "#F59E0B", iconName = "MenuBook"),
                SubjectEntity(name = "Computer Science", colorHex = "#06B6D4", iconName = "Code"),
                SubjectEntity(name = "History", colorHex = "#D97706", iconName = "HistoryEdu"),
                SubjectEntity(name = "Geography", colorHex = "#059669", iconName = "Public"),
                SubjectEntity(name = "Economics", colorHex = "#6366F1", iconName = "TrendingUp"),
                SubjectEntity(name = "Political Science", colorHex = "#84CC16", iconName = "Gavel"),
                SubjectEntity(name = "Business Studies", colorHex = "#14B8A6", iconName = "Business")
            )
            defaults.forEach { subjectDao.insertSubject(it) }
        }

        val existingNotes = allNotes.firstOrNull()
        if (existingNotes.isNullOrEmpty()) {
            val sampleNotes = listOf(
                NoteEntity(
                    title = "Physics: Quantum Mechanics Fundamentals",
                    content = "Quantum mechanics deals with phenomena at microscopic scales where action is on the order of the Planck constant.\n\nKey Concepts:\n1. Wave-Particle Duality: Light and matter exhibit properties of both waves and particles (de Broglie hypothesis: λ = h / p).\n2. Heisenberg Uncertainty Principle: Δx * Δp >= ħ/2. It is impossible to simultaneously measure position and momentum with arbitrary precision.\n3. Schrödinger Wave Equation: iħ ∂ψ/∂t = Hψ.",
                    subject = "Physics",
                    isFavorite = true,
                    isPinned = true
                ),
                NoteEntity(
                    title = "Mathematics: Calculus & Derivatives",
                    content = "Derivatives measure the instantaneous rate of change of a function with respect to one of its variables.\n\nFormulas:\n• d/dx(x^n) = n*x^(n-1)\n• Product Rule: d/dx(u*v) = u'v + uv'\n• Quotient Rule: d/dx(u/v) = (u'v - uv') / v²\n• Chain Rule: d/dx(f(g(x))) = f'(g(x)) * g'(x)",
                    subject = "Mathematics",
                    isFavorite = true,
                    isPinned = false
                ),
                NoteEntity(
                    title = "Chemistry: Organic Reactions Summary",
                    content = "Nucleophilic Substitution Reactions (SN1 vs SN2):\n\nSN1 Reaction:\n- Two-step mechanism via carbocation intermediate.\n- First order kinetics: Rate = k[Substrate].\n- Favored by tertiary alkyl halides and polar protic solvents.\n\nSN2 Reaction:\n- Concerted one-step mechanism with inversion of configuration (Walden inversion).\n- Second order kinetics: Rate = k[Substrate][Nucleophile].",
                    subject = "Chemistry",
                    isFavorite = false,
                    isPinned = false
                )
            )
            sampleNotes.forEach { notesDao.insertNote(it) }
        }

        val existingFlashcards = allFlashcards.firstOrNull()
        if (existingFlashcards.isNullOrEmpty()) {
            val sampleCards = listOf(
                FlashcardEntity(
                    subject = "Physics",
                    question = "What is Planck's constant value?",
                    answer = "h ≈ 6.626 × 10⁻³⁴ J·s"
                ),
                FlashcardEntity(
                    subject = "Mathematics",
                    question = "What is the derivative of sin(x)?",
                    answer = "cos(x)"
                ),
                FlashcardEntity(
                    subject = "Chemistry",
                    question = "What is Avogadro's Number?",
                    answer = "6.022 × 10²³ particles/mol"
                )
            )
            flashcardDao.insertAll(sampleCards)
        }

        val existingTasks = allTasks.firstOrNull()
        if (existingTasks.isNullOrEmpty()) {
            val sampleTasks = listOf(
                PlannerTaskEntity(
                    title = "Revise Quantum Mechanics Chapter 3",
                    subject = "Physics",
                    description = "Solve 5 practice problems on Heisenberg Uncertainty Principle",
                    priority = "High",
                    estimatedMinutes = 45,
                    dueDateMillis = System.currentTimeMillis() + 3600000 * 4
                ),
                PlannerTaskEntity(
                    title = "Complete Calculus Integration Problem Set",
                    subject = "Mathematics",
                    description = "Integration by parts and substitution method",
                    priority = "Medium",
                    estimatedMinutes = 60,
                    dueDateMillis = System.currentTimeMillis() + 3600000 * 24
                )
            )
            sampleTasks.forEach { plannerDao.insertTask(it) }
        }

        val existingExams = allExams.firstOrNull()
        if (existingExams.isNullOrEmpty()) {
            plannerDao.insertExam(
                ExamEntity(
                    name = "Physics Midterm Board Exam",
                    subject = "Physics",
                    examDateMillis = System.currentTimeMillis() + (86400000L * 12),
                    prepProgressPercent = 65
                )
            )
            plannerDao.insertExam(
                ExamEntity(
                    name = "Calculus Final Test",
                    subject = "Mathematics",
                    examDateMillis = System.currentTimeMillis() + (86400000L * 20),
                    prepProgressPercent = 80
                )
            )
        }

        val existingTimetable = allTimetableSlots.firstOrNull()
        if (existingTimetable.isNullOrEmpty()) {
            plannerDao.insertTimetableSlot(
                TimetableSlotEntity(dayOfWeek = "Monday", subject = "Physics", timeRange = "09:00 - 10:30 AM", colorHex = "#8B5CF6")
            )
            plannerDao.insertTimetableSlot(
                TimetableSlotEntity(dayOfWeek = "Monday", subject = "Mathematics", timeRange = "11:00 - 12:30 PM", colorHex = "#3B82F6")
            )
            plannerDao.insertTimetableSlot(
                TimetableSlotEntity(dayOfWeek = "Tuesday", subject = "Chemistry", timeRange = "10:00 - 11:30 AM", colorHex = "#EC4899")
            )
        }
    }
}
