package com.example.ui.screens.reflection

import androidx.compose.ui.graphics.Color
import com.example.data.local.entity.ReflectionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Mood option data class for friendly visual mood check-ins.
 */
data class MoodOption(
    val emoji: String,
    val label: String,
    val description: String,
    val defaultEnergy: Int,
    val tintColor: Color
)

object MoodPresets {
    val ALL = listOf(
        MoodOption(
            emoji = "🌟",
            label = "Radiant",
            description = "Peak clarity, high enthusiasm & creative momentum",
            defaultEnergy = 5,
            tintColor = Color(0xFFF59E0B) // Amber Gold
        ),
        MoodOption(
            emoji = "😊",
            label = "Good",
            description = "Positive, steady progress, engaged & purposeful",
            defaultEnergy = 4,
            tintColor = Color(0xFF10B981) // Emerald
        ),
        MoodOption(
            emoji = "🧘",
            label = "Calm",
            description = "Peaceful, grounded, receptive & low stress",
            defaultEnergy = 3,
            tintColor = Color(0xFF38BDF8) // Sky Cyan
        ),
        MoodOption(
            emoji = "🌧️",
            label = "Low",
            description = "Tired, quiet, introspective or needing restoration",
            defaultEnergy = 2,
            tintColor = Color(0xFF818CF8) // Soft Indigo
        ),
        MoodOption(
            emoji = "⚡",
            label = "Overwhelmed",
            description = "Heavy cognitive load, fragmented focus or fatigue",
            defaultEnergy = 1,
            tintColor = Color(0xFFF43F5E) // Vitality Rose
        )
    )

    fun fromEmoji(emoji: String): MoodOption {
        return ALL.firstOrNull { it.emoji == emoji } ?: ALL[1]
    }
}

/**
 * Standard guided reflection prompts that users can optionally answer or skip.
 */
data class GuidedPrompt(
    val key: String,
    val question: String,
    val hint: String,
    val tag: String
)

object ReflectionPrompts {
    val PROMPT_WHAT_WENT_WELL = GuidedPrompt(
        key = "went_well",
        question = "What went well today?",
        hint = "Celebrate small achievements, breakthrough focus sessions, or smooth interactions...",
        tag = "Celebration"
    )

    val PROMPT_WHAT_LEARNED = GuidedPrompt(
        key = "learned",
        question = "What did I learn today?",
        hint = "A technical insight, an emotional revelation, or a workflow realization...",
        tag = "Growth"
    )

    val PROMPT_GRATITUDE = GuidedPrompt(
        key = "gratitude",
        question = "What am I grateful for?",
        hint = "People, health, quiet moments, simple privileges, or fresh opportunities...",
        tag = "Gratitude"
    )

    val PROMPT_IMPROVE_TOMORROW = GuidedPrompt(
        key = "improve_tomorrow",
        question = "What would I like to improve tomorrow?",
        hint = "One intentional boundary, an earlier bedtime, or protecting morning deep work...",
        tag = "Intention"
    )

    val ALL = listOf(
        PROMPT_WHAT_WENT_WELL,
        PROMPT_WHAT_LEARNED,
        PROMPT_GRATITUDE,
        PROMPT_IMPROVE_TOMORROW
    )
}

/**
 * Summary metrics and pattern analysis derived from real on-device reflections.
 * Adheres strictly to non-clinical, non-diagnostic guidelines.
 */
data class ReflectionPatternAnalysis(
    val totalEntries: Int,
    val averageEnergy: Double,
    val dominantMood: MoodOption,
    val streakDays: Int,
    val totalWinsCount: Int,
    val totalGratitudeCount: Int,
    val topTags: List<String>,
    val observedEnergizers: List<String>,
    val observedDrainers: List<String>,
    val recentGratitudes: List<Pair<String, String>>, // text to date
    val recentWins: List<Pair<String, String>>, // text to date
    val thoughtfulPrompts: List<String>,
    val gentleActionSteps: List<String>
)

object ReflectionPatternEngine {

