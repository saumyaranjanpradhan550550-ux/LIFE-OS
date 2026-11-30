package com.example.ai

import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.DecisionEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.ReflectionEntity
import com.example.data.local.entity.SkillEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Central AI Life Assistant Engine:
 * Connects all LIFE OS modules through a context-aware, privacy-respecting intelligence layer.
 * Implements conversational reasoning, smart context retrieval, and structured action proposals.
 */
object CentralAiEngine {

    /**
     * Builds a selective, lightweight context snapshot honoring user privacy preferences.
     */
    fun buildContextSnapshot(
        query: String,
        preferences: AiPrivacyPreferences,
        goals: List<GoalEntity>,
        tasks: List<TaskEntity>,
        skills: List<SkillEntity>,
        notes: List<NoteEntity>,
        decisions: List<DecisionEntity>,
        transactions: List<TransactionEntity>,
        reflections: List<ReflectionEntity>
    ): AiContextSnapshot {
        val lower = query.lowercase()
        val referencedModules = mutableListOf<String>()

        // 1. Goals Context
        val activeGoals = if (preferences.includeGoals && (lower.contains("goal") || lower.contains("sprint") || lower.contains("ambition") || lower.contains("direction") || lower.contains("plan") || lower.contains("priority") || lower.contains("all"))) {
            referencedModules.add("Goals")
            goals.filter { !it.isCompleted }.take(5).map {
                GoalSummary(it.id, it.title, it.category, it.progress, it.deadline, it.priority)
            }
        } else emptyList()

        // 2. Tasks & Schedule Context
        val todayTasks = if (preferences.includeTasks && (lower.contains("task") || lower.contains("today") || lower.contains("plan") || lower.contains("schedule") || lower.contains("routine") || lower.contains("morning") || lower.contains("priority") || lower.contains("all"))) {
            referencedModules.add("Tasks")
            tasks.take(10).map {
                TaskSummary(it.id, it.title, it.isCompleted, it.category, it.timeEstimate, it.priority, it.isPriority)
            }
        } else emptyList()

        // 3. Skills Context
        val activeSkills = if (preferences.includeSkills && (lower.contains("skill") || lower.contains("learn") || lower.contains("master") || lower.contains("study") || lower.contains("practice") || lower.contains("all"))) {
            referencedModules.add("Skills")
            skills.take(5).map {
                SkillSummary(it.id, it.name, it.level, it.targetLevel, it.weeklyGoalMinutes / 60)
            }
        } else emptyList()

        // 4. Notes & Organizer Context
        val notesSummary = if (preferences.includeNotes && (lower.contains("note") || lower.contains("search") || lower.contains("find") || lower.contains("organizer") || lower.contains("document") || lower.contains("idea") || lower.contains("all"))) {
            referencedModules.add("Notes")
            val matching = notes.filter { n ->
                !n.isArchived && (query.split(" ").any { word -> word.length > 3 && (n.title.contains(word, ignoreCase = true) || n.tags.contains(word, ignoreCase = true)) })
            }
            val list = if (matching.isNotEmpty()) matching else notes.filter { !it.isArchived }.take(5)
            list.map {
                NoteSummary(it.id, it.title, it.folderName, it.tags, it.isPinned)
            }
        } else emptyList()

        // 5. Decisions Context
        val activeDecisions = if (preferences.includeDecisions && (lower.contains("decide") || lower.contains("decision") || lower.contains("compare") || lower.contains("matrix") || lower.contains("10/10/10") || lower.contains("all"))) {
            referencedModules.add("Decisions")
            decisions.take(5).map {
                DecisionSummary(it.id, it.title, it.framework, it.status)
            }
        } else emptyList()

        // 6. Sensitive: Financial Summary (Opt-in only)
        val financeSummary = if (preferences.includeFinanceSummary && (lower.contains("money") || lower.contains("financ") || lower.contains("spent") || lower.contains("expense") || lower.contains("income") || lower.contains("budget") || lower.contains("balance"))) {
            referencedModules.add("Finance")
            val income = transactions.filter { it.type.equals("income", ignoreCase = true) }.sumOf { it.amount }
            val expense = transactions.filter { it.type.equals("expense", ignoreCase = true) }.sumOf { it.amount }
            FinanceSummary(income, expense, income - expense, transactions.size)
        } else null

        // 7. Sensitive: Reflection Summary (Opt-in only)
        val reflectionSummary = if (preferences.includeReflections && (lower.contains("reflect") || lower.contains("journal") || lower.contains("vitality") || lower.contains("energy") || lower.contains("mood") || lower.contains("win"))) {
            referencedModules.add("Reflection")
            val avg = if (reflections.isNotEmpty()) reflections.map { it.energyScore }.average() else 3.0
            val recent = reflections.firstOrNull()
            ReflectionSummary(
                dominantMood = recent?.moodLabel ?: "Good",
                avgVitality = avg,
                recentLesson = recent?.keyLesson ?: "",
                recentGratitude = recent?.gratitude ?: ""
            )
        } else null

        return AiContextSnapshot(
            activeGoals = activeGoals,
            todayTasks = todayTasks,
            activeSkills = activeSkills,
            notesSummary = notesSummary,
            activeDecisions = activeDecisions,
            financeSummary = financeSummary,
            reflectionSummary = reflectionSummary,
            referencedModules = referencedModules
        )
    }

