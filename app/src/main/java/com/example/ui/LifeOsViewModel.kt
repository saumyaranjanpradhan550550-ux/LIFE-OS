package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.DecisionEntity
import com.example.data.local.entity.DigitalResourceEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.MoneyAccountEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrganizerDocumentEntity
import com.example.data.local.entity.OrganizerFolderEntity
import com.example.data.local.entity.ReflectionEntity
import com.example.data.local.entity.RoutineEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.SkillEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserSettingsEntity
import com.example.data.model.MilestoneItem
import kotlinx.coroutines.flow.map
import com.example.data.model.PracticeTaskItem
import com.example.data.model.RoadmapStage
import com.example.data.model.SkillActivityItem
import com.example.data.model.SkillProjectItem
import com.example.data.repository.LifeOsRepository
import com.example.ai.AiPrivacyPreferences
import com.example.ai.CentralAiEngine
import com.example.ai.remote.AiBackendConfig
import com.example.ai.remote.AiBackendService
import com.example.ai.remote.AiProviderStatus
import com.example.ai.voice.VoiceAssistantManager
import com.example.ai.voice.VoiceLanguage
import com.example.ai.voice.VoiceState
import com.example.data.remote.supabase.SupabaseAuthManager
import com.example.data.remote.supabase.SupabaseConfig
import com.example.data.remote.supabase.SupabaseConnectionState
import com.example.data.remote.supabase.SupabaseConnectionStatus
import com.example.data.remote.supabase.SupabaseService
import com.example.data.remote.supabase.SupabaseServiceImpl
import com.example.data.remote.supabase.SupabaseStorageService
import com.example.data.remote.supabase.StorageUploadResult
import com.example.data.remote.supabase.SupabaseSyncService
import com.example.data.remote.supabase.SyncResultSummary
import com.example.data.remote.supabase.UserSession
import com.example.ui.screens.reflection.ReflectionPatternEngine
import com.example.ui.screens.skills.SkillDiscoveryHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

class LifeOsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LifeOsRepository
    val authManager: SupabaseAuthManager = SupabaseAuthManager(application)
    val session: StateFlow<UserSession?> = authManager.session
    val aiBackendService: AiBackendService = AiBackendService()
    val aiProviderStatus: StateFlow<AiProviderStatus> = aiBackendService.providerStatus
    val voiceAssistantManager: VoiceAssistantManager = VoiceAssistantManager(application)
    val voiceState: StateFlow<VoiceState> = voiceAssistantManager.voiceState
    val voiceRecognizedText: StateFlow<String> = voiceAssistantManager.recognizedText
    val voiceSoundLevel: StateFlow<Float> = voiceAssistantManager.soundLevel
    val voiceErrorMessage: StateFlow<String?> = voiceAssistantManager.errorMessage
    val isVoiceMuted: StateFlow<Boolean> = voiceAssistantManager.isMuted
    val voiceLanguage: StateFlow<VoiceLanguage> = voiceAssistantManager.language
    private val supabaseService: SupabaseService = SupabaseServiceImpl()
    val storageService: SupabaseStorageService = SupabaseStorageService()
    private val supabaseSyncService: SupabaseSyncService

    init {
        val db = AppDatabase.getDatabase(application)
        repository = LifeOsRepository(db.lifeOsDao())
        supabaseSyncService = SupabaseSyncService(db.lifeOsDao())
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }
        viewModelScope.launch {
            session.collect { currentSession ->
                if (currentSession != null && !currentSession.isGuest) {
                    val currentSettings = userSettings.value
                    val newName = currentSession.displayName?.ifBlank { null } ?: currentSettings.displayName
                    val newEmail = currentSession.email.ifBlank { currentSettings.emailPlaceholder }
                    if (newName != currentSettings.displayName || newEmail != currentSettings.emailPlaceholder) {
                        repository.updateSettings(
                            currentSettings.copy(
                                displayName = newName,
                                emailPlaceholder = newEmail
                            )
                        )
                    }
                }
            }
        }
    }

    val goals: StateFlow<List<GoalEntity>> = repository.goals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = repository.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<RoutineEntity>> = repository.routines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<SkillEntity>> = repository.skills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accounts: StateFlow<List<MoneyAccountEntity>> = repository.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<BudgetEntity>> = repository.budgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingsGoals: StateFlow<List<SavingsGoalEntity>> = repository.savingsGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val decisions: StateFlow<List<DecisionEntity>> = repository.decisions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reflections: StateFlow<List<ReflectionEntity>> = repository.reflections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resources: StateFlow<List<DigitalResourceEntity>> = repository.resources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<OrganizerFolderEntity>> = repository.folders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documents: StateFlow<List<OrganizerDocumentEntity>> = repository.documents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<UserSettingsEntity> = repository.userSettings
        .map { it ?: UserSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettingsEntity())

    // UI Navigation & Filters
    private val _currentSection = MutableStateFlow("home")
    val currentSection: StateFlow<String> = _currentSection.asStateFlow()

    private val _selectedDay = MutableStateFlow("Thu")
    val selectedDay: StateFlow<String> = _selectedDay.asStateFlow()

    private val _selectedGoalCategory = MutableStateFlow("All")
    val selectedGoalCategory: StateFlow<String> = _selectedGoalCategory.asStateFlow()

    private val _selectedGoalIdForDetail = MutableStateFlow<Long?>(null)
    val selectedGoalIdForDetail: StateFlow<Long?> = _selectedGoalIdForDetail.asStateFlow()

    private val _goalStatusFilter = MutableStateFlow("All") // "All", "Active", "Completed"
    val goalStatusFilter: StateFlow<String> = _goalStatusFilter.asStateFlow()

    private val _goalSearchQuery = MutableStateFlow("")
    val goalSearchQuery: StateFlow<String> = _goalSearchQuery.asStateFlow()

    private val _isGeneratingAi = MutableStateFlow(false)
    val isGeneratingAi: StateFlow<Boolean> = _isGeneratingAi.asStateFlow()

    private val _aiPrivacyPreferences = MutableStateFlow(AiPrivacyPreferences())
    val aiPrivacyPreferences: StateFlow<AiPrivacyPreferences> = _aiPrivacyPreferences.asStateFlow()

    fun updateAiPrivacyPreferences(preferences: AiPrivacyPreferences) {
        _aiPrivacyPreferences.value = preferences
    }

    // Supabase Backend Integration State
    private val _supabaseStatus = MutableStateFlow(SupabaseConfig.getInitialStatus())
    val supabaseStatus: StateFlow<SupabaseConnectionStatus> = _supabaseStatus.asStateFlow()

    private val _isTestingSupabase = MutableStateFlow(false)
    val isTestingSupabase: StateFlow<Boolean> = _isTestingSupabase.asStateFlow()

    private val _isSyncingSupabase = MutableStateFlow(false)
    val isSyncingSupabase: StateFlow<Boolean> = _isSyncingSupabase.asStateFlow()

    private val _lastSyncResult = MutableStateFlow<SyncResultSummary?>(null)
    val lastSyncResult: StateFlow<SyncResultSummary?> = _lastSyncResult.asStateFlow()

    fun testSupabaseConnection() {
        viewModelScope.launch {
            _isTestingSupabase.value = true
            val status = supabaseService.checkHealth()
            _supabaseStatus.value = status
            _isTestingSupabase.value = false
        }
    }

    fun syncWithSupabase() {
        viewModelScope.launch {
            _isSyncingSupabase.value = true
            val result = supabaseSyncService.syncLocalToCloud()
            result.fold(
                onSuccess = { summary ->
                    _lastSyncResult.value = summary
                },
                onFailure = { error ->
                    _lastSyncResult.value = SyncResultSummary(message = "Sync failed: ${error.localizedMessage}")
                }
            )
            _isSyncingSupabase.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            authManager.signOut()
            navigateTo("home")
        }
    }

    fun continueAsGuest() {
        authManager.continueAsGuest()
    }

    // Time & Routine State
    private val _timeFilter = MutableStateFlow("Today") // "Today", "Upcoming", "High Priority", "Completed", "All"
    val timeFilter: StateFlow<String> = _timeFilter.asStateFlow()

    private val _weekOffset = MutableStateFlow(0) // 0 = current week, -1 = last week, +1 = next week
    val weekOffset: StateFlow<Int> = _weekOffset.asStateFlow()

    // Skill Builder State
    private val _selectedSkillIdForDetail = MutableStateFlow<Long?>(null)
    val selectedSkillIdForDetail: StateFlow<Long?> = _selectedSkillIdForDetail.asStateFlow()

    private val _skillCategoryFilter = MutableStateFlow("All")
    val skillCategoryFilter: StateFlow<String> = _skillCategoryFilter.asStateFlow()

    private val _skillSearchQuery = MutableStateFlow("")
    val skillSearchQuery: StateFlow<String> = _skillSearchQuery.asStateFlow()

    // Money Manager State
    private val _moneyTab = MutableStateFlow("Overview") // "Overview", "Transactions", "Budgets", "Savings", "Insights"
    val moneyTab: StateFlow<String> = _moneyTab.asStateFlow()

    private val _selectedMonthYear = MutableStateFlow("Nov 2026")
    val selectedMonthYear: StateFlow<String> = _selectedMonthYear.asStateFlow()

    private val _transactionCategoryFilter = MutableStateFlow("All")
    val transactionCategoryFilter: StateFlow<String> = _transactionCategoryFilter.asStateFlow()

    private val _transactionTypeFilter = MutableStateFlow("All") // "All", "income", "expense"
    val transactionTypeFilter: StateFlow<String> = _transactionTypeFilter.asStateFlow()

    private val _transactionSearchQuery = MutableStateFlow("")
    val transactionSearchQuery: StateFlow<String> = _transactionSearchQuery.asStateFlow()

    // Digital Organizer State
    private val _organizerTab = MutableStateFlow("Notes") // "Notes", "Documents", "Folders"
    val organizerTab: StateFlow<String> = _organizerTab.asStateFlow()

    private val _noteSearchQuery = MutableStateFlow("")
    val noteSearchQuery: StateFlow<String> = _noteSearchQuery.asStateFlow()

    private val _selectedOrganizerFolder = MutableStateFlow("All")
    val selectedOrganizerFolder: StateFlow<String> = _selectedOrganizerFolder.asStateFlow()

    private val _selectedOrganizerTag = MutableStateFlow<String?>(null)
    val selectedOrganizerTag: StateFlow<String?> = _selectedOrganizerTag.asStateFlow()

    private val _noteFilterType = MutableStateFlow("All") // "All", "Favorites", "Pinned", "Archived"
    val noteFilterType: StateFlow<String> = _noteFilterType.asStateFlow()

    private val _noteSortOrder = MutableStateFlow("Newest") // "Newest", "Oldest", "Alphabetical"
    val noteSortOrder: StateFlow<String> = _noteSortOrder.asStateFlow()

    private val _selectedNoteForDetail = MutableStateFlow<NoteEntity?>(null)
    val selectedNoteForDetail: StateFlow<NoteEntity?> = _selectedNoteForDetail.asStateFlow()

    fun setOrganizerTab(tab: String) {
        _organizerTab.value = tab
    }

    fun setNoteSearchQuery(query: String) {
        _noteSearchQuery.value = query
    }

    fun setSelectedOrganizerFolder(folder: String) {
        _selectedOrganizerFolder.value = folder
    }

    fun setSelectedOrganizerTag(tag: String?) {
        _selectedOrganizerTag.value = tag
    }

    fun setNoteFilterType(filter: String) {
        _noteFilterType.value = filter
    }

    fun setNoteSortOrder(sort: String) {
        _noteSortOrder.value = sort
    }

    fun setSelectedNoteForDetail(note: NoteEntity?) {
        _selectedNoteForDetail.value = note
    }

    // Decision Assistant State
    private val _selectedDecisionForDetail = MutableStateFlow<DecisionEntity?>(null)
    val selectedDecisionForDetail: StateFlow<DecisionEntity?> = _selectedDecisionForDetail.asStateFlow()

    private val _decisionSearchQuery = MutableStateFlow("")
    val decisionSearchQuery: StateFlow<String> = _decisionSearchQuery.asStateFlow()

    private val _decisionStatusFilter = MutableStateFlow("All") // "All", "Active", "Decided"
    val decisionStatusFilter: StateFlow<String> = _decisionStatusFilter.asStateFlow()

    private val _decisionFrameworkFilter = MutableStateFlow("All Frameworks")
    val decisionFrameworkFilter: StateFlow<String> = _decisionFrameworkFilter.asStateFlow()

    fun selectDecisionForDetail(decision: DecisionEntity?) {
        _selectedDecisionForDetail.value = decision
    }

    fun setDecisionSearchQuery(query: String) {
        _decisionSearchQuery.value = query
    }

    fun setDecisionStatusFilter(filter: String) {
        _decisionStatusFilter.value = filter
    }

    fun setDecisionFrameworkFilter(framework: String) {
        _decisionFrameworkFilter.value = framework
    }

    // Personal Support & Reflection State
    private val _selectedReflectionForDetail = MutableStateFlow<ReflectionEntity?>(null)
    val selectedReflectionForDetail: StateFlow<ReflectionEntity?> = _selectedReflectionForDetail.asStateFlow()

    private val _reflectionSearchQuery = MutableStateFlow("")
    val reflectionSearchQuery: StateFlow<String> = _reflectionSearchQuery.asStateFlow()

    private val _selectedReflectionTag = MutableStateFlow<String?>("All")
    val selectedReflectionTag: StateFlow<String?> = _selectedReflectionTag.asStateFlow()

    private val _reflectionActiveTab = MutableStateFlow(0) // 0: Daily Journal, 1: Mood & Vitality, 2: Personal Growth, 3: AI Reflection Insights
    val reflectionActiveTab: StateFlow<Int> = _reflectionActiveTab.asStateFlow()

    fun selectReflectionForDetail(reflection: ReflectionEntity?) {
        _selectedReflectionForDetail.value = reflection
    }

    fun setReflectionSearchQuery(query: String) {
        _reflectionSearchQuery.value = query
    }

    fun setSelectedReflectionTag(tag: String?) {
        _selectedReflectionTag.value = tag
    }

    fun setReflectionActiveTab(tab: Int) {
        _reflectionActiveTab.value = tab
    }

    fun navigateTo(section: String) {
        _currentSection.value = section
    }

    fun selectDay(day: String) {
        _selectedDay.value = day
    }

    fun selectGoalCategory(category: String) {
        _selectedGoalCategory.value = category
    }

    fun selectGoalForDetail(goalId: Long?) {
        _selectedGoalIdForDetail.value = goalId
    }

    fun setGoalStatusFilter(status: String) {
        _goalStatusFilter.value = status
    }

    fun setGoalSearchQuery(query: String) {
        _goalSearchQuery.value = query
    }

    fun selectSkillForDetail(skillId: Long?) {
        _selectedSkillIdForDetail.value = skillId
    }

    fun setSkillCategoryFilter(category: String) {
        _skillCategoryFilter.value = category
    }

    fun setSkillSearchQuery(query: String) {
        _skillSearchQuery.value = query
    }

    fun setMoneyTab(tab: String) {
        _moneyTab.value = tab
    }

    fun setSelectedMonthYear(monthYear: String) {
        _selectedMonthYear.value = monthYear
    }

    fun nextMonth() {
        val months = listOf("Oct 2026", "Nov 2026", "Dec 2026", "Jan 2027", "Feb 2027")
        val currentIdx = months.indexOf(_selectedMonthYear.value)
        if (currentIdx in 0 until months.size - 1) {
            _selectedMonthYear.value = months[currentIdx + 1]
        }
    }

    fun prevMonth() {
        val months = listOf("Oct 2026", "Nov 2026", "Dec 2026", "Jan 2027", "Feb 2027")
        val currentIdx = months.indexOf(_selectedMonthYear.value)
        if (currentIdx > 0) {
            _selectedMonthYear.value = months[currentIdx - 1]
        }
    }

    fun setTransactionCategoryFilter(category: String) {
        _transactionCategoryFilter.value = category
    }

    fun setTransactionTypeFilter(type: String) {
        _transactionTypeFilter.value = type
    }

    fun setTransactionSearchQuery(query: String) {
        _transactionSearchQuery.value = query
    }

    fun setTimeFilter(filter: String) {
        _timeFilter.value = filter
    }

    fun nextWeek() {
        _weekOffset.value += 1
    }

    fun prevWeek() {
        _weekOffset.value -= 1
    }

    fun resetToCurrentWeek() {
        _weekOffset.value = 0
    }

    // Task actions
    fun toggleTask(id: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setTaskCompleted(id, completed)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun rescheduleTask(task: TaskEntity, newDay: String, newDateString: String = "") {
        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    dayOfWeek = newDay,
                    dateString = if (newDateString.isNotBlank()) newDateString else task.dateString
                )
            )
        }
    }

    fun addTask(
        title: String,
        category: String,
        dayOfWeek: String,
        timeEstimate: String,
        scheduledTime: String,
        priority: String,
        isPriority: Boolean
    ) {
        viewModelScope.launch {
            repository.addTask(
                TaskEntity(
                    title = title,
                    category = category,
                    dayOfWeek = dayOfWeek,
                    timeEstimate = timeEstimate,
                    scheduledTime = scheduledTime,
                    priority = priority,
                    isPriority = isPriority
                )
            )
        }
    }

    fun createDetailedTask(
        title: String,
        description: String = "",
        category: String = "Deep Work",
        dayOfWeek: String = "Thu",
        scheduledTime: String = "",
        endTime: String = "",
        priority: String = "Medium",
        goalId: Long? = null,
        notes: String = "",
        dateString: String = "2026-11-26"
    ) {
        viewModelScope.launch {
            repository.addTask(
                TaskEntity(
                    title = title,
                    description = description,
                    category = category,
                    dayOfWeek = dayOfWeek,
                    timeEstimate = if (scheduledTime.isNotBlank() && endTime.isNotBlank()) "$scheduledTime - $endTime" else "",
                    scheduledTime = scheduledTime,
                    endTime = endTime,
                    priority = priority,
                    isPriority = priority == "High",
                    goalId = goalId,
                    notes = notes,
                    dateString = dateString
                )
            )
        }
    }

    fun addTaskForGoal(
        goalId: Long,
        title: String,
        category: String = "Deep Work",
        dayOfWeek: String = "Thu",
        timeEstimate: String = "45m",
        scheduledTime: String = "10:00 AM",
        priority: String = "High",
        isPriority: Boolean = false
    ) {
        viewModelScope.launch {
            repository.addTask(
                TaskEntity(
                    title = title,
                    category = category,
                    dayOfWeek = dayOfWeek,
                    timeEstimate = timeEstimate,
                    scheduledTime = scheduledTime,
                    priority = priority,
                    isPriority = isPriority,
                    goalId = goalId
                )
            )
        }
    }

    // Routine actions
    fun toggleRoutine(id: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setRoutineCompleted(id, completed)
        }
    }

    fun addRoutine(
        title: String,
        period: String,
        time: String,
        frequency: String = "Daily",
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.addRoutine(
                RoutineEntity(
                    title = title,
                    period = period,
                    time = time,
                    frequency = frequency,
                    notes = notes,
                    isCompleted = false
                )
            )
        }
    }

    fun updateRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            repository.updateRoutine(routine)
        }
    }

    fun deleteRoutine(id: Long) {
        viewModelScope.launch {
            repository.deleteRoutine(id)
        }
    }

    // Goal actions
    fun addGoal(
        title: String,
        description: String,
        category: String,
        deadline: String,
        daysRemaining: Int,
        priority: String,
        milestones: List<String>,
        whyItMatters: String = ""
    ) {
        viewModelScope.launch {
            val milestoneItems = milestones.mapIndexed { index, mTitle ->
                MilestoneItem(id = index + 1, title = mTitle, completed = false)
            }
            val entity = GoalEntity(
                title = title,
                description = description,
                category = category,
                deadline = deadline,
                daysRemaining = daysRemaining,
                priority = priority,
                progress = 0,
                milestonesJson = MilestoneItem.serializeList(milestoneItems),
                whyItMatters = whyItMatters,
                notes = "",
                isCompleted = false
            )
            repository.addGoal(entity)
        }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.updateGoal(goal)
        }
    }

    fun toggleGoalCompleted(goal: GoalEntity) {
        viewModelScope.launch {
            val newCompleted = !goal.isCompleted
            val newProgress = if (newCompleted) 100 else {
                val list = MilestoneItem.parseList(goal.milestonesJson)
                if (list.isNotEmpty()) {
                    val completedCount = list.count { it.completed }
                    (completedCount * 100) / list.size
                } else 0
            }
            repository.updateGoal(goal.copy(isCompleted = newCompleted, progress = newProgress))
        }
    }

    fun toggleGoalMilestone(goal: GoalEntity, milestoneId: Int) {
        viewModelScope.launch {
            val list = MilestoneItem.parseList(goal.milestonesJson).map {
                if (it.id == milestoneId) it.copy(completed = !it.completed) else it
            }
            val completedCount = list.count { it.completed }
            val newProgress = if (list.isNotEmpty()) (completedCount * 100) / list.size else goal.progress
            val isNowCompleted = list.isNotEmpty() && completedCount == list.size
            val updated = goal.copy(
                milestonesJson = MilestoneItem.serializeList(list),
                progress = newProgress,
                isCompleted = if (isNowCompleted) true else goal.isCompleted
            )
            repository.updateGoal(updated)
        }
    }

    fun addMilestone(goal: GoalEntity, milestoneTitle: String) {
        if (milestoneTitle.isBlank()) return
        viewModelScope.launch {
            val list = MilestoneItem.parseList(goal.milestonesJson).toMutableList()
            val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
            list.add(MilestoneItem(id = newId, title = milestoneTitle.trim(), completed = false))
            val completedCount = list.count { it.completed }
            val newProgress = (completedCount * 100) / list.size
            repository.updateGoal(
                goal.copy(
                    milestonesJson = MilestoneItem.serializeList(list),
                    progress = newProgress,
                    isCompleted = false
                )
            )
        }
    }

    fun editMilestone(goal: GoalEntity, milestoneId: Int, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            val list = MilestoneItem.parseList(goal.milestonesJson).map {
                if (it.id == milestoneId) it.copy(title = newTitle.trim()) else it
            }
            repository.updateGoal(goal.copy(milestonesJson = MilestoneItem.serializeList(list)))
        }
    }

    fun deleteMilestone(goal: GoalEntity, milestoneId: Int) {
        viewModelScope.launch {
            val list = MilestoneItem.parseList(goal.milestonesJson).filter { it.id != milestoneId }
            val newProgress = if (list.isNotEmpty()) {
                val completedCount = list.count { it.completed }
                (completedCount * 100) / list.size
            } else 0
            repository.updateGoal(
                goal.copy(
                    milestonesJson = MilestoneItem.serializeList(list),
                    progress = newProgress
                )
            )
        }
    }

    fun updateGoalNotes(goal: GoalEntity, notes: String) {
        viewModelScope.launch {
            repository.updateGoal(goal.copy(notes = notes))
        }
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteGoal(id)
            if (_selectedGoalIdForDetail.value == id) {
                _selectedGoalIdForDetail.value = null
            }
        }
    }

    // Skill actions
    fun addSkill(
        name: String,
        category: String,
        level: String,
        targetXp: Int,
        weeklyGoalMinutes: Int,
        learningSchedule: String
    ) {
        viewModelScope.launch {
            val (stages, practice, projects) = SkillDiscoveryHelper.generateRealisticRoadmap(
                skillName = name,
                category = category,
                currentLevel = level,
                targetLevel = "Advanced",
                objective = "Build high-impact practical mastery and real-world projects."
            )
            val activities = SkillDiscoveryHelper.generateDefaultWeeklyActivities(
                preferredDays = "Mon, Wed, Fri",
                minutes = 45
            )
            repository.addSkill(
                SkillEntity(
                    name = name,
                    category = category,
                    level = level,
                    targetLevel = "Advanced",
                    objective = "Build high-impact practical mastery and real-world projects.",
                    availableTimePerDay = "45m",
                    preferredDays = "Mon, Wed, Fri",
                    durationOrTargetDate = "8 Weeks",
                    learningPreferences = "Project-based",
                    currentXp = 100,
                    targetXp = targetXp,
                    streakDays = 1,
                    weeklyGoalMinutes = weeklyGoalMinutes,
                    completedMinutes = 0,
                    learningSchedule = learningSchedule,
                    roadmapJson = RoadmapStage.serializeList(stages),
                    practiceTasksJson = PracticeTaskItem.serializeList(practice),
                    projectsJson = SkillProjectItem.serializeList(projects),
                    weeklyActivitiesJson = SkillActivityItem.serializeList(activities),
                    notes = ""
                )
            )
        }
    }

    fun createLearningPlan(
        name: String,
        category: String,
        currentLevel: String,
        targetLevel: String,
        objective: String,
        availableTimePerDay: String,
        preferredDays: String,
        durationOrTargetDate: String,
        learningPreferences: String
    ) {
        viewModelScope.launch {
            val (stages, practice, projects) = SkillDiscoveryHelper.generateRealisticRoadmap(
                skillName = name,
                category = category,
                currentLevel = currentLevel,
                targetLevel = targetLevel,
                objective = objective
            )
            val minutesInt = availableTimePerDay.filter { it.isDigit() }.toIntOrNull() ?: 45
            val activities = SkillDiscoveryHelper.generateDefaultWeeklyActivities(
                preferredDays = preferredDays,
                minutes = minutesInt
            )
            val scheduleStr = "$preferredDays • $availableTimePerDay"
            val daysCount = preferredDays.split(",").count { it.isNotBlank() }.coerceAtLeast(1)
            val weeklyGoalMins = daysCount * minutesInt

            repository.addSkill(
                SkillEntity(
                    name = name,
                    category = category,
                    level = currentLevel,
                    targetLevel = targetLevel,
                    objective = objective,
                    availableTimePerDay = availableTimePerDay,
                    preferredDays = preferredDays,
                    durationOrTargetDate = durationOrTargetDate,
                    learningPreferences = learningPreferences,
                    currentXp = 150,
                    targetXp = 5000,
                    streakDays = 1,
                    weeklyGoalMinutes = weeklyGoalMins,
                    completedMinutes = 0,
                    learningSchedule = scheduleStr,
                    roadmapJson = RoadmapStage.serializeList(stages),
                    practiceTasksJson = PracticeTaskItem.serializeList(practice),
                    projectsJson = SkillProjectItem.serializeList(projects),
                    weeklyActivitiesJson = SkillActivityItem.serializeList(activities),
                    notes = ""
                )
            )
        }
    }

    fun updateSkill(skill: SkillEntity) {
        viewModelScope.launch {
            repository.updateSkill(skill)
        }
    }

    fun deleteSkill(id: Long) {
        viewModelScope.launch {
            repository.deleteSkill(id)
            if (_selectedSkillIdForDetail.value == id) {
                _selectedSkillIdForDetail.value = null
            }
        }
    }

    fun toggleRoadmapStage(skill: SkillEntity, stageNumber: Int) {
        viewModelScope.launch {
            val list = RoadmapStage.parseList(skill.roadmapJson).map {
                if (it.stageNumber == stageNumber) it.copy(isCompleted = !it.isCompleted) else it
            }
            val completedStage = list.firstOrNull { it.stageNumber == stageNumber }?.isCompleted == true
            val xpBonus = if (completedStage) 250 else 0
            val updated = skill.copy(
                roadmapJson = RoadmapStage.serializeList(list),
                currentXp = skill.currentXp + xpBonus
            )
            repository.updateSkill(updated)
        }
    }

    fun togglePracticeTask(skill: SkillEntity, taskId: Int) {
        viewModelScope.launch {
            val list = PracticeTaskItem.parseList(skill.practiceTasksJson).map {
                if (it.id == taskId) it.copy(completed = !it.completed) else it
            }
            val targetTask = list.firstOrNull { it.id == taskId }
            val completedNow = targetTask?.completed == true
            val mins = targetTask?.durationMinutes ?: 30
            val xpDelta = if (completedNow) mins * 10 else -(mins * 10)
            val minsDelta = if (completedNow) mins else -mins

            val updated = skill.copy(
                practiceTasksJson = PracticeTaskItem.serializeList(list),
                currentXp = (skill.currentXp + xpDelta).coerceAtLeast(0),
                completedMinutes = (skill.completedMinutes + minsDelta).coerceAtLeast(0),
                streakDays = if (completedNow) skill.streakDays + 1 else skill.streakDays
            )
            repository.updateSkill(updated)
        }
    }

    fun addPracticeTask(skill: SkillEntity, title: String, durationMinutes: Int, notes: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val list = PracticeTaskItem.parseList(skill.practiceTasksJson).toMutableList()
            val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
            list.add(PracticeTaskItem(newId, title.trim(), durationMinutes, false, notes.trim()))
            repository.updateSkill(skill.copy(practiceTasksJson = PracticeTaskItem.serializeList(list)))
        }
    }

    fun deletePracticeTask(skill: SkillEntity, taskId: Int) {
        viewModelScope.launch {
            val list = PracticeTaskItem.parseList(skill.practiceTasksJson).filter { it.id != taskId }
            repository.updateSkill(skill.copy(practiceTasksJson = PracticeTaskItem.serializeList(list)))
        }
    }

    fun addSkillProject(skill: SkillEntity, title: String, description: String, nextStep: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val list = SkillProjectItem.parseList(skill.projectsJson).toMutableList()
            val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
            list.add(SkillProjectItem(newId, title.trim(), description.trim(), "In Progress", 10, nextStep.trim()))
            repository.updateSkill(skill.copy(projectsJson = SkillProjectItem.serializeList(list)))
        }
    }

    fun updateSkillProject(skill: SkillEntity, updatedProject: SkillProjectItem) {
        viewModelScope.launch {
            val list = SkillProjectItem.parseList(skill.projectsJson).map {
                if (it.id == updatedProject.id) updatedProject else it
            }
            val xpBonus = if (updatedProject.status == "Completed") 300 else 0
            repository.updateSkill(
                skill.copy(
                    projectsJson = SkillProjectItem.serializeList(list),
                    currentXp = skill.currentXp + xpBonus
                )
            )
        }
    }

    fun deleteSkillProject(skill: SkillEntity, projectId: Int) {
        viewModelScope.launch {
            val list = SkillProjectItem.parseList(skill.projectsJson).filter { it.id != projectId }
            repository.updateSkill(skill.copy(projectsJson = SkillProjectItem.serializeList(list)))
        }
    }

    fun toggleSkillActivity(skill: SkillEntity, activityId: Int) {
        viewModelScope.launch {
            val list = SkillActivityItem.parseList(skill.weeklyActivitiesJson).map {
                if (it.id == activityId) it.copy(isCompleted = !it.isCompleted) else it
            }
            val target = list.firstOrNull { it.id == activityId }
            val completedNow = target?.isCompleted == true
            val mins = target?.durationMinutes ?: 45
            val xpDelta = if (completedNow) mins * 10 else -(mins * 10)
            val minsDelta = if (completedNow) mins else -mins

            val updated = skill.copy(
                weeklyActivitiesJson = SkillActivityItem.serializeList(list),
                currentXp = (skill.currentXp + xpDelta).coerceAtLeast(0),
                completedMinutes = (skill.completedMinutes + minsDelta).coerceAtLeast(0)
            )
            repository.updateSkill(updated)
        }
    }

    fun addSkillActivity(skill: SkillEntity, title: String, dayOfWeek: String, durationMinutes: Int, notes: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val list = SkillActivityItem.parseList(skill.weeklyActivitiesJson).toMutableList()
            val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
            list.add(SkillActivityItem(newId, title.trim(), dayOfWeek, durationMinutes, false, notes.trim()))
            repository.updateSkill(skill.copy(weeklyActivitiesJson = SkillActivityItem.serializeList(list)))
        }
    }

    fun deleteSkillActivity(skill: SkillEntity, activityId: Int) {
        viewModelScope.launch {
            val list = SkillActivityItem.parseList(skill.weeklyActivitiesJson).filter { it.id != activityId }
            repository.updateSkill(skill.copy(weeklyActivitiesJson = SkillActivityItem.serializeList(list)))
        }
    }

    fun updateSkillNotes(skill: SkillEntity, notes: String) {
        viewModelScope.launch {
            repository.updateSkill(skill.copy(notes = notes))
        }
    }

    fun addSkillActivityToPlanner(skill: SkillEntity, activityTitle: String, dayOfWeek: String, durationMinutes: Int) {
        viewModelScope.launch {
            repository.addTask(
                TaskEntity(
                    title = "Skill Practice: ${skill.name} - $activityTitle",
                    category = "Skills",
                    dayOfWeek = dayOfWeek,
                    timeEstimate = "${durationMinutes}m",
                    scheduledTime = "04:00 PM",
                    priority = "Medium",
                    isPriority = false,
                    notes = "Linked to ${skill.name} learning plan."
                )
            )
        }
    }

    fun logSkillPractice(skill: SkillEntity, minutes: Int) {
        viewModelScope.launch {
            val xpGain = minutes * 10
            val newXp = skill.currentXp + xpGain
            val newMins = skill.completedMinutes + minutes
            val updated = skill.copy(
                currentXp = newXp,
                completedMinutes = newMins,
                streakDays = skill.streakDays + 1
            )
            repository.updateSkill(updated)
        }
    }

    // Money actions
    fun addTransaction(title: String, category: String, amount: Double, type: String) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    title = title,
                    category = category,
                    amount = amount,
                    type = type,
                    date = "Nov 26, 2026",
                    monthYear = _selectedMonthYear.value
                )
            )
        }
    }

    fun addDetailedTransaction(
        title: String,
        category: String,
        amount: Double,
        type: String,
        date: String,
        notes: String = "",
        monthYear: String = "Nov 2026"
    ) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    title = title,
                    category = category,
                    amount = amount,
                    type = type,
                    date = date,
                    notes = notes,
                    monthYear = monthYear
                )
            )
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    // Budget actions
    fun addBudget(category: String, monthlyLimit: Double, monthYear: String = "Nov 2026", notes: String = "") {
        viewModelScope.launch {
            repository.addBudget(
                BudgetEntity(
                    category = category,
                    monthlyLimit = monthlyLimit,
                    monthYear = monthYear,
                    notes = notes
                )
            )
        }
    }

    fun updateBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            repository.updateBudget(budget)
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch {
            repository.deleteBudget(id)
        }
    }

    // Savings Goal actions
    fun addSavingsGoal(
        title: String,
        targetAmount: Double,
        currentSaved: Double = 0.0,
        targetDate: String = "",
        category: String = "Savings",
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.addSavingsGoal(
                SavingsGoalEntity(
                    title = title,
                    targetAmount = targetAmount,
                    currentSaved = currentSaved,
                    targetDate = targetDate,
                    category = category,
                    notes = notes,
                    isCompleted = currentSaved >= targetAmount
                )
            )
        }
    }

    fun updateSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            repository.updateSavingsGoal(
                goal.copy(isCompleted = goal.currentSaved >= goal.targetAmount)
            )
        }
    }

    fun addContributionToSavingsGoal(goal: SavingsGoalEntity, contribution: Double) {
        viewModelScope.launch {
            val newSaved = (goal.currentSaved + contribution).coerceAtLeast(0.0)
            repository.updateSavingsGoal(
                goal.copy(
                    currentSaved = newSaved,
                    isCompleted = newSaved >= goal.targetAmount
                )
            )
        }
    }

    fun deleteSavingsGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(id)
        }
    }

    // Decision actions
    fun addDecision(
        title: String,
        framework: String,
        conclusion: String,
        decisionDataJson: String = "{}",
        status: String = "Active"
    ) {
        viewModelScope.launch {
            repository.addDecision(
                DecisionEntity(
                    title = title,
                    framework = framework,
                    decisionDataJson = decisionDataJson,
                    conclusion = conclusion,
                    status = status
                )
            )
        }
    }

    fun updateDecision(decision: DecisionEntity) {
        viewModelScope.launch {
            repository.updateDecision(decision)
            if (_selectedDecisionForDetail.value?.id == decision.id) {
                _selectedDecisionForDetail.value = decision
            }
        }
    }

    fun deleteDecision(id: Long) {
        viewModelScope.launch {
            repository.deleteDecision(id)
            if (_selectedDecisionForDetail.value?.id == id) {
                _selectedDecisionForDetail.value = null
            }
        }
    }

    // Reflection actions
    fun addReflection(energyScore: Int, moodEmoji: String, needleMover: String, drainGain: String, keyLesson: String) {
        viewModelScope.launch {
            val reflection = ReflectionEntity(
                date = "Today",
                energyScore = energyScore,
                moodEmoji = moodEmoji,
                moodLabel = when (energyScore) {
                    5 -> "Radiant"
                    4 -> "Good"
                    3 -> "Calm"
                    2 -> "Low"
                    else -> "Overwhelmed"
                },
                needleMover = needleMover,
                energyDrainGain = drainGain,
                keyLesson = keyLesson
            )
            repository.addReflection(reflection.copy(aiInsight = ReflectionPatternEngine.synthesizeInsight(reflection)))
        }
    }

    fun quickMoodLog(moodEmoji: String, moodLabel: String, energyScore: Int, note: String) {
        viewModelScope.launch {
            val reflection = ReflectionEntity(
                date = "Today",
                energyScore = energyScore,
                moodEmoji = moodEmoji,
                moodLabel = moodLabel,
                moodNote = note,
                freeformJournal = if (note.isNotBlank()) "Mood check-in: $note" else "",
                timestamp = System.currentTimeMillis()
            )
            val insight = ReflectionPatternEngine.synthesizeInsight(reflection)
            repository.addReflection(reflection.copy(aiInsight = insight))
        }
    }

    fun saveJournalEntry(
        id: Long = 0,
        date: String = ReflectionPatternEngine.formatDateToday(),
        energyScore: Int = 3,
        moodEmoji: String = "😊",
        moodLabel: String = "Good",
        moodNote: String = "",
        freeformJournal: String = "",
        whatWentWell: String = "",
        whatLearned: String = "",
        gratitude: String = "",
        improveTomorrow: String = "",
        wins: String = "",
        tags: String = "",
        keyLesson: String = "",
        needleMover: String = "",
        drainGain: String = "",
        customAiInsight: String = ""
    ) {
        viewModelScope.launch {
            val tempEntity = ReflectionEntity(
                id = id,
                date = date,
                energyScore = energyScore,
                moodEmoji = moodEmoji,
                moodLabel = moodLabel,
                moodNote = moodNote,
                needleMover = needleMover,
                energyDrainGain = drainGain,
                keyLesson = keyLesson,
                freeformJournal = freeformJournal,
                whatWentWell = whatWentWell,
                whatLearned = whatLearned,
                gratitude = gratitude,
                improveTomorrow = improveTomorrow,
                wins = wins,
                tags = tags,
                aiInsight = if (customAiInsight.isNotBlank()) customAiInsight else ReflectionPatternEngine.synthesizeInsight(
                    ReflectionEntity(
                        id = id,
                        date = date,
                        energyScore = energyScore,
                        moodEmoji = moodEmoji,
                        moodLabel = moodLabel,
                        moodNote = moodNote,
                        needleMover = needleMover,
                        keyLesson = keyLesson,
                        freeformJournal = freeformJournal,
                        whatWentWell = whatWentWell,
                        whatLearned = whatLearned,
                        gratitude = gratitude,
                        improveTomorrow = improveTomorrow,
                        wins = wins
                    )
                ),
                timestamp = System.currentTimeMillis()
            )

            if (id > 0) {
                repository.updateReflection(tempEntity)
                if (_selectedReflectionForDetail.value?.id == id) {
                    _selectedReflectionForDetail.value = tempEntity
                }
            } else {
                repository.addReflection(tempEntity)
            }
        }
    }

    fun updateReflection(reflection: ReflectionEntity) {
        viewModelScope.launch {
            repository.updateReflection(reflection)
            if (_selectedReflectionForDetail.value?.id == reflection.id) {
                _selectedReflectionForDetail.value = reflection
            }
        }
    }

    fun deleteReflection(id: Long) {
        viewModelScope.launch {
            repository.deleteReflection(id)
            if (_selectedReflectionForDetail.value?.id == id) {
                _selectedReflectionForDetail.value = null
            }
        }
    }

    // Resource actions
    fun addResource(title: String, category: String, urlOrNote: String, tags: String) {
        viewModelScope.launch {
            repository.addResource(
                DigitalResourceEntity(
                    title = title,
                    category = category,
                    urlOrNote = urlOrNote,
                    tags = tags
                )
            )
        }
    }

    // Central AI Life Assistant
    fun sendAiMessage(prompt: String, speakResponse: Boolean = false) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _isGeneratingAi.value = true

            // 1. Save user prompt immediately
            val userMsg = ChatMessageEntity(
                sender = "user",
                message = prompt.trim(),
                timestamp = System.currentTimeMillis()
            )
            repository.saveChatMessage(userMsg)

            // 2. Realistic executive deliberation delay
            delay(150)

            // 3. Build selective context snapshot honoring user privacy preferences
            val snapshot = CentralAiEngine.buildContextSnapshot(
                query = prompt,
                preferences = _aiPrivacyPreferences.value,
                goals = goals.value,
                tasks = tasks.value,
                skills = skills.value,
                notes = notes.value,
                decisions = decisions.value,
                transactions = transactions.value,
                reflections = reflections.value
            )

            // 4. Process query through production AiBackendService with conversation history and language hint
            val currentLang = voiceAssistantManager.language.value
            val langHint = if (currentLang == VoiceLanguage.HINDI) "Hindi (हिन्दी)" else "English"

            val aiResponse = aiBackendService.executeQuery(
                rawQuery = prompt,
                snapshot = snapshot,
                preferences = _aiPrivacyPreferences.value,
                conversationHistory = chatMessages.value.takeLast(8),
                languageHint = langHint,
                authToken = session.value?.accessToken
            )

            // 5. Save assistant response with action proposal and context metadata
            val assistantMsg = ChatMessageEntity(
                sender = "assistant",
                message = aiResponse.replyText,
                timestamp = System.currentTimeMillis() + 50,
                actionType = aiResponse.actionProposal?.type,
                actionPayload = aiResponse.actionProposal?.payloadJson,
                actionTitle = aiResponse.actionProposal?.title,
                actionModule = aiResponse.actionProposal?.module,
                actionStatus = aiResponse.actionProposal?.status ?: "PROPOSED",
                contextTags = if (aiResponse.contextTags.isNotEmpty()) aiResponse.contextTags.joinToString(" • ") else null
            )
            repository.saveChatMessage(assistantMsg)

            _isGeneratingAi.value = false

            // 6. Speak aloud if requested (voice interaction mode) and not muted
            if (speakResponse) {
                voiceAssistantManager.speak(aiResponse.replyText)
            }
        }
    }

    // Voice Assistant controls
    fun startVoiceListening() = voiceAssistantManager.startListening()
    fun stopVoiceListening() = voiceAssistantManager.stopListening()
    fun cancelVoiceListening() = voiceAssistantManager.cancelListening()
    fun stopVoiceSpeaking() = voiceAssistantManager.stopSpeaking()
    fun toggleVoiceMute() = voiceAssistantManager.toggleMute()
    fun setVoiceLanguage(lang: VoiceLanguage) = voiceAssistantManager.setLanguage(lang)
    fun updateVoiceRecognizedText(text: String) = voiceAssistantManager.updateRecognizedText(text)
    fun clearVoiceRecognizedText() = voiceAssistantManager.clearRecognizedText()
    fun speakAssistantMessage(text: String) = voiceAssistantManager.speak(text)
    fun isSpeechRecognitionAvailable(): Boolean = voiceAssistantManager.isSpeechRecognitionAvailable()

    fun setAiModel(model: String) {
        AiBackendConfig.activeModel = model
    }

    fun confirmAndExecuteAiAction(messageId: Long, actionType: String, actionPayload: String) {
        viewModelScope.launch {
            try {
                when (actionType) {
                    "CREATE_TASK" -> {
                        val obj = JSONObject(actionPayload)
                        val title = obj.optString("title", "High-Priority Task")
                        val category = obj.optString("category", "Deep Work")
                        val dayOfWeek = obj.optString("dayOfWeek", "Today")
                        val timeEstimate = obj.optString("timeEstimate", "60m")
                        val scheduledTime = obj.optString("scheduledTime", "09:00 AM")
                        val priority = obj.optString("priority", "High")
                        val isPriority = obj.optBoolean("isPriority", true)

                        addTask(title, category, dayOfWeek, timeEstimate, scheduledTime, priority, isPriority)
                    }
                    "ORGANIZE_DAY" -> {
                        val obj = JSONObject(actionPayload)
                        val title = obj.optString("title", "Deep Work Focus Block")
                        val category = obj.optString("category", "Deep Work")
                        val dayOfWeek = obj.optString("dayOfWeek", "Today")
                        val timeEstimate = obj.optString("timeEstimate", "90m")
                        val scheduledTime = obj.optString("scheduledTime", "08:30 AM")
                        val priority = obj.optString("priority", "High")
                        val isPriority = obj.optBoolean("isPriority", true)

                        addTask(title, category, dayOfWeek, timeEstimate, scheduledTime, priority, isPriority)
                    }
                    "CREATE_GOAL" -> {
                        val obj = JSONObject(actionPayload)
                        val title = obj.optString("title", "Strategic Goal")
                        val desc = obj.optString("description", "Created via Central AI Life Assistant.")
                        val category = obj.optString("category", "Business")
                        val deadline = obj.optString("deadline", "Next Month")
                        val daysRemaining = obj.optInt("daysRemaining", 30)
                        val priority = obj.optString("priority", "High")
                        val whyItMatters = obj.optString("whyItMatters", "High-leverage achievement advancing personal sovereignty.")
                        val milestones = mutableListOf<String>()
                        val mArray = obj.optJSONArray("milestones")
                        if (mArray != null) {
                            for (i in 0 until mArray.length()) {
                                milestones.add(mArray.getString(i))
                            }
                        } else {
                            milestones.addAll(listOf("Phase 1: Architecture", "Phase 2: Execution", "Phase 3: Launch"))
                        }

                        addGoal(title, desc, category, deadline, daysRemaining, priority, milestones, whyItMatters)
                    }
                    "CREATE_NOTE" -> {
                        val obj = JSONObject(actionPayload)
                        val title = obj.optString("title", "Executive Note")
                        val content = obj.optString("content", "")
                        val folder = obj.optString("folderName", "General")
                        val tags = obj.optString("tags", "AI, Strategy")

                        addNote(title, content, folder, tags)
                    }
                    "CREATE_SKILL_PLAN" -> {
                        val obj = JSONObject(actionPayload)
                        val name = obj.optString("name", "New Skill")
                        val category = obj.optString("category", "Tech")
                        val currentLevel = obj.optString("currentLevel", "Beginner")
                        val targetLevel = obj.optString("targetLevel", "Advanced")
                        val hours = obj.optInt("hoursPerWeek", 6)

                        addSkill(
                            name = name,
                            category = category,
                            level = currentLevel,
                            targetXp = 5000,
                            weeklyGoalMinutes = hours * 60,
                            learningSchedule = "Mon, Wed, Fri • ${hours * 60 / 3}m"
                        )
                    }
                    "CREATE_DECISION" -> {
                        val obj = JSONObject(actionPayload)
                        val title = obj.optString("title", "Strategic Decision")
                        val problem = obj.optString("problem", title)
                        val framework = obj.optString("framework", "10/10/10 Rule")

                        val opt1 = com.example.ui.screens.decision.DecisionOptionData(
                            id = "opt_1",
                            title = "Option A: Direct Action",
                            scores = mapOf("crit_1" to 8, "crit_2" to 7, "crit_3" to 8),
                            pros = listOf(com.example.ui.screens.decision.ScoredPoint("Immediate traction", 4)),
                            cons = listOf(com.example.ui.screens.decision.ScoredPoint("Higher initial cognitive load", 2))
                        )
                        val opt2 = com.example.ui.screens.decision.DecisionOptionData(
                            id = "opt_2",
                            title = "Option B: Reversible Experiment",
                            scores = mapOf("crit_1" to 9, "crit_2" to 8, "crit_3" to 7),
                            pros = listOf(com.example.ui.screens.decision.ScoredPoint("Preserves optionality", 5)),
                            cons = listOf(com.example.ui.screens.decision.ScoredPoint("Slightly slower feedback loop", 2))
                        )

                        val payload = com.example.ui.screens.decision.DecisionPayload(
                            problem = problem,
                            context = "Evaluated via Central AI Life Assistant.",
                            priorities = "Sovereign execution, minimum friction.",
                            options = listOf(opt1, opt2),
                            criteria = com.example.ui.screens.decision.DecisionPayload.defaultCriteria()
                        )

                        addDecision(
                            title = title,
                            framework = framework,
                            conclusion = "Option B preserves optionality while generating actionable data.",
                            decisionDataJson = payload.serialize(),
                            status = "Active"
                        )
                    }
                }

                // Update message actionStatus to "CONFIRMED"
                val existing = chatMessages.value.firstOrNull { it.id == messageId }
                if (existing != null) {
                    repository.updateChatMessage(existing.copy(actionStatus = "CONFIRMED"))
                }
            } catch (e: Exception) {
                val existing = chatMessages.value.firstOrNull { it.id == messageId }
                if (existing != null) {
                    repository.updateChatMessage(existing.copy(actionStatus = "FAILED"))
                }
            }
        }
    }

    fun dismissAiAction(messageId: Long) {
        viewModelScope.launch {
            val existing = chatMessages.value.firstOrNull { it.id == messageId }
            if (existing != null) {
                repository.updateChatMessage(existing.copy(actionStatus = "DISMISSED"))
            }
        }
    }

    fun sendAiMessageAndNavigate(prompt: String) {
        _currentSection.value = "ai"
        sendAiMessage(prompt)
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }

    // Digital Organizer: Note Actions
    fun addNote(
        title: String,
        content: String,
        folderName: String = "General",
        tags: String = "",
        isPinned: Boolean = false,
        isFavorite: Boolean = false,
        colorHex: String = "#1E2230"
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addNote(
                NoteEntity(
                    title = title.trim(),
                    content = content.trim(),
                    folderName = folderName,
                    tags = tags.trim(),
                    isPinned = isPinned,
                    isFavorite = isFavorite,
                    isArchived = false,
                    colorHex = colorHex,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
            if (_selectedNoteForDetail.value?.id == note.id) {
                _selectedNoteForDetail.value = note.copy(updatedAt = System.currentTimeMillis())
            }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNote(id)
            if (_selectedNoteForDetail.value?.id == id) {
                _selectedNoteForDetail.value = null
            }
        }
    }

    fun toggleNotePinned(id: Long, isPinned: Boolean) {
        viewModelScope.launch {
            repository.setNotePinned(id, !isPinned)
            val current = _selectedNoteForDetail.value
            if (current?.id == id) {
                _selectedNoteForDetail.value = current.copy(isPinned = !isPinned)
            }
        }
    }

    fun toggleNoteFavorite(id: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.setNoteFavorite(id, !isFavorite)
            val current = _selectedNoteForDetail.value
            if (current?.id == id) {
                _selectedNoteForDetail.value = current.copy(isFavorite = !isFavorite)
            }
        }
    }

    fun toggleNoteArchived(id: Long, isArchived: Boolean) {
        viewModelScope.launch {
            repository.setNoteArchived(id, !isArchived)
            val current = _selectedNoteForDetail.value
            if (current?.id == id) {
                _selectedNoteForDetail.value = current.copy(isArchived = !isArchived)
            }
        }
    }

    // Digital Organizer: Folder Actions
    fun addFolder(name: String, iconName: String = "Folder", colorHex: String = "#F59E0B") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addFolder(
                OrganizerFolderEntity(
                    name = name.trim(),
                    iconName = iconName,
                    colorHex = colorHex
                )
            )
        }
    }

    fun updateFolder(folder: OrganizerFolderEntity) {
        viewModelScope.launch {
            repository.updateFolder(folder)
        }
    }

    fun deleteFolder(id: Long) {
        viewModelScope.launch {
            repository.deleteFolder(id)
        }
    }

    // Digital Organizer: Document Actions
    fun addDocument(
        name: String,
        filePath: String = "",
        fileSizeFormatted: String = "0 KB",
        fileType: String = "Document",
        mimeType: String = "application/octet-stream",
        folderName: String = "General",
        tags: String = "",
        notes: String = "",
        isStoredLocally: Boolean = true
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addDocument(
                OrganizerDocumentEntity(
                    name = name.trim(),
                    filePath = filePath,
                    fileSizeFormatted = fileSizeFormatted,
                    fileType = fileType,
                    mimeType = mimeType,
                    folderName = folderName,
                    tags = tags.trim(),
                    notes = notes.trim(),
                    uploadTimestamp = System.currentTimeMillis(),
                    isStoredLocally = isStoredLocally
                )
            )
        }
    }

    fun updateDocument(doc: OrganizerDocumentEntity) {
        viewModelScope.launch {
            repository.updateDocument(doc)
        }
    }

    fun deleteDocument(id: Long) {
        viewModelScope.launch {
            repository.deleteDocument(id)
        }
    }

    fun resetToDemoData() {
        viewModelScope.launch {
            repository.seedDemoData()
        }
    }

    // Global Settings & Personalization Center Actions
    fun updateProfile(displayName: String, bio: String, avatarId: String) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(
                current.copy(
                    displayName = displayName.trim().ifBlank { current.displayName },
                    bio = bio.trim(),
                    avatarId = avatarId
                )
            )
        }
    }

    fun updatePersonalization(
        productivityStyle: String,
        dailyPlanningStyle: String,
        dailyFocusPreference: String,
        prominentModules: String,
        personalPriorities: String
    ) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(
                current.copy(
                    productivityStyle = productivityStyle,
                    dailyPlanningStyle = dailyPlanningStyle,
                    dailyFocusPreference = dailyFocusPreference,
                    prominentModules = prominentModules,
                    personalPriorities = personalPriorities
                )
            )
        }
    }

    fun updateThemeMode(themeMode: String) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(current.copy(themeMode = themeMode))
        }
    }

    fun updateAppearance(themeMode: String, accentColor: String, compactDensity: Boolean) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(
                current.copy(
                    themeMode = themeMode,
                    accentColor = accentColor,
                    compactDensity = compactDensity
                )
            )
        }
    }

    fun updateLanguage(languageCode: String) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(current.copy(languageCode = languageCode))
        }
    }

    fun updateNotificationPreferences(
        remindersEnabled: Boolean,
        dailyPlanningReminder: Boolean,
        dailyPlanningTime: String,
        goalCheckInReminder: Boolean,
        skillPracticeReminder: Boolean,
        reflectionReminder: Boolean,
        reflectionTime: String
    ) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(
                current.copy(
                    remindersEnabled = remindersEnabled,
                    dailyPlanningReminder = dailyPlanningReminder,
                    dailyPlanningTime = dailyPlanningTime,
                    goalCheckInReminder = goalCheckInReminder,
                    skillPracticeReminder = skillPracticeReminder,
                    reflectionReminder = reflectionReminder,
                    reflectionTime = reflectionTime
                )
            )
        }
    }

    fun updateAppPreferences(
        dateFormat: String,
        weekStartDay: String,
        defaultPlannerView: String,
        showDashboardQuotes: Boolean
    ) {
        viewModelScope.launch {
            val current = userSettings.value
            repository.updateSettings(
                current.copy(
                    dateFormat = dateFormat,
                    weekStartDay = weekStartDay,
                    defaultPlannerView = defaultPlannerView,
                    showDashboardQuotes = showDashboardQuotes
                )
            )
        }
    }

    fun clearLocalCache(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.clearLocalCacheAndPreserveSettings()
            onComplete()
        }
    }

    fun exportDataSummary(): String {
        val s = userSettings.value
        val gList = goals.value
        val tList = tasks.value
        val skList = skills.value
        val txList = transactions.value
        val nList = notes.value
        val dList = decisions.value
        val rList = reflections.value

        val json = JSONObject()
        json.put("app", "LIFE OS Personal Operating System")
        json.put("version", "1.0.0")
        json.put("exportedAt", System.currentTimeMillis())

        val profileJson = JSONObject()
        profileJson.put("displayName", s.displayName)
        profileJson.put("bio", s.bio)
        profileJson.put("avatarId", s.avatarId)
        profileJson.put("tier", s.accountTier)
        profileJson.put("email", s.emailPlaceholder)
        profileJson.put("productivityStyle", s.productivityStyle)
        profileJson.put("dailyPlanningStyle", s.dailyPlanningStyle)
        profileJson.put("focusPreference", s.dailyFocusPreference)
        profileJson.put("personalPriorities", s.personalPriorities)
        profileJson.put("themeMode", s.themeMode)
        profileJson.put("dateFormat", s.dateFormat)
        profileJson.put("weekStartDay", s.weekStartDay)
        json.put("profileAndPreferences", profileJson)

        val telemetryJson = JSONObject()
        telemetryJson.put("totalGoals", gList.size)
        telemetryJson.put("completedGoals", gList.count { it.isCompleted })
        telemetryJson.put("totalTasks", tList.size)
        telemetryJson.put("completedTasks", tList.count { it.isCompleted })
        telemetryJson.put("activeSkills", skList.size)
        telemetryJson.put("totalPracticeMinutes", skList.sumOf { it.completedMinutes })
        telemetryJson.put("recordedTransactions", txList.size)
        telemetryJson.put("activeNotes", nList.count { !it.isArchived })
        telemetryJson.put("decisionsCount", dList.size)
        telemetryJson.put("reflectionsCount", rList.size)
        json.put("telemetry", telemetryJson)

        return json.toString(2)
    }

    override fun onCleared() {
        super.onCleared()
        voiceAssistantManager.shutdown()
    }
}
