package com.example.data.remote.supabase

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit REST interface for Supabase PostgREST & Storage API endpoints.
 * Provides complete Create, Read, Update, Delete (CRUD) operations.
 */
interface SupabaseRestApi {

    /**
     * Health check endpoint pinging the root of PostgREST OpenAPI spec.
     */
    @GET("/")
    suspend fun pingHealth(): Response<ResponseBody>

    // -------------------------------------------------------------
    // Profiles
    // -------------------------------------------------------------
    @GET("profiles?select=*")
    suspend fun getProfiles(): Response<List<SupabaseProfileDto>>

    @POST("profiles")
    suspend fun upsertProfile(
        @Body profile: SupabaseProfileDto,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation"
    ): Response<List<SupabaseProfileDto>>

    // -------------------------------------------------------------
    // Goals
    // -------------------------------------------------------------
    @GET("goals?select=*")
    suspend fun getGoals(
        @Query("order") order: String = "created_at.desc"
    ): Response<List<SupabaseGoalDto>>

    @POST("goals")
    suspend fun insertGoal(
        @Body goal: SupabaseGoalDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseGoalDto>>

    @POST("goals")
    suspend fun insertGoalsBatch(
        @Body goals: List<SupabaseGoalDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseGoalDto>>

    @PATCH("goals")
    suspend fun updateGoal(
        @Query("id") idFilter: String, // e.g. "eq.{id}"
        @Body goal: SupabaseGoalDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseGoalDto>>

    @DELETE("goals")
    suspend fun deleteGoal(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    // -------------------------------------------------------------
    // Tasks
    // -------------------------------------------------------------
    @GET("tasks?select=*")
    suspend fun getTasks(
        @Query("order") order: String = "created_at.desc"
    ): Response<List<SupabaseTaskDto>>

    @POST("tasks")
    suspend fun insertTask(
        @Body task: SupabaseTaskDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseTaskDto>>

    @POST("tasks")
    suspend fun insertTasksBatch(
        @Body tasks: List<SupabaseTaskDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseTaskDto>>

    @PATCH("tasks")
    suspend fun updateTask(
        @Query("id") idFilter: String,
        @Body task: SupabaseTaskDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseTaskDto>>

    @DELETE("tasks")
    suspend fun deleteTask(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    // -------------------------------------------------------------
    // Routines
    // -------------------------------------------------------------
    @GET("routines?select=*")
    suspend fun getRoutines(): Response<List<SupabaseRoutineDto>>

    @POST("routines")
    suspend fun insertRoutinesBatch(
        @Body routines: List<SupabaseRoutineDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseRoutineDto>>

    @DELETE("routines")
    suspend fun deleteRoutine(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    // -------------------------------------------------------------
    // Skills
    // -------------------------------------------------------------
    @GET("skills?select=*")
    suspend fun getSkills(): Response<List<SupabaseSkillDto>>

    @POST("skills")
    suspend fun insertSkill(
        @Body skill: SupabaseSkillDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseSkillDto>>

    @POST("skills")
    suspend fun insertSkillsBatch(
        @Body skills: List<SupabaseSkillDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseSkillDto>>

    @PATCH("skills")
    suspend fun updateSkill(
        @Query("id") idFilter: String,
        @Body skill: SupabaseSkillDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseSkillDto>>

    @DELETE("skills")
    suspend fun deleteSkill(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    // -------------------------------------------------------------
    // Transactions
    // -------------------------------------------------------------
    @GET("transactions?select=*")
    suspend fun getTransactions(
        @Query("order") order: String = "date.desc"
    ): Response<List<SupabaseTransactionDto>>

    @POST("transactions")
    suspend fun insertTransaction(
        @Body transaction: SupabaseTransactionDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseTransactionDto>>

    @POST("transactions")
    suspend fun insertTransactionsBatch(
        @Body transactions: List<SupabaseTransactionDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseTransactionDto>>

    @DELETE("transactions")
    suspend fun deleteTransaction(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    // -------------------------------------------------------------
    // Budgets & Savings
    // -------------------------------------------------------------
    @GET("budgets?select=*")
    suspend fun getBudgets(): Response<List<SupabaseBudgetDto>>

    @POST("budgets")
    suspend fun insertBudgetsBatch(
        @Body budgets: List<SupabaseBudgetDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseBudgetDto>>

    @GET("savings_goals?select=*")
    suspend fun getSavingsGoals(): Response<List<SupabaseSavingsGoalDto>>

    @POST("savings_goals")
    suspend fun insertSavingsGoalsBatch(
        @Body goals: List<SupabaseSavingsGoalDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseSavingsGoalDto>>

    // -------------------------------------------------------------
    // Notes & Folders
    // -------------------------------------------------------------
    @GET("notes?select=*")
    suspend fun getNotes(
        @Query("order") order: String = "updated_at.desc"
    ): Response<List<SupabaseNoteDto>>

    @POST("notes")
    suspend fun insertNote(
        @Body note: SupabaseNoteDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseNoteDto>>

    @POST("notes")
    suspend fun insertNotesBatch(
        @Body notes: List<SupabaseNoteDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseNoteDto>>

    @PATCH("notes")
    suspend fun updateNote(
        @Query("id") idFilter: String,
        @Body note: SupabaseNoteDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseNoteDto>>

    @DELETE("notes")
    suspend fun deleteNote(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    @GET("organizer_folders?select=*")
    suspend fun getFolders(): Response<List<SupabaseFolderDto>>

    @POST("organizer_folders")
    suspend fun insertFoldersBatch(
        @Body folders: List<SupabaseFolderDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseFolderDto>>

    // -------------------------------------------------------------
    // Decisions
    // -------------------------------------------------------------
    @GET("decisions?select=*")
    suspend fun getDecisions(): Response<List<SupabaseDecisionDto>>

    @POST("decisions")
    suspend fun insertDecisionsBatch(
        @Body decisions: List<SupabaseDecisionDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseDecisionDto>>

    @DELETE("decisions")
    suspend fun deleteDecision(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    // -------------------------------------------------------------
    // Reflections
    // -------------------------------------------------------------
    @GET("reflections?select=*")
    suspend fun getReflections(
        @Query("order") order: String = "created_at.desc"
    ): Response<List<SupabaseReflectionDto>>

    @POST("reflections")
    suspend fun insertReflection(
        @Body reflection: SupabaseReflectionDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseReflectionDto>>

    @POST("reflections")
    suspend fun insertReflectionsBatch(
        @Body reflections: List<SupabaseReflectionDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseReflectionDto>>

    @DELETE("reflections")
    suspend fun deleteReflection(
        @Query("id") idFilter: String
    ): Response<ResponseBody>

    // -------------------------------------------------------------
    // Documents Metadata
    // -------------------------------------------------------------
    @GET("organizer_documents?select=*")
    suspend fun getDocuments(): Response<List<SupabaseDocumentDto>>

    @POST("organizer_documents")
    suspend fun insertDocument(
        @Body doc: SupabaseDocumentDto,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseDocumentDto>>

    @POST("organizer_documents")
    suspend fun insertDocumentsBatch(
        @Body docs: List<SupabaseDocumentDto>,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<SupabaseDocumentDto>>

    @DELETE("organizer_documents")
    suspend fun deleteDocument(
        @Query("id") idFilter: String
    ): Response<ResponseBody>
}
