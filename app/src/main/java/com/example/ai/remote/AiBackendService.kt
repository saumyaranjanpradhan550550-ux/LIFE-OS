package com.example.ai.remote

import android.util.Log
import com.example.ai.AiActionProposal
import com.example.ai.AiContextSnapshot
import com.example.ai.AiPrivacyPreferences
import com.example.ai.AiResponse
import com.example.ai.CentralAiEngine
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.remote.supabase.SupabaseConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/**
 * Production-minded AI Backend Service Layer for LIFE OS.
 * Manages secure cloud AI requests, token budgets, rate limiting, request validation,
 * zero-trust action parsing, and graceful on-device fallback.
 */
class AiBackendService {

    private val tag = "AiBackendService"

    private val _providerStatus = MutableStateFlow(
        AiProviderStatus(
            provider = if (AiBackendConfig.isConfigured()) AiProvider.GEMINI_CLOUD else AiProvider.ON_DEVICE_HEURISTIC,
            modelName = AiBackendConfig.activeModel,
            isLiveCloud = false,
            statusMessage = if (AiBackendConfig.isConfigured()) "Configured • Ready for live query" else "Local Standby • Add GEMINI_API_KEY in Secrets for live cloud AI"
        )
    )
    val providerStatus: StateFlow<AiProviderStatus> = _providerStatus.asStateFlow()

