package com.example.data.remote.supabase

import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.DecisionEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrganizerDocumentEntity
import com.example.data.local.entity.OrganizerFolderEntity
import com.example.data.local.entity.ReflectionEntity
import com.example.data.local.entity.RoutineEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.SkillEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserSettingsEntity
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.util.UUID

/**
 * Data Transfer Objects (DTOs) for Supabase PostgREST database operations.
 * Covers all LIFE OS domain records with clean mapping to Room local entities.
 */

// 1. User Profiles
@JsonClass(generateAdapter = true)
data class SupabaseProfileDto(
    @Json(name = "id") val id: String = "1",
    @Json(name = "display_name") val displayName: String = "Saumya Ranjan",
    @Json(name = "avatar_id") val avatarId: String = "executive",
    @Json(name = "bio") val bio: String = "",
    @Json(name = "productivity_style") val productivityStyle: String = "Deep Work",
    @Json(name = "daily_planning_style") val dailyPlanningStyle: String = "Time Blocked",
    @Json(name = "focus_preference") val focusPreference: String = "Goal Execution & Growth",
    @Json(name = "personal_priorities") val personalPriorities: String = "Health, Mastery, Financial Independence",
    @Json(name = "theme_mode") val themeMode: String = "dark",
    @Json(name = "language_code") val languageCode: String = "en",
    @Json(name = "account_tier") val accountTier: String = "Autonomous System 1.0 (Cloud Sync)"
) {
    companion object {
        fun fromEntity(entity: UserSettingsEntity): SupabaseProfileDto {
            return SupabaseProfileDto(
                id = entity.id.toString(),
                displayName = entity.displayName,
                avatarId = entity.avatarId,
                bio = entity.bio,
                productivityStyle = entity.productivityStyle,
                dailyPlanningStyle = entity.dailyPlanningStyle,
                focusPreference = entity.dailyFocusPreference,
                personalPriorities = entity.personalPriorities,
                themeMode = entity.themeMode,
                languageCode = entity.languageCode,
                accountTier = entity.accountTier
            )
        }
    }
}

// 2. Goals & Milestones
@JsonClass(generateAdapter = true)
data class SupabaseGoalDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String? = null,
    @Json(name = "category") val category: String = "Personal Growth",
    @Json(name = "deadline") val deadline: String? = null,
    @Json(name = "days_remaining") val daysRemaining: Int = 30,
    @Json(name = "priority") val priority: String = "High",
    @Json(name = "progress") val progress: Int = 0,
    @Json(name = "milestones_json") val milestonesJson: String = "[]",
    @Json(name = "why_it_matters") val whyItMatters: String? = null,
    @Json(name = "notes") val notes: String? = null,
    @Json(name = "is_completed") val isCompleted: Boolean = false,
    @Json(name = "is_archived") val isArchived: Boolean = false
) {
    companion object {
        fun fromEntity(entity: GoalEntity): SupabaseGoalDto {
            return SupabaseGoalDto(
                title = entity.title,
                description = entity.description,
                category = entity.category,
                deadline = entity.deadline,
                daysRemaining = entity.daysRemaining,
                priority = entity.priority,
                progress = entity.progress,
                milestonesJson = entity.milestonesJson,
                whyItMatters = entity.whyItMatters,
                notes = entity.notes,
                isCompleted = entity.isCompleted,
                isArchived = entity.isArchived
            )
        }
    }
}

// 3. Tasks & Routines
@JsonClass(generateAdapter = true)
data class SupabaseTaskDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "title") val title: String,
    @Json(name = "category") val category: String = "Deep Work",
    @Json(name = "day_of_week") val dayOfWeek: String = "Today",
    @Json(name = "scheduled_time") val scheduledTime: String? = null,
    @Json(name = "time_estimate") val timeEstimate: String = "60m",
    @Json(name = "priority") val priority: String = "High",
    @Json(name = "is_priority") val isPriority: Boolean = false,
    @Json(name = "is_completed") val isCompleted: Boolean = false,
    @Json(name = "notes") val notes: String? = null,
    @Json(name = "description") val description: String = "",
    @Json(name = "date_string") val dateString: String = "2026-11-26"
) {
    companion object {
        fun fromEntity(entity: TaskEntity): SupabaseTaskDto {
            return SupabaseTaskDto(
                title = entity.title,
                category = entity.category,
                dayOfWeek = entity.dayOfWeek,
                scheduledTime = entity.scheduledTime,
                timeEstimate = entity.timeEstimate,
                priority = entity.priority,
                isPriority = entity.isPriority,
                isCompleted = entity.isCompleted,
                notes = entity.notes,
                description = entity.description,
                dateString = entity.dateString
            )
        }
    }
}

