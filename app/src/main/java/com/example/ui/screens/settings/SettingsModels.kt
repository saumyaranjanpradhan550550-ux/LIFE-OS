package com.example.ui.screens.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector

enum class SettingsTab(val id: String, val label: String, val icon: ImageVector) {
    PROFILE("profile", "Profile", Icons.Default.AccountCircle),
    PERSONALIZATION("personalization", "Personalization", Icons.Default.Tune),
    APPEARANCE("appearance", "Appearance", Icons.Default.DarkMode),
    LANGUAGE("language", "Language", Icons.Default.Language),
    NOTIFICATIONS("notifications", "Notifications", Icons.Default.Alarm),
    PREFERENCES("preferences", "Preferences", Icons.Default.CalendarMonth),
    DATA_PRIVACY("data_privacy", "Data & Privacy", Icons.Default.Security),
    CLOUD_BACKEND("cloud", "Cloud Sync", Icons.Default.CloudDone)
}

data class ProductivityStyleOption(
    val title: String,
    val subtitle: String,
    val iconDescription: String
)

data class PlanningStyleOption(
    val title: String,
    val description: String
)

data class FocusAreaOption(
    val title: String,
    val tag: String
)

data class LanguageOption(
    val code: String,
    val name: String,
    val nativeName: String,
    val region: String,
    val readiness: String,
    val isPrimary: Boolean = false
)

data class AvatarOption(
    val id: String,
    val title: String,
    val role: String,
    val emoji: String
)

object SettingsConfigData {
    val PRODUCTIVITY_STYLES = listOf(
        ProductivityStyleOption(
            title = "Deep Work",
            subtitle = "Uninterrupted 90-150 min focus bouts with protected high-energy cognitive windows.",
            iconDescription = "Deep Cognitive Focus"
        ),
        ProductivityStyleOption(
            title = "Time Blocking",
            subtitle = "Every hour of the day assigned a specific intention, priority, and time envelope.",
            iconDescription = "Calendar Precision"
        ),
        ProductivityStyleOption(
            title = "Pomodoro Focus",
            subtitle = "25-minute deliberate sprints with 5-minute structured recovery intervals.",
            iconDescription = "Sprint Cycles"
        ),
        ProductivityStyleOption(
            title = "80/20 Leverage",
            subtitle = "Relentless focus on the vital 20% inputs producing 80% compounding output.",
            iconDescription = "Pareto Efficiency"
        ),
        ProductivityStyleOption(
            title = "Flow State",
            subtitle = "High immersion through matched challenge levels, immediate feedback, and zero drag.",
            iconDescription = "Optimal Experience"
        )
    )

    val PLANNING_STYLES = listOf(
        PlanningStyleOption(
            title = "Time Blocked",
            description = "Strict calendar-aligned hourly time envelopes for scheduled tasks."
        ),
        PlanningStyleOption(
            title = "Priority Checklist",
            description = "Top 3 non-negotiables followed by secondary outcomes."
        ),
        PlanningStyleOption(
            title = "Morning Ritual + Evening Review",
            description = "Intentional dawn preparation paired with sunset retrospective."
        ),
        PlanningStyleOption(
            title = "Context Based",
            description = "Organized dynamically by cognitive energy, location, and tools."
        )
    )

    val FOCUS_AREAS = listOf(
        FocusAreaOption("Goal Execution & Growth", "High-Impact Milestones"),
        FocusAreaOption("Skill Mastery", "Deliberate Practice & XP"),
        FocusAreaOption("Financial Health", "Cashflow Discipline & Reserves"),
        FocusAreaOption("Mind & Balance", "Clarity, Energy & Reflection"),
        FocusAreaOption("Deep Productivity", "Throughput & Task Velocity")
    )

    val LANGUAGES = listOf(
        LanguageOption(
            code = "en",
            name = "English (US)",
            nativeName = "English",
            region = "Global Standard",
            readiness = "100% Active",
            isPrimary = true
        ),
        LanguageOption(
            code = "hi",
            name = "Hindi",
            nativeName = "हिंदी",
            region = "India",
            readiness = "Framework Ready"
        ),
        LanguageOption(
            code = "es",
            name = "Spanish",
            nativeName = "Español",
            region = "Spain / Latin America",
            readiness = "Framework Ready"
        ),
        LanguageOption(
            code = "fr",
            name = "French",
            nativeName = "Français",
            region = "France / Francophone",
            readiness = "Framework Ready"
        ),
        LanguageOption(
            code = "de",
            name = "German",
            nativeName = "Deutsch",
            region = "Germany / DACH",
            readiness = "Framework Ready"
        ),
        LanguageOption(
            code = "ja",
            name = "Japanese",
            nativeName = "日本語",
            region = "Japan",
            readiness = "Framework Ready"
        )
    )

    val AVATARS = listOf(
        AvatarOption("executive", "Executive Strategist", "Autonomous Operator", "⚡"),
        AvatarOption("zen", "Mindful Architect", "Clarity & Equanimity", "🧘"),
        AvatarOption("technologist", "Systems Engineer", "Deterministic Builder", "💻"),
        AvatarOption("creator", "Creative Director", "Original Synthesis", "🎨"),
        AvatarOption("scholar", "Polymath Scholar", "Perpetual Student", "📚")
    )

    val DATE_FORMATS = listOf(
        "MMM d, yyyy",
        "dd/MM/yyyy",
        "yyyy-MM-dd",
        "MM/dd/yyyy"
    )

    val WEEK_DAYS = listOf("Monday", "Sunday")

    val PLANNER_VIEWS = listOf("Daily", "Weekly", "Time Blocked")

    val MODULE_OPTIONS = listOf(
        Pair("goals", "Life Direction & Goals"),
        Pair("time", "Time & Routine Planner"),
        Pair("skills", "Skill Builder & Roadmap"),
        Pair("money", "Money Manager"),
        Pair("organizer", "Digital Organizer & Notes"),
        Pair("decision", "Decision Assistant Matrix"),
        Pair("reflection", "Personal Support & Journal")
    )
}