    /**
     * Generates a context-aware, coherent AI response with optional action proposals.
     */
    fun processQuery(
        query: String,
        snapshot: AiContextSnapshot,
        preferences: AiPrivacyPreferences
    ): AiResponse {
        val lower = query.lowercase().trim()

        // Intent 1: Daily Planning & Today's Schedule
        if (lower.contains("plan my day") || lower.contains("schedule today") || lower.contains("today's plan") || lower.contains("what should i do today") || lower.contains("priorities today") || lower.contains("organize my day")) {
            return generateDailyPlanResponse(snapshot)
        }

        // Intent 2: Create a Task
        if (lower.startsWith("add task") || lower.startsWith("create task") || lower.contains("remind me to") || lower.contains("new task")) {
            return generateCreateTaskProposal(query, snapshot)
        }

        // Intent 3: Goal Review or Goal Creation
        if (lower.contains("my goal") || lower.contains("active goal") || lower.contains("review goals") || lower.contains("show goals")) {
            return generateGoalsReviewResponse(snapshot)
        }
        if (lower.startsWith("add goal") || lower.startsWith("create goal") || lower.contains("new goal") || lower.contains("break down goal")) {
            return generateCreateGoalProposal(query)
        }

        // Intent 4: Note Search & Creation
        if (lower.startsWith("search note") || lower.startsWith("find note") || lower.contains("notes about") || lower.contains("show notes")) {
            return generateNoteSearchResponse(query, snapshot, preferences)
        }
        if (lower.startsWith("create note") || lower.startsWith("add note") || lower.startsWith("write note") || lower.contains("save note")) {
            return generateCreateNoteProposal(query)
        }

        // Intent 5: Skill Learning Roadmap
        if (lower.contains("learn") || lower.contains("skill") || lower.contains("mastery") || lower.contains("study plan")) {
            return generateSkillPlanResponse(query, snapshot)
        }

        // Intent 6: Decision Evaluation
        if (lower.contains("decide") || lower.contains("decision") || lower.contains("compare") || lower.contains("10/10/10")) {
            return generateDecisionEvaluationResponse(query, snapshot)
        }

        // Intent 7: Financial Summary
        if (lower.contains("financial") || lower.contains("how much spent") || lower.contains("balance") || lower.contains("budget") || lower.contains("money manager")) {
            return generateFinancialSummaryResponse(snapshot, preferences)
        }

        // Intent 8: Reflection & Personal Support
        if (lower.contains("reflect") || lower.contains("journal") || lower.contains("my energy") || lower.contains("vitality") || lower.contains("wins")) {
            return generateReflectionReviewResponse(snapshot, preferences)
        }

        // Fallback: General Strategic Advisory grounded in real context
        return generateGeneralExecutiveResponse(query, snapshot, preferences)
    }