@JsonClass(generateAdapter = true)
data class SupabaseRoutineDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "title") val title: String,
    @Json(name = "period") val period: String = "Morning",
    @Json(name = "time") val time: String = "07:00 AM",
    @Json(name = "is_completed") val isCompleted: Boolean = false,
    @Json(name = "order_index") val orderIndex: Int = 0,
    @Json(name = "frequency") val frequency: String = "Daily",
    @Json(name = "notes") val notes: String = ""
) {
    companion object {
        fun fromEntity(entity: RoutineEntity): SupabaseRoutineDto {
            return SupabaseRoutineDto(
                title = entity.title,
                period = entity.period,
                time = entity.time,
                isCompleted = entity.isCompleted,
                orderIndex = entity.orderIndex,
                frequency = entity.frequency,
                notes = entity.notes
            )
        }
    }
}

// 4. Skills & Learning Plans
@JsonClass(generateAdapter = true)
data class SupabaseSkillDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "name") val name: String,
    @Json(name = "category") val category: String = "AI",
    @Json(name = "level") val level: String = "Intermediate",
    @Json(name = "target_level") val targetLevel: String = "Advanced",
    @Json(name = "objective") val objective: String = "",
    @Json(name = "current_xp") val currentXp: Int = 100,
    @Json(name = "target_xp") val targetXp: Int = 5000,
    @Json(name = "streak_days") val streakDays: Int = 1,
    @Json(name = "weekly_goal_minutes") val weeklyGoalMinutes: Int = 180,
    @Json(name = "completed_minutes") val completedMinutes: Int = 0,
    @Json(name = "roadmap_json") val roadmapJson: String = "[]",
    @Json(name = "notes") val notes: String = ""
) {
    companion object {
        fun fromEntity(entity: SkillEntity): SupabaseSkillDto {
            return SupabaseSkillDto(
                name = entity.name,
                category = entity.category,
                level = entity.level,
                targetLevel = entity.targetLevel,
                objective = entity.objective,
                currentXp = entity.currentXp,
                targetXp = entity.targetXp,
                streakDays = entity.streakDays,
                weeklyGoalMinutes = entity.weeklyGoalMinutes,
                completedMinutes = entity.completedMinutes,
                roadmapJson = entity.roadmapJson,
                notes = entity.notes
            )
        }
    }
}

// 5. Money Transactions, Budgets & Savings
@JsonClass(generateAdapter = true)
data class SupabaseTransactionDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "title") val title: String,
    @Json(name = "category") val category: String,
    @Json(name = "amount") val amount: Double,
    @Json(name = "type") val type: String,
    @Json(name = "date") val date: String,
    @Json(name = "notes") val notes: String? = null
) {
    companion object {
        fun fromEntity(entity: TransactionEntity): SupabaseTransactionDto {
            return SupabaseTransactionDto(
                title = entity.title,
                category = entity.category,
                amount = entity.amount,
                type = entity.type,
                date = entity.date,
                notes = entity.notes
            )
        }
    }
}

@JsonClass(generateAdapter = true)
data class SupabaseBudgetDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "category") val category: String,
    @Json(name = "monthly_limit") val monthlyLimit: Double,
    @Json(name = "month_year") val monthYear: String = "Nov 2026",
    @Json(name = "notes") val notes: String = ""
) {
    companion object {
        fun fromEntity(entity: BudgetEntity): SupabaseBudgetDto {
            return SupabaseBudgetDto(
                category = entity.category,
                monthlyLimit = entity.monthlyLimit,
                monthYear = entity.monthYear,
                notes = entity.notes
            )
        }
    }
}

@JsonClass(generateAdapter = true)
data class SupabaseSavingsGoalDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "title") val title: String,
    @Json(name = "target_amount") val targetAmount: Double,
    @Json(name = "current_saved") val currentSaved: Double = 0.0,
    @Json(name = "target_date") val targetDate: String = "",
    @Json(name = "category") val category: String = "Savings",
    @Json(name = "is_completed") val isCompleted: Boolean = false
) {
    companion object {
        fun fromEntity(entity: SavingsGoalEntity): SupabaseSavingsGoalDto {
            return SupabaseSavingsGoalDto(
                title = entity.title,
                targetAmount = entity.targetAmount,
                currentSaved = entity.currentSaved,
                targetDate = entity.targetDate,
                category = entity.category,
                isCompleted = entity.isCompleted
            )
        }
    }
}

// 6. Notes & Folders
@JsonClass(generateAdapter = true)
data class SupabaseNoteDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "folder_name") val folderName: String = "General",
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String = "",
    @Json(name = "tags") val tags: String = "",
    @Json(name = "is_pinned") val isPinned: Boolean = false,
    @Json(name = "is_favorite") val isFavorite: Boolean = false,
    @Json(name = "is_archived") val isArchived: Boolean = false,
    @Json(name = "color_hex") val colorHex: String = "#1E2230"
) {
    companion object {
        fun fromEntity(entity: NoteEntity): SupabaseNoteDto {
            return SupabaseNoteDto(
                folderName = entity.folderName,
                title = entity.title,
                content = entity.content,
                tags = entity.tags,
                isPinned = entity.isPinned,
                isFavorite = entity.isFavorite,
                isArchived = entity.isArchived,
                colorHex = entity.colorHex
            )
        }
    }
}

