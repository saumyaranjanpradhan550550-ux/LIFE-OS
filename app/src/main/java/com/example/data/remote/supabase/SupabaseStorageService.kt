package com.example.data.remote.supabase

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class StorageUploadResult(
    val bucket: String,
    val storagePath: String,
    val publicUrl: String,
    val fileSizeBytes: Long
)

/**
 * Service managing real Supabase Storage interactions for LIFE OS documents.
 * Adheres to zero-trust private bucket policies.
 * Never fakes uploads when storage or backend is unconfigured.
 */
class SupabaseStorageService {

    companion object {
        const val BUCKET_NAME = "documents"
        const val MAX_FILE_SIZE_BYTES = 25 * 1024 * 1024L // 25 MB limit
        val ALLOWED_MIME_TYPES = setOf(
            "application/pdf",
            "text/plain",
            "text/markdown",
            "text/csv",
            "application/json",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-excel",
            "image/png",
            "image/jpeg",
            "image/webp"
        )
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Validates file size and MIME type.
     */
    fun validateFile(fileSizeBytes: Long, mimeType: String): Result<Unit> {
        if (fileSizeBytes <= 0) {
            return Result.failure(IllegalArgumentException("File is empty (0 bytes)."))
        }
        if (fileSizeBytes > MAX_FILE_SIZE_BYTES) {
            return Result.failure(IllegalArgumentException("File exceeds maximum allowed size of 25 MB."))
        }
        if (mimeType.isNotBlank() && mimeType !in ALLOWED_MIME_TYPES && !mimeType.startsWith("text/")) {
            return Result.failure(IllegalArgumentException("File format '$mimeType' is not supported. Supported: PDF, Markdown, Text, Spreadsheets, Images."))
        }
        return Result.success(Unit)
    }

    /**
     * Uploads a document to the private Supabase Storage 'documents' bucket.
     * Fails truthfully if Supabase is unconfigured, unreachable, or returns HTTP error.
     */
    suspend fun uploadDocument(
        fileName: String,
        mimeType: String,
        fileBytes: ByteArray
    ): Result<StorageUploadResult> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Supabase Storage is not configured. Provide VITE_SUPABASE_URL and VITE_SUPABASE_ANON_KEY.")
            )
        }

        val validation = validateFile(fileBytes.size.toLong(), mimeType)
        if (validation.isFailure) {
            return@withContext Result.failure(validation.exceptionOrNull()!!)
        }

        val projectUrl = SupabaseConfig.rawUrl.trimEnd('/')
        val anonKey = SupabaseConfig.rawAnonKey.trim()
        val sanitizedFileName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val storagePath = "uploads/${System.currentTimeMillis()}_$sanitizedFileName"
        val uploadUrl = "$projectUrl/storage/v1/object/$BUCKET_NAME/$storagePath"

        try {
            val mediaType = mimeType.toMediaTypeOrNull() ?: "application/octet-stream".toMediaTypeOrNull()
            val requestBody = fileBytes.toRequestBody(mediaType)

            val request = Request.Builder()
                .url(uploadUrl)
                .header("apikey", anonKey)
                .header("Authorization", "Bearer $anonKey")
                .header("Content-Type", mimeType)
                .post(requestBody)
                .build()

            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val authenticatedUrl = "$projectUrl/storage/v1/object/authenticated/$BUCKET_NAME/$storagePath"
                Result.success(
                    StorageUploadResult(
                        bucket = BUCKET_NAME,
                        storagePath = storagePath,
                        publicUrl = authenticatedUrl,
                        fileSizeBytes = fileBytes.size.toLong()
                    )
                )
            } else {
                val errorBody = response.body?.string() ?: response.message
                Result.failure(Exception("Supabase Storage error (HTTP ${response.code}): $errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deletes a document from the private Supabase Storage 'documents' bucket.
     */
    suspend fun deleteDocument(storagePath: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Supabase Storage is not configured.")
            )
        }

        val projectUrl = SupabaseConfig.rawUrl.trimEnd('/')
        val anonKey = SupabaseConfig.rawAnonKey.trim()
        val deleteUrl = "$projectUrl/storage/v1/object/$BUCKET_NAME/$storagePath"

        try {
            val request = Request.Builder()
                .url(deleteUrl)
                .header("apikey", anonKey)
                .header("Authorization", "Bearer $anonKey")
                .delete()
                .build()

            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful || response.code == 404) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete file from Supabase Storage: HTTP ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