    // -------------------------------------------------------------
    // INTENT HANDLERS
    // -------------------------------------------------------------

    private fun generateDailyPlanResponse(snapshot: AiContextSnapshot): AiResponse {
        val tasks = snapshot.todayTasks
        val pending = tasks.filter { !it.isCompleted }
        val completed = tasks.filter { it.isCompleted }
        val highPriority = pending.filter { it.isPriority || it.priority.equals("High", ignoreCase = true) }

        val sb = StringBuilder()
        sb.append("Here is your curated executive daily planning blueprint:\n\n")

        if (tasks.isEmpty()) {
            sb.append("📋 **Current State:** No tasks currently scheduled for today in Time & Routine.\n\n")
            sb.append("⚡ **Recommended Focus Flow (3 Priorities Max):**\n")
            sb.append("1. **Morning Prime (08:30 – 10:00 AM):** Deep strategic work on your highest-leverage goal.\n")
            sb.append("2. **Midday Execution (11:00 AM – 12:30 PM):** Core operational deliverables & team alignment.\n")
            sb.append("3. **Afternoon Consolidation (02:00 – 03:00 PM):** Review, inbox clearing, and planning tomorrow.\n\n")
            sb.append("Would you like me to add this protected Deep Work block to your schedule?")

            val payload = JSONObject().apply {
                put("title", "90-Min Morning Deep Work Block")
                put("category", "Deep Work")
                put("dayOfWeek", "Today")
                put("timeEstimate", "90m")
                put("scheduledTime", "08:30 AM")
                put("priority", "High")
                put("isPriority", true)
            }.toString()

            val proposal = AiActionProposal(
                type = "CREATE_TASK",
                title = "Schedule Deep Work Block (08:30 AM, 90m)",
                module = "Time & Routine",
                description = "Reserve an uninterrupted 90-minute morning focus window.",
                changes = listOf(
                    "Task: '90-Min Morning Deep Work Block'",
                    "Time: 08:30 AM (90 mins)",
                    "Priority: High (Priority flag set)"
                ),
                payloadJson = payload
            )

            return AiResponse(
                replyText = sb.toString(),
                actionProposal = proposal,
                contextTags = listOf("Time & Routine: 0 Scheduled")
            )
        }

        sb.append("📊 **Schedule Snapshot:** ${completed.size} completed / ${pending.size} pending tasks.\n\n")

        if (highPriority.isNotEmpty()) {
            sb.append("🎯 **High-Leverage Needle Movers (Tackle First):**\n")
            highPriority.take(3).forEach { t ->
                sb.append("• **${t.title}** (${t.timeEstimate}, ${t.category})\n")
            }
            sb.append("\n")
        }

        sb.append("🗓️ **Realistic Cadence (Avoiding Cognitive Overload):**\n")
        sb.append("• Protect an unbroken 90-minute block for your #1 priority.\n")
        sb.append("• Batch reactive emails and administrative items into late afternoon.\n")
        sb.append("• Ensure at least one restorative 20-minute midday reset.")

        // Propose scheduling next priority
        val nextTask = pending.firstOrNull { !it.isPriority }
        val proposal = if (nextTask != null) {
            val payload = JSONObject().apply {
                put("title", "Complete ${nextTask.title}")
                put("category", nextTask.category)
                put("dayOfWeek", "Today")
                put("timeEstimate", nextTask.timeEstimate)
                put("scheduledTime", "01:30 PM")
                put("priority", "High")
                put("isPriority", true)
            }.toString()

            AiActionProposal(
                type = "CREATE_TASK",
                title = "Elevate '${nextTask.title}' to Priority Block",
                module = "Time & Routine",
                description = "Protect a scheduled afternoon time-block for this task.",
                changes = listOf(
                    "Task: '${nextTask.title}'",
                    "Scheduled: 01:30 PM",
                    "Priority elevated to High"
                ),
                payloadJson = payload
            )
        } else null

        return AiResponse(
            replyText = sb.toString(),
            actionProposal = proposal,
            contextTags = listOf("Time & Routine (${tasks.size} Tasks)")
        )
    }

