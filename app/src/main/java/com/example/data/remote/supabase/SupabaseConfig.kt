package com.example.data.remote.supabase

import com.example.BuildConfig

/**
 * Status of the Supabase Cloud Backend connection.
 */
enum class SupabaseConnectionState {
    UNCONFIGURED,       // Credentials are placeholder or empty (Local Room only)
    CONFIGURED_STANDBY, // Valid URL and Anon Key detected, awaiting ping/verification
    CONNECTING,         // Currently pinging Supabase endpoint (Loading state)
    CONNECTED,          // Successful handshake with live Supabase project (Success state)
    ERROR               // Connection failed, unreachable, or invalid credentials (Error state)
}

data class SupabaseConnectionStatus(
    val state: SupabaseConnectionState,
    val projectUrl: String = "",
    val message: String = "",
    val latencyMs: Long = 0L,
    val lastCheckedTimestamp: Long = 0L
)

/**
 * Supabase configuration provider.
 * Safely accesses VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY configured via Secrets panel in AI Studio.
 * Enforces zero-trust: only the public anon/publishable key is permitted on the client.
 * Never exposes or accepts a secret or service-role key.
 */
object SupabaseConfig {

    /**
     * Resolves the Supabase Project URL from VITE_SUPABASE_URL (with SUPABASE_URL fallback).
     * Checks System environment variables first, then BuildConfig.
     */
    val rawUrl: String
        get() {
            val envViteUrl = System.getenv("VITE_SUPABASE_URL")
            if (!envViteUrl.isNullOrBlank() && !envViteUrl.contains("placeholder")) return envViteUrl.trim()

            val buildConfigVite = try { BuildConfig.VITE_SUPABASE_URL } catch (e: Throwable) { "" }
            if (buildConfigVite.isNotBlank() && !buildConfigVite.contains("placeholder")) return buildConfigVite.trim()

            val envUrl = System.getenv("SUPABASE_URL")
            if (!envUrl.isNullOrBlank() && !envUrl.contains("placeholder")) return envUrl.trim()

            val buildConfigUrl = try { BuildConfig.SUPABASE_URL } catch (e: Throwable) { "" }
            if (buildConfigUrl.isNotBlank() && !buildConfigUrl.contains("placeholder")) return buildConfigUrl.trim()

            return ""
        }

    /**
     * Resolves the Supabase publishable anon key from VITE_SUPABASE_ANON_KEY (with SUPABASE_ANON_KEY fallback).
     * Checks System environment variables first, then BuildConfig.
     */
    val rawAnonKey: String
        get() {
            val envViteKey = System.getenv("VITE_SUPABASE_ANON_KEY")
            if (!envViteKey.isNullOrBlank() && !envViteKey.contains("placeholder")) return envViteKey.trim()

            val buildConfigVite = try { BuildConfig.VITE_SUPABASE_ANON_KEY } catch (e: Throwable) { "" }
            if (buildConfigVite.isNotBlank() && !buildConfigVite.contains("placeholder")) return buildConfigVite.trim()

            val envKey = System.getenv("SUPABASE_ANON_KEY")
            if (!envKey.isNullOrBlank() && !envKey.contains("placeholder")) return envKey.trim()

            val buildConfigKey = try { BuildConfig.SUPABASE_ANON_KEY } catch (e: Throwable) { "" }
            if (buildConfigKey.isNotBlank() && !buildConfigKey.contains("placeholder")) return buildConfigKey.trim()

            return ""
        }

    /**
     * Safety check: Enforces that no service-role or administrative secret key is provided.
     * The client must strictly use the public anon/publishable key.
     */
    fun isSecretOrServiceRoleKeyProvided(): Boolean {
        val key = rawAnonKey.lowercase()
        return key.contains("service_role") || key.contains("secret") || key.startsWith("sbp_")
    }

    /**
     * Checks whether real Supabase credentials have been configured.
     * Rejects empty strings, placeholders, service-role keys, or malformed URLs.
     */
    fun isConfigured(): Boolean {
        val url = rawUrl.trim()
        val key = rawAnonKey.trim()

        if (url.isBlank() || key.isBlank()) return false
        if (url.contains("placeholder") || key.contains("placeholder")) return false
        if (!url.startsWith("https://")) return false
        if (!url.contains("supabase.co") && !url.contains("localhost") && !url.contains("127.0.0.1")) return false
        if (key.length < 20) return false
        if (isSecretOrServiceRoleKeyProvided()) return false

        return true
    }

    /**
     * Formats a user-friendly masked display of the Supabase URL.
     */
    fun getMaskedUrl(): String {
        val url = rawUrl.trim()
        if (url.isBlank() || url.contains("placeholder")) return "Not Configured (Standby)"
        return if (url.length > 28) {
            "${url.take(18)}...${url.takeLast(8)}"
        } else url
    }

    /**
     * Returns an initial connection status based on configuration presence.
     */
    fun getInitialStatus(): SupabaseConnectionStatus {
        if (isSecretOrServiceRoleKeyProvided()) {
            return SupabaseConnectionStatus(
                state = SupabaseConnectionState.ERROR,
                projectUrl = rawUrl,
                message = "Security Warning: A service-role or secret key was detected. Only the public anon key (VITE_SUPABASE_ANON_KEY) is permitted on the client."
            )
        }

        return if (isConfigured()) {
            SupabaseConnectionStatus(
                state = SupabaseConnectionState.CONFIGURED_STANDBY,
                projectUrl = rawUrl,
                message = "Supabase configuration detected (VITE_SUPABASE_URL). Ready to test connection."
            )
        } else {
            SupabaseConnectionStatus(
                state = SupabaseConnectionState.UNCONFIGURED,
                projectUrl = "",
                message = "Running in Local-Only Mode. All records are stored privately on this device."
            )
        }
    }
}