@JsonClass(generateAdapter = true)
data class SupabaseFolderDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "name") val name: String,
    @Json(name = "icon_name") val iconName: String = "Folder",
    @Json(name = "color_hex") val colorHex: String = "#F59E0B"
) {
    companion object {
        fun fromEntity(entity: OrganizerFolderEntity): SupabaseFolderDto {
            return SupabaseFolderDto(
                name = entity.name,
                iconName = entity.iconName,
                colorHex = entity.colorHex
            )
        }
    }
}

// 7. Decision Records
@JsonClass(generateAdapter = true)
data class SupabaseDecisionDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "title") val title: String,
    @Json(name = "framework") val framework: String = "10/10/10 Rule",
    @Json(name = "decision_data_json") val decisionDataJson: String = "{}",
    @Json(name = "conclusion") val conclusion: String = "",
    @Json(name = "status") val status: String = "Active"
) {
    companion object {
        fun fromEntity(entity: DecisionEntity): SupabaseDecisionDto {
            return SupabaseDecisionDto(
                title = entity.title,
                framework = entity.framework,
                decisionDataJson = entity.decisionDataJson,
                conclusion = entity.conclusion,
                status = entity.status
            )
        }
    }
}

// 8. Personal Reflections & Journal Entries
@JsonClass(generateAdapter = true)
data class SupabaseReflectionDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "date") val date: String,
    @Json(name = "energy_score") val energyScore: Int = 3,
    @Json(name = "mood_emoji") val moodEmoji: String = "😊",
    @Json(name = "mood_label") val moodLabel: String = "Good",
    @Json(name = "mood_note") val moodNote: String? = null,
    @Json(name = "needle_mover") val needleMover: String? = null,
    @Json(name = "energy_drain_gain") val energyDrainGain: String? = null,
    @Json(name = "key_lesson") val keyLesson: String? = null,
    @Json(name = "freeform_journal") val freeformJournal: String? = null,
    @Json(name = "what_went_well") val whatWentWell: String? = null,
    @Json(name = "what_learned") val whatLearned: String? = null,
    @Json(name = "gratitude") val gratitude: String? = null,
    @Json(name = "improve_tomorrow") val improveTomorrow: String? = null,
    @Json(name = "wins") val wins: String? = null,
    @Json(name = "tags") val tags: String? = null,
    @Json(name = "ai_insight") val aiInsight: String? = null
) {
    companion object {
        fun fromEntity(entity: ReflectionEntity): SupabaseReflectionDto {
            return SupabaseReflectionDto(
                date = entity.date,
                energyScore = entity.energyScore,
                moodEmoji = entity.moodEmoji,
                moodLabel = entity.moodLabel,
                moodNote = entity.moodNote,
                needleMover = entity.needleMover,
                energyDrainGain = entity.energyDrainGain,
                keyLesson = entity.keyLesson,
                freeformJournal = entity.freeformJournal,
                whatWentWell = entity.whatWentWell,
                whatLearned = entity.whatLearned,
                gratitude = entity.gratitude,
                improveTomorrow = entity.improveTomorrow,
                wins = entity.wins,
                tags = entity.tags,
                aiInsight = entity.aiInsight
            )
        }
    }
}

// 9. Document Metadata & File Storage Link
@JsonClass(generateAdapter = true)
data class SupabaseDocumentDto(
    @Json(name = "id") val id: String = UUID.randomUUID().toString(),
    @Json(name = "name") val name: String,
    @Json(name = "file_path") val filePath: String = "",
    @Json(name = "file_size_formatted") val fileSizeFormatted: String = "0 KB",
    @Json(name = "file_type") val fileType: String = "Document",
    @Json(name = "mime_type") val mimeType: String = "application/octet-stream",
    @Json(name = "folder_name") val folderName: String = "General",
    @Json(name = "storage_bucket") val storageBucket: String = "documents",
    @Json(name = "storage_path") val storagePath: String = "",
    @Json(name = "tags") val tags: String = "",
    @Json(name = "notes") val notes: String = ""
) {
    companion object {
        fun fromEntity(entity: OrganizerDocumentEntity): SupabaseDocumentDto {
            return SupabaseDocumentDto(
                name = entity.name,
                filePath = entity.filePath,
                fileSizeFormatted = entity.fileSizeFormatted,
                fileType = entity.fileType,
                mimeType = entity.mimeType,
                folderName = entity.folderName,
                storageBucket = "documents",
                storagePath = "user_uploads/${entity.name}",
                tags = entity.tags,
                notes = entity.notes
            )
        }
    }
}
