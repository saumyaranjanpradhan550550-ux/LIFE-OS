package com.example.data.remote.supabase

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit REST interface for Supabase GoTrue Auth endpoints (/auth/v1/).
 */
interface SupabaseAuthApi {

    @POST("signup")
    suspend fun signUp(
        @Body request: SignUpRequest
    ): Response<AuthResponse>

    @POST("token")
    suspend fun signInWithPassword(
        @Query("grant_type") grantType: String = "password",
        @Body request: SignInRequest
    ): Response<AuthResponse>

    @POST("recover")
    suspend fun recoverPassword(
        @Body request: RecoverPasswordRequest
    ): Response<ResponseBody>

    @POST("logout")
    suspend fun logout(
        @Header("Authorization") bearerToken: String
    ): Response<ResponseBody>

    @GET("user")
    suspend fun getUser(
        @Header("Authorization") bearerToken: String
    ): Response<SupabaseUser>
}
