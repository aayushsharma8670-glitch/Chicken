package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class AppScreen {
    Splash,
    Onboarding,
    MainHome,
    NotesTab,
    PdfViewer,
    AiHubTab,
    AiChatScreen,
    AiSummaryScreen,
    AiQuestionSolverScreen,
    QuizTab,
    FlashcardsTab,
    PlannerTab,
    TimetableScreen,
    CalendarScreen,
    PomodoroScreen,
    StatisticsScreen,
    ProfileTab,
    SettingsScreen,
    PremiumScreen,
    OcrScreen,
    GlobalSearchScreen
}

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = StudyRepository(db)

    // Current Navigation Screen
    private val _currentScreen = MutableStateFlow(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Selected Bottom Nav Item (0: Home, 1: Notes, 2: AI, 3: Planner, 4: Profile)
    private val _selectedBottomTab = MutableStateFlow(0)
    val selectedBottomTab: StateFlow<Int> = _selectedBottomTab.asStateFlow()

    // Global Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Notes Data Flows
    val allNotes: StateFlow<List<NoteEntity>> = repository.allNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val favoriteNotes: StateFlow<List<NoteEntity>> = repository.favoriteNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val trashNotes: StateFlow<List<NoteEntity>> = repository.trashNotes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val allSubjects: StateFlow<List<SubjectEntity>> = repository.allSubjects.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Active Note for PDF Viewer or Editing
    private val _activeNote = MutableStateFlow<NoteEntity?>(null)
    val activeNote: StateFlow<NoteEntity?> = _activeNote.asStateFlow()

    // Planner Data Flows
    val allTasks: StateFlow<List<PlannerTaskEntity>> = repository.allTasks.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val timetableSlots: StateFlow<List<TimetableSlotEntity>> = repository.allTimetableSlots.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val allExams: StateFlow<List<ExamEntity>> = repository.allExams.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Flashcards Flow
    val allFlashcards: StateFlow<List<FlashcardEntity>> = repository.allFlashcards.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Quizzes Flow
    val allQuizzes: StateFlow<List<QuizEntity>> = repository.allQuizzes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // AI Chat Flow
    val aiChatMessages: StateFlow<List<AIChatMessageEntity>> = repository.getChatMessages("default").stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Study Sessions & Profile
    val allSessions: StateFlow<List<StudySessionEntity>> = repository.allSessions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    // AI Processing States
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiSummaryResult = MutableStateFlow("")
    val aiSummaryResult: StateFlow<String> = _aiSummaryResult.asStateFlow()

    private val _aiSolutionResult = MutableStateFlow("")
    val aiSolutionResult: StateFlow<String> = _aiSolutionResult.asStateFlow()

    private val _ocrExtractedText = MutableStateFlow("")
    val ocrExtractedText: StateFlow<String> = _ocrExtractedText.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedInitialDataIfEmpty()
        }
    }

    // Navigation helper
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectBottomTab(tabIndex: Int) {
        _selectedBottomTab.value = tabIndex
        when (tabIndex) {
            0 -> _currentScreen.value = AppScreen.MainHome
            1 -> _currentScreen.value = AppScreen.NotesTab
            2 -> _currentScreen.value = AppScreen.AiHubTab
            3 -> _currentScreen.value = AppScreen.PlannerTab
            4 -> _currentScreen.value = AppScreen.ProfileTab
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setActiveNote(note: NoteEntity?) {
        _activeNote.value = note
        note?.let {
            viewModelScope.launch {
                repository.updateNote(it.copy(lastOpenedTimestamp = System.currentTimeMillis()))
            }
        }
    }

    // Notes Actions
    fun saveNote(title: String, content: String, subject: String, isPdf: Boolean = false, pdfUri: String? = null) {
        viewModelScope.launch {
            val newNote = NoteEntity(
                title = title.ifBlank { "Untitled Note" },
                content = content,
                subject = subject,
                isPdf = isPdf,
                pdfUriOrPath = pdfUri
            )
            repository.saveNote(newNote)
        }
    }

    fun toggleNoteFavorite(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isFavorite = !note.isFavorite))
        }
    }

    fun toggleNotePin(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun moveToTrash(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isTrash = true))
        }
    }

    fun restoreFromTrash(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isTrash = false))
        }
    }

    fun deleteNotePermanently(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // Subjects
    fun addSubject(name: String, colorHex: String, iconName: String) {
        viewModelScope.launch {
            repository.addSubject(SubjectEntity(name = name, colorHex = colorHex, iconName = iconName))
        }
    }

    // Planner Actions
    fun addTask(title: String, subject: String, priority: String, estimatedMins: Int, taskType: String = "Daily") {
        viewModelScope.launch {
            repository.saveTask(
                PlannerTaskEntity(
                    title = title,
                    subject = subject,
                    priority = priority,
                    estimatedMinutes = estimatedMins,
                    taskType = taskType
                )
            )
        }
    }

    fun toggleTaskStatus(task: PlannerTaskEntity) {
        viewModelScope.launch {
            val newStatus = if (task.status == "Completed") "Pending" else "Completed"
            repository.updateTask(task.copy(status = newStatus))
        }
    }

    fun deleteTask(task: PlannerTaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun addTimetableSlot(day: String, subject: String, timeRange: String, colorHex: String) {
        viewModelScope.launch {
            repository.saveTimetableSlot(
                TimetableSlotEntity(dayOfWeek = day, subject = subject, timeRange = timeRange, colorHex = colorHex)
            )
        }
    }

    fun addExam(name: String, subject: String, examDateMillis: Long) {
        viewModelScope.launch {
            repository.saveExam(
                ExamEntity(name = name, subject = subject, examDateMillis = examDateMillis, prepProgressPercent = 20)
            )
        }
    }

    // Flashcard Actions
    fun addFlashcard(subject: String, question: String, answer: String) {
        viewModelScope.launch {
            repository.saveFlashcard(FlashcardEntity(subject = subject, question = question, answer = answer))
        }
    }

    fun toggleFlashcardBookmark(flashcard: FlashcardEntity) {
        viewModelScope.launch {
            repository.updateFlashcard(flashcard.copy(isBookmarked = !flashcard.isBookmarked))
        }
    }

    fun deleteFlashcard(flashcard: FlashcardEntity) {
        viewModelScope.launch {
            repository.deleteFlashcard(flashcard)
        }
    }

    // AI Interactions
    fun sendAiChatMessage(userMessage: String, bitmap: Bitmap? = null) {
        if (userMessage.isBlank() && bitmap == null) return
        viewModelScope.launch {
            repository.saveChatMessage(
                AIChatMessageEntity(role = "user", text = userMessage)
            )
            _isAiLoading.value = true

            val aiResponseText = if (bitmap != null) {
                repository.performOcr(bitmap, userMessage.ifBlank { "Analyze this study image and answer questions about it." })
            } else {
                repository.askAi(userMessage)
            }

            repository.saveChatMessage(
                AIChatMessageEntity(role = "model", text = aiResponseText)
            )
            _isAiLoading.value = false
        }
    }

    fun clearAiChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun generateAiSummary(textToSummarize: String, mode: String = "Quick Summary") {
        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = "Generate a $mode for the following study material:\n\n$textToSummarize"
            val result = repository.askAi(prompt)
            _aiSummaryResult.value = result
            _isAiLoading.value = false
        }
    }

    fun solveAiQuestion(questionText: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = "Solve the following question step by step for a student. Explain the core concept, highlight common mistakes, and provide a clear solution:\n\n$questionText"
            val result = repository.askAi(prompt)
            _aiSolutionResult.value = result
            _isAiLoading.value = false
        }
    }

    fun processOcrImage(bitmap: Bitmap) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val text = repository.performOcr(bitmap)
            _ocrExtractedText.value = text
            _isAiLoading.value = false
        }
    }

    fun generateAiQuiz(subject: String, sourceText: String, difficulty: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = "Generate a 5-question multiple choice quiz for $subject at $difficulty difficulty based on this text:\n\n$sourceText\n\nRespond in JSON format as a list of questions with 'question', 'optionA', 'optionB', 'optionC', 'optionD', 'correctOptionIndex' (0-3), and 'explanation'."
            val rawResponse = repository.askAi(prompt)
            
            // Save Generated Quiz
            val quizEntity = QuizEntity(
                title = "$subject $difficulty Quiz",
                subject = subject,
                difficulty = difficulty,
                totalQuestions = 5,
                score = 0,
                completed = false,
                questionsJson = rawResponse
            )
            repository.saveQuiz(quizEntity)
            _isAiLoading.value = false
        }
    }

    fun generateAiFlashcards(subject: String, sourceText: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            val prompt = "Generate 4 key flashcards for $subject based on this material:\n\n$sourceText\n\nRespond in JSON array format with objects having 'question' and 'answer'."
            val rawResponse = repository.askAi(prompt)

            // Parse or fallback to insert
            try {
                val jsonArray = JSONArray(rawResponse.substring(rawResponse.indexOf('['), rawResponse.lastIndexOf(']') + 1))
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val q = obj.getString("question")
                    val a = obj.getString("answer")
                    repository.saveFlashcard(FlashcardEntity(subject = subject, question = q, answer = a))
                }
            } catch (e: Exception) {
                // Fallback sample cards
                repository.saveFlashcard(FlashcardEntity(subject = subject, question = "What is the key takeaways?", answer = "Core concepts from material."))
            }
            _isAiLoading.value = false
        }
    }

    fun updateProfileNameAndTheme(username: String, themeMode: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            repository.updateProfile(current.copy(username = username, themeMode = themeMode))
        }
    }

    fun togglePremiumStatus() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            repository.updateProfile(current.copy(isPremium = !current.isPremium))
        }
    }

    fun recordStudySession(minutes: Int, subject: String = "General") {
        viewModelScope.launch {
            repository.recordStudySession(StudySessionEntity(subject = subject, durationMinutes = minutes))
        }
    }
}
