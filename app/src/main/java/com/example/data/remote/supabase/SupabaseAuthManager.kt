package com.example.data.remote.supabase

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Manages Supabase Authentication, session lifecycle, token persistence, and route protection.
 */
class SupabaseAuthManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("life_os_auth_prefs", Context.MODE_PRIVATE)

    private val _session = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = _session.asStateFlow()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        loadPersistedSession()
    }

    private fun loadPersistedSession() {
        val userId = prefs.getString("user_id", null)
        val email = prefs.getString("email", null)
        val displayName = prefs.getString("display_name", null)
        val accessToken = prefs.getString("access_token", null)
        val refreshToken = prefs.getString("refresh_token", "") ?: ""
        val expiresAt = prefs.getLong("expires_at", 0L)
        val isGuest = prefs.getBoolean("is_guest", false)

        if (isGuest) {
            _session.value = UserSession(
                userId = userId ?: "guest_local",
                email = email ?: "guest@local.lifeos",
                displayName = displayName ?: "Saumya (Offline)",
                accessToken = "guest_token",
                refreshToken = "",
                isGuestMode = true
            )
            SupabaseClient.authToken = null
        } else if (!userId.isNullOrBlank() && !accessToken.isNullOrBlank() && (expiresAt > System.currentTimeMillis())) {
            _session.value = UserSession(
                userId = userId,
                email = email ?: "",
                displayName = displayName ?: "Operator",
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresAt = expiresAt,
                isGuestMode = false
            )
            SupabaseClient.authToken = accessToken
        } else {
            _session.value = null
            SupabaseClient.authToken = null
        }
    }

    private fun persistSession(session: UserSession) {
        prefs.edit()
            .putString("user_id", session.userId)
            .putString("email", session.email)
            .putString("display_name", session.displayName)
            .putString("access_token", session.accessToken)
            .putString("refresh_token", session.refreshToken)
            .putLong("expires_at", session.expiresAt)
            .putBoolean("is_guest", session.isGuestMode)
            .apply()
        _session.value = session
        SupabaseClient.authToken = if (session.isGuestMode) null else session.accessToken
    }

    private fun clearPersistedSession() {
        prefs.edit().clear().apply()
        _session.value = null
        SupabaseClient.authToken = null
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }

    /**
     * Sign Up with Email and Password.
     */
    suspend fun signUp(name: String, email: String, password: String): Result<UserSession> = withContext(Dispatchers.IO) {
        _uiState.value = AuthUiState(isLoading = true)

        if (name.isBlank()) {
            val err = "Full Name cannot be empty."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalArgumentException(err))
        }

        if (!isValidEmail(email)) {
            val err = "Please enter a valid email address."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalArgumentException(err))
        }

        if (password.length < 6) {
            val err = "Password must be at least 6 characters long."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalArgumentException(err))
        }

        if (!SupabaseConfig.isConfigured()) {
            val err = "Supabase backend is not configured or publishable key is incomplete. Please set VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY in Secrets."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalStateException(err))
        }

        val api = SupabaseClient.getAuthApi()
        if (api == null) {
            val err = "Failed to initialize Supabase Auth client."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalStateException(err))
        }

        try {
            val request = SignUpRequest(
                email = email.trim(),
                password = password,
                data = mapOf("full_name" to name.trim())
            )
            val response = api.signUp(request)

            if (response.isSuccessful) {
                val body = response.body()
                val user = body?.user
                val accessToken = body?.accessToken

                if (!accessToken.isNullOrBlank() && user != null) {
                    val session = UserSession(
                        userId = user.id,
                        email = user.email ?: email.trim(),
                        displayName = name.trim(),
                        accessToken = accessToken,
                        refreshToken = body.refreshToken ?: "",
                        expiresAt = System.currentTimeMillis() + (body.expiresIn ?: 3600L) * 1000L
                    )
                    persistSession(session)
                    _uiState.value = AuthUiState(successMessage = "Account created and signed in successfully!")
                    Result.success(session)
                } else if (user != null) {
                    // Confirmation email flow
                    _uiState.value = AuthUiState(
                        successMessage = "Account created! Please check your email inbox to confirm your address before logging in."
                    )
                    val pendingSession = UserSession(
                        userId = user.id,
                        email = user.email ?: email.trim(),
                        displayName = name.trim(),
                        accessToken = "",
                        refreshToken = ""
                    )
                    Result.success(pendingSession)
                } else {
                    val err = body?.errorDescription ?: body?.msg ?: "Sign up failed. Please try again."
                    _uiState.value = AuthUiState(error = err)
                    Result.failure(Exception(err))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                _uiState.value = AuthUiState(error = errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            val err = e.localizedMessage ?: "Network connection error during sign up."
            _uiState.value = AuthUiState(error = err)
            Result.failure(e)
        }
    }

    /**
     * Sign In with Email and Password.
     */
    suspend fun login(email: String, password: String): Result<UserSession> = withContext(Dispatchers.IO) {
        _uiState.value = AuthUiState(isLoading = true)

        if (!isValidEmail(email)) {
            val err = "Please enter a valid email address."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalArgumentException(err))
        }

        if (password.isBlank()) {
            val err = "Password cannot be empty."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalArgumentException(err))
        }

        if (!SupabaseConfig.isConfigured()) {
            val err = "Supabase backend is not configured or publishable key is incomplete. Please set VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY in Secrets."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalStateException(err))
        }

        val api = SupabaseClient.getAuthApi()
        if (api == null) {
            val err = "Failed to initialize Supabase Auth client."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalStateException(err))
        }

        try {
            val request = SignInRequest(email = email.trim(), password = password)
            val response = api.signInWithPassword(grantType = "password", request = request)

            if (response.isSuccessful) {
                val body = response.body()
                val user = body?.user
                val accessToken = body?.accessToken

                if (!accessToken.isNullOrBlank() && user != null) {
                    val displayName = user.userMetadata?.get("full_name") ?: email.substringBefore("@")
                    val session = UserSession(
                        userId = user.id,
                        email = user.email ?: email.trim(),
                        displayName = displayName,
                        accessToken = accessToken,
                        refreshToken = body.refreshToken ?: "",
                        expiresAt = System.currentTimeMillis() + (body.expiresIn ?: 3600L) * 1000L
                    )
                    persistSession(session)
                    _uiState.value = AuthUiState()
                    Result.success(session)
                } else {
                    val err = body?.errorDescription ?: body?.msg ?: "Invalid login response from server."
                    _uiState.value = AuthUiState(error = err)
                    Result.failure(Exception(err))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                _uiState.value = AuthUiState(error = errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            val err = e.localizedMessage ?: "Network connection error during login."
            _uiState.value = AuthUiState(error = err)
            Result.failure(e)
        }
    }

    /**
     * Password Recovery.
     */
    suspend fun recoverPassword(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        _uiState.value = AuthUiState(isLoading = true)

        if (!isValidEmail(email)) {
            val err = "Please enter a valid email address."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalArgumentException(err))
        }

        if (!SupabaseConfig.isConfigured()) {
            val err = "Supabase backend is not configured. Please set VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY in Secrets."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalStateException(err))
        }

        val api = SupabaseClient.getAuthApi()
        if (api == null) {
            val err = "Failed to initialize Supabase Auth client."
            _uiState.value = AuthUiState(error = err)
            return@withContext Result.failure(IllegalStateException(err))
        }

        try {
            val response = api.recoverPassword(RecoverPasswordRequest(email.trim()))
            if (response.isSuccessful) {
                _uiState.value = AuthUiState(
                    successMessage = "Password recovery email sent! Check your inbox for reset instructions.",
                    isPasswordRecoverySent = true
                )
                Result.success(Unit)
            } else {
                val err = parseErrorMessage(response.errorBody()?.string())
                _uiState.value = AuthUiState(error = err)
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            val err = e.localizedMessage ?: "Failed to send password recovery email."
            _uiState.value = AuthUiState(error = err)
            Result.failure(e)
        }
    }

    /**
     * Logout.
     */
    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        val currentSession = _session.value
        val token = currentSession?.accessToken

        if (!token.isNullOrBlank() && !currentSession.isGuestMode && SupabaseConfig.isConfigured()) {
            try {
                SupabaseClient.getAuthApi()?.logout("Bearer $token")
            } catch (_: Throwable) {
                // Ignore network failure on logout
            }
        }

        clearPersistedSession()
        _uiState.value = AuthUiState()
        Result.success(Unit)
    }

    /**
     * Enters offline guest mode for testing local SQLite features without cloud backend.
     */
    fun enterGuestMode(displayName: String = "Saumya (Offline Mode)") {
        val guestSession = UserSession(
            userId = "guest_local",
            email = "guest@local.lifeos",
            displayName = displayName,
            accessToken = "guest_token",
            refreshToken = "",
            isGuestMode = true
        )
        persistSession(guestSession)
        _uiState.value = AuthUiState()
    }

    suspend fun signOut(): Result<Unit> = logout()

    fun continueAsGuest(displayName: String = "Guest Operator") {
        enterGuestMode(displayName)
    }

    fun clearSession() {
        clearPersistedSession()
    }

    private fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
    }

    private fun parseErrorMessage(errorBody: String?): String {
        if (errorBody.isNullOrBlank()) return "Authentication request failed. Please check your credentials."
        return try {
            val json = JSONObject(errorBody)
            when {
                json.has("msg") -> json.getString("msg")
                json.has("error_description") -> json.getString("error_description")
                json.has("message") -> json.getString("message")
                else -> errorBody
            }
        } catch (_: Throwable) {
            errorBody
        }
    }
}
