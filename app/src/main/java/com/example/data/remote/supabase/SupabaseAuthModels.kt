package com.example.data.remote.supabase

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Data structures for Supabase GoTrue Authentication API requests and responses.
 */

@JsonClass(generateAdapter = true)
data class SignUpRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "data") val data: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class SignInRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

@JsonClass(generateAdapter = true)
data class RecoverPasswordRequest(
    @Json(name = "email") val email: String
)

@JsonClass(generateAdapter = true)
data class SupabaseUser(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "user_metadata") val userMetadata: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "token_type") val tokenType: String? = null,
    @Json(name = "expires_in") val expiresIn: Long? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "user") val user: SupabaseUser? = null,
    @Json(name = "error_description") val errorDescription: String? = null,
    @Json(name = "msg") val msg: String? = null
)

/**
 * Active authenticated session representation.
 * Persists locally and guards protected screens.
 */
data class UserSession(
    val userId: String,
    val email: String,
    val displayName: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long = System.currentTimeMillis() + 3600 * 1000L,
    val isGuestMode: Boolean = false
) {
    val isGuest: Boolean get() = isGuestMode

    fun isValid(): Boolean = isGuestMode || (accessToken.isNotBlank() && (System.currentTimeMillis() / 1000L < expiresAt || System.currentTimeMillis() < expiresAt))

    fun toJson(): String {
        val json = org.json.JSONObject()
        json.put("userId", userId)
        json.put("email", email)
        json.put("displayName", displayName)
        json.put("accessToken", accessToken)
        json.put("refreshToken", refreshToken)
        json.put("expiresAt", expiresAt)
        json.put("isGuestMode", isGuestMode)
        return json.toString()
    }

    companion object {
        fun createGuest(displayName: String = "Guest Operator"): UserSession = UserSession(
            userId = "guest_local",
            email = "guest@lifeos.local",
            displayName = displayName,
            accessToken = "guest_sandbox_token",
            refreshToken = "",
            expiresAt = Long.MAX_VALUE,
            isGuestMode = true
        )

        fun fromJson(jsonStr: String): UserSession? {
            return try {
                val json = org.json.JSONObject(jsonStr)
                UserSession(
                    userId = json.getString("userId"),
                    email = json.getString("email"),
                    displayName = json.optString("displayName", "Operator"),
                    accessToken = json.getString("accessToken"),
                    refreshToken = json.optString("refreshToken", ""),
                    expiresAt = json.optLong("expiresAt", System.currentTimeMillis() + 3600 * 1000L),
                    isGuestMode = json.optBoolean("isGuestMode", false)
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

/**
 * UI State for Auth Screens (Loading, Error, Success).
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isPasswordRecoverySent: Boolean = false
)
