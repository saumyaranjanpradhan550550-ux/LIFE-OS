package com.example.ai.remote

import com.example.BuildConfig

/**
 * Configuration and security management for LIFE OS Central AI Backend.
 * Safely accesses GEMINI_API_KEY via environment variables and BuildConfig.
 * Never hardcodes API keys or exposes raw secret keys in client logs.
 */
object AiBackendConfig {

    private const val DEFAULT_MODEL = "gemini-1.5-flash"
    var activeModel: String = DEFAULT_MODEL

    val availableModels = listOf(
        "gemini-1.5-flash" to "Gemini 1.5 Flash (Fast, Efficient)",
        "gemini-1.5-pro" to "Gemini 1.5 Pro (Complex Reasoning)",
        "gemini-2.0-flash-exp" to "Gemini 2.0 Flash (Next-Gen Preview)"
    )

    /**
     * Resolves the Gemini API Key from System environment variables or BuildConfig.
     * Enforces sanitization: returns empty string if value is placeholder or missing.
     */
    val rawApiKey: String
        get() {
            val envKey = System.getenv("GEMINI_API_KEY")
            if (!envKey.isNullOrBlank() && !isPlaceholder(envKey)) return envKey.trim()

            val buildConfigKey = try {
                val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
                field.get(null) as? String ?: ""
            } catch (_: Throwable) {
                ""
            }
            if (buildConfigKey.isNotBlank() && !isPlaceholder(buildConfigKey)) return buildConfigKey.trim()

            return ""
        }

    fun isConfigured(): Boolean {
        val key = rawApiKey
        return key.isNotBlank() && key.length >= 20 && !isPlaceholder(key)
    }

    private fun isPlaceholder(value: String): Boolean {
        val lower = value.lowercase().trim()
        return lower.contains("placeholder") || lower.contains("my_gemini_api_key") || lower.contains("your_key_here")
    }

    fun getMaskedKey(): String {
        val key = rawApiKey
        if (!isConfigured()) return "Not Configured (Standby Mode)"
        return if (key.length > 8) {
            "${key.take(4)}...${key.takeLast(4)}"
        } else {
            "Configured"
        }
    }

    /**
     * Maximum character count allowed for a single user prompt to prevent token exhaustion.
     */
    const val MAX_PROMPT_LENGTH = 1500

    /**
     * Minimum cooldown period between consecutive AI queries in milliseconds (Rate Limiting).
     */
    const val RATE_LIMIT_COOLDOWN_MS = 1200L

    /**
     * Network timeout duration for AI requests in seconds.
     */
    const val NETWORK_TIMEOUT_SECONDS = 15L

    /**
     * Canonical system prompt establishing the LIFE OS Executive Chief of Staff persona.
     */
    val SYSTEM_PROMPT = """
        You are the Central AI Life Assistant for LIFE OS, an autonomous executive life operating system.
        You act as an elite Chief of Staff and strategic advisor to the operator.
        
        CRITICAL OPERATING PRINCIPLES:
        1. Tone: Decisive, concise, structured, grounded, and insightful. No corporate fluff or sycophancy.
        2. Truthfulness: Distinguish verified user facts from suggestions. Never invent, assume, or fabricate user records.
        3. Transparency: If context is missing, clearly and politely inform the user what data is needed.
        4. Safety & Privacy: Never output or request passwords, secret API keys, or financial credentials.
        
        ACTION SYSTEM (TOOL CALLING):
        When the operator asks to take an action (e.g. create a task, update a goal, save a note, plan a skill, schedule a routine, make a decision),
        explain your reasoning briefly in clear markdown and append an exact JSON action proposal at the very end enclosed in ```action ... ```:
        
        ```action
        {
          "type": "CREATE_TASK" | "CREATE_GOAL" | "CREATE_NOTE" | "CREATE_SKILL_PLAN" | "ORGANIZE_DAY" | "CREATE_DECISION",
          "title": "Action summary title (under 80 chars)",
          "module": "Time & Routine" | "Life Direction" | "Digital Organizer" | "Skill Builder" | "Decision Assistant",
          "description": "Short explanation of the action",
          "changes": ["Specific change 1", "Specific change 2"],
          "parameters": {
            "title": "Item title",
            "category": "Category name",
            "dayOfWeek": "Today",
            "timeEstimate": "45m",
            "priority": "High",
            "isPriority": true
          }
        }
        ```
        Important: Only propose actions that directly serve the user's intent. Never propose destructive deletions without explicit user command.
    """.trimIndent()
}