    private fun generateCreateTaskProposal(query: String, snapshot: AiContextSnapshot): AiResponse {
        val cleaned = query
            .replace("add task", "", ignoreCase = true)
            .replace("create task", "", ignoreCase = true)
            .replace("remind me to", "", ignoreCase = true)
            .replace("new task", "", ignoreCase = true)
            .trim()
            .trimStart(':', '-', ' ')

        val taskTitle = if (cleaned.isNotBlank()) cleaned.replaceFirstChar { it.uppercase() } else "High-Leverage Execution Block"

        val category = when {
            taskTitle.contains("code", true) || taskTitle.contains("arch", true) || taskTitle.contains("spec", true) -> "Deep Work"
            taskTitle.contains("meet", true) || taskTitle.contains("call", true) || taskTitle.contains("client", true) -> "Meetings"
            taskTitle.contains("read", true) || taskTitle.contains("study", true) || taskTitle.contains("learn", true) -> "Learning"
            taskTitle.contains("run", true) || taskTitle.contains("gym", true) || taskTitle.contains("health", true) -> "Health"
            else -> "Strategy"
        }

        val payload = JSONObject().apply {
            put("title", taskTitle)
            put("category", category)
            put("dayOfWeek", "Today")
            put("timeEstimate", "60m")
            put("scheduledTime", "10:00 AM")
            put("priority", "High")
            put("isPriority", true)
        }.toString()

        val proposal = AiActionProposal(
            type = "CREATE_TASK",
            title = "Create Task: '$taskTitle'",
            module = "Time & Routine",
            description = "Add '$taskTitle' to your daily planner.",
            changes = listOf(
                "Title: '$taskTitle'",
                "Category: $category",
                "Duration: 60m",
                "Time: 10:00 AM",
                "Priority: High"
            ),
            payloadJson = payload
        )

        val reply = "I have drafted a task proposal for **'$taskTitle'**. Please confirm below before I add it to your Time & Routine planner."

        return AiResponse(
            replyText = reply,
            actionProposal = proposal,
            contextTags = listOf("Time & Routine")
        )
    }

    private fun generateGoalsReviewResponse(snapshot: AiContextSnapshot): AiResponse {
        val goals = snapshot.activeGoals
        if (goals.isEmpty()) {
            val reply = """
                You currently have no active goals in Life Direction.
                
                🎯 **Recommendation:** Defining 1 to 3 non-negotiable quarterly goals establishes clear executive trajectory. Would you like to create your first goal?
            """.trimIndent()

            val payload = JSONObject().apply {
                put("title", "Establish Core Quarterly Vision")
                put("category", "Career")
                put("deadline", "End of Quarter")
                put("daysRemaining", 45)
                put("priority", "High")
                put("milestones", JSONArray().apply {
                    put("Define clear success criteria")
                    put("Deconstruct into 4 weekly sprints")
                    put("Establish weekly review ritual")
                })
            }.toString()

            val proposal = AiActionProposal(
                type = "CREATE_GOAL",
                title = "Create Goal: 'Establish Core Quarterly Vision'",
                module = "Life Direction",
                description = "Define clear executive direction with milestone tracking.",
                changes = listOf(
                    "Goal: 'Establish Core Quarterly Vision'",
                    "Category: Career",
                    "Deadline: End of Quarter (45 days)",
                    "Milestones: 3 structured phases"
                ),
                payloadJson = payload
            )

            return AiResponse(reply, proposal, listOf("Life Direction: 0 Active Goals"))
        }

        val sb = StringBuilder()
        sb.append("Here is an executive review of your active Life Direction goals:\n\n")
        goals.forEachIndexed { idx, g ->
            sb.append("${idx + 1}. **${g.title}**\n")
            sb.append("   • Category: ${g.category} | Priority: ${g.priority}\n")
            sb.append("   • Progress: ${g.progress}% | Deadline: ${g.deadline}\n\n")
        }
        sb.append("💡 **Strategic Insight:** Your focus is currently balanced across ${goals.map { it.category }.distinct().joinToString(", ")}. Prioritize finishing in-flight milestones before introducing new commitments.")

        return AiResponse(sb.toString(), null, listOf("Life Direction (${goals.size} Active Goals)"))
    }

