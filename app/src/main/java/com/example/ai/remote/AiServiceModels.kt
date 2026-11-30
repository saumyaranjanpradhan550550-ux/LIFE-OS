package com.example.ai.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Supported AI execution providers for LIFE OS.
 */
enum class AiProvider(val label: String, val badge: String) {
    GEMINI_CLOUD("Google Gemini 1.5 Flash", "GEMINI CLOUD"),
    SUPABASE_EDGE("Supabase AI Gateway", "SUPABASE EDGE"),
    ON_DEVICE_HEURISTIC("On-Device Executive Engine", "LOCAL ENGINE")
}

/**
 * Active telemetry and connection state for the AI Assistant.
 */
data class AiProviderStatus(
    val provider: AiProvider,
    val modelName: String,
    val isLiveCloud: Boolean,
    val statusMessage: String,
    val lastTokensUsed: Int = 0,
    val lastLatencyMs: Long = 0L
)

/**
 * Gemini REST API Request & Response DTOs.
 */
@JsonClass(generateAdapter = true)
data class GeminiGenerateRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "role") val role: String = "user",
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Double = 0.7,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int = 1024,
    @Json(name = "topP") val topP: Double = 0.95
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null,
    @Json(name = "usageMetadata") val usageMetadata: GeminiUsageMetadata? = null,
    @Json(name = "error") val error: GeminiError? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null,
    @Json(name = "finishReason") val finishReason: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiUsageMetadata(
    @Json(name = "promptTokenCount") val promptTokenCount: Int = 0,
    @Json(name = "candidatesTokenCount") val candidatesTokenCount: Int = 0,
    @Json(name = "totalTokenCount") val totalTokenCount: Int = 0
)

@JsonClass(generateAdapter = true)
data class GeminiError(
    @Json(name = "code") val code: Int? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "status") val status: String? = null
)

/**
 * Supabase Edge Function AI Gateway Request & Response DTOs.
 */
@JsonClass(generateAdapter = true)
data class SupabaseAiEdgeRequest(
    @Json(name = "prompt") val prompt: String,
    @Json(name = "system_prompt") val systemPrompt: String,
    @Json(name = "context_json") val contextJson: String,
    @Json(name = "model") val model: String = "gemini-1.5-flash"
)

@JsonClass(generateAdapter = true)
data class SupabaseAiEdgeResponse(
    @Json(name = "reply") val reply: String? = null,
    @Json(name = "action_json") val actionJson: String? = null,
    @Json(name = "tokens_used") val tokensUsed: Int? = null,
    @Json(name = "error") val error: String? = null
)
