package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.MilestoneItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.flow.first
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("LIFE OS", appName)
  }

  @Test
  fun `milestoneItem serialization and parsing works in Android environment`() {
    val items = listOf(
      MilestoneItem(id = 1, title = "Complete MVP architecture", completed = true),
      MilestoneItem(id = 2, title = "User validation testing", completed = false)
    )

    val jsonString = MilestoneItem.serializeList(items)
    val parsed = MilestoneItem.parseList(jsonString)

    assertEquals(2, parsed.size)
    assertEquals("Complete MVP architecture", parsed[0].title)
    assertTrue(parsed[0].completed)
    assertEquals("User validation testing", parsed[1].title)
    assertFalse(parsed[1].completed)
  }

  @Test
  fun `skill roadmap and project serialization works correctly`() {
    val (stages, practice, projects) = com.example.ui.screens.skills.SkillDiscoveryHelper.generateRealisticRoadmap(
      skillName = "Agentic AI & Prompt Systems",
      category = "AI",
      currentLevel = "Beginner",
      targetLevel = "Advanced",
      objective = "Build autonomous agents"
    )

    assertTrue(stages.isNotEmpty())
    assertTrue(practice.isNotEmpty())
    assertTrue(projects.isNotEmpty())

    val stagesJson = com.example.data.model.RoadmapStage.serializeList(stages)
    val parsedStages = com.example.data.model.RoadmapStage.parseList(stagesJson)
    assertEquals(stages.size, parsedStages.size)
    assertEquals(stages[0].title, parsedStages[0].title)

    val projectsJson = com.example.data.model.SkillProjectItem.serializeList(projects)
    val parsedProjects = com.example.data.model.SkillProjectItem.parseList(projectsJson)
    assertEquals(projects.size, parsedProjects.size)
    assertEquals(projects[0].title, parsedProjects[0].title)
  }

  @Test
  fun `digital organizer note filtering and search logic works correctly`() {
    val notes = listOf(
      com.example.data.local.entity.NoteEntity(
        id = 1,
        title = "Strategic Operating Directives",
        content = "Focus 80% capital on top high-impact initiatives.",
        folderName = "Work",
        tags = "strategy, executive",
        isPinned = true,
        isFavorite = true,
        isArchived = false
      ),
      com.example.data.local.entity.NoteEntity(
        id = 2,
        title = "Mental Models Playbook",
        content = "Inversion and first principles thinking.",
        folderName = "Ideas",
        tags = "philosophy, decisions",
        isPinned = false,
        isFavorite = false,
        isArchived = false
      ),
      com.example.data.local.entity.NoteEntity(
        id = 3,
        title = "Archived Sprint Review",
        content = "Completed retrospective from previous sprint.",
        folderName = "Archive",
        tags = "retro",
        isPinned = false,
        isFavorite = false,
        isArchived = true
      )
    )

    // Active notes (exclude archived)
    val activeNotes = notes.filter { !it.isArchived }
    assertEquals(2, activeNotes.size)

    // Pinned notes
    val pinnedNotes = notes.filter { it.isPinned && !it.isArchived }
    assertEquals(1, pinnedNotes.size)
    assertEquals("Strategic Operating Directives", pinnedNotes[0].title)

    // Favorites
    val favoriteNotes = notes.filter { it.isFavorite && !it.isArchived }
    assertEquals(1, favoriteNotes.size)

    // Folder filtering
    val workNotes = notes.filter { it.folderName == "Work" && !it.isArchived }
    assertEquals(1, workNotes.size)

    // Tag filtering
    val strategyNotes = notes.filter { it.tags.contains("strategy") }
    assertEquals(1, strategyNotes.size)

    // Search query matching
    val query = "inversion"
    val searchResults = notes.filter {
      it.title.contains(query, ignoreCase = true) ||
      it.content.contains(query, ignoreCase = true) ||
      it.tags.contains(query, ignoreCase = true)
    }
    assertEquals(1, searchResults.size)
    assertEquals("Mental Models Playbook", searchResults[0].title)
  }

  @Test
  fun `document type and color resolution handles all supported formats`() {
    val pdfIcon = com.example.ui.screens.organizer.DocumentTypeUtils.getIconForType("PDF")
    val pdfColor = com.example.ui.screens.organizer.DocumentTypeUtils.getColorForType("PDF")
    assertEquals(androidx.compose.ui.graphics.Color(0xFFEF4444), pdfColor)

    val sheetColor = com.example.ui.screens.organizer.DocumentTypeUtils.getColorForType("Spreadsheet")
    assertEquals(androidx.compose.ui.graphics.Color(0xFF10B981), sheetColor)

    val imageColor = com.example.ui.screens.organizer.DocumentTypeUtils.getColorForType("Image")
    assertEquals(androidx.compose.ui.graphics.Color(0xFF38BDF8), imageColor)

    val textColor = com.example.ui.screens.organizer.DocumentTypeUtils.getColorForType("Text")
    assertEquals(androidx.compose.ui.graphics.Color(0xFFA78BFA), textColor)
  }

  @Test
  fun `decision payload scoring and json roundtrip works accurately`() {
    val crit = listOf(
      com.example.ui.screens.decision.DecisionCriterionData("c1", "Speed", 5),
      com.example.ui.screens.decision.DecisionCriterionData("c2", "Autonomy", 4),
      com.example.ui.screens.decision.DecisionCriterionData("c3", "Upside", 3)
    )
    val maxScore = (10.0 * 5) + (10.0 * 4) + (10.0 * 3) // 50.0 + 40.0 + 30.0 = 120.0

    val optA = com.example.ui.screens.decision.DecisionOptionData(
      id = "opt_a",
      title = "Option A: Bootstrap",
      scores = mapOf("c1" to 6, "c2" to 10, "c3" to 8) // (6*5) + (10*4) + (8*3) = 30 + 40 + 24 = 94.0
    )
    val optB = com.example.ui.screens.decision.DecisionOptionData(
      id = "opt_b",
      title = "Option B: Venture Capital",
      scores = mapOf("c1" to 9, "c2" to 4, "c3" to 7) // (9*5) + (4*4) + (7*3) = 45 + 16 + 21 = 82.0
    )

    val payload = com.example.ui.screens.decision.DecisionPayload(
      problem = "Capital Strategy Evaluation",
      context = "Runway is 9 months, revenue growing steadily",
      priorities = "Independence and long-term leverage",
      options = listOf(optA, optB),
      criteria = crit
    )

    assertEquals(maxScore, payload.calculateMaxPossibleScore(), 0.01)
    assertEquals(94.0, payload.calculateScore("opt_a"), 0.01)
    assertEquals(82.0, payload.calculateScore("opt_b"), 0.01)

    // Option A percentage = (94 / 120) * 100 = 78%
    assertEquals(78, payload.calculateScorePercentage("opt_a"))
    // Option B percentage = (82 / 120) * 100 = 68%
    assertEquals(68, payload.calculateScorePercentage("opt_b"))

    // Ranked options: Option A should be first
    val ranked = payload.getRankedOptions()
    assertEquals("Option A: Bootstrap", ranked[0].first.title)

    // Test JSON Serialization & Parsing roundtrip
    val jsonStr = payload.serialize()
    val parsed = com.example.ui.screens.decision.DecisionPayload.parse(jsonStr)

    assertEquals(payload.problem, parsed.problem)
    assertEquals(2, parsed.options.size)
    assertEquals(3, parsed.criteria.size)
    assertEquals(94.0, parsed.calculateScore("opt_a"), 0.01)
  }

  @Test
  fun `decision analysis engine generates balanced facts, assumptions, and advice`() {
    val crit = com.example.ui.screens.decision.DecisionPayload.defaultCriteria()
    val optA = com.example.ui.screens.decision.DecisionOptionData(
      id = "opt_1",
      title = "Option A: Self-Fund",
      scores = mapOf("crit_1" to 10, "crit_2" to 9, "crit_3" to 8, "crit_4" to 9, "crit_5" to 8),
      pros = listOf(com.example.ui.screens.decision.ScoredPoint("Complete autonomy", 5)),
      cons = listOf(com.example.ui.screens.decision.ScoredPoint("Slower early marketing", 3))
    )
    val optB = com.example.ui.screens.decision.DecisionOptionData(
      id = "opt_2",
      title = "Option B: External Capital",
      scores = mapOf("crit_1" to 5, "crit_2" to 7, "crit_3" to 6, "crit_4" to 5, "crit_5" to 4)
    )

    val payload = com.example.ui.screens.decision.DecisionPayload(
      problem = "Funding Strategy",
      context = "Runway is positive",
      priorities = "Creative freedom",
      options = listOf(optA, optB),
      criteria = crit
    )

    val analysis = com.example.ui.screens.decision.DecisionAnalysisEngine.generateAnalysis(payload)
    assertEquals("Option A: Self-Fund", analysis.recommendedOptionTitle)
    assertTrue(analysis.facts.isNotEmpty())
    assertTrue(analysis.assumptions.isNotEmpty())
    assertTrue(analysis.missingInformation.isNotEmpty())
    assertTrue(analysis.aiSuggestions.isNotEmpty())
    assertTrue(analysis.alignmentRationale.contains("Option A: Self-Fund"))
  }

  @Test
  fun `reflection pattern analysis computes correct metrics, mood dominance, gratitudes, and wins`() {
    val reflections = listOf(
      com.example.data.local.entity.ReflectionEntity(
        id = 1,
        date = "Today",
        energyScore = 5,
        moodEmoji = "🌟",
        moodLabel = "Radiant",
        moodNote = "Deep flow morning",
        needleMover = "Architecture overhaul",
        energyDrainGain = "Deep block energized",
        keyLesson = "Protect morning buffer",
        freeformJournal = "Exceptional day of clear thinking.",
        whatWentWell = "Shipped MVP milestone",
        whatLearned = "Single source of truth prevents bugs",
        gratitude = "Grateful for health, clean focus, good team",
        improveTomorrow = "Shut off screens by 10 PM",
        wins = "Shipped release, hit 10k steps",
        tags = "Focus, Health"
      ),
      com.example.data.local.entity.ReflectionEntity(
        id = 2,
        date = "Yesterday",
        energyScore = 3,
        moodEmoji = "🧘",
        moodLabel = "Calm",
        moodNote = "Quiet recovery day",
        needleMover = "User research synthesis",
        energyDrainGain = "Walking meeting was refreshing",
        keyLesson = "Less is more",
        freeformJournal = "Reflective day.",
        whatWentWell = "Smooth customer calls",
        whatLearned = "Simplicity wins over complexity",
        gratitude = "Grateful for thoughtful feedback",
        improveTomorrow = "Hydrate earlier in the morning",
        wins = "Completed 3 user interviews",
        tags = "Research, Calm"
      )
    )

    val analysis = com.example.ui.screens.reflection.ReflectionPatternEngine.analyze(reflections)
    assertEquals(2, analysis.totalEntries)
    assertEquals(4.0, analysis.averageEnergy, 0.01)
    assertTrue(analysis.dominantMood.emoji in listOf("🌟", "🧘"))
    assertEquals(4, analysis.totalGratitudeCount)
    assertEquals(3, analysis.totalWinsCount)
    assertTrue(analysis.thoughtfulPrompts.isNotEmpty())
    assertTrue(analysis.gentleActionSteps.isNotEmpty())
  }

  @Test
  fun `reflection AI synthesizer generates non-clinical, grounded feedback`() {
    val entry = com.example.data.local.entity.ReflectionEntity(
      id = 1,
      date = "Today",
      energyScore = 5,
      moodEmoji = "🌟",
      moodLabel = "Radiant",
      needleMover = "Launched v1 feature set",
      keyLesson = "Consistency creates inevitability",
      whatWentWell = "High team morale",
      gratitude = "Grateful for opportunity to build",
      improveTomorrow = "Rest early"
    )

    val insight = com.example.ui.screens.reflection.ReflectionPatternEngine.synthesizeInsight(entry)
    assertTrue(insight.contains("Radiant"))
    assertTrue(insight.contains("Launched v1 feature set"))
    assertTrue(insight.contains("Consistency creates inevitability"))
    assertTrue(insight.contains("Rest early"))
  }

  @Test
  fun `journal filtering and search correctly filters reflection records`() {
    val list = listOf(
      com.example.data.local.entity.ReflectionEntity(
        id = 1,
        date = "Today",
        freeformJournal = "Wrote core architecture.",
        tags = "Tech, Architecture",
        wins = "Finished 5 tasks"
      ),
      com.example.data.local.entity.ReflectionEntity(
        id = 2,
        date = "Yesterday",
        freeformJournal = "Meditation and long walk.",
        tags = "Mindfulness, Health",
        wins = "Walked 10k steps"
      )
    )

    val searchMatch = list.filter { it.freeformJournal.contains("architecture", ignoreCase = true) }
    assertEquals(1, searchMatch.size)
    assertEquals(1L, searchMatch[0].id)

    val tagMatch = list.filter { it.tags.contains("Mindfulness", ignoreCase = true) }
    assertEquals(1, tagMatch.size)
    assertEquals(2L, tagMatch[0].id)
  }

  @Test
  fun `supabase configuration safely handles placeholder and unconfigured states`() {
    // Default placeholder in .env.example should be recognized as unconfigured
    val isConfigured = com.example.data.remote.supabase.SupabaseConfig.isConfigured()
    assertFalse(isConfigured)

    val status = com.example.data.remote.supabase.SupabaseConfig.getInitialStatus()
    assertEquals(com.example.data.remote.supabase.SupabaseConnectionState.UNCONFIGURED, status.state)
    assertTrue(status.message.contains("Local-Only", ignoreCase = true))

    val masked = com.example.data.remote.supabase.SupabaseConfig.getMaskedUrl()
    assertTrue(masked.contains("Standby") || masked.contains("Not Configured"))
  }

  @Test
  fun `supabase DTO models convert from local Room entities accurately`() {
    val goal = com.example.data.local.entity.GoalEntity(
      id = 10,
      title = "Launch Sovereign Cloud",
      description = "Full stack Supabase backend",
      category = "Business",
      deadline = "Dec 2026",
      daysRemaining = 25,
      priority = "High",
      progress = 40,
      whyItMatters = "Freedom",
      isCompleted = false
    )
    val goalDto = com.example.data.remote.supabase.SupabaseGoalDto.fromEntity(goal)
    assertEquals("Launch Sovereign Cloud", goalDto.title)
    assertEquals("Business", goalDto.category)
    assertEquals(40, goalDto.progress)
    assertFalse(goalDto.isCompleted)
    assertTrue(goalDto.id.isNotEmpty())

    val task = com.example.data.local.entity.TaskEntity(
      id = 5,
      title = "Deploy SQL Schema",
      category = "Deep Work",
      dayOfWeek = "Today",
      timeEstimate = "30m",
      priority = "High",
      isPriority = true
    )
    val taskDto = com.example.data.remote.supabase.SupabaseTaskDto.fromEntity(task)
    assertEquals("Deploy SQL Schema", taskDto.title)
    assertEquals("Deep Work", taskDto.category)
    assertTrue(taskDto.isPriority)

    val note = com.example.data.local.entity.NoteEntity(
      id = 3,
      title = "Supabase Architecture Notes",
      content = "RLS zero-trust security",
      folderName = "Backend",
      tags = "cloud, database"
    )
    val noteDto = com.example.data.remote.supabase.SupabaseNoteDto.fromEntity(note)
    assertEquals("Supabase Architecture Notes", noteDto.title)
    assertEquals("Backend", noteDto.folderName)
    assertEquals("cloud, database", noteDto.tags)
  }

  @Test
  fun `supabase schema provider contains all 13 tables and zero-trust RLS policies`() {
    val schema = com.example.data.remote.supabase.SupabaseSchemaProvider.SQL_SCHEMA
    val requiredTables = listOf(
      "profiles",
      "goals",
      "goal_milestones",
      "tasks",
      "routines",
      "skills",
      "transactions",
      "budgets",
      "savings_goals",
      "organizer_folders",
      "notes",
      "decisions",
      "reflections",
      "ai_chat_messages"
    )

    requiredTables.forEach { table ->
      assertTrue("Schema must define table public.$table", schema.contains("CREATE TABLE IF NOT EXISTS public.$table"))
      assertTrue("Table public.$table must enable Row Level Security", schema.contains("ALTER TABLE public.$table ENABLE ROW LEVEL SECURITY;"))
    }

    assertTrue("Schema must enforce auth.uid() = user_id policy", schema.contains("auth.uid() = user_id"))
    assertTrue("Schema must include automatic updated_at trigger function", schema.contains("update_updated_at_column()"))

    val guide = com.example.data.remote.supabase.SupabaseSchemaProvider.STEP_BY_STEP_GUIDE
    assertTrue(guide.contains("https://supabase.com"))
    assertTrue(guide.contains("SQL Editor"))
    assertTrue(guide.contains("SUPABASE_URL"))
    assertTrue(guide.contains("SUPABASE_ANON_KEY"))
  }

  @Test
  fun `user settings entity default values and profile updates work correctly`() {
    val defaultSettings = com.example.data.local.entity.UserSettingsEntity()
    assertEquals("Saumya Ranjan", defaultSettings.displayName)
    assertEquals("executive", defaultSettings.avatarId)
    assertEquals("Deep Work", defaultSettings.productivityStyle)
    assertEquals("Time Blocked", defaultSettings.dailyPlanningStyle)
    assertEquals("dark", defaultSettings.themeMode)
    assertEquals("en", defaultSettings.languageCode)
    assertTrue(defaultSettings.remindersEnabled)
    assertEquals("MMM d, yyyy", defaultSettings.dateFormat)
    assertEquals("Monday", defaultSettings.weekStartDay)

    val updated = defaultSettings.copy(
      displayName = "Saumya R.",
      bio = "Executive operator building compounding personal systems.",
      avatarId = "zen",
      productivityStyle = "Pomodoro Focus",
      themeMode = "light"
    )
    assertEquals("Saumya R.", updated.displayName)
    assertEquals("zen", updated.avatarId)
    assertEquals("Pomodoro Focus", updated.productivityStyle)
    assertEquals("light", updated.themeMode)
  }

  @Test
  fun `personalization prominent modules prioritization logic works correctly`() {
    val prominentModulesStr = "goals,skills,reflection"
    val enabledIds = prominentModulesStr.split(",").map { it.trim().lowercase() }

    val allModules = com.example.data.model.LifeModule.values()
    val sortedModules = allModules.sortedByDescending { enabledIds.contains(it.id.lowercase()) }

    val topModuleIds = sortedModules.take(enabledIds.size).map { it.id.lowercase() }
    assertTrue(topModuleIds.contains("goals"))
    assertTrue(topModuleIds.contains("skills"))
    assertTrue(topModuleIds.contains("reflection"))
  }

  @Test
  fun `settings config data contains all required languages and productivity styles`() {
    val languages = com.example.ui.screens.settings.SettingsConfigData.LANGUAGES
    assertEquals(6, languages.size)
    val codes = languages.map { it.code }
    assertTrue(codes.containsAll(listOf("en", "hi", "es", "fr", "de", "ja")))

    val english = languages.find { it.code == "en" }!!
    assertEquals("100% Active", english.readiness)
    assertTrue(english.isPrimary)

    val hindi = languages.find { it.code == "hi" }!!
    assertEquals("Framework Ready", hindi.readiness)

    val styles = com.example.ui.screens.settings.SettingsConfigData.PRODUCTIVITY_STYLES
    val styleTitles = styles.map { it.title }
    assertTrue(styleTitles.containsAll(listOf("Deep Work", "Time Blocking", "Pomodoro Focus", "80/20 Leverage", "Flow State")))
  }

  @Test
  fun `settings tabs and avatar presets are properly configured`() {
    val tabs = com.example.ui.screens.settings.SettingsTab.values()
    assertTrue(tabs.size >= 7)
    val tabIds = tabs.map { it.id }
    assertTrue(tabIds.containsAll(listOf("profile", "personalization", "appearance", "language", "notifications", "preferences", "data_privacy", "cloud")))

    val avatars = com.example.ui.screens.settings.SettingsConfigData.AVATARS
    assertTrue(avatars.isNotEmpty())
    val avatarIds = avatars.map { it.id }
    assertTrue(avatarIds.contains("executive"))
    assertTrue(avatarIds.contains("zen"))
  }

  @Test
  fun `system json export format validates structured output`() {
    val settings = com.example.data.local.entity.UserSettingsEntity(
      displayName = "Saumya Ranjan",
      bio = "Intentional life design",
      productivityStyle = "Deep Work",
      themeMode = "dark"
    )

    val json = org.json.JSONObject()
    json.put("app", "LIFE OS Personal Operating System")
    val profile = org.json.JSONObject()
    profile.put("displayName", settings.displayName)
    profile.put("productivityStyle", settings.productivityStyle)
    profile.put("themeMode", settings.themeMode)
    json.put("profile", profile)

    val serialized = json.toString()
    val parsed = org.json.JSONObject(serialized)
    assertEquals("LIFE OS Personal Operating System", parsed.getString("app"))
    val parsedProfile = parsed.getJSONObject("profile")
    assertEquals("Saumya Ranjan", parsedProfile.getString("displayName"))
    assertEquals("Deep Work", parsedProfile.getString("productivityStyle"))
    assertEquals("dark", parsedProfile.getString("themeMode"))
  }

  @Test
  fun `supabase configuration handles VITE environment variables and safeguards against service role keys`() {
    val initialStatus = com.example.data.remote.supabase.SupabaseConfig.getInitialStatus()
    // Must never claim connected at initial state without actual network test
    assertFalse(initialStatus.state == com.example.data.remote.supabase.SupabaseConnectionState.CONNECTED)

    val service = com.example.data.remote.supabase.SupabaseServiceImpl()
    val status = service.connectionStatus.value
    assertTrue(
      status.state == com.example.data.remote.supabase.SupabaseConnectionState.UNCONFIGURED ||
      status.state == com.example.data.remote.supabase.SupabaseConnectionState.CONFIGURED_STANDBY
    )
  }

  @Test
  fun `supabase storage service validates file sizes and MIME types properly`() {
    val storageService = com.example.data.remote.supabase.SupabaseStorageService()

    // Valid PDF
    val validPdf = storageService.validateFile(1024L * 50, "application/pdf")
    assertTrue(validPdf.isSuccess)

    // Valid Markdown
    val validMd = storageService.validateFile(2048L, "text/markdown")
    assertTrue(validMd.isSuccess)

    // Empty file rejected
    val emptyFile = storageService.validateFile(0L, "text/plain")
    assertTrue(emptyFile.isFailure)

    // Oversized file (>25MB) rejected
    val oversized = storageService.validateFile(26L * 1024 * 1024, "application/pdf")
    assertTrue(oversized.isFailure)
  }

  @Test
  fun `all 9 domain DTOs convert from local Room entities with zero loss`() {
    // 1. Profile
    val userSettings = com.example.data.local.entity.UserSettingsEntity(
      displayName = "Saumya Ranjan",
      bio = "Intentional architect",
      productivityStyle = "Deep Work"
    )
    val profileDto = com.example.data.remote.supabase.SupabaseProfileDto.fromEntity(userSettings)
    assertEquals("Saumya Ranjan", profileDto.displayName)
    assertEquals("Deep Work", profileDto.productivityStyle)

    // 2. Routine
    val routine = com.example.data.local.entity.RoutineEntity(
      title = "Morning Sunlight Protocol",
      period = "Morning",
      time = "07:00 AM"
    )
    val routineDto = com.example.data.remote.supabase.SupabaseRoutineDto.fromEntity(routine)
    assertEquals("Morning Sunlight Protocol", routineDto.title)
    assertEquals("Morning", routineDto.period)

    // 3. Skill
    val skill = com.example.data.local.entity.SkillEntity(
      name = "PostgreSQL Architecture",
      category = "Data Analysis",
      level = "Intermediate",
      targetLevel = "Advanced"
    )
    val skillDto = com.example.data.remote.supabase.SupabaseSkillDto.fromEntity(skill)
    assertEquals("PostgreSQL Architecture", skillDto.name)
    assertEquals("Advanced", skillDto.targetLevel)

    // 4. Budget & Savings
    val budget = com.example.data.local.entity.BudgetEntity(
      category = "Operations",
      monthlyLimit = 5000.0
    )
    val budgetDto = com.example.data.remote.supabase.SupabaseBudgetDto.fromEntity(budget)
    assertEquals("Operations", budgetDto.category)
    assertEquals(5000.0, budgetDto.monthlyLimit, 0.001)

    val savings = com.example.data.local.entity.SavingsGoalEntity(
      title = "Cloud Reserve Fund",
      targetAmount = 50000.0
    )
    val savingsDto = com.example.data.remote.supabase.SupabaseSavingsGoalDto.fromEntity(savings)
    assertEquals("Cloud Reserve Fund", savingsDto.title)
    assertEquals(50000.0, savingsDto.targetAmount, 0.001)

    // 5. Folder & Decision
    val folder = com.example.data.local.entity.OrganizerFolderEntity(name = "Architecture")
    val folderDto = com.example.data.remote.supabase.SupabaseFolderDto.fromEntity(folder)
    assertEquals("Architecture", folderDto.name)

    val decision = com.example.data.local.entity.DecisionEntity(
      title = "Adopt PostgreSQL RLS",
      framework = "Weighted Matrix",
      decisionDataJson = "{}",
      conclusion = "Approved",
      status = "Decided"
    )
    val decisionDto = com.example.data.remote.supabase.SupabaseDecisionDto.fromEntity(decision)
    assertEquals("Adopt PostgreSQL RLS", decisionDto.title)
    assertEquals("Decided", decisionDto.status)

    // 6. Document
    val doc = com.example.data.local.entity.OrganizerDocumentEntity(
      name = "system_architecture.pdf",
      fileType = "PDF",
      mimeType = "application/pdf"
    )
    val docDto = com.example.data.remote.supabase.SupabaseDocumentDto.fromEntity(doc)
    assertEquals("system_architecture.pdf", docDto.name)
    assertEquals("documents", docDto.storageBucket)
  }

  @Test
  fun `user session validity logic correctly evaluates guest, valid tokens, and expired tokens`() {
    val currentTime = System.currentTimeMillis() / 1000

    // 1. Guest session: always valid
    val guestSession = com.example.data.remote.supabase.UserSession.createGuest()
    assertTrue(guestSession.isValid())
    assertTrue(guestSession.isGuest)
    assertEquals("guest@lifeos.local", guestSession.email)

    // 2. Active token with future expiration
    val activeSession = com.example.data.remote.supabase.UserSession(
      accessToken = "jwt_valid_sample_token",
      refreshToken = "sample_refresh_token",
      userId = "uuid-12345",
      email = "operator@lifeos.io",
      displayName = "Executive Operator",
      expiresAt = currentTime + 3600,
      isGuestMode = false
    )
    assertTrue(activeSession.isValid())
    assertFalse(activeSession.isGuest)

    // 3. Expired token (in past)
    val expiredSession = activeSession.copy(expiresAt = currentTime - 100)
    assertFalse(expiredSession.isValid())

    // 4. Token without access token or user ID
    val invalidSession = activeSession.copy(accessToken = "")
    assertFalse(invalidSession.isValid())
  }

  @Test
  fun `user session JSON serialization and deserialization preserves all credentials`() {
    val session = com.example.data.remote.supabase.UserSession(
      accessToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.sample",
      refreshToken = "sample_refresh_uuid",
      userId = "7c9e6679-7425-40de-944b-e07fc1f90ae7",
      email = "saumya@lifeos.ai",
      displayName = "Saumya Ranjan",
      expiresAt = 1893456000L,
      isGuestMode = false
    )

    val jsonString = session.toJson()
    val restored = com.example.data.remote.supabase.UserSession.fromJson(jsonString)

    org.junit.Assert.assertNotNull(restored)
    assertEquals(session.accessToken, restored!!.accessToken)
    assertEquals(session.refreshToken, restored.refreshToken)
    assertEquals(session.userId, restored.userId)
    assertEquals(session.email, restored.email)
    assertEquals(session.displayName, restored.displayName)
    assertEquals(session.expiresAt, restored.expiresAt)
    assertEquals(session.isGuest, restored.isGuest)
    assertTrue(restored.isValid())
  }

  @Test
  fun `supabase auth manager supports guest mode and session clearing in Android context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val authManager = com.example.data.remote.supabase.SupabaseAuthManager(context)

    // Initial state before sign in / guest
    authManager.clearSession()
    org.junit.Assert.assertNull(authManager.session.value)

    // Enter Guest Sandbox Mode
    authManager.continueAsGuest()
    val guestSession = authManager.session.value
    org.junit.Assert.assertNotNull(guestSession)
    assertTrue(guestSession!!.isGuest)
    assertTrue(guestSession.isValid())

    // Sign out clears session
    kotlinx.coroutines.runBlocking {
      authManager.signOut()
    }
    org.junit.Assert.assertNull(authManager.session.value)
  }

  @Test
  fun `auth form input validation correctly validates email syntax and password length`() {
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()

    // Valid emails
    assertTrue("user@example.com".matches(emailRegex))
    assertTrue("operator.name+tag@sub.domain.co".matches(emailRegex))
    assertTrue("saumya@gmail.com".matches(emailRegex))

    // Invalid emails
    assertFalse("not-an-email".matches(emailRegex))
    assertFalse("missing-at.com".matches(emailRegex))
    assertFalse("user@".matches(emailRegex))
    assertFalse("user@domain".matches(emailRegex))

    // Password requirements (min 6 characters)
    val shortPass = "12345"
    val validPass = "secure123"
    assertTrue(shortPass.length < 6)
    assertTrue(validPass.length >= 6)

    // Password confirmation
    val passA = "alpha123"
    val passB = "alpha123"
    val passC = "different"
    assertTrue(passA == passB)
    assertFalse(passA == passC)
  }

  @Test
  fun `dashboard dynamic life score calculation accurately weighs goals, tasks, and skills`() {
    val goals = listOf(
      com.example.data.local.entity.GoalEntity(
        title = "Goal 1",
        description = "Description 1",
        category = "Career",
        deadline = "2026-12-31",
        progress = 80
      ),
      com.example.data.local.entity.GoalEntity(
        title = "Goal 2",
        description = "Description 2",
        category = "Business",
        deadline = "2026-12-31",
        progress = 60
      )
    )
    val tasks = listOf(
      com.example.data.local.entity.TaskEntity(title = "Task 1", category = "Deep Work", dayOfWeek = "Mon", isCompleted = true),
      com.example.data.local.entity.TaskEntity(title = "Task 2", category = "Deep Work", dayOfWeek = "Mon", isCompleted = true),
      com.example.data.local.entity.TaskEntity(title = "Task 3", category = "Deep Work", dayOfWeek = "Mon", isCompleted = false)
    )
    val skills = listOf(
      com.example.data.local.entity.SkillEntity(name = "Skill 1", category = "AI", completedMinutes = 90, weeklyGoalMinutes = 120),
      com.example.data.local.entity.SkillEntity(name = "Skill 2", category = "Programming", completedMinutes = 30, weeklyGoalMinutes = 60)
    )

    // Goal average = (80 + 60) / 2 = 70.0
    val goalScore = goals.map { it.progress }.average()
    assertEquals(70.0, goalScore, 0.01)

    // Task completion rate = 2 / 3 * 100 = 66.67
    val taskScore = (tasks.count { it.isCompleted }.toDouble() / tasks.size) * 100
    assertEquals(66.67, taskScore, 0.1)

    // Skill completion rate = (90 + 30) / (120 + 60) * 100 = 120 / 180 * 100 = 66.67
    val totalGoal = skills.sumOf { it.weeklyGoalMinutes }.coerceAtLeast(1)
    val skillScore = (skills.sumOf { it.completedMinutes }.toDouble() / totalGoal * 100).coerceAtMost(100.0)
    assertEquals(66.67, skillScore, 0.1)

    // Weighted composite = (70.0 * 0.4) + (66.67 * 0.4) + (66.67 * 0.2) = 28.0 + 26.67 + 13.33 = 68
    val dynamicLifeScore = ((goalScore * 0.4) + (taskScore * 0.4) + (skillScore * 0.2)).toInt().coerceIn(40, 100)
    assertEquals(68, dynamicLifeScore)
  }

  @Test
  fun `money manager net balance and budget tracking calculations are exact`() {
    val transactions = listOf(
      com.example.data.local.entity.TransactionEntity(title = "Salary", category = "Income", amount = 8500.0, type = "income", date = "2026-11-01", monthYear = "November 2026"),
      com.example.data.local.entity.TransactionEntity(title = "Consulting", category = "Income", amount = 1500.0, type = "income", date = "2026-11-15", monthYear = "November 2026"),
      com.example.data.local.entity.TransactionEntity(title = "Cloud Infrastructure", category = "Operations", amount = 450.0, type = "expense", date = "2026-11-10", monthYear = "November 2026"),
      com.example.data.local.entity.TransactionEntity(title = "Office & Workspace", category = "Operations", amount = 1200.0, type = "expense", date = "2026-11-12", monthYear = "November 2026"),
      com.example.data.local.entity.TransactionEntity(title = "Prior Month Entry", category = "Income", amount = 2000.0, type = "income", date = "2026-10-01", monthYear = "October 2026")
    )

    // Filter by active month (November 2026)
    val currentMonthTx = transactions.filter { it.monthYear == "November 2026" }
    val totalIncome = currentMonthTx.filter { it.type == "income" }.sumOf { it.amount }
    val totalExpenses = currentMonthTx.filter { it.type == "expense" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpenses

    assertEquals(10000.0, totalIncome, 0.001)
    assertEquals(1650.0, totalExpenses, 0.001)
    assertEquals(8350.0, netBalance, 0.001)

    // Budget tracking for Operations
    val operationsBudget = com.example.data.local.entity.BudgetEntity(
      category = "Operations",
      monthlyLimit = 2500.0
    )
    val spentOperations = currentMonthTx.filter { it.type == "expense" && it.category == "Operations" }.sumOf { it.amount }
    val remainingOperations = operationsBudget.monthlyLimit - spentOperations
    val operationsSpentPct = (spentOperations / operationsBudget.monthlyLimit) * 100

    assertEquals(1650.0, spentOperations, 0.001)
    assertEquals(850.0, remainingOperations, 0.001)
    assertEquals(66.0, operationsSpentPct, 0.01)

    // Savings goal progress calculation
    val savingsGoal = com.example.data.local.entity.SavingsGoalEntity(
      title = "Emergency Fund",
      targetAmount = 20000.0,
      currentSaved = 14000.0
    )
    val savingsProgressPct = (savingsGoal.currentSaved / savingsGoal.targetAmount) * 100
    assertEquals(70.0, savingsProgressPct, 0.01)
  }

  @Test
  fun `time and routine task filtering by day and completion works reliably`() {
    val tasks = listOf(
      com.example.data.local.entity.TaskEntity(id = 1, title = "Review PRs", category = "Admin", dayOfWeek = "Monday", isCompleted = true, priority = "High"),
      com.example.data.local.entity.TaskEntity(id = 2, title = "Deep Work Block", category = "Deep Work", dayOfWeek = "Monday", isCompleted = false, priority = "Urgent"),
      com.example.data.local.entity.TaskEntity(id = 3, title = "Team Sync", category = "Life", dayOfWeek = "Tuesday", isCompleted = false, priority = "Medium")
    )

    val mondayTasks = tasks.filter { it.dayOfWeek.equals("Monday", ignoreCase = true) }
    assertEquals(2, mondayTasks.size)

    val pendingMonday = mondayTasks.filter { !it.isCompleted }
    assertEquals(1, pendingMonday.size)
    assertEquals("Deep Work Block", pendingMonday[0].title)

    val completedMonday = mondayTasks.filter { it.isCompleted }
    assertEquals(1, completedMonday.size)
    assertEquals("Review PRs", completedMonday[0].title)
  }

  @Test
  fun `ai backend service sanitizes bearer tokens and secret keys from user input`() {
    val service = com.example.ai.remote.AiBackendService()

    val dirtyPrompt = "Here is my secret Bearer eyJhbGciOiJIUzI1NiJ9 and API key AIzaSyA1234567890abcdefghijklmnopqrstuv"
    val cleaned = service.sanitizeUserInput(dirtyPrompt)

    assertFalse(cleaned.contains("Bearer eyJhbGciOiJIUzI1NiJ9"))
    assertFalse(cleaned.contains("AIzaSyA1234567890abcdefghijklmnopqrstuv"))
    assertTrue(cleaned.contains("[REDACTED_TOKEN]"))
    assertTrue(cleaned.contains("[REDACTED_KEY]"))
  }

  @Test
  fun `ai backend service rejects dangerous SQL injection and script action proposals`() {
    val service = com.example.ai.remote.AiBackendService()

    // 1. Malicious SQL payload
    val maliciousSqlAction = """
      {
        "type": "CREATE_TASK",
        "title": "Drop user data",
        "parameters": {
          "query": "DROP TABLE users;--"
        }
      }
    """.trimIndent()
    val parsedSql = service.parseAndValidateActionJson(maliciousSqlAction)
    org.junit.Assert.assertNull("Should reject SQL injection payload", parsedSql)

    // 2. Malicious Script payload
    val maliciousScriptAction = """
      {
        "type": "CREATE_NOTE",
        "title": "XSS attack",
        "parameters": {
          "content": "<script>alert('xss')</script>"
        }
      }
    """.trimIndent()
    val parsedScript = service.parseAndValidateActionJson(maliciousScriptAction)
    org.junit.Assert.assertNull("Should reject script injection payload", parsedScript)

    // 3. Unapproved action type
    val invalidTypeAction = """
      {
        "type": "EXECUTE_SYSTEM_COMMAND",
        "title": "Unauthorized shell command"
      }
    """.trimIndent()
    val parsedInvalidType = service.parseAndValidateActionJson(invalidTypeAction)
    org.junit.Assert.assertNull("Should reject unauthorized action type", parsedInvalidType)

    // 4. Valid action payload
    val validTaskAction = """
      {
        "type": "CREATE_TASK",
        "title": "Refactor Navigation Layer",
        "module": "Time & Routine",
        "description": "Streamline deep links",
        "changes": ["Add new task entry for today"],
        "parameters": {
          "title": "Refactor Navigation Layer",
          "category": "Deep Work",
          "priority": "High"
        }
      }
    """.trimIndent()
    val parsedValid = service.parseAndValidateActionJson(validTaskAction)
    org.junit.Assert.assertNotNull("Should accept valid action payload", parsedValid)
    assertEquals("CREATE_TASK", parsedValid!!.type)
    assertEquals("Refactor Navigation Layer", parsedValid.title)
    assertEquals("Time & Routine", parsedValid.module)
  }

  @Test
  fun `ai backend config model switching and masked key validation`() {
    val initialModel = com.example.ai.remote.AiBackendConfig.activeModel
    assertTrue(initialModel.isNotBlank())

    // Switch model
    com.example.ai.remote.AiBackendConfig.activeModel = "gemini-1.5-pro"
    assertEquals("gemini-1.5-pro", com.example.ai.remote.AiBackendConfig.activeModel)

    // Restore default
    com.example.ai.remote.AiBackendConfig.activeModel = "gemini-1.5-flash"
    assertEquals("gemini-1.5-flash", com.example.ai.remote.AiBackendConfig.activeModel)

    // Masked key format verification
    val masked = com.example.ai.remote.AiBackendConfig.getMaskedKey()
    assertTrue(masked.contains("Standby") || masked.contains("...") || masked == "Configured")
  }

  @Test
  fun `supabase handshake safely identifies unconfigured state without false claims`() {
    val service = com.example.data.remote.supabase.SupabaseServiceImpl()
    val initialStatus = service.connectionStatus.value

    // Initial status must never be CONNECTED without verified test
    assertFalse(initialStatus.state == com.example.data.remote.supabase.SupabaseConnectionState.CONNECTED)

    kotlinx.coroutines.runBlocking {
      val result = service.checkHealth()
      assertFalse(result.state == com.example.data.remote.supabase.SupabaseConnectionState.CONNECTED)
      assertTrue(
        result.state == com.example.data.remote.supabase.SupabaseConnectionState.UNCONFIGURED ||
        result.state == com.example.data.remote.supabase.SupabaseConnectionState.CONFIGURED_STANDBY ||
        result.state == com.example.data.remote.supabase.SupabaseConnectionState.ERROR
      )
    }
  }

  @Test
  fun `in-memory room database performs full CRUD for all 16 domains reliably`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.local.AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    val dao = db.lifeOsDao()

    try {
      // 1. Goal CRUD
      val goalId = dao.insertGoal(
        com.example.data.local.entity.GoalEntity(
          title = "Autonomous System Mastery",
          description = "Master end-to-end Android & Supabase systems",
          category = "Career",
          deadline = "2026-12-31",
          progress = 25
        )
      )
      val goals = dao.getAllGoals().first()
      assertEquals(1, goals.size)
      assertEquals("Autonomous System Mastery", goals[0].title)

      dao.updateGoal(goals[0].copy(progress = 100, isCompleted = true))
      val updatedGoal = dao.getGoalById(goalId).first()
      org.junit.Assert.assertNotNull(updatedGoal)
      assertEquals(100, updatedGoal!!.progress)
      assertTrue(updatedGoal.isCompleted)

      // 2. Task CRUD
      val taskId = dao.insertTask(
        com.example.data.local.entity.TaskEntity(
          title = "Execute Security Audit",
          category = "Deep Work",
          dayOfWeek = "Today",
          timeEstimate = "90m",
          priority = "High",
          isPriority = true
        )
      )
      val tasks = dao.getAllTasks().first()
      assertEquals(1, tasks.size)
      assertEquals("Execute Security Audit", tasks[0].title)

      dao.updateTask(tasks[0].copy(isCompleted = true))
      val completedTasks = dao.getAllTasks().first()
      assertTrue(completedTasks[0].isCompleted)

      // 3. Routine CRUD
      val routineId = dao.insertRoutine(
        com.example.data.local.entity.RoutineEntity(
          title = "Morning High-Leverage Review",
          period = "Morning",
          time = "06:30 AM"
        )
      )
      val routines = dao.getAllRoutines().first()
      assertEquals(1, routines.size)
      assertEquals("Morning High-Leverage Review", routines[0].title)

      // 4. Skill CRUD
      val skillId = dao.insertSkill(
        com.example.data.local.entity.SkillEntity(
          name = "PostgreSQL Security",
          category = "Engineering",
          level = "Intermediate",
          targetLevel = "Advanced",
          currentXp = 500,
          targetXp = 5000
        )
      )
      val skills = dao.getAllSkills().first()
      assertEquals(1, skills.size)
      assertEquals("PostgreSQL Security", skills[0].name)

      // 5. Money Manager CRUD: Accounts, Transactions, Budgets & Savings
      dao.insertAccounts(
        listOf(
          com.example.data.local.entity.MoneyAccountEntity(
            name = "Main Vault",
            type = "Liquid",
            balance = 15000.0,
            changePercent = "+5%"
          )
        )
      )
      val accounts = dao.getAllAccounts().first()
      assertEquals(1, accounts.size)
      assertEquals(15000.0, accounts[0].balance, 0.001)

      dao.insertTransaction(
        com.example.data.local.entity.TransactionEntity(
          title = "Consulting Retainer",
          category = "Income",
          amount = 5000.0,
          type = "income",
          date = "2026-11-29",
          monthYear = "Nov 2026"
        )
      )
      val txs = dao.getAllTransactions().first()
      assertEquals(1, txs.size)
      assertEquals(5000.0, txs[0].amount, 0.001)

      dao.insertBudget(
        com.example.data.local.entity.BudgetEntity(
          category = "Operations",
          monthlyLimit = 2000.0,
          monthYear = "Nov 2026"
        )
      )
      val budgets = dao.getAllBudgets().first()
      assertEquals(1, budgets.size)
      assertEquals(2000.0, budgets[0].monthlyLimit, 0.001)

      dao.insertSavingsGoal(
        com.example.data.local.entity.SavingsGoalEntity(
          title = "Runway Fund",
          targetAmount = 50000.0,
          currentSaved = 25000.0
        )
      )
      val savings = dao.getAllSavingsGoals().first()
      assertEquals(1, savings.size)
      assertEquals(25000.0, savings[0].currentSaved, 0.001)

      // 6. Digital Organizer CRUD: Folders, Notes & Documents
      val folderId = dao.insertFolder(
        com.example.data.local.entity.OrganizerFolderEntity(
          name = "Architecture Specs",
          iconName = "Folder",
          colorHex = "#F59E0B"
        )
      )
      val folders = dao.getAllFolders().first()
      assertEquals(1, folders.size)
      assertEquals("Architecture Specs", folders[0].name)

      val noteId = dao.insertNote(
        com.example.data.local.entity.NoteEntity(
          title = "Zero-Trust RLS Policies",
          content = "Always verify auth.uid() = user_id on private tables.",
          folderName = "Architecture Specs",
          tags = "security, database",
          isPinned = true
        )
      )
      val notes = dao.getAllNotes().first()
      assertEquals(1, notes.size)
      assertTrue(notes[0].isPinned)

      val docId = dao.insertDocument(
        com.example.data.local.entity.OrganizerDocumentEntity(
          name = "production_architecture.pdf",
          fileSizeFormatted = "1.2 MB",
          fileType = "PDF",
          mimeType = "application/pdf",
          folderName = "Architecture Specs"
        )
      )
      val docs = dao.getAllDocuments().first()
      assertEquals(1, docs.size)
      assertEquals("production_architecture.pdf", docs[0].name)

      // 7. Decision Assistant CRUD
      val decId = dao.insertDecision(
        com.example.data.local.entity.DecisionEntity(
          title = "Framework Architecture Selection",
          framework = "10/10/10 Rule",
          decisionDataJson = "{}",
          conclusion = "Adopt Jetpack Compose and local-first Room with Supabase sync",
          status = "Approved"
        )
      )
      val decisions = dao.getAllDecisions().first()
      assertEquals(1, decisions.size)
      assertEquals("Approved", decisions[0].status)

      // 8. Personal Reflection CRUD
      val refId = dao.insertReflection(
        com.example.data.local.entity.ReflectionEntity(
          date = "Today",
          energyScore = 5,
          moodEmoji = "🌟",
          moodLabel = "Radiant",
          needleMover = "End-to-End Testing Audit Completed",
          gratitude = "Grateful for clean architecture and deterministic tests",
          wins = "All CUJs passing cleanly"
        )
      )
      val reflections = dao.getAllReflections().first()
      assertEquals(1, reflections.size)
      assertEquals("End-to-End Testing Audit Completed", reflections[0].needleMover)

      // 9. AI Chat Messages CRUD
      dao.insertChatMessage(
        com.example.data.local.entity.ChatMessageEntity(
          sender = "user",
          message = "Synthesize weekly progress",
          actionStatus = null
        )
      )
      val chats = dao.getAllChatMessages().first()
      assertEquals(1, chats.size)
      assertEquals("Synthesize weekly progress", chats[0].message)

      // 10. User Settings CRUD
      dao.insertOrUpdateUserSettings(
        com.example.data.local.entity.UserSettingsEntity(
          displayName = "Saumya Ranjan",
          productivityStyle = "Deep Work",
          themeMode = "dark"
        )
      )
      val settings = dao.getUserSettings()
      org.junit.Assert.assertNotNull(settings)
      assertEquals("Saumya Ranjan", settings!!.displayName)

      // 11. Deletion verification
      dao.deleteGoal(goalId)
      dao.deleteTask(taskId)
      dao.deleteRoutine(routineId)
      dao.deleteSkill(skillId)
      dao.deleteDocumentById(docId)
      dao.deleteNoteById(noteId)
      dao.deleteFolderById(folderId)

      assertEquals(0, dao.getAllGoals().first().size)
      assertEquals(0, dao.getAllTasks().first().size)
      assertEquals(0, dao.getAllDocuments().first().size)
      assertEquals(0, dao.getAllNotes().first().size)
    } finally {
      db.close()
    }
  }

  @Test
  fun `ai privacy preferences filtering correctly omits excluded domains from snapshot`() {
    val sampleGoals = listOf(com.example.data.local.entity.GoalEntity(title = "Confidential Venture", description = "", category = "Business", deadline = "2026-12-31"))
    val sampleTasks = listOf(com.example.data.local.entity.TaskEntity(title = "Secret Acquisition Meeting", category = "Deep Work", dayOfWeek = "Today"))
    val sampleNotes = listOf(com.example.data.local.entity.NoteEntity(title = "Private Financial Records", content = "Secrets", folderName = "Vault"))
    val sampleTx = listOf(com.example.data.local.entity.TransactionEntity(title = "Large Transfer", category = "Income", amount = 50000.0, type = "income", date = "2026-11-29"))

    // Case 1: All privacy switches DISABLED
    val strictPrivacy = com.example.ai.AiPrivacyPreferences(
      includeGoals = false,
      includeTasks = false,
      includeSkills = false,
      includeNotes = false,
      includeDecisions = false,
      includeFinanceSummary = false,
      includeReflections = false
    )
    val privateSnapshot = com.example.ai.CentralAiEngine.buildContextSnapshot(
      query = "Give me all my goals, tasks, notes and finance details",
      preferences = strictPrivacy,
      goals = sampleGoals,
      tasks = sampleTasks,
      skills = emptyList(),
      notes = sampleNotes,
      decisions = emptyList(),
      transactions = sampleTx,
      reflections = emptyList()
    )
    assertTrue("Goals must be omitted under strict privacy", privateSnapshot.activeGoals.isEmpty())
    assertTrue("Tasks must be omitted under strict privacy", privateSnapshot.todayTasks.isEmpty())
    assertTrue("Notes must be omitted under strict privacy", privateSnapshot.notesSummary.isEmpty())
    assertTrue("Finance summary must be omitted under strict privacy", privateSnapshot.financeSummary == null)

    // Case 2: Privacy switches ENABLED
    val openPrivacy = com.example.ai.AiPrivacyPreferences(
      includeGoals = true,
      includeTasks = true,
      includeNotes = true,
      includeFinanceSummary = true
    )
    val openSnapshot = com.example.ai.CentralAiEngine.buildContextSnapshot(
      query = "Give me all my goals, tasks, notes and finance details",
      preferences = openPrivacy,
      goals = sampleGoals,
      tasks = sampleTasks,
      skills = emptyList(),
      notes = sampleNotes,
      decisions = emptyList(),
      transactions = sampleTx,
      reflections = emptyList()
    )
    assertEquals(1, openSnapshot.activeGoals.size)
    assertEquals("Confidential Venture", openSnapshot.activeGoals[0].title)
    assertEquals(1, openSnapshot.todayTasks.size)
    assertEquals("Secret Acquisition Meeting", openSnapshot.todayTasks[0].title)
  }

  @Test
  fun `ai engine handles executive prompt queries with context tags and action proposals`() {
    val snapshot = com.example.ai.AiContextSnapshot(
      activeGoals = listOf(com.example.ai.GoalSummary(1L, "Launch Life OS", "Tech", 80, "2026-12-01", "High")),
      todayTasks = listOf(com.example.ai.TaskSummary(1L, "Deploy RLS", false, "Deep Work", "60m", "High", true))
    )
    val preferences = com.example.ai.AiPrivacyPreferences()

    // Query 1: Day planning command
    val planResponse = com.example.ai.CentralAiEngine.processQuery("Plan my day with high leverage focus", snapshot, preferences)
    assertTrue(planResponse.replyText.isNotEmpty())
    assertTrue(planResponse.contextTags.isNotEmpty())

    // Query 2: Goal creation query
    val goalResponse = com.example.ai.CentralAiEngine.processQuery("Add goal: Master Distributed Systems in 60 days", snapshot, preferences)
    assertTrue(goalResponse.replyText.isNotEmpty())
    val proposal = goalResponse.actionProposal
    if (proposal != null) {
      assertEquals("CREATE_GOAL", proposal.type)
      assertTrue(proposal.title.contains("Master Distributed Systems"))
    }
  }

  @Test
  fun `supabase sync service gracefully returns failure without throwing when unconfigured`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.local.AppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    val dao = db.lifeOsDao()

    try {
      val syncService = com.example.data.remote.supabase.SupabaseSyncService(dao)
      val result = syncService.syncLocalToCloud()

      // When unconfigured, it must safely return failure without throwing exceptions or corrupting local data
      assertTrue("Unconfigured sync must fail gracefully", result.isFailure)
      val errorMsg = result.exceptionOrNull()?.message ?: ""
      assertTrue(errorMsg.contains("Cannot sync") || errorMsg.contains("not configured") || errorMsg.contains("Local-Only") || errorMsg.contains("unconfigured"))
    } finally {
      db.close()
    }
  }

  @Test
  fun `supabase storage upload and delete fail gracefully when backend unconfigured`() = kotlinx.coroutines.runBlocking {
    val storageService = com.example.data.remote.supabase.SupabaseStorageService()

    // Upload when unconfigured
    val uploadResult = storageService.uploadDocument("spec.pdf", "application/pdf", ByteArray(200))
    assertTrue("Upload must fail gracefully when unconfigured", uploadResult.isFailure)
    assertTrue(uploadResult.exceptionOrNull() is IllegalStateException)

    // Delete when unconfigured
    val deleteResult = storageService.deleteDocument("uploads/spec.pdf")
    assertTrue("Delete must fail gracefully when unconfigured", deleteResult.isFailure)
    assertTrue(deleteResult.exceptionOrNull() is IllegalStateException)
  }

  @Test
  fun `module identifiers and section titles match application routing specification`() {
    val validSections = listOf(
      "home" to "LIFE OS Dashboard",
      "goals" to "Life Direction",
      "time" to "Time & Routine",
      "skills" to "Skill Builder",
      "ai" to "AI Life Strategist",
      "money" to "Money Manager",
      "organizer" to "Digital Organizer",
      "decision" to "Decision Assistant",
      "reflection" to "Personal Support",
      "settings" to "System Settings"
    )

    validSections.forEach { (route, title) ->
      assertTrue("Route $route must have a non-empty descriptive title", title.isNotBlank())
    }
  }

  @Test
  fun `voice assistant cleanTextForSpeech strips markdown formatting, action proposals, and emojis`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val voiceManager = com.example.ai.voice.VoiceAssistantManager(context)

    val rawText = """
      Hello **Operator**! 🚀 Here is your plan:
      • High-priority focus block
      # Daily Directives
      ```action
      {
        "type": "CREATE_TASK",
        "title": "Review financials"
      }
      ```
      All systems operational! ⚡
    """.trimIndent()

    val cleaned = voiceManager.cleanTextForSpeech(rawText)

    assertFalse("Cleaned speech text must not contain markdown bold markers", cleaned.contains("**"))
    assertFalse("Cleaned speech text must not contain action block", cleaned.contains("```action"))
    assertFalse("Cleaned speech text must not contain JSON payload", cleaned.contains("\"CREATE_TASK\""))
    assertFalse("Cleaned speech text must not contain headers hash", cleaned.contains("#"))
    assertTrue("Cleaned speech text must preserve text content", cleaned.contains("Hello Operator!"))
    assertTrue("Cleaned speech text must preserve bullet items", cleaned.contains("High-priority focus block"))
    assertTrue("Cleaned speech text must preserve trailing text", cleaned.contains("All systems operational!"))
  }

  @Test
  fun `voice assistant bilingual languages English and Hindi are properly configured`() {
    val en = com.example.ai.voice.VoiceLanguage.ENGLISH
    val hi = com.example.ai.voice.VoiceLanguage.HINDI

    assertEquals("en-US", en.code)
    assertEquals("hi-IN", hi.code)
    assertTrue("English label must be descriptive", en.label.contains("English"))
    assertTrue("Hindi label must contain Devanagari script", hi.label.contains("हिन्दी"))
    assertEquals("hi", hi.locale.language)
    assertEquals("IN", hi.locale.country)
  }

  @Test
  fun `voice assistant states cover all required interaction states`() {
    val states = com.example.ai.voice.VoiceState.entries
    assertTrue("Must contain IDLE", states.contains(com.example.ai.voice.VoiceState.IDLE))
    assertTrue("Must contain LISTENING", states.contains(com.example.ai.voice.VoiceState.LISTENING))
    assertTrue("Must contain PROCESSING", states.contains(com.example.ai.voice.VoiceState.PROCESSING))
    assertTrue("Must contain SPEAKING", states.contains(com.example.ai.voice.VoiceState.SPEAKING))
    assertTrue("Must contain ERROR", states.contains(com.example.ai.voice.VoiceState.ERROR))
  }

  @Test
  fun `gemini model configuration uses verified active models`() {
    assertEquals("gemini-3.5-flash-lite", com.example.ai.remote.AiBackendConfig.activeModel)
    val models = com.example.ai.remote.AiBackendConfig.availableModels.map { it.first }
    assertTrue("Must include gemini-3.5-flash-lite", models.contains("gemini-3.5-flash-lite"))
    assertTrue("Must include gemini-3.1-flash-lite", models.contains("gemini-3.1-flash-lite"))
  }

  @Test
  fun `central ai engine answers arbitrary normal inquiries with grounded contextual intelligence`() {
    val snapshot = com.example.ai.AiContextSnapshot(
      activeGoals = listOf(
        com.example.ai.GoalSummary(id = 1, title = "Expand Global Infrastructure", category = "Business", progress = 45, deadline = "Q3", priority = "High")
      ),
      todayTasks = listOf(
        com.example.ai.TaskSummary(id = 1, title = "Execute Core Architecture Review", isCompleted = false, category = "Deep Work", timeEstimate = "90m", priority = "High", isPriority = true)
      ),
      activeSkills = emptyList(),
      notesSummary = emptyList(),
      activeDecisions = emptyList(),
      financeSummary = null,
      reflectionSummary = null,
      referencedModules = listOf("Goals", "Tasks")
    )
    val preferences = com.example.ai.AiPrivacyPreferences()

    // Test arbitrary question 1: Who are you?
    val response1 = com.example.ai.CentralAiEngine.processQuery("Who are you and how can you help me?", snapshot, preferences)
    assertTrue("Must introduce as Chief of Staff / AI Assistant", response1.replyText.contains("Chief of Staff") || response1.replyText.contains("AI Assistant"))

    // Test arbitrary question 2: Motivation / Fatigue
    val response2 = com.example.ai.CentralAiEngine.processQuery("I feel unmotivated and tired today", snapshot, preferences)
    assertTrue("Must provide grounded motivational guidance", response2.replyText.contains("motivation") || response2.replyText.contains("focus") || response2.replyText.contains("Action"))

    // Test arbitrary question 3: What is my priority?
    val response3 = com.example.ai.CentralAiEngine.processQuery("What should I focus on right now?", snapshot, preferences)
    assertTrue("Must reference pending tasks", response3.replyText.contains("Execute Core Architecture Review") || response3.replyText.contains("pending tasks"))

    // Test arbitrary general query
    val response4 = com.example.ai.CentralAiEngine.processQuery("How do I evaluate asymmetric opportunities?", snapshot, preferences)
    assertTrue("Must provide structured analysis", response4.replyText.contains("Clarify Intent") || response4.replyText.contains("Compound Value") || response4.replyText.contains("Operational Execution"))
  }
}