    private fun generateCreateGoalProposal(query: String): AiResponse {
        val cleaned = query
            .replace("add goal", "", ignoreCase = true)
            .replace("create goal", "", ignoreCase = true)
            .replace("new goal", "", ignoreCase = true)
            .replace("break down goal", "", ignoreCase = true)
            .trim()
            .trimStart(':', '-', ' ')

        val title = if (cleaned.isNotBlank()) cleaned.replaceFirstChar { it.uppercase() } else "Achieve Strategic Milestone"

        val payload = JSONObject().apply {
            put("title", title)
            put("description", "Strategic objective created via Central AI Life Assistant.")
            put("category", "Business")
            put("deadline", "Next Month")
            put("daysRemaining", 30)
            put("priority", "High")
            put("milestones", JSONArray().apply {
                put("Phase 1: Architecture & Specs")
                put("Phase 2: Core Execution Sprint")
                put("Phase 3: Validation & Polish")
                put("Phase 4: Launch & Retrospective")
            })
            put("whyItMatters", "High-leverage achievement advancing personal sovereignty.")
        }.toString()

        val proposal = AiActionProposal(
            type = "CREATE_GOAL",
            title = "Create Goal: '$title'",
            module = "Life Direction",
            description = "Add '$title' with a 4-phase milestone roadmap.",
            changes = listOf(
                "Title: '$title'",
                "Category: Business",
                "Deadline: Next Month (30 days)",
                "Includes 4 structured milestones"
            ),
            payloadJson = payload
        )

        return AiResponse(
            replyText = "I have drafted a structured Life Direction goal for **'$title'** with 4 execution milestones. Review and confirm below to record it in your database.",
            actionProposal = proposal,
            contextTags = listOf("Life Direction")
        )
    }

    private fun generateNoteSearchResponse(query: String, snapshot: AiContextSnapshot, preferences: AiPrivacyPreferences): AiResponse {
        if (!preferences.includeNotes) {
            return AiResponse(
                replyText = "Note context is currently disabled in your AI Privacy Preferences. You can toggle Note Context ON in the top-right privacy settings.",
                actionProposal = null,
                contextTags = listOf("Notes: Disabled by Privacy")
            )
        }

        val notes = snapshot.notesSummary
        if (notes.isEmpty()) {
            return AiResponse(
                replyText = "No matching notes found in your Digital Organizer for query: \"$query\". Would you like me to draft a new note on this subject?",
                actionProposal = null,
                contextTags = listOf("Digital Organizer: 0 Matches")
            )
        }

        val sb = StringBuilder()
        sb.append("Found ${notes.size} note(s) in your Digital Organizer:\n\n")
        notes.forEach { n ->
            val pin = if (n.isPinned) "📌 " else ""
            sb.append("• $pin**${n.title}** (Folder: *${n.folderName}*)\n")
            if (n.tags.isNotBlank()) {
                sb.append("  Tags: ${n.tags}\n")
            }
        }
        sb.append("\nYou can open any of these directly in the Digital Organizer module.")

        return AiResponse(sb.toString(), null, listOf("Digital Organizer (${notes.size} Notes)"))
    }

