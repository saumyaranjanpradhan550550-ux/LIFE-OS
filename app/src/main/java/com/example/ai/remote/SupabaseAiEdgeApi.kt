package com.example.ai.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit interface for Supabase Edge Functions AI Gateway.
 */
interface SupabaseAiEdgeApi {

    @POST("functions/v1/ai-assistant")
    suspend fun processAiQuery(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Body request: SupabaseAiEdgeRequest
    ): Response<SupabaseAiEdgeResponse>
}