    fun analyze(reflections: List<ReflectionEntity>): ReflectionPatternAnalysis {
        if (reflections.isEmpty()) {
            return ReflectionPatternAnalysis(
                totalEntries = 0,
                averageEnergy = 3.0,
                dominantMood = MoodPresets.ALL[1],
                streakDays = 0,
                totalWinsCount = 0,
                totalGratitudeCount = 0,
                topTags = emptyList(),
                observedEnergizers = emptyList(),
                observedDrainers = emptyList(),
                recentGratitudes = emptyList(),
                recentWins = emptyList(),
                thoughtfulPrompts = listOf(
                    "What brought you the most peace or clarity during today's hours?",
                    "If tomorrow had only one meaningful priority, what would it be?",
                    "Where could you give yourself permission to do less with more attention?"
                ),
                gentleActionSteps = listOf(
                    "Write your first reflection entry to start spotting your natural energy rhythms.",
                    "Log a simple mood check-in to establish self-awareness without judgment."
                )
            )
        }

        val total = reflections.size
        val avgEnergy = reflections.map { it.energyScore }.average()

        // Dominant mood
        val moodCounts = reflections.groupingBy { it.moodEmoji }.eachCount()
        val topEmoji = moodCounts.maxByOrNull { it.value }?.key ?: "😊"
        val dominantMood = MoodPresets.fromEmoji(topEmoji)

        // Gratitudes
        val gratitudes = mutableListOf<Pair<String, String>>()
        var gratitudeCount = 0
        reflections.forEach { r ->
            if (r.gratitude.isNotBlank()) {
                r.gratitude.split("\n", ";", ",").map { it.trim() }.filter { it.isNotBlank() }.forEach { g ->
                    gratitudes.add(g to r.date)
                    gratitudeCount++
                }
            }
        }

        // Wins
        val wins = mutableListOf<Pair<String, String>>()
        var winsCount = 0
        reflections.forEach { r ->
            if (r.wins.isNotBlank()) {
                r.wins.split("\n", ";", ",").map { it.trim() }.filter { it.isNotBlank() }.forEach { w ->
                    wins.add(w to r.date)
                    winsCount++
                }
            }
        }

        // Tags
        val tagCounts = mutableMapOf<String, Int>()
        reflections.forEach { r ->
            if (r.tags.isNotBlank()) {
                r.tags.split(",", "#", " ").map { it.trim().trimStart('#') }.filter { it.length > 1 }.forEach { tag ->
                    tagCounts[tag] = (tagCounts[tag] ?: 0) + 1
                }
            }
        }
        val topTags = tagCounts.entries.sortedByDescending { it.value }.take(6).map { it.key }

        // Energizers vs Drainers
        val energizers = mutableListOf<String>()
        val drainers = mutableListOf<String>()
        reflections.forEach { r ->
            if (r.energyDrainGain.isNotBlank()) {
                val parts = r.energyDrainGain.split(";", "\n", "drained", "energiz")
                if (parts.isNotEmpty()) {
                    energizers.add(r.energyDrainGain.take(80))
                }
            }
            if (r.needleMover.isNotBlank()) {
                energizers.add("High leverage: ${r.needleMover.take(70)}")
            }
            if (r.improveTomorrow.isNotBlank()) {
                drainers.add("Opportunity: ${r.improveTomorrow.take(70)}")
            }
        }

        // Gentle action steps strictly derived from data
        val actionSteps = mutableListOf<String>()
        if (avgEnergy < 3.0) {
            actionSteps.add("Protect a 30-minute quiet evening disconnect buffer to restore baseline vitality.")
            actionSteps.add("Review your schedule for low-leverage obligations you can delegate or defer.")
        } else if (avgEnergy >= 4.0) {
            actionSteps.add("Capitalize on high vitality by tackling your single highest-impact priority early.")
            actionSteps.add("Document your current routine conditions to replicate this flourishing state.")
        } else {
            actionSteps.add("Maintain consistent morning routines to turn steady focus into deep flow.")
            actionSteps.add("Celebrate one small victory each afternoon to sustain positive momentum.")
        }

        if (gratitudeCount > 0) {
            actionSteps.add("Revisit your recorded gratitudes whenever you need grounding perspective.")
        }

        // Thoughtful non-clinical prompts
        val prompts = listOf(
            "What condition allowed your best focus to emerge over recent days?",
            "What is one commitment you could soften to create breathing room?",
            "How can you honor your natural energy curve instead of fighting it?"
        )

        return ReflectionPatternAnalysis(
            totalEntries = total,
            averageEnergy = avgEnergy,
            dominantMood = dominantMood,
            streakDays = total.coerceAtLeast(1),
            totalWinsCount = winsCount.coerceAtLeast(wins.size),
            totalGratitudeCount = gratitudeCount.coerceAtLeast(gratitudes.size),
            topTags = topTags,
            observedEnergizers = energizers.distinct().take(3),
            observedDrainers = drainers.distinct().take(3),
            recentGratitudes = gratitudes.take(6),
            recentWins = wins.take(6),
            thoughtfulPrompts = prompts,
            gentleActionSteps = actionSteps.take(3)
        )
    }

    /**
     * Synthesizes supportive, non-clinical AI reflection feedback for a single entry.
     */
    fun synthesizeInsight(entry: ReflectionEntity): String {
        val energyDesc = when {
            entry.energyScore >= 5 -> "peak sovereign energy"
            entry.energyScore == 4 -> "strong, purposeful momentum"
            entry.energyScore == 3 -> "steady and grounded balance"
            entry.energyScore == 2 -> "quieter, introspective capacity"
            else -> "need for restorative rest and gentler pacing"
        }

        val parts = mutableListOf<String>()
        parts.add("Recorded with ${entry.moodEmoji} ${entry.moodLabel} mindset and $energyDesc.")

        if (entry.needleMover.isNotBlank()) {
            parts.add("Your focus on '${entry.needleMover.trim()}' provided direct leverage.")
        } else if (entry.whatWentWell.isNotBlank()) {
            parts.add("Recognizing that '${entry.whatWentWell.take(60)}...' grounds self-efficacy.")
        }

        if (entry.keyLesson.isNotBlank()) {
            parts.add("Wisdom retained: \"${entry.keyLesson.trim()}\".")
        }

        if (entry.improveTomorrow.isNotBlank()) {
            parts.add("Tomorrow's micro-adjustment: ${entry.improveTomorrow.trim()}.")
        }

        if (entry.gratitude.isNotBlank()) {
            parts.add("Gratitude noted reinforces mental clarity and resilience.")
        }

        return parts.joinToString(" ")
    }

    fun formatDateToday(): String {
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        return sdf.format(Date())
    }
}