    private fun generateCreateNoteProposal(query: String): AiResponse {
        val cleaned = query
            .replace("create note", "", ignoreCase = true)
            .replace("add note", "", ignoreCase = true)
            .replace("write note", "", ignoreCase = true)
            .replace("save note", "", ignoreCase = true)
            .trim()
            .trimStart(':', '-', ' ')

        val title = if (cleaned.isNotBlank()) cleaned.replaceFirstChar { it.uppercase() } else "Executive Meeting Brief"

        val payload = JSONObject().apply {
            put("title", title)
            put("content", "Key takeaways and strategic directives recorded via Central AI Assistant on ${System.currentTimeMillis()}.\n\n• Core Decision:\n• Action Items:\n• Follow-ups:")
            put("folderName", "General")
            put("tags", "AI, Strategy, Executive")
        }.toString()

        val proposal = AiActionProposal(
            type = "CREATE_NOTE",
            title = "Create Note: '$title'",
            module = "Digital Organizer",
            description = "Save a new note in Digital Organizer.",
            changes = listOf(
                "Title: '$title'",
                "Folder: General",
                "Tags: AI, Strategy, Executive"
            ),
            payloadJson = payload
        )

        return AiResponse(
            replyText = "I have drafted a new note **'$title'** for your Digital Organizer. Confirm below to store it in your database.",
            actionProposal = proposal,
            contextTags = listOf("Digital Organizer")
        )
    }

    private fun generateSkillPlanResponse(query: String, snapshot: AiContextSnapshot): AiResponse {
        val skills = snapshot.activeSkills
        val sb = StringBuilder()

        if (skills.isNotEmpty()) {
            sb.append("You currently have ${skills.size} active learning track(s):\n")
            skills.forEach { s ->
                sb.append("• **${s.name}** (${s.currentLevel} → ${s.targetLevel}, ${s.hoursPerWeek}h/wk)\n")
            }
            sb.append("\n")
        }

        val subject = query
            .replace("learn", "", ignoreCase = true)
            .replace("skill", "", ignoreCase = true)
            .replace("plan", "", ignoreCase = true)
            .replace("study", "", ignoreCase = true)
            .trim()
            .ifBlank { "System Architecture & Scalability" }
            .replaceFirstChar { it.uppercase() }

        sb.append("📚 **Accelerated 30-Day Mastery Blueprint for '$subject':**\n\n")
        sb.append("1. **Week 1 (Deconstruction):** Learn the core 5 mental models. Zero fluff.\n")
        sb.append("2. **Week 2 (Micro-Projects):** Build 3 targeted prototypes to cement neural patterns.\n")
        sb.append("3. **Week 3 (Feedback & Stress-Testing):** Identify bottlenecks and review against industry gold standards.\n")
        sb.append("4. **Week 4 (Synthesis & Output):** Ship a capstone project or write a clear technical memo.\n\n")
        sb.append("Would you like to formalize this into a new track in your Skill Builder?")

        val payload = JSONObject().apply {
            put("name", subject)
            put("category", "Tech")
            put("currentLevel", "Beginner")
            put("targetLevel", "Advanced")
            put("hoursPerWeek", 6)
        }.toString()

        val proposal = AiActionProposal(
            type = "CREATE_SKILL_PLAN",
            title = "Add Skill Plan: '$subject'",
            module = "Skill Builder",
            description = "Initialize 4-stage roadmap with 6 hours/week deliberate practice.",
            changes = listOf(
                "Skill: '$subject'",
                "Level: Beginner → Advanced",
                "Time: 6h / week deliberate practice"
            ),
            payloadJson = payload
        )

        return AiResponse(sb.toString(), proposal, listOf("Skill Builder"))
    }

