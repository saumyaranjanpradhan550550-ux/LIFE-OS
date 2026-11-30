package com.example.ui.screens.goals

import androidx.compose.ui.graphics.Color

object GoalCategoryHelper {
    val categories = listOf(
        "Career",
        "Education",
        "Business",
        "Personal Growth",
        "Creativity",
        "Financial",
        "Lifestyle",
        "Other"
    )

    fun getCategoryColor(category: String): Color {
        return when (category.lowercase().trim()) {
            "career" -> Color(0xFF38BDF8)
            "education" -> Color(0xFF818CF8)
            "business" -> Color(0xFFF59E0B)
            "personal growth", "personal" -> Color(0xFF10B981)
            "creativity" -> Color(0xFFC084FC)
            "financial", "wealth" -> Color(0xFF34D399)
            "lifestyle", "health" -> Color(0xFFFB7185)
            else -> Color(0xFF94A3B8)
        }
    }
}
