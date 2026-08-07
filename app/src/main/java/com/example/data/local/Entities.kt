package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val subject: String = "General",
    val folder: String = "Main",
    val isPdf: Boolean = false,
    val pdfUriOrPath: String? = null,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val isBookmarked: Boolean = false,
    val isTrash: Boolean = false,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val lastOpenedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String,
    val iconName: String = "Book",
    val folder: String = "Main"
)

@Entity(tableName = "planner_tasks")
data class PlannerTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val description: String = "",
    val priority: String = "Medium", // Low, Medium, High
    val estimatedMinutes: Int = 30,
    val dueDateMillis: Long = System.currentTimeMillis(),
    val reminderTimeMillis: Long = 0,
    val status: String = "Pending", // Pending, In Progress, Completed
    val taskType: String = "Daily" // Daily, Weekly, Monthly
)

@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: String, // Monday..Sunday
    val subject: String,
    val timeRange: String, // e.g., "09:00 - 10:00 AM"
    val colorHex: String = "#6366F1",
    val locationOrNotes: String = ""
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val subject: String,
    val examDateMillis: Long,
    val prepProgressPercent: Int = 0
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val question: String,
    val answer: String,
    val isBookmarked: Boolean = false,
    val reviewCount: Int = 0,
    val lastReviewedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val difficulty: String = "Medium", // Easy, Medium, Hard
    val totalQuestions: Int = 5,
    val score: Int = 0,
    val completed: Boolean = false,
    val questionsJson: String = "[]", // JSON string of questions
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_chat_messages")
data class AIChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String = "default",
    val role: String, // "user" or "model"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUri: String? = null
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String = "General",
    val durationMinutes: Int,
    val timestampMillis: Long = System.currentTimeMillis(),
    val sessionType: String = "Pomodoro" // Pomodoro or Manual
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "Student",
    val avatarName: String = "Avatar1",
    val themeMode: String = "AMOLED", // Dark, Light, AMOLED
    val dailyGoalMinutes: Int = 120,
    val currentStreakDays: Int = 3,
    val longestStreakDays: Int = 7,
    val isPremium: Boolean = false,
    val notificationsEnabled: Boolean = true
)