    private fun generateDecisionEvaluationResponse(query: String, snapshot: AiContextSnapshot): AiResponse {
        val sb = StringBuilder()
        sb.append("⚖️ **Strategic Decision Analysis (10/10/10 Framework):**\n\n")
        sb.append("When evaluating high-stakes choices, emotional distance clarifies asymmetry:\n\n")
        sb.append("⏱️ **In 10 Minutes:** Emotional relief or anxiety will dominate. This is physiological, not analytical.\n")
        sb.append("🗓️ **In 10 Months:** Friction will have normalized. Did the choice compound leverage or increase maintenance drag?\n")
        sb.append("🌟 **In 10 Years:** Only irreversible commitments leave lasting scars. Bias toward choices that preserve optionality.\n\n")
        sb.append("Would you like me to record an evaluation in your Decision Assistant matrix?")

        val payload = JSONObject().apply {
            put("problem", query.take(80))
            put("title", "Strategic Evaluation: ${query.take(40)}")
            put("framework", "10/10/10 Rule")
            put("status", "Active")
        }.toString()

        val proposal = AiActionProposal(
            type = "CREATE_DECISION",
            title = "Initialize Decision Matrix Evaluation",
            module = "Decision Assistant",
            description = "Create a structured decision evaluation card.",
            changes = listOf(
                "Problem: '${query.take(50)}'",
                "Framework: 10/10/10 Emotional Distance",
                "Status: Active Evaluation"
            ),
            payloadJson = payload
        )

        return AiResponse(sb.toString(), proposal, listOf("Decision Assistant"))
    }

    private fun generateFinancialSummaryResponse(snapshot: AiContextSnapshot, preferences: AiPrivacyPreferences): AiResponse {
        if (!preferences.includeFinanceSummary) {
            return AiResponse(
                replyText = "Financial context is currently **disabled** in your AI Privacy Preferences to protect your personal privacy.\n\nTo allow the Central AI Assistant to review financial totals, enable **Financial Overview Context** in the top-right AI Privacy Settings.",
                actionProposal = null,
                contextTags = listOf("Finance: Protected by Privacy")
            )
        }

        val fin = snapshot.financeSummary
        if (fin == null || fin.transactionCount == 0) {
            return AiResponse(
                replyText = "No transactions have been recorded yet in Money Manager. Add your income and expenses there to see a truthful cash flow analysis.",
                actionProposal = null,
                contextTags = listOf("Money Manager: 0 Transactions")
            )
        }

        val formattedIncome = String.format("$%.2f", fin.totalIncome)
        val formattedExpense = String.format("$%.2f", fin.totalExpenses)
        val formattedBalance = String.format("$%.2f", fin.balance)

        val reply = """
            💳 **Money Manager Summary (Truthful On-Device Data):**
            
            • **Total Income Recorded:** $formattedIncome
            • **Total Expenses Recorded:** $formattedExpense
            • **Net Available Balance:** $formattedBalance across ${fin.transactionCount} transactions.
            
            💡 **Strategic Guidance:** Maintaining a 30% savings and capital buffer protects operational independence during market downturns.
        """.trimIndent()

        return AiResponse(reply, null, listOf("Money Manager (${fin.transactionCount} Records)"))
    }

    private fun generateReflectionReviewResponse(snapshot: AiContextSnapshot, preferences: AiPrivacyPreferences): AiResponse {
        if (!preferences.includeReflections) {
            return AiResponse(
                replyText = "Journal & Reflection context is **disabled** in your AI Privacy Preferences for your personal confidentiality.\n\nTo allow pattern synthesis from your daily reflections, enable **Reflection Highlights** in Privacy Settings.",
                actionProposal = null,
                contextTags = listOf("Reflection: Protected by Privacy")
            )
        }

        val ref = snapshot.reflectionSummary
        if (ref == null) {
            return AiResponse(
                replyText = "No reflections recorded yet in Personal Support & Reflection. Record your first daily entry to begin tracking your energy rhythms.",
                actionProposal = null,
                contextTags = listOf("Reflection: 0 Entries")
            )
        }

        val reply = """
            🧘 **Mindset & Vitality Pulse:**
            
            • **Recent Mood State:** ${ref.dominantMood}
            • **Average Vitality:** ${String.format("%.1f/5", ref.avgVitality)}
            • **Key Retained Lesson:** "${ref.recentLesson}"
            • **Gratitude Focus:** "${ref.recentGratitude}"
            
            🌱 **Encouragement:** Consistency in small daily disciplines compounds into massive character and capability reserves.
        """.trimIndent()

        return AiResponse(reply, null, listOf("Personal Support & Reflection"))
    }

