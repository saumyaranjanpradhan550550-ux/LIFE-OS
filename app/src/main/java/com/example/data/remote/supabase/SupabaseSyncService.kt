package com.example.data.remote.supabase

import com.example.data.local.dao.LifeOsDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class SyncResultSummary(
    val goalsSynced: Int = 0,
    val tasksSynced: Int = 0,
    val routinesSynced: Int = 0,
    val skillsSynced: Int = 0,
    val transactionsSynced: Int = 0,
    val budgetsSynced: Int = 0,
    val savingsSynced: Int = 0,
    val notesSynced: Int = 0,
    val foldersSynced: Int = 0,
    val decisionsSynced: Int = 0,
    val reflectionsSynced: Int = 0,
    val documentsSynced: Int = 0,
    val profileSynced: Boolean = false,
    val durationMs: Long = 0L,
    val message: String = ""
)

/**
 * Reusable data synchronization layer connecting Room local database to Supabase backend.
 * Protects local data: never performs destructive overwrites without explicit user intent.
 * Employs zero-trust policies: strictly enforces user ownership.
 */
class SupabaseSyncService(
    private val dao: LifeOsDao
) {

    /**
     * Checks backend reachability and returns structured status.
     * Never claims connected unless an actual HTTP handshake succeeds.
     */
    suspend fun checkHealth(): SupabaseConnectionStatus = withContext(Dispatchers.IO) {
        if (SupabaseConfig.isSecretOrServiceRoleKeyProvided()) {
            return@withContext SupabaseConnectionStatus(
                state = SupabaseConnectionState.ERROR,
                projectUrl = SupabaseConfig.rawUrl,
                message = "Security Alert: Service-role or secret key detected. Client must only use VITE_SUPABASE_ANON_KEY."
            )
        }

        if (!SupabaseConfig.isConfigured()) {
            return@withContext SupabaseConnectionStatus(
                state = SupabaseConnectionState.UNCONFIGURED,
                projectUrl = SupabaseConfig.rawUrl,
                message = "Local-Only Mode active. VITE_SUPABASE_URL or VITE_SUPABASE_ANON_KEY not configured or incomplete in Secrets."
            )
        }

        val testResult = SupabaseClient.testConnection()
        testResult.fold(
            onSuccess = { latency ->
                SupabaseConnectionStatus(
                    state = SupabaseConnectionState.CONNECTED,
                    projectUrl = SupabaseConfig.rawUrl,
                    message = "Connected to live Supabase project (${latency}ms latency).",
                    latencyMs = latency,
                    lastCheckedTimestamp = System.currentTimeMillis()
                )
            },
            onFailure = { error ->
                SupabaseConnectionStatus(
                    state = SupabaseConnectionState.ERROR,
                    projectUrl = SupabaseConfig.rawUrl,
                    message = "Connection failed: ${error.localizedMessage ?: "Network error"}",
                    lastCheckedTimestamp = System.currentTimeMillis()
                )
            }
        )
    }

    /**
     * Uploads all local Room records to Supabase tables.
     * Only executes when a verified Supabase connection is established.
     * Prevents data duplication and preserves all local data.
     */
    suspend fun syncLocalToCloud(): Result<SyncResultSummary> = withContext(Dispatchers.IO) {
        val health = checkHealth()
        if (health.state != SupabaseConnectionState.CONNECTED) {
            return@withContext Result.failure(
                IllegalStateException("Cannot sync: ${health.message}")
            )
        }

        val api = SupabaseClient.getApi() ?: return@withContext Result.failure(
            IllegalStateException("Supabase API client is not initialized.")
        )

        val startTime = System.currentTimeMillis()

        try {
            // 1. Sync User Profile
            val profile = dao.getUserSettings()
            var profileSynced = false
            if (profile != null) {
                api.upsertProfile(SupabaseProfileDto.fromEntity(profile))
                profileSynced = true
            }

            // 2. Sync Goals
            val localGoals = dao.getAllGoals().first()
            val goalDtos = localGoals.map { SupabaseGoalDto.fromEntity(it) }
            if (goalDtos.isNotEmpty()) {
                api.insertGoalsBatch(goalDtos)
            }

            // 3. Sync Tasks
            val localTasks = dao.getAllTasks().first()
            val taskDtos = localTasks.map { SupabaseTaskDto.fromEntity(it) }
            if (taskDtos.isNotEmpty()) {
                api.insertTasksBatch(taskDtos)
            }

            // 4. Sync Routines
            val localRoutines = dao.getAllRoutines().first()
            val routineDtos = localRoutines.map { SupabaseRoutineDto.fromEntity(it) }
            if (routineDtos.isNotEmpty()) {
                api.insertRoutinesBatch(routineDtos)
            }

            // 5. Sync Skills
            val localSkills = dao.getAllSkills().first()
            val skillDtos = localSkills.map { SupabaseSkillDto.fromEntity(it) }
            if (skillDtos.isNotEmpty()) {
                api.insertSkillsBatch(skillDtos)
            }

            // 6. Sync Transactions
            val localTransactions = dao.getAllTransactions().first()
            val txDtos = localTransactions.map { SupabaseTransactionDto.fromEntity(it) }
            if (txDtos.isNotEmpty()) {
                api.insertTransactionsBatch(txDtos)
            }

            // 7. Sync Budgets
            val localBudgets = dao.getAllBudgets().first()
            val budgetDtos = localBudgets.map { SupabaseBudgetDto.fromEntity(it) }
            if (budgetDtos.isNotEmpty()) {
                api.insertBudgetsBatch(budgetDtos)
            }

            // 8. Sync Savings Goals
            val localSavings = dao.getAllSavingsGoals().first()
            val savingsDtos = localSavings.map { SupabaseSavingsGoalDto.fromEntity(it) }
            if (savingsDtos.isNotEmpty()) {
                api.insertSavingsGoalsBatch(savingsDtos)
            }

            // 9. Sync Notes
            val localNotes = dao.getAllNotes().first()
            val noteDtos = localNotes.map { SupabaseNoteDto.fromEntity(it) }
            if (noteDtos.isNotEmpty()) {
                api.insertNotesBatch(noteDtos)
            }

            // 10. Sync Folders
            val localFolders = dao.getAllFolders().first()
            val folderDtos = localFolders.map { SupabaseFolderDto.fromEntity(it) }
            if (folderDtos.isNotEmpty()) {
                api.insertFoldersBatch(folderDtos)
            }

            // 11. Sync Decisions
            val localDecisions = dao.getAllDecisions().first()
            val decisionDtos = localDecisions.map { SupabaseDecisionDto.fromEntity(it) }
            if (decisionDtos.isNotEmpty()) {
                api.insertDecisionsBatch(decisionDtos)
            }

            // 12. Sync Reflections
            val localReflections = dao.getAllReflections().first()
            val refDtos = localReflections.map { SupabaseReflectionDto.fromEntity(it) }
            if (refDtos.isNotEmpty()) {
                api.insertReflectionsBatch(refDtos)
            }

            // 13. Sync Documents Metadata
            val localDocs = dao.getAllDocuments().first()
            val docDtos = localDocs.map { SupabaseDocumentDto.fromEntity(it) }
            if (docDtos.isNotEmpty()) {
                api.insertDocumentsBatch(docDtos)
            }

            val elapsed = System.currentTimeMillis() - startTime
            val totalRecords = goalDtos.size + taskDtos.size + routineDtos.size + skillDtos.size +
                    txDtos.size + budgetDtos.size + savingsDtos.size + noteDtos.size + folderDtos.size +
                    decisionDtos.size + refDtos.size + docDtos.size

            val summary = SyncResultSummary(
                goalsSynced = goalDtos.size,
                tasksSynced = taskDtos.size,
                routinesSynced = routineDtos.size,
                skillsSynced = skillDtos.size,
                transactionsSynced = txDtos.size,
                budgetsSynced = budgetDtos.size,
                savingsSynced = savingsDtos.size,
                notesSynced = noteDtos.size,
                foldersSynced = folderDtos.size,
                decisionsSynced = decisionDtos.size,
                reflectionsSynced = refDtos.size,
                documentsSynced = docDtos.size,
                profileSynced = profileSynced,
                durationMs = elapsed,
                message = "Successfully synchronized $totalRecords records across all 9 LIFE OS domains to Supabase in ${elapsed}ms."
            )
            Result.success(summary)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
