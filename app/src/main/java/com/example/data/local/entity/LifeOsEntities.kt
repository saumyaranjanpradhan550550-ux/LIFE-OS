package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String, // Career, Education, Business, Personal Growth, Creativity, Financial, Lifestyle, Other
    val deadline: String,
    val daysRemaining: Int = 30,
    val priority: String = "High", // High, Medium, Low
    val progress: Int = 0, // 0-100
    val milestonesJson: String = "[]", // JSON string array of milestones
    val isArchived: Boolean = false,
    val whyItMatters: String = "",
    val notes: String = "",
    val isCompleted: Boolean = false
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Deep Work, Health, Life, Admin, Finance, Skills
    val dayOfWeek: String, // Mon, Tue, Wed, Thu, Fri, Sat, Sun
    val timeEstimate: String = "", // "45m", "1h"
    val scheduledTime: String = "", // "09:00 AM" (optional)
    val priority: String = "Medium", // High, Medium, Low
    val isCompleted: Boolean = false,
    val isPriority: Boolean = false,
    val goalId: Long? = null,
    val description: String = "",
    val endTime: String = "",
    val notes: String = "",
    val dateString: String = "2026-11-26"
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val period: String, // Morning, Afternoon, Evening
    val time: String, // "07:00 AM"
    val isCompleted: Boolean = false,
    val orderIndex: Int = 0,
    val frequency: String = "Daily", // Daily, Weekdays, Weekends, Custom
    val notes: String = ""
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // AI, Programming, Web Development, Graphic Design, Video Editing, Writing, English, Marketing, Business, Data Analysis, Animation, Communication, Other
    val level: String = "Intermediate", // current level: Beginner, Intermediate, Advanced
    val targetLevel: String = "Advanced", // target level: Intermediate, Advanced, Mastery
    val objective: String = "",
    val availableTimePerDay: String = "45m",
    val preferredDays: String = "Mon, Wed, Fri",
    val durationOrTargetDate: String = "8 Weeks",
    val learningPreferences: String = "Project-based",
    val currentXp: Int = 100,
    val targetXp: Int = 5000,
    val streakDays: Int = 1,
    val weeklyGoalMinutes: Int = 180,
    val completedMinutes: Int = 0,
    val learningSchedule: String = "Mon, Wed, Fri • 45m",
    val roadmapJson: String = "[]",
    val practiceTasksJson: String = "[]",
    val projectsJson: String = "[]",
    val weeklyActivitiesJson: String = "[]",
    val notes: String = ""
)

@Entity(tableName = "money_accounts")
data class MoneyAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // Liquid, Investment, Retirement, Crypto
    val balance: Double,
    val changePercent: String
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Food, Education, Transportation, Shopping, Bills, Entertainment, Health and wellbeing, Savings, Work, Other
    val amount: Double,
    val type: String, // "income" or "expense"
    val date: String,
    val notes: String = "",
    val monthYear: String = "Nov 2026",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val monthlyLimit: Double,
    val monthYear: String = "Nov 2026",
    val notes: String = ""
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val currentSaved: Double = 0.0,
    val targetDate: String = "",
    val category: String = "Savings",
    val notes: String = "",
    val isCompleted: Boolean = false
)

@Entity(tableName = "decisions")
data class DecisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val framework: String, // "10/10/10 Rule", "Weighted Matrix", "Pros & Cons"
    val decisionDataJson: String,
    val conclusion: String,
    val status: String, // "Active", "Decided", "Reviewing"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val energyScore: Int = 3, // 1 to 5
    val moodEmoji: String = "😊",
    val moodLabel: String = "Good",
    val moodNote: String = "",
    val needleMover: String = "",
    val energyDrainGain: String = "",
    val keyLesson: String = "",
    val freeformJournal: String = "",
    val whatWentWell: String = "",
    val whatLearned: String = "",
    val gratitude: String = "",
    val improveTomorrow: String = "",
    val wins: String = "",
    val tags: String = "",
    val aiInsight: String = "",
    val timestamp: Long = System.currentTimeMillis()
)


@Entity(tableName = "digital_resources")
data class DigitalResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // Documents, Bookmarks, Prompts, Reading
    val urlOrNote: String,
    val tags: String,
    val isPinned: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "user", "assistant"
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val actionType: String? = null,
    val actionPayload: String? = null,
    val actionTitle: String? = null,
    val actionModule: String? = null,
    val actionStatus: String? = null, // "PROPOSED", "CONFIRMED", "DISMISSED"
    val contextTags: String? = null // e.g. "Goals, Tasks"
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String = "",
    val folderName: String = "General",
    val tags: String = "",
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val colorHex: String = "#1E2230",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "organizer_folders")
data class OrganizerFolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String = "Folder",
    val colorHex: String = "#F59E0B",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "organizer_documents")
data class OrganizerDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val filePath: String = "",
    val fileSizeFormatted: String = "0 KB",
    val fileType: String = "Document",
    val mimeType: String = "application/octet-stream",
    val folderName: String = "General",
    val tags: String = "",
    val notes: String = "",
    val uploadTimestamp: Long = System.currentTimeMillis(),
    val isStoredLocally: Boolean = true
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Long = 1L,
    val displayName: String = "Saumya Ranjan",
    val avatarId: String = "executive", // "executive", "zen", "technologist", "creator", "scholar"
    val bio: String = "Designing an intentional life through high-leverage systems, deliberate practice, and strategic focus.",
    val emailPlaceholder: String = "saumyaranjan9861918612@gmail.com",
    val accountTier: String = "Autonomous System 1.0 (Local Pro)",
    
    // Personalization
    val productivityStyle: String = "Deep Work", // "Deep Work", "Time Blocking", "Pomodoro Focus", "80/20 Leverage", "Flow State"
    val dailyPlanningStyle: String = "Time Blocked", // "Time Blocked", "Priority Checklist", "Morning Ritual + Review", "Context Based"
    val dailyFocusPreference: String = "Goal Execution & Growth", // "Goal Execution & Growth", "Skill Mastery", "Financial Health", "Mind & Balance", "Deep Productivity"
    val prominentModules: String = "goals,time,skills,money,organizer,decision,reflection", // comma separated
    val personalPriorities: String = "Health, Mastery, Financial Independence, Meaning",
    
    // Appearance
    val themeMode: String = "dark", // "dark", "light", "system"
    val accentColor: String = "gold", // "gold", "sapphire", "emerald"
    val compactDensity: Boolean = false,
    
    // Language
    val languageCode: String = "en", // "en", "hi", "es", "fr", "de", "ja"
    
    // Notifications
    val remindersEnabled: Boolean = true,
    val dailyPlanningReminder: Boolean = true,
    val dailyPlanningTime: String = "08:00 AM",
    val goalCheckInReminder: Boolean = true,
    val skillPracticeReminder: Boolean = true,
    val reflectionReminder: Boolean = true,
    val reflectionTime: String = "09:30 PM",
    
    // App Preferences
    val dateFormat: String = "MMM d, yyyy", // "MMM d, yyyy", "dd/MM/yyyy", "yyyy-MM-dd", "MM/dd/yyyy"
    val weekStartDay: String = "Monday", // "Monday", "Sunday"
    val defaultPlannerView: String = "Daily", // "Daily", "Weekly", "Time Blocked"
    val showDashboardQuotes: Boolean = true,
    val lastBackupTimestamp: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