    private fun generateGeneralExecutiveResponse(query: String, snapshot: AiContextSnapshot, preferences: AiPrivacyPreferences): AiResponse {
        val lower = query.lowercase()
        val activeGoals = snapshot.activeGoals
        val todayTasks = snapshot.todayTasks
        val pendingCount = todayTasks.count { !it.isCompleted }

        val reply = when {
            lower.contains("who are you") || lower.contains("what can you do") || lower.contains("help") -> {
                """
                I am your **LIFE OS Central AI Assistant & Chief of Staff**.
                
                I connect with all 9 modules of your operating system:
                • **Life Direction:** Strategic goals, milestones, and high-impact sprints.
                • **Time & Routine:** Daily prioritized schedules, deep work blocks, and task tracking.
                • **Skill Builder:** 30-day deliberate practice roadmaps and progress logs.
                • **Digital Organizer:** Note management, idea vault, and cross-linking.
                • **Money & Decisions:** Cash flow summaries and structured mental model frameworks.
                • **Voice Assistant:** Hands-free speech interaction with bilingual English and Hindi support.
                
                Ask me to plan your day, draft a goal, summarize finances, or dictate any thought!
                """.trimIndent()
            }
            lower.contains("motivat") || lower.contains("tired") || lower.contains("lazy") || lower.contains("focus") -> {
                val focusTask = todayTasks.firstOrNull { !it.isCompleted }
                val taskHint = if (focusTask != null) "\n\n🎯 **Immediate Next Step:** Start with **'${focusTask.title}'** for just 15 minutes of uninterrupted focus." else ""
                """
                Action precedes motivation, not the other way around. 
                
                When energy feels low:
                1. Shrink the unit of work to the smallest possible boundary.
                2. Eliminate ambient distractions and close background loops.
                3. Reward the initiation of deep work, not the completion.
                $taskHint
                """.trimIndent()
            }
            lower.contains("priority") || lower.contains("what should i do") || lower.contains("next") -> {
                if (todayTasks.any { !it.isCompleted }) {
                    val pending = todayTasks.filter { !it.isCompleted }
                    """
                    Looking at your current schedule, you have **${pending.size} pending tasks** today:
                    ${pending.take(3).joinToString("\n") { "• **${it.title}** (${it.priority} priority, ${it.timeEstimate})" }}
                    
                    ⚡ Focus on completing the highest leverage task first before moving to administrative items.
                    """.trimIndent()
                } else {
                    """
                    Your scheduled queue is currently clear! This is prime time for strategic planning, reviewing your active goals, or investing in deliberate skill practice.
                    """.trimIndent()
                }
            }
            else -> {
                val contextLine = if (activeGoals.isNotEmpty() || todayTasks.isNotEmpty()) {
                    "*(Active Context: ${activeGoals.size} active goals, $pendingCount scheduled tasks)*\n\n"
                } else ""
                """
                ${contextLine}Understood: "$query"
                
                Here is your executive analysis:
                • **Clarify Intent:** Identify the primary outcome you want to achieve from this inquiry.
                • **Operational Execution:** Break complex ideas down into distinct, testable micro-actions.
                • **Compound Value:** Focus on actions that create long-term leverage rather than short-term relief.
                
                Would you like me to schedule a task, refine an active goal, or document this in your notes?
                """.trimIndent()
            }
        }

        return AiResponse(reply, null, snapshot.referencedModules.ifEmpty { listOf("LIFE OS Executive") })
    }
}
