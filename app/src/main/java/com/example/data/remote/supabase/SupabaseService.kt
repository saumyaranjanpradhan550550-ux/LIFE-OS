package com.example.data.remote.supabase

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Service contract for managing Supabase cloud backend integration safely.
 * Adheres to zero-trust architecture: never exposes credentials or service-role keys.
 * Never claims connection until verified with an actual network test.
 */
interface SupabaseService {
    val connectionStatus: StateFlow<SupabaseConnectionStatus>
    val isTesting: StateFlow<Boolean>

    suspend fun checkHealth(): SupabaseConnectionStatus
    suspend fun testConnection(): Result<Long>
}

/**
 * Concrete implementation of the Supabase service layer.
 */
class SupabaseServiceImpl : SupabaseService {

    private val _connectionStatus = MutableStateFlow(SupabaseConfig.getInitialStatus())
    override val connectionStatus: StateFlow<SupabaseConnectionStatus> = _connectionStatus.asStateFlow()

    private val _isTesting = MutableStateFlow(false)
    override val isTesting: StateFlow<Boolean> = _isTesting.asStateFlow()

    /**
     * Inspects configuration and performs an actual network handshake with the project endpoint.
     * Transitions through:
     * - CONNECTING (Loading state)
     * - CONNECTED (Success state - verified by response)
     * - ERROR (Error state)
     */
    override suspend fun checkHealth(): SupabaseConnectionStatus = withContext(Dispatchers.IO) {
        if (SupabaseConfig.isSecretOrServiceRoleKeyProvided()) {
            val status = SupabaseConnectionStatus(
                state = SupabaseConnectionState.ERROR,
                projectUrl = SupabaseConfig.rawUrl,
                message = "Security Alert: Service-role or secret key detected. Client must only use VITE_SUPABASE_ANON_KEY."
            )
            _connectionStatus.value = status
            return@withContext status
        }

        if (!SupabaseConfig.isConfigured()) {
            val status = SupabaseConnectionStatus(
                state = SupabaseConnectionState.UNCONFIGURED,
                projectUrl = "",
                message = "Local-Only Mode. Please configure VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY in AI Studio Secrets."
            )
            _connectionStatus.value = status
            return@withContext status
        }

        // Set loading state
        _isTesting.value = true
        _connectionStatus.value = SupabaseConnectionStatus(
            state = SupabaseConnectionState.CONNECTING,
            projectUrl = SupabaseConfig.rawUrl,
            message = "Testing handshake with Supabase project endpoint..."
        )

        val testResult = SupabaseClient.testConnection()
        _isTesting.value = false

        val finalStatus = testResult.fold(
            onSuccess = { latency ->
                SupabaseConnectionStatus(
                    state = SupabaseConnectionState.CONNECTED,
                    projectUrl = SupabaseConfig.rawUrl,
                    message = "Connected to Supabase project (${latency}ms latency).",
                    latencyMs = latency,
                    lastCheckedTimestamp = System.currentTimeMillis()
                )
            },
            onFailure = { error ->
                SupabaseConnectionStatus(
                    state = SupabaseConnectionState.ERROR,
                    projectUrl = SupabaseConfig.rawUrl,
                    message = "Handshake failed: ${error.localizedMessage ?: "Network error or unreachable project"}",
                    lastCheckedTimestamp = System.currentTimeMillis()
                )
            }
        )

        _connectionStatus.value = finalStatus
        return@withContext finalStatus
    }

    override suspend fun testConnection(): Result<Long> = withContext(Dispatchers.IO) {
        val health = checkHealth()
        if (health.state == SupabaseConnectionState.CONNECTED) {
            Result.success(health.latencyMs)
        } else {
            Result.failure(IllegalStateException(health.message))
        }
    }
}