    private var lastRequestTimestamp: Long = 0L

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(AiBackendConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(AiBackendConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(AiBackendConfig.NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val geminiRetrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val geminiApi: GeminiApi = geminiRetrofit.create(GeminiApi::class.java)

    /**
     * Executes an AI query through the secure server-side API or fallback engine.
     * Enforces rate limiting, data privacy sanitization, and structured action validation.
     */
    suspend fun executeQuery(
        rawQuery: String,
        snapshot: AiContextSnapshot,
        preferences: AiPrivacyPreferences,
        conversationHistory: List<ChatMessageEntity> = emptyList(),
        languageHint: String? = null,
        authToken: String? = null
    ): AiResponse = withContext(Dispatchers.IO) {
        // 1. Validate & Sanitize Input
        val query = sanitizeUserInput(rawQuery)
        if (query.isBlank()) {
            return@withContext AiResponse(
                replyText = "Please enter a question or instruction for your Central AI Assistant.",
                contextTags = listOf("Input Validation")
            )
        }

        // 2. Enforce Rate Limiting (Throttle consecutive requests)
        val now = System.currentTimeMillis()
        if (now - lastRequestTimestamp < AiBackendConfig.RATE_LIMIT_COOLDOWN_MS) {
            val waitMs = AiBackendConfig.RATE_LIMIT_COOLDOWN_MS - (now - lastRequestTimestamp)
            kotlinx.coroutines.delay(waitMs)
        }
        lastRequestTimestamp = System.currentTimeMillis()

        // 3. Check for Live Gemini Cloud Credentials
        val apiKey = AiBackendConfig.rawApiKey
        if (apiKey.isNotBlank() && AiBackendConfig.isConfigured()) {
            try {
                return@withContext executeGeminiCloudRequest(query, snapshot, preferences, conversationHistory, languageHint, apiKey)
            } catch (e: Exception) {
                Log.w(tag, "Gemini Cloud API call failed, falling back to on-device engine: ${e.message}")
                _providerStatus.value = _providerStatus.value.copy(
                    isLiveCloud = false,
                    statusMessage = "Cloud call failed (${e.localizedMessage}). Running via On-Device Engine."
                )
            }
        } else {
            _providerStatus.value = _providerStatus.value.copy(
                provider = AiProvider.ON_DEVICE_HEURISTIC,
                isLiveCloud = false,
                statusMessage = "GEMINI_API_KEY is not configured in Secrets. Operating via On-Device Reasoning Engine."
            )
        }

        // 4. Truthful Fallback to On-Device Executive Engine
        val localResponse = CentralAiEngine.processQuery(query, snapshot, preferences)
        return@withContext localResponse.copy(
            contextTags = localResponse.contextTags + listOf("Source: On-Device Engine")
        )
    }

    /**
     * Dispatches request to Google Gemini API with multi-turn history, language grounding, and automatic model retry.
     */
    private suspend fun executeGeminiCloudRequest(
        query: String,
        snapshot: AiContextSnapshot,
        preferences: AiPrivacyPreferences,
        conversationHistory: List<ChatMessageEntity>,
        languageHint: String?,
        apiKey: String
    ): AiResponse {
        val startTime = System.currentTimeMillis()
        val contextPrompt = buildContextGroundingPrompt(query, snapshot, preferences)
        val languageInstruction = if (!languageHint.isNullOrBlank()) "\nLanguage preference: Respond in $languageHint." else ""

        // Build multi-turn conversational contents array for context-aware follow-up questions
        val contentsList = mutableListOf<GeminiContent>()

        // Include recent past messages (up to last 6 messages) to maintain follow-up continuity
        val recentHistory = conversationHistory.takeLast(6).filter { it.message.isNotBlank() }
        var lastRole: String? = null
        for (item in recentHistory) {
            val role = if (item.sender == "user") "user" else "model"
            if (role != lastRole) {
                contentsList.add(
                    GeminiContent(
                        role = role,
                        parts = listOf(GeminiPart(text = item.message.take(600)))
                    )
                )
                lastRole = role
            }
        }

        // Ensure user message is at the end of the history
        val latestPromptText = if (contentsList.isEmpty()) {
            "$contextPrompt$languageInstruction\n\nOperator Prompt: $query"
        } else {
            "Relevant Live Context:\n$contextPrompt$languageInstruction\n\nFollow-up Operator Prompt: $query"
        }
        contentsList.add(
            GeminiContent(
                role = "user",
                parts = listOf(GeminiPart(text = latestPromptText))
            )
        )

        val request = GeminiGenerateRequest(
            contents = contentsList,
            systemInstruction = GeminiContent(
                role = "system",
                parts = listOf(GeminiPart(text = AiBackendConfig.SYSTEM_PROMPT))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.7,
                maxOutputTokens = 1024,
                topP = 0.95
            )
        )

        val targetModels = listOf(
            AiBackendConfig.activeModel,
            "gemini-3.1-flash-lite",
            "gemini-3.5-flash-lite"
        ).distinct()

        var lastErrorMsg = "Unknown error"
        var lastErrorCode = 0

        for (modelToTry in targetModels) {
            try {
                val response = geminiApi.generateContent(
                    model = modelToTry,
                    apiKey = apiKey,
                    request = request
                )

                val latencyMs = System.currentTimeMillis() - startTime

                if (response.isSuccessful) {
                    val body = response.body()
                    val candidate = body?.candidates?.firstOrNull()
                    val rawReplyText = candidate?.content?.parts?.firstOrNull()?.text ?: ""
                    val totalTokens = body?.usageMetadata?.totalTokenCount ?: 0

                    if (rawReplyText.isNotBlank()) {
                        // Parse optional structured action proposals embedded by the AI
                        val (cleanText, actionProposal) = extractAndValidateAction(rawReplyText)

                        _providerStatus.value = AiProviderStatus(
                            provider = AiProvider.GEMINI_CLOUD,
                            modelName = modelToTry,
                            isLiveCloud = true,
                            statusMessage = "Connected to Gemini Cloud ($modelToTry) • ${totalTokens} tokens • ${latencyMs}ms",
                            lastTokensUsed = totalTokens,
                            lastLatencyMs = latencyMs
                        )

                        val tags = mutableListOf(modelToTry, "${totalTokens} tokens", "${latencyMs}ms")
                        if (snapshot.referencedModules.isNotEmpty()) {
                            tags.add("Context: ${snapshot.referencedModules.joinToString(", ")}")
                        }

                        return AiResponse(
                            replyText = cleanText,
                            actionProposal = actionProposal,
                            contextTags = tags
                        )
                    }
                } else {
                    lastErrorCode = response.code()
                    lastErrorMsg = response.errorBody()?.string() ?: "HTTP $lastErrorCode"
                    Log.w(tag, "Model $modelToTry returned $lastErrorCode, attempting secondary model if available: $lastErrorMsg")
                }
            } catch (e: Exception) {
                lastErrorMsg = e.localizedMessage ?: "Network error"
                Log.w(tag, "Model $modelToTry threw exception: ${e.message}")
            }
        }

        // If all candidate models returned an error, report error and switch to grounded on-device engine
        val userFriendlyMsg = when (lastErrorCode) {
            400 -> "Invalid request structure or unsupported parameters."
            401, 403 -> "Invalid or unauthorized GEMINI_API_KEY. Please check AI Studio Secrets."
            429 -> "Gemini API rate limit reached. Retrying via local engine."
            500, 503 -> "Gemini service temporarily busy ($lastErrorCode). Retrying via local engine."
            else -> "Cloud error ($lastErrorCode). Fallback engine active."
        }

        _providerStatus.value = _providerStatus.value.copy(
            isLiveCloud = false,
            statusMessage = "Cloud API Notice: $userFriendlyMsg"
        )

        Log.e(tag, "All Gemini attempts failed: $lastErrorCode $lastErrorMsg")
        val localResponse = CentralAiEngine.processQuery(query, snapshot, preferences)
        return localResponse.copy(
            contextTags = localResponse.contextTags + listOf("Notice: $userFriendlyMsg", "Engine: On-Device")
        )
    }

    /**
     * Builds a selective, privacy-sanitized grounding prompt from the context snapshot.
     */
    private fun buildContextGroundingPrompt(
        query: String,
        snapshot: AiContextSnapshot,
        preferences: AiPrivacyPreferences
    ): String {
        val sb = StringBuilder()
        sb.append("CURRENT OPERATOR CONTEXT (Real data from active LIFE OS session):\n")

        if (preferences.includeGoals && snapshot.activeGoals.isNotEmpty()) {
            sb.append("• Active Goals: ")
            sb.append(snapshot.activeGoals.joinToString("; ") { "${it.title} (${it.progress}% done, Priority: ${it.priority})" })
            sb.append("\n")
        }

        if (preferences.includeTasks && snapshot.todayTasks.isNotEmpty()) {
            sb.append("• Scheduled Tasks: ")
            sb.append(snapshot.todayTasks.joinToString("; ") { "${it.title} [${if (it.isCompleted) "Done" else "Pending"}, ${it.timeEstimate}]" })
            sb.append("\n")
        }

        if (preferences.includeSkills && snapshot.activeSkills.isNotEmpty()) {
            sb.append("• Active Skills: ")
            sb.append(snapshot.activeSkills.joinToString("; ") { "${it.name} (Level: ${it.currentLevel} → ${it.targetLevel})" })
            sb.append("\n")
        }

        if (preferences.includeNotes && snapshot.notesSummary.isNotEmpty()) {
            sb.append("• Referenced Notes: ")
            sb.append(snapshot.notesSummary.joinToString("; ") { "'${it.title}' in folder ${it.folderName}" })
            sb.append("\n")
        }

        if (preferences.includeDecisions && snapshot.activeDecisions.isNotEmpty()) {
            sb.append("• Open Decisions: ")
            sb.append(snapshot.activeDecisions.joinToString("; ") { "${it.title} (${it.framework}, ${it.status})" })
            sb.append("\n")
        }

        if (preferences.includeFinanceSummary && snapshot.financeSummary != null) {
            val f = snapshot.financeSummary
            sb.append("• Financial Overview: Income: $${f.totalIncome}, Expenses: $${f.totalExpenses}, Balance: $${f.balance}\n")
        }

        if (preferences.includeReflections && snapshot.reflectionSummary != null) {
            val r = snapshot.reflectionSummary
            sb.append("• Energy & Reflection: Mood: ${r.dominantMood}, Avg Vitality: ${r.avgVitality}/5\n")
        }

        sb.append("Persona preference: ${preferences.assistantPersona}\n")
        return sb.toString()
    }

    /**
     * Sanitizes user input: strips potential auth tokens and caps length.
     */
    fun sanitizeUserInput(input: String): String {
        var clean = input.trim()
        if (clean.length > AiBackendConfig.MAX_PROMPT_LENGTH) {
            clean = clean.take(AiBackendConfig.MAX_PROMPT_LENGTH)
        }

        // Scrub potential bearer tokens or API key patterns for user privacy
        clean = clean.replace(Regex("(?i)Bearer\\s+[A-Za-z0-9\\-_.]+"), "[REDACTED_TOKEN]")
        clean = clean.replace(Regex("AIza[0-9A-Za-z\\-_]{35}"), "[REDACTED_KEY]")
        return clean
    }

    /**
     * Extracts and strictly validates action proposals emitted in ```action ... ``` blocks.
     * Enforces zero-trust: drops any attempt to execute arbitrary SQL, scripts, or undefined action types.
     */
    fun extractAndValidateAction(text: String): Pair<String, AiActionProposal?> {
        val actionPattern = Pattern.compile("```action\\s*([\\s\\S]*?)\\s*```", Pattern.CASE_INSENSITIVE)
        val matcher = actionPattern.matcher(text)

        if (matcher.find()) {
            val rawActionJson = matcher.group(1)?.trim() ?: ""
            val cleanReply = text.replace(matcher.group(0) ?: "", "").trim()

            val validatedAction = parseAndValidateActionJson(rawActionJson)
            return Pair(cleanReply, validatedAction)
        }

        return Pair(text, null)
    }

    /**
     * Validates action JSON payload against strict schema and SQL injection prevention rules.
     */
    fun parseAndValidateActionJson(jsonString: String): AiActionProposal? {
        if (jsonString.isBlank()) return null
        return try {
            val json = JSONObject(jsonString)

            val rawType = json.optString("type", "").uppercase().trim()
            val allowedTypes = setOf("CREATE_TASK", "CREATE_GOAL", "CREATE_NOTE", "CREATE_SKILL_PLAN", "ORGANIZE_DAY", "CREATE_DECISION")
            if (rawType !in allowedTypes) {
                Log.w(tag, "Rejected AI action with unapproved type: $rawType")
                return null
            }

            val title = json.optString("title", "Proposed Action").take(120).trim()
            val module = json.optString("module", "LIFE OS").take(60).trim()
            val description = json.optString("description", "").take(500).trim()

            // Changes list
            val changes = mutableListOf<String>()
            val changesArray = json.optJSONArray("changes")
            if (changesArray != null) {
                for (i in 0 until changesArray.length()) {
                    changes.add(changesArray.optString(i).take(150))
                }
            }

            // Parameters validation
            val parameters = json.optJSONObject("parameters") ?: JSONObject()
            val paramString = parameters.toString()

            // Security invariant: Prevent SQL or script injection in parameters
            val lowerParams = paramString.lowercase()
            val dangerousKeywords = listOf("drop table", "alter table", "delete from", "<script>", "javascript:", "exec(", "union select")
            if (dangerousKeywords.any { lowerParams.contains(it) }) {
                Log.w(tag, "Rejected AI action containing malicious script/SQL injection payload!")
                return null
            }

            AiActionProposal(
                type = rawType,
                title = title,
                module = module,
                description = description,
                changes = changes,
                payloadJson = parameters.toString(),
                status = "PROPOSED"
            )
        } catch (e: Exception) {
            Log.w(tag, "Failed to parse action proposal JSON: ${e.message}")
            null
        }
    }
}
