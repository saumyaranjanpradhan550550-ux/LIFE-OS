package com.example.data.remote.supabase

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton factory managing the Supabase OkHttpClient and Retrofit REST API.
 */
object SupabaseClient {

    private var apiInstance: SupabaseRestApi? = null
    private var lastUrl: String = ""
    private var lastKey: String = ""

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Volatile
    var authToken: String? = null
        set(value) {
            field = value
            synchronized(this) {
                apiInstance = null
            }
        }

    /**
     * Retrieves or builds the active SupabaseRestApi instance.
     * Returns null if Supabase is unconfigured.
     */
    fun getApi(): SupabaseRestApi? {
        if (!SupabaseConfig.isConfigured()) return null

        val currentUrl = SupabaseConfig.rawUrl.trim().trimEnd('/')
        val currentKey = SupabaseConfig.rawAnonKey.trim()

        if (apiInstance != null && currentUrl == lastUrl && currentKey == lastKey) {
            return apiInstance
        }

        synchronized(this) {
            val authInterceptor = Interceptor { chain ->
                val bearerToken = authToken?.takeIf { it.isNotBlank() } ?: currentKey
                val request = chain.request().newBuilder()
                    .header("apikey", currentKey)
                    .header("Authorization", "Bearer $bearerToken")
                    .header("Content-Type", "application/json")
                    .build()
                chain.proceed(request)
            }

            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            val baseUrl = "$currentUrl/rest/v1/"

            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()

            val instance = retrofit.create(SupabaseRestApi::class.java)
            apiInstance = instance
            lastUrl = currentUrl
            lastKey = currentKey
            return instance
        }
    }

    private var authApiInstance: SupabaseAuthApi? = null

    /**
     * Retrieves or builds the active SupabaseAuthApi instance for GoTrue auth.
     */
    fun getAuthApi(): SupabaseAuthApi? {
        if (!SupabaseConfig.isConfigured()) return null

        val currentUrl = SupabaseConfig.rawUrl.trim().trimEnd('/')
        val currentKey = SupabaseConfig.rawAnonKey.trim()

        if (authApiInstance != null && currentUrl == lastUrl && currentKey == lastKey) {
            return authApiInstance
        }

        synchronized(this) {
            val authInterceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("apikey", currentKey)
                    .addHeader("Content-Type", "application/json")
                    .build()
                chain.proceed(request)
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            val baseUrl = "$currentUrl/auth/v1/"

            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()

            val instance = retrofit.create(SupabaseAuthApi::class.java)
            authApiInstance = instance
            return instance
        }
    }

    /**
     * Performs a non-destructive handshake ping to verify whether the configured Supabase endpoint is live.
     * Returns latency in milliseconds on success.
     */
    suspend fun testConnection(): Result<Long> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Supabase is not configured. Add VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY in AI Studio Secrets.")
            )
        }

        val api = getApi() ?: return@withContext Result.failure(
            IllegalStateException("Failed to initialize Supabase client.")
        )

        val startTime = System.currentTimeMillis()
        try {
            val response = api.pingHealth()
            val latency = System.currentTimeMillis() - startTime
            if (response.isSuccessful) {
                Result.success(latency)
            } else if (response.code() == 401) {
                Result.failure(Exception("HTTP 401 Unauthorized: Invalid API key. Please verify VITE_SUPABASE_ANON_KEY in the Secrets panel."))
            } else if (response.code() == 404) {
                Result.failure(Exception("HTTP 404 Not Found: Project endpoint not reached. Please check VITE_SUPABASE_URL."))
            } else {
                Result.failure(Exception("Supabase responded with HTTP ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
