package com.example.data.repository

import com.example.data.local.dao.LifeOsDao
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
import com.example.data.model.PracticeTaskItem
import com.example.data.model.RoadmapStage
import com.example.data.model.SkillActivityItem
import com.example.data.model.SkillProjectItem
import com.example.ui.screens.decision.DecisionAnalysisEngine
import com.example.ui.screens.decision.DecisionCriterionData
import com.example.ui.screens.decision.DecisionOptionData
import com.example.ui.screens.decision.DecisionPayload
import com.example.ui.screens.decision.RiskPoint
import com.example.ui.screens.decision.ScenarioTriple
import com.example.ui.screens.decision.ScoredPoint
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LifeOsRepository(private val dao: LifeOsDao) {

    val goals: Flow<List<GoalEntity>> = dao.getAllGoals()
    val tasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    val routines: Flow<List<RoutineEntity>> = dao.getAllRoutines()
    val skills: Flow<List<SkillEntity>> = dao.getAllSkills()
    val accounts: Flow<List<MoneyAccountEntity>> = dao.getAllAccounts()
    val transactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()
    val budgets: Flow<List<BudgetEntity>> = dao.getAllBudgets()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = dao.getAllSavingsGoals()
    val decisions: Flow<List<DecisionEntity>> = dao.getAllDecisions()
    val reflections: Flow<List<ReflectionEntity>> = dao.getAllReflections()
    val resources: Flow<List<DigitalResourceEntity>> = dao.getAllResources()
    val notes: Flow<List<NoteEntity>> = dao.getAllNotes()
    val folders: Flow<List<OrganizerFolderEntity>> = dao.getAllFolders()
    val documents: Flow<List<OrganizerDocumentEntity>> = dao.getAllDocuments()
    val chatMessages: Flow<List<ChatMessageEntity>> = dao.getAllChatMessages()
    val userSettings: Flow<UserSettingsEntity?> = dao.getUserSettingsFlow()

    suspend fun checkAndSeedInitialData() {
        val count = dao.getGoalsCount()
        if (count == 0) {
            seedDemoData()
        }
        getOrCreateSettings()
    }

    suspend fun seedDemoData() {
        // Clear all first
        dao.clearGoals()
        dao.clearTasks()
        dao.clearRoutines()
        dao.clearSkills()
        dao.clearAccounts()
        dao.clearTransactions()
        dao.clearBudgets()
        dao.clearSavingsGoals()
        dao.clearDecisions()
        dao.clearReflections()
        dao.clearResources()
        dao.clearNotes()
        dao.clearFolders()
        dao.clearDocuments()
        dao.clearChat()

        // 1. Initial Goals
        val goal1Milestones = MilestoneItem.serializeList(
            listOf(
                MilestoneItem(1, "Complete system architecture & API schemas", true),
                MilestoneItem(2, "Build MVP prototype with closed beta testers", true),
                MilestoneItem(3, "Secure first 50 enterprise pilots", false),
                MilestoneItem(4, "Public Product Hunt & Tech launch", false)
            )
        )
        val goal2Milestones = MilestoneItem.serializeList(
            listOf(
                MilestoneItem(1, "Daily 500kcal deficit & 150g protein tracking", true),
                MilestoneItem(2, "Zone 2 cardio 3x per week (45 min)", true),
                MilestoneItem(3, "Body composition DEXA scan check-in", false)
            )
        )
        val goal3Milestones = MilestoneItem.serializeList(
            listOf(
                MilestoneItem(1, "Automate monthly DCA into Index Funds ($2.5k)", true),
                MilestoneItem(2, "Max out Tax-Advantaged Retirement accounts", true),
                MilestoneItem(3, "Establish 6-month High-Yield Emergency Reserve", false)
            )
        )

        dao.insertGoals(
            listOf(
                GoalEntity(
                    id = 1L,
                    title = "Launch Autonomous AI Venture",
                    description = "Deploy multi-agent platform for operational automation and reach $10k MRR.",
                    category = "Business",
                    deadline = "Dec 20, 2026",
                    daysRemaining = 24,
                    priority = "High",
                    progress = 50,
                    milestonesJson = goal1Milestones,
                    whyItMatters = "Build sovereign financial freedom and solve real enterprise workflow bottlenecks with cutting-edge autonomous agents.",
                    notes = "Focus on 80/20 leverage. Early customer validation beats building in a vacuum.",
                    isCompleted = false
                ),
                GoalEntity(
                    id = 2L,
                    title = "Optimal Athletic Conditioning & 14% Body Fat",
                    description = "Consistent hybrid training: 4 strength sessions and 3 aerobic threshold runs.",
                    category = "Lifestyle",
                    deadline = "Jan 30, 2027",
                    daysRemaining = 65,
                    priority = "High",
                    progress = 66,
                    milestonesJson = goal2Milestones,
                    whyItMatters = "High physical vitality directly amplifies executive cognitive stamina, emotional poise, and long-term healthspan.",
                    notes = "Consistent Zone 2 cardio base plus 4 heavy compound strength days.",
                    isCompleted = false
                ),
                GoalEntity(
                    id = 3L,
                    title = "Liquid Capital Expansion ($150K Reserve)",
                    description = "Diversified sovereign asset allocation across equities, treasury bonds and crypto.",
                    category = "Financial",
                    deadline = "Mar 31, 2027",
                    daysRemaining = 125,
                    priority = "Medium",
                    progress = 66,
                    milestonesJson = goal3Milestones,
                    whyItMatters = "An unassailable 6-month cash reserve removes existential fear and provides asymmetric dry powder for market opportunities.",
                    notes = "Automate DCA and ignore short-term market noise.",
                    isCompleted = false
                ),
                GoalEntity(
                    id = 4L,
                    title = "Master Cloud Architecture & Microservices",
                    description = "Master distributed systems, event streaming, and cloud infrastructure deployment.",
                    category = "Education",
                    deadline = "Nov 15, 2026",
                    daysRemaining = 0,
                    priority = "High",
                    progress = 100,
                    milestonesJson = MilestoneItem.serializeList(
                        listOf(
                            MilestoneItem(1, "Deep dive into distributed consensus and Raft", true),
                            MilestoneItem(2, "Architect fault-tolerant microservices demo", true),
                            MilestoneItem(3, "Pass executive technical review and publish paper", true)
                        )
                    ),
                    whyItMatters = "Technical depth is the ultimate moat in software engineering leadership.",
                    notes = "Completed certified architect curriculum and deployed production proof of concept.",
                    isCompleted = true
                )
            )
        )

        // 2. Initial Tasks
        dao.insertTasks(
            listOf(
                TaskEntity(
                    title = "Review Q4 System Architecture & Data Schema",
                    category = "Deep Work",
                    dayOfWeek = "Thu",
                    timeEstimate = "90m",
                    scheduledTime = "09:30 AM",
                    priority = "High",
                    isCompleted = false,
                    isPriority = true
                ),
                TaskEntity(
                    title = "Execute Zone 2 Aerobic Run (6.5 km)",
                    category = "Health",
                    dayOfWeek = "Thu",
                    timeEstimate = "45m",
                    scheduledTime = "12:00 PM",
                    priority = "High",
                    isCompleted = true,
                    isPriority = true
                ),
                TaskEntity(
                    title = "Weekly Rebalance of DCA Portfolios",
                    category = "Finance",
                    dayOfWeek = "Thu",
                    timeEstimate = "20m",
                    scheduledTime = "03:00 PM",
                    priority = "Medium",
                    isCompleted = false,
                    isPriority = false
                ),
                TaskEntity(
                    title = "Skill Drill: Prompt Optimization Benchmarks",
                    category = "Skills",
                    dayOfWeek = "Thu",
                    timeEstimate = "40m",
                    scheduledTime = "05:00 PM",
                    priority = "Medium",
                    isCompleted = false,
                    isPriority = false
                )
            )
        )

        // 3. Initial Routines
        dao.insertRoutines(
            listOf(
                RoutineEntity(title = "Hydrate 500ml + Electrolytes & Sunlight", period = "Morning", time = "06:30 AM", isCompleted = true, orderIndex = 0),
                RoutineEntity(title = "15-Minute Mindful Meditation & Breathing", period = "Morning", time = "06:50 AM", isCompleted = true, orderIndex = 1),
                RoutineEntity(title = "Review Top 3 Priority Objectives in LIFE OS", period = "Morning", time = "07:15 AM", isCompleted = true, orderIndex = 2),
                RoutineEntity(title = "Digital Sunset & Screens Off", period = "Evening", time = "09:30 PM", isCompleted = false, orderIndex = 3),
                RoutineEntity(title = "Daily Retrospective & Gratitude Note", period = "Evening", time = "10:00 PM", isCompleted = false, orderIndex = 4),
                RoutineEntity(title = "Prep Tomorrow's Deep Work Wardrobe & Workspace", period = "Evening", time = "10:15 PM", isCompleted = false, orderIndex = 5)
            )
        )

        // 4. Initial Skills
        val skill1Tasks = PracticeTaskItem.serializeList(
            listOf(
                PracticeTaskItem(1, "Test Chain-of-Thought prompting variations", 30, true),
                PracticeTaskItem(2, "Implement Tool-Use reflection loop", 45, false),
                PracticeTaskItem(3, "Evaluate latency vs accuracy tradeoffs", 30, false)
            )
        )
        val skill2Tasks = PracticeTaskItem.serializeList(
            listOf(
                PracticeTaskItem(1, "Design Event-Driven distributed bus", 60, true),
                PracticeTaskItem(2, "Review CAP theorem consistency patterns", 40, true),
                PracticeTaskItem(3, "Simulate failover and rate limiting", 50, false)
            )
        )
        val skill3Tasks = PracticeTaskItem.serializeList(
            listOf(
                PracticeTaskItem(1, "Daily 20m Box Breathing & Heart Rate Variability", 20, true),
                PracticeTaskItem(2, "Vipassana body scan drill", 25, false)
            )
        )

        val skill1Roadmap = RoadmapStage.serializeList(
            listOf(
                RoadmapStage(1, "Foundations & Cognitive Frameworks", "Weeks 1–2", "Master model architectures and prompt reasoning schemas.", listOf("Tokenomics & Attention Mechanisms", "Chain-of-Thought & Self-Consistency", "System Instruction Calibration"), "Prompt Benchmarking Harness", true),
                RoadmapStage(2, "Agentic Tool-Use & State Loops", "Weeks 3–5", "Implement function calling, reflection loops, and schema-constrained JSON.", listOf("Structured Tool Calling", "Error Recovery & Self-Healing Prompts", "RAG & Vector Retrieval Nuances"), "Autonomous Researcher Agent", true),
                RoadmapStage(3, "Multi-Agent Orchestration & Telemetry", "Weeks 6–8", "Orchestrate heterogeneous agents with specialized sub-tasks.", listOf("Leader-Worker Topology", "Shared State & Blackboard Architecture", "Production Telemetry & Caching"), "Autonomous Enterprise Operations Assistant", false)
            )
        )
        val skill1Projects = SkillProjectItem.serializeList(
            listOf(
                SkillProjectItem(1, "Multi-Agent Code Review Bot", "Automated code quality & security review bot with GitHub integration.", "In Progress", 65, "Implement AST semantic parsing and fix prompt caching latency."),
                SkillProjectItem(2, "Autonomous Market Trend Synthesizer", "Scrapes financial and technology reports and synthesizes 1-page executive briefs.", "Planned", 10, "Define scraping boundaries and structured output schema.")
            )
        )
        val skill1Activities = SkillActivityItem.serializeList(
            listOf(
                SkillActivityItem(1, "Chain-of-Thought Prompt Optimization", "Mon", 45, true, "Benchmarked 5 few-shot patterns."),
                SkillActivityItem(2, "Agent Tool Calling & Reflection Loop", "Wed", 60, true, "Integrated structured JSON validation."),
                SkillActivityItem(3, "Multi-Agent Protocol Testing", "Fri", 45, false, "Build mock worker nodes.")
            )
        )

        val skill2Roadmap = RoadmapStage.serializeList(
            listOf(
                RoadmapStage(1, "Distributed Consensus & Consistency", "Weeks 1–3", "Master Raft, Paxos, and CAP theorem tradeoffs.", listOf("Raft Leader Election & Log Replication", "Eventual vs Strong Consistency", "Vector Clocks & Idempotency"), "Distributed Key-Value Store", true),
                RoadmapStage(2, "Microservice Resiliency Patterns", "Weeks 4–6", "Implement circuit breakers, backpressure, and rate limiting.", listOf("Circuit Breaker & Retry Budgets", "Token Bucket Rate Limiting", "Dead Letter Queues"), "Fault-Tolerant API Gateway", true),
                RoadmapStage(3, "High-Throughput Event Streaming", "Weeks 7–10", "Deploy Kafka/Pulsar streaming pipelines with zero message loss.", listOf("Partitioning Strategies", "Consumer Groups & Rebalancing", "Exactly-Once Semantics"), "Real-time Telemetry Pipeline", false)
            )
        )
        val skill2Projects = SkillProjectItem.serializeList(
            listOf(
                SkillProjectItem(1, "Fault-Tolerant Distributed Cache", "High-performance in-memory cache with Raft consensus and LRU eviction.", "In Progress", 80, "Run chaotic network partition tests and measure failover."),
                SkillProjectItem(2, "Event-Driven Order Processing Engine", "Microservices architecture handling 10k transactions/sec with zero loss.", "Planned", 0, "Draft sequence diagrams and partition key strategy.")
            )
        )
        val skill2Activities = SkillActivityItem.serializeList(
            listOf(
                SkillActivityItem(1, "Raft Protocol Leader Election Drill", "Tue", 60, true, "Implemented heartbeats and term incrementation."),
                SkillActivityItem(2, "Cache Invalidation & Thundering Herd Defense", "Thu", 60, true, "Built probabilistic early expiration."),
                SkillActivityItem(3, "Chaos Engineering Failure Simulation", "Sat", 60, false, "Inject 200ms latency spikes.")
            )
        )

        dao.insertSkills(
            listOf(
                SkillEntity(
                    id = 1L,
                    name = "Agentic AI & Prompt Engineering",
                    category = "AI",
                    level = "Advanced",
                    targetLevel = "Mastery",
                    objective = "Build production-grade autonomous agent loops and multi-agent enterprise architectures.",
                    availableTimePerDay = "45m",
                    preferredDays = "Mon, Wed, Fri",
                    durationOrTargetDate = "8 Weeks",
                    learningPreferences = "Project-based, Real-world prototypes",
                    currentXp = 4850,
                    targetXp = 6000,
                    streakDays = 18,
                    weeklyGoalMinutes = 240,
                    completedMinutes = 195,
                    learningSchedule = "Mon, Wed, Fri • 45m",
                    roadmapJson = skill1Roadmap,
                    practiceTasksJson = skill1Tasks,
                    projectsJson = skill1Projects,
                    weeklyActivitiesJson = skill1Activities,
                    notes = "Core insight: Structured tool-calling with pydantic/kotlinx validation beats conversational prompting by 10x in reliability."
                ),
                SkillEntity(
                    id = 2L,
                    name = "Cloud & Distributed System Design",
                    category = "Programming",
                    level = "Advanced",
                    targetLevel = "Mastery",
                    objective = "Master fault-tolerant microservices, high-throughput streaming, and distributed consensus.",
                    availableTimePerDay = "60m",
                    preferredDays = "Tue, Thu, Sat",
                    durationOrTargetDate = "10 Weeks",
                    learningPreferences = "System architecture whitepapers and code drills",
                    currentXp = 8200,
                    targetXp = 10000,
                    streakDays = 12,
                    weeklyGoalMinutes = 180,
                    completedMinutes = 150,
                    learningSchedule = "Tue, Thu • 60m",
                    roadmapJson = skill2Roadmap,
                    practiceTasksJson = skill2Tasks,
                    projectsJson = skill2Projects,
                    weeklyActivitiesJson = skill2Activities,
                    notes = "Key principle: Embrace failure as normal operational condition. Architect every remote call with timeouts, retries with jitter, and circuit breakers."
                ),
                SkillEntity(
                    id = 3L,
                    name = "High-Stakes Communication & Rhetoric",
                    category = "Communication",
                    level = "Intermediate",
                    targetLevel = "Advanced",
                    objective = "Deliver crisp executive presentations and negotiate high-impact strategic contracts.",
                    availableTimePerDay = "20m",
                    preferredDays = "Daily",
                    durationOrTargetDate = "6 Weeks",
                    learningPreferences = "Impromptu speech drills and voice recordings",
                    currentXp = 2100,
                    targetXp = 3500,
                    streakDays = 27,
                    weeklyGoalMinutes = 140,
                    completedMinutes = 120,
                    learningSchedule = "Daily • 20m",
                    roadmapJson = RoadmapStage.serializeList(
                        listOf(
                            RoadmapStage(1, "The Pyramid Principle & Bottom-Line First", "Weeks 1–2", "Structure every memo and response with conclusion first.", listOf("Executive Summary Formulation", "Eliminating Filler Words", "Cadence and Pauses"), "1-Page Executive Strategy Memo", true),
                            RoadmapStage(2, "Principled Negotiation & Empathy Mapping", "Weeks 3–4", "Separate people from the problem; invent options for mutual gain.", listOf("Labeling Emotions (Voss Technique)", "Calibrated Open-Ended Questions", "BATNA Preparation"), "Simulated Contract Renegotiation", false),
                            RoadmapStage(3, "Keynote Delivery & Crisis Defense", "Weeks 5–6", "Master physical presence, storytelling arcs, and hostile Q&A.", listOf("Narrative Tension Arcs", "Defense Against Leading Questions", "Vocal Resonance"), "10-Minute High-Stakes Pitch", false)
                        )
                    ),
                    practiceTasksJson = skill3Tasks,
                    projectsJson = SkillProjectItem.serializeList(
                        listOf(
                            SkillProjectItem(1, "Executive Advisory Pitch Deck", "Comprehensive pitch for venture board meeting.", "In Progress", 50, "Refine 3 core financial scenario slides.")
                        )
                    ),
                    weeklyActivitiesJson = SkillActivityItem.serializeList(
                        listOf(
                            SkillActivityItem(1, "Daily 10m Impromptu Voice Recording", "Daily", 20, true, "Spoke on asymmetric downside risk.")
                        )
                    ),
                    notes = "Rule: Clarity of thought produces brevity of speech. If you cannot explain it in two sentences, you do not understand it yet."
                )
            )
        )

        // 5. Money Accounts
        dao.insertAccounts(
            listOf(
                MoneyAccountEntity(name = "High-Yield Reserve (4.8% APY)", type = "Savings", balance = 68450.00, changePercent = "+$280.20/mo"),
                MoneyAccountEntity(name = "Global Equity Vanguard Index", type = "Investments", balance = 58900.00, changePercent = "+5.8% YTD"),
                MoneyAccountEntity(name = "Operational Checking Account", type = "Liquid Cash", balance = 9850.00, changePercent = "+$3,200 net"),
                MoneyAccountEntity(name = "Bitcoin & Hardware Cold Vault", type = "Digital Assets", balance = 15300.00, changePercent = "+12.4% 30d")
            )
        )

        // 6. Transactions
        dao.insertTransactions(
            listOf(
                TransactionEntity(title = "Enterprise Retainer & Consulting", category = "Work", amount = 8500.00, type = "income", date = "Nov 26, 2026", notes = "Q4 Milestone delivery retainer", monthYear = "Nov 2026"),
                TransactionEntity(title = "Monthly Automated Vanguard DCA", category = "Savings", amount = 2500.00, type = "expense", date = "Nov 25, 2026", notes = "Automated index fund allocation", monthYear = "Nov 2026"),
                TransactionEntity(title = "Whole Foods Organic Groceries", category = "Food", amount = 145.80, type = "expense", date = "Nov 25, 2026", notes = "Weekly meal prep essentials", monthYear = "Nov 2026"),
                TransactionEntity(title = "Cloud Infrastructure & GPUs", category = "Bills", amount = 349.50, type = "expense", date = "Nov 24, 2026", notes = "Compute clusters and inference servers", monthYear = "Nov 2026"),
                TransactionEntity(title = "Executive Health Biomarker Panel", category = "Health and wellbeing", amount = 420.00, type = "expense", date = "Nov 22, 2026", notes = "Comprehensive bloodwork and DEXA scan", monthYear = "Nov 2026"),
                TransactionEntity(title = "High-Speed Transit & Train Pass", category = "Transportation", amount = 85.00, type = "expense", date = "Nov 20, 2026", notes = "Monthly metropolitan transit", monthYear = "Nov 2026"),
                TransactionEntity(title = "Specialty Coffee Roastery & Lunch", category = "Food", amount = 32.50, type = "expense", date = "Nov 19, 2026", notes = "Partner strategic sync", monthYear = "Nov 2026"),
                TransactionEntity(title = "Distributed Systems Masterclass", category = "Education", amount = 199.00, type = "expense", date = "Nov 15, 2026", notes = "Advanced engineering architecture course", monthYear = "Nov 2026"),
                TransactionEntity(title = "Ergonomic Workspace Accessories", category = "Shopping", amount = 120.00, type = "expense", date = "Nov 12, 2026", notes = "Monitor arm and desk organizer", monthYear = "Nov 2026"),
                TransactionEntity(title = "Concert & Cultural Evening", category = "Entertainment", amount = 75.00, type = "expense", date = "Nov 08, 2026", notes = "Weekend recovery event", monthYear = "Nov 2026")
            )
        )

        // Budgets
        dao.insertBudgets(
            listOf(
                BudgetEntity(category = "Bills", monthlyLimit = 1200.00, monthYear = "Nov 2026", notes = "Utilities, cloud infrastructure, and subscriptions"),
                BudgetEntity(category = "Food", monthlyLimit = 650.00, monthYear = "Nov 2026", notes = "Clean whole food nutrition & social dining"),
                BudgetEntity(category = "Health and wellbeing", monthlyLimit = 500.00, monthYear = "Nov 2026", notes = "Supplements, athletic recovery, and biomarkers"),
                BudgetEntity(category = "Transportation", monthlyLimit = 200.00, monthYear = "Nov 2026", notes = "Transit passes and ride-sharing"),
                BudgetEntity(category = "Education", monthlyLimit = 300.00, monthYear = "Nov 2026", notes = "Books, courses, and engineering papers"),
                BudgetEntity(category = "Shopping", monthlyLimit = 350.00, monthYear = "Nov 2026", notes = "Hardware tools and essentials"),
                BudgetEntity(category = "Entertainment", monthlyLimit = 200.00, monthYear = "Nov 2026", notes = "Concerts, films, and recreational events")
            )
        )

        // Savings Goals
        dao.insertSavingsGoals(
            listOf(
                SavingsGoalEntity(title = "High-Yield 6-Month Emergency Reserve", targetAmount = 50000.00, currentSaved = 38500.00, targetDate = "Dec 31, 2026", category = "Savings", notes = "Unassailable liquid capital cushion"),
                SavingsGoalEntity(title = "Q1 Strategic Venture Dry Powder", targetAmount = 25000.00, currentSaved = 12500.00, targetDate = "Mar 31, 2027", category = "Work", notes = "Asymmetric market investments & seed capital"),
                SavingsGoalEntity(title = "Executive Health & Longevity Retreat", targetAmount = 5000.00, currentSaved = 3800.00, targetDate = "Feb 15, 2027", category = "Health and wellbeing", notes = "Cognitive reboot and recovery sabbatical")
            )
        )

        // 7. Decisions
        val crit = DecisionPayload.defaultCriteria()
        val dec1Payload = DecisionPayload(
            problem = "Seed Round VC Investment vs Bootstrap to Profitability",
            context = "Current cash runway is 8 months. Generating $18K MRR growing 15% MoM with high customer NPS.",
            priorities = "Creative governance, long-term equity value, and operational sustainability.",
            deadline = "Dec 15, 2026",
            relatedGoalTitle = "Build Scalable SaaS MVP",
            options = listOf(
                DecisionOptionData(
                    id = "opt_1",
                    title = "Option A: Self-Fund via High-Ticket Enterprise Contracts",
                    description = "Maintain 100% equity, fund R&D through prepaid enterprise pilot agreements.",
                    scores = mapOf("crit_1" to 10, "crit_2" to 9, "crit_3" to 8, "crit_4" to 9, "crit_5" to 8),
                    pros = listOf(
                        ScoredPoint("Zero equity dilution and complete strategic sovereignty", 5),
                        ScoredPoint("Direct alignment with paying customers rather than investor vanity metrics", 4),
                        ScoredPoint("High resilience against macroeconomic fundraising downturns", 4)
                    ),
                    cons = listOf(
                        ScoredPoint("Slower early marketing budget and conservative hiring cadence", -3),
                        ScoredPoint("Requires founder time dedicated to direct enterprise sales", -3)
                    ),
                    opportunityCosts = listOf("Foregoing immediate multi-city PR blitz"),
                    risks = listOf(
                        RiskPoint("Enterprise contract delays could strain monthly cashflow", "Medium", "Secure 50% upfront deposits on all signed enterprise pilots")
                    ),
                    scenario = ScenarioTriple(
                        bestCase = "Reach $2M ARR with zero dilution and high EBITDA margin.",
                        baseCase = "Steady compounding to $1M ARR within 18 months, maintaining 100% ownership.",
                        worstCase = "Growth levels off at $500K ARR; retain option to raise later at higher valuation."
                    )
                ),
                DecisionOptionData(
                    id = "opt_2",
                    title = "Option B: Accept $1.5M Seed Term Sheet at $8M Post",
                    description = "Take venture funding to accelerate engineering hires and marketing scale.",
                    scores = mapOf("crit_1" to 5, "crit_2" to 8, "crit_3" to 7, "crit_4" to 5, "crit_5" to 4),
                    pros = listOf(
                        ScoredPoint("Instant 24-month runway with ability to hire 3 senior engineers", 5),
                        ScoredPoint("Tier-1 venture brand signaling for recruiting credibility", 4)
                    ),
                    cons = listOf(
                        ScoredPoint("18.75% equity dilution plus quarterly board oversight", -4),
                        ScoredPoint("Unrelenting pressure toward high-burn venture-scale growth", -5)
                    ),
                    opportunityCosts = listOf("Loss of lifestyle autonomy and private dividend distribution optionality"),
                    risks = listOf(
                        RiskPoint("Burn rate acceleration leads to runway cliff if Series A market cools", "High", "Enforce strict 18-month hiring freeze triggers")
                    ),
                    scenario = ScenarioTriple(
                        bestCase = "10x market dominance and unicorn trajectory within 4 years.",
                        baseCase = "Series A milestone achieved with additional 25% dilution.",
                        worstCase = "Down-round liquidation preference if growth slows below 3x YoY."
                    )
                )
            ),
            criteria = crit
        )
        val dec1Report = DecisionAnalysisEngine.generateAnalysis(dec1Payload)
        val dec1Final = dec1Payload.copy(aiAnalysis = dec1Report)

        val dec2Payload = DecisionPayload(
            problem = "Infrastructure Architecture: Serverless Cloud Run vs Kubernetes Cluster",
            context = "Evaluating backend hosting options for LIFE OS microservices and Room sync layer.",
            priorities = "Zero DevOps operational burden, fast developer velocity, and pay-as-you-go pricing.",
            deadline = "Completed",
            chosenOptionTitle = "Option A: Fully-Managed Serverless Cloud Run",
            reflectionNotes = "Audited after 3 months in production: 99.99% uptime achieved with $42/month hosting bill and zero DevOps maintenance interruptions.",
            options = listOf(
                DecisionOptionData(
                    id = "opt_1",
                    title = "Option A: Fully-Managed Serverless Cloud Run",
                    description = "Container-based serverless deployment with automated autoscaling to zero.",
                    scores = mapOf("crit_1" to 9, "crit_2" to 9, "crit_3" to 10, "crit_4" to 9, "crit_5" to 9),
                    pros = listOf(
                        ScoredPoint("Zero infrastructure maintenance or cluster patching overhead", 5),
                        ScoredPoint("Autoscales to zero during off-peak hours saving significant cloud costs", 4)
                    ),
                    cons = listOf(
                        ScoredPoint("Cold start latency (150ms) on initial container spin-up", -2)
                    ),
                    isChosen = true
                ),
                DecisionOptionData(
                    id = "opt_2",
                    title = "Option B: Self-Managed Kubernetes Cluster",
                    description = "Custom k8s cluster for granular networking and compute control.",
                    scores = mapOf("crit_1" to 6, "crit_2" to 7, "crit_3" to 4, "crit_4" to 4, "crit_5" to 4),
                    pros = listOf(
                        ScoredPoint("Complete container orchestration and multi-cloud portability", 4)
                    ),
                    cons = listOf(
                        ScoredPoint("Significant operational tax requiring dedicated DevOps hours weekly", -5),
                        ScoredPoint("Fixed minimum cluster cost of $250+/month regardless of traffic", -4)
                    )
                )
            ),
            criteria = crit
        )
        val dec2Report = DecisionAnalysisEngine.generateAnalysis(dec2Payload)
        val dec2Final = dec2Payload.copy(aiAnalysis = dec2Report)

        val dec3Payload = DecisionPayload(
            problem = "Strategic Advisory Offer from High-Growth FinTech Startup",
            context = "Offered 0.5% equity vesting over 2 years in exchange for 2 hours/month advisory calls.",
            priorities = "Preserve deep work focus; avoid context-switching cognitive debt.",
            deadline = "Dec 20, 2026",
            options = listOf(
                DecisionOptionData(
                    id = "opt_1",
                    title = "Option A: Negotiate Asynchronous Advisory Protocol",
                    description = "Cap commitment to monthly Loom video review and async Slack voice memos.",
                    scores = mapOf("crit_1" to 8, "crit_2" to 8, "crit_3" to 9, "crit_4" to 8, "crit_5" to 8),
                    pros = listOf(
                        ScoredPoint("Zero calendar fragmentation or mandatory scheduled meetings", 5),
                        ScoredPoint("High-leverage equity upside with zero operational distraction", 4)
                    ),
                    cons = listOf(
                        ScoredPoint("Founder may prefer face-to-face synchronous meetings", -2)
                    )
                ),
                DecisionOptionData(
                    id = "opt_2",
                    title = "Option B: Decline Graciously to Protect Focus",
                    description = "Politely pass to maintain 100% undivided bandwidth on core LIFE OS objectives.",
                    scores = mapOf("crit_1" to 10, "crit_2" to 7, "crit_3" to 10, "crit_4" to 10, "crit_5" to 10),
                    pros = listOf(
                        ScoredPoint("Maximum cognitive focus and absolute calendar sovereignty", 5)
                    ),
                    cons = listOf(
                        ScoredPoint("Forfeiting potential 6-figure equity upside upon successful exit", -3)
                    )
                )
            ),
            criteria = crit
        )
        val dec3Report = DecisionAnalysisEngine.generateAnalysis(dec3Payload)
        val dec3Final = dec3Payload.copy(aiAnalysis = dec3Report)

        dao.insertDecisions(
            listOf(
                DecisionEntity(
                    title = dec1Payload.problem,
                    framework = "Weighted Matrix",
                    decisionDataJson = dec1Final.serialize(),
                    conclusion = "Option A leads with 92% alignment; high sovereignty and lower irreversible drag.",
                    status = "Active"
                ),
                DecisionEntity(
                    title = dec2Payload.problem,
                    framework = "Opportunity Cost",
                    decisionDataJson = dec2Final.serialize(),
                    conclusion = "Decided: Serverless Cloud Run. Minimizes initial DevOps overhead.",
                    status = "Decided"
                ),
                DecisionEntity(
                    title = dec3Payload.problem,
                    framework = "10/10/10 Rule",
                    decisionDataJson = dec3Final.serialize(),
                    conclusion = "Negotiate asynchronous advisory capacity to eliminate calendar fragmentation.",
                    status = "Active"
                )
            )
        )

        // 8. Reflections
        dao.insertReflections(
            listOf(
                ReflectionEntity(
                    date = "Today",
                    energyScore = 5,
                    moodEmoji = "🌟",
                    moodLabel = "Radiant",
                    moodNote = "Deep creative flow throughout the morning; felt in command of priorities.",
                    needleMover = "Streamlined core architecture and finalized system telemetry.",
                    energyDrainGain = "Deep uninterrupted 2-hour morning block was energizing; afternoon notifications drained momentum.",
                    keyLesson = "Protect the morning block with zero notifications.",
                    freeformJournal = "Woke up early with absolute mental clarity. Focused entirely on the highest-leverage sprint item before opening email. The feeling of steady accomplishment sets an undeniable baseline for the rest of the day.",
                    whatWentWell = "Shipped the core architectural design ahead of schedule and led a crisp, high-alignment team standup.",
                    whatLearned = "Batching communications into two 20-minute windows preserves cognitive depth.",
                    gratitude = "Grateful for supportive peers, clean physical health, and the privilege of solving challenging problems.",
                    improveTomorrow = "Take a full 30-minute disconnect lunch away from screens to recharge mid-day.",
                    wins = "Finished core deliverable, hit 8,500 steps before 4 PM, maintained disciplined nutrition.",
                    tags = "Focus, Productivity, Health",
                    aiInsight = "High energy correlates strongly with your protected 2-hour morning deep work. Consider institutionalizing 'No-Meeting Mornings' to sustain this weekly peak state."
                ),
                ReflectionEntity(
                    date = "Yesterday",
                    energyScore = 4,
                    moodEmoji = "🧘",
                    moodLabel = "Calm",
                    moodNote = "Grounded and reflective after an intense afternoon workout.",
                    needleMover = "Conducted 3 high-impact client discovery interviews.",
                    energyDrainGain = "Good cardio workout cleared mental fatigue; late evening screen time delayed sleep.",
                    keyLesson = "Clarity of intent precedes velocity of execution.",
                    freeformJournal = "A balanced day. The client conversations revealed subtle insights into what users truly value. Left the meetings energized rather than drained because I listened 80% of the time.",
                    whatWentWell = "Listened deeply during user interviews without rushing to solutions.",
                    whatLearned = "People don't want more features; they want less cognitive friction in their daily routines.",
                    gratitude = "Grateful for thoughtful feedback and an invigorating outdoor run at sunset.",
                    improveTomorrow = "Shut down digital devices 45 minutes before bedtime.",
                    wins = "3 high-signal client interviews completed, completed 5k Zone 2 run, closed out all pending inbox items.",
                    tags = "Listening, Strategy, Fitness",
                    aiInsight = "Your reflective mindset during listening sessions yielded high signal. Maintaining a low-stress evening transition will optimize overnight recovery."
                ),
                ReflectionEntity(
                    date = "Nov 25",
                    energyScore = 4,
                    moodEmoji = "😊",
                    moodLabel = "Good",
                    moodNote = "Steady progress across all learning objectives.",
                    needleMover = "Mastered Kotlin coroutine channel architecture.",
                    energyDrainGain = "Structured study session gave a great mental boost.",
                    keyLesson = "Complex systems become simple when deconstructed into first principles.",
                    freeformJournal = "Dedication to deliberate practice always pays compound interest. Spent 90 minutes exploring reactive state streams.",
                    whatWentWell = "Built a working prototype on the first run without runtime exceptions.",
                    whatLearned = "Single source of truth prevents 90% of state synchronization bugs.",
                    gratitude = "Grateful for access to open knowledge, clean coffee, and peaceful working space.",
                    improveTomorrow = "Review notes before sleeping to reinforce retention.",
                    wins = "Read 2 technical papers, completed study session, drank 3L of water.",
                    tags = "Learning, Coding, Discipline",
                    aiInsight = "Consistent deliberate practice sessions are building strong cognitive reserves. Great habit consistency."
                )
            )
        )

        // 9. Digital Resources
        dao.insertResources(
            listOf(
                DigitalResourceEntity(title = "High-Leverage Executive Operating Manual", category = "Documents", urlOrNote = "Core principles: 80/20 leverage, irreversible vs reversible decisions, asymmetric bets.", tags = "Philosophy, Systems", isPinned = true),
                DigitalResourceEntity(title = "System Design & Distributed Data Patterns", category = "Reading", urlOrNote = "Database sharding, cache invalidation, idempotent operations.", tags = "Tech, Architecture", isPinned = true),
                DigitalResourceEntity(title = "Optimal Prompt Chains & Reasoning Frameworks", category = "Prompts", urlOrNote = "Few-shot cot, self-consistency evaluation schemas.", tags = "AI, Prompting", isPinned = false),
                DigitalResourceEntity(title = "Biomarkers & Sleep Optimization Protocol", category = "Documents", urlOrNote = "Huberman-inspired light timing, cold exposure, magnesium bisglycinate timing.", tags = "Health, Protocol", isPinned = false)
            )
        )

        // 10. Initial Chat Message
        dao.insertChatMessage(
            ChatMessageEntity(
                sender = "assistant",
                message = "Welcome to LIFE OS. I am your Executive AI Strategist.\n\nI can help you audit your life direction, deconstruct ambitious goals into actionable sprints, optimize your daily routines, or resolve high-stakes decisions.\n\nTry tapping one of the suggested prompts below or ask me anything.",
                timestamp = System.currentTimeMillis()
            )
        )

        // 11. Organizer Folders
        dao.insertFolders(
            listOf(
                OrganizerFolderEntity(name = "Work & Strategy", iconName = "Work", colorHex = "#F59E0B"),
                OrganizerFolderEntity(name = "Ideas & Innovation", iconName = "Lightbulb", colorHex = "#A78BFA"),
                OrganizerFolderEntity(name = "Executive Protocols", iconName = "MenuBook", colorHex = "#38BDF8"),
                OrganizerFolderEntity(name = "Personal & Health", iconName = "Favorite", colorHex = "#34D399"),
                OrganizerFolderEntity(name = "Archive", iconName = "Archive", colorHex = "#94A3B8")
            )
        )

        // 12. Notes
        val now = System.currentTimeMillis()
        val oneHourAgo = now - 3600000L
        val twoDaysAgo = now - 172800000L
        val threeDaysAgo = now - 259200000L
        dao.insertNotes(
            listOf(
                NoteEntity(
                    title = "LIFE OS: High-Leverage Strategic Directives 2026",
                    content = "# Executive Operating Directives\n## 1. Asymmetric Bets & Focus\n- Direct 80% of mental capital toward top 2 high-impact initiatives.\n- Say 'no' by default to low-leverage requests and vanity metric tasks.\n\n## 2. Weekly Review Protocol\n1. **Direction**: Check alignment with quarterly milestones.\n2. **Velocity**: Review completed deliverables vs planned sprints.\n3. **Recovery**: Deep sleep metrics, HRV calibration, and energy logs.\n\n## 3. High-Fidelity Execution\n> \"Focus is not about doing things right; it is deciding what is truly worth doing.\"",
                    folderName = "Work & Strategy",
                    tags = "strategy, executive, focus, life-os",
                    isPinned = true,
                    isFavorite = true,
                    isArchived = false,
                    colorHex = "#2E1065",
                    createdAt = threeDaysAgo,
                    updatedAt = now
                ),
                NoteEntity(
                    title = "Mental Models & Decision-Making Playbook",
                    content = "# Core Mental Models\n- **Inversion**: Instead of asking how to succeed, ask how to guarantee failure—then systematically avoid those failure modes.\n- **First Principles**: Boil problems down to their fundamental truths and reason upward from there.\n- **Second-Order Thinking**: Ask \"And then what?\" to predict delayed ripple effects.\n- **Regret Minimization Framework**: In 10 years, will I regret trying this and failing, or never attempting it at all?",
                    folderName = "Ideas & Innovation",
                    tags = "mental-models, decisions, philosophy",
                    isPinned = true,
                    isFavorite = false,
                    isArchived = false,
                    colorHex = "#1E2230",
                    createdAt = twoDaysAgo,
                    updatedAt = oneHourAgo
                ),
                NoteEntity(
                    title = "Morning Deep Work & Cognitive State Routine",
                    content = "# Morning Cognitive Protocol\n- **06:30**: Hydration (500ml water + electrolytes) + 10 mins outdoor sunlight exposure.\n- **07:00**: 90-minute uninterrupted deep work block on highest priority creative task.\n- **Phone Policy**: Airplane mode until first deep work sprint is completed.\n- **Caffeine Timing**: Delay 90 minutes post-waking to optimize natural cortisol clearance.",
                    folderName = "Personal & Health",
                    tags = "habits, routine, focus, health",
                    isPinned = false,
                    isFavorite = true,
                    isArchived = false,
                    colorHex = "#064E3B",
                    createdAt = twoDaysAgo,
                    updatedAt = twoDaysAgo
                ),
                NoteEntity(
                    title = "System Architecture & Offline-First State Design",
                    content = "# Clean Architecture Insights\n- Single Source of Truth via Room local database.\n- Unidirectional Data Flow with Kotlin StateFlow & Jetpack Compose.\n- Zero-latency local optimistic updates with resilient room transactions.",
                    folderName = "Work & Strategy",
                    tags = "engineering, architecture, kotlin",
                    isPinned = false,
                    isFavorite = false,
                    isArchived = false,
                    colorHex = "#1E2230",
                    createdAt = threeDaysAgo,
                    updatedAt = threeDaysAgo
                ),
                NoteEntity(
                    title = "Book Notes: High Output Management (Andy Grove)",
                    content = "# Key Takeaways\n- A manager's output = the output of their organization + the output of the neighboring organizations under their influence.\n- Leverage is the measure of the output generated by any specific managerial activity.\n- Meetings are the medium of a manager's work—run them with a strict agenda.",
                    folderName = "Executive Protocols",
                    tags = "reading, leadership, management",
                    isPinned = false,
                    isFavorite = false,
                    isArchived = false,
                    colorHex = "#1E2230",
                    createdAt = threeDaysAgo,
                    updatedAt = threeDaysAgo
                ),
                NoteEntity(
                    title = "Q2 2026 Strategy Brainstorm (Completed)",
                    content = "Archived draft notes for previous quarter sprint deliverables.\nAll action items transitioned into active goals.",
                    folderName = "Archive",
                    tags = "archive, review, 2026",
                    isPinned = false,
                    isFavorite = false,
                    isArchived = true,
                    colorHex = "#1E2230",
                    createdAt = threeDaysAgo,
                    updatedAt = threeDaysAgo
                )
            )
        )

        // 13. Organizer Documents
        dao.insertDocuments(
            listOf(
                OrganizerDocumentEntity(
                    name = "Annual_Strategic_Roadmap_2026.pdf",
                    filePath = "",
                    fileSizeFormatted = "1.2 MB",
                    fileType = "PDF",
                    mimeType = "application/pdf",
                    folderName = "Work & Strategy",
                    tags = "roadmap, executive, q4",
                    notes = "Executive quarterly goals and high-leverage milestones roadmap.",
                    uploadTimestamp = now - 86400000L,
                    isStoredLocally = true
                ),
                OrganizerDocumentEntity(
                    name = "Investment_Portfolio_Allocation.xlsx",
                    filePath = "",
                    fileSizeFormatted = "340 KB",
                    fileType = "Spreadsheet",
                    mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    folderName = "Personal & Health",
                    tags = "finance, allocation, assets",
                    notes = "Target asset distribution breakdown and monthly rebalancing sheet.",
                    uploadTimestamp = now - 172800000L,
                    isStoredLocally = true
                ),
                OrganizerDocumentEntity(
                    name = "Architecture_System_Diagram.png",
                    filePath = "",
                    fileSizeFormatted = "820 KB",
                    fileType = "Image",
                    mimeType = "image/png",
                    folderName = "Work & Strategy",
                    tags = "tech, architecture, diagram",
                    notes = "High-level diagram of clean architecture and local Room persistence.",
                    uploadTimestamp = now - 259200000L,
                    isStoredLocally = true
                )
            )
        )
    }

    // Goal actions
    suspend fun addGoal(goal: GoalEntity) = dao.insertGoal(goal)
    suspend fun updateGoal(goal: GoalEntity) = dao.updateGoal(goal)
    suspend fun deleteGoal(id: Long) = dao.deleteGoal(id)

    // Task actions
    suspend fun addTask(task: TaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun setTaskCompleted(id: Long, completed: Boolean) = dao.setTaskCompleted(id, completed)
    suspend fun deleteTask(id: Long) = dao.deleteTask(id)

    // Routine actions
    suspend fun addRoutine(routine: RoutineEntity) = dao.insertRoutine(routine)
    suspend fun updateRoutine(routine: RoutineEntity) = dao.updateRoutine(routine)
    suspend fun deleteRoutine(id: Long) = dao.deleteRoutine(id)
    suspend fun setRoutineCompleted(id: Long, completed: Boolean) = dao.setRoutineCompleted(id, completed)

    // Skill actions
    suspend fun addSkill(skill: SkillEntity) = dao.insertSkill(skill)
    suspend fun updateSkill(skill: SkillEntity) = dao.updateSkill(skill)
    suspend fun deleteSkill(id: Long) = dao.deleteSkill(id)

    // Transaction actions
    suspend fun addTransaction(transaction: TransactionEntity) = dao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: TransactionEntity) = dao.updateTransaction(transaction)
    suspend fun deleteTransaction(id: Long) = dao.deleteTransaction(id)

    // Budget actions
    suspend fun addBudget(budget: BudgetEntity) = dao.insertBudget(budget)
    suspend fun updateBudget(budget: BudgetEntity) = dao.updateBudget(budget)
    suspend fun deleteBudget(id: Long) = dao.deleteBudget(id)

    // Savings Goal actions
    suspend fun addSavingsGoal(goal: SavingsGoalEntity) = dao.insertSavingsGoal(goal)
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) = dao.updateSavingsGoal(goal)
    suspend fun deleteSavingsGoal(id: Long) = dao.deleteSavingsGoal(id)

    // Decision actions
    suspend fun addDecision(decision: DecisionEntity): Long = dao.insertDecision(decision)
    suspend fun updateDecision(decision: DecisionEntity) = dao.updateDecision(decision)
    suspend fun deleteDecision(id: Long) = dao.deleteDecisionById(id)

    // Reflection actions
    suspend fun addReflection(reflection: ReflectionEntity) = dao.insertReflection(reflection)
    suspend fun updateReflection(reflection: ReflectionEntity) = dao.updateReflection(reflection)
    suspend fun deleteReflection(id: Long) = dao.deleteReflectionById(id)
    suspend fun getReflectionById(id: Long): ReflectionEntity? = dao.getReflectionById(id)

    // Resource actions
    suspend fun addResource(resource: DigitalResourceEntity) = dao.insertResource(resource)

    // Chat actions
    suspend fun sendChatMessage(userText: String): ChatMessageEntity {
        // Save user message
        val userMsg = ChatMessageEntity(
            sender = "user",
            message = userText,
            timestamp = System.currentTimeMillis()
        )
        dao.insertChatMessage(userMsg)

        // Generate intelligent AI life strategist response
        val aiReply = generateAiLifeResponse(userText)
        val assistantMsg = ChatMessageEntity(
            sender = "assistant",
            message = aiReply.text,
            timestamp = System.currentTimeMillis() + 100,
            actionType = aiReply.actionType,
            actionPayload = aiReply.actionPayload
        )
        dao.insertChatMessage(assistantMsg)
        return assistantMsg
    }

    suspend fun clearChat() = dao.clearChat()
    suspend fun saveChatMessage(message: ChatMessageEntity): Long = dao.insertChatMessage(message)
    suspend fun updateChatMessage(message: ChatMessageEntity) = dao.updateChatMessage(message)
    suspend fun deleteChatMessage(id: Long) = dao.deleteChatMessageById(id)

    private data class AiReplyResult(
        val text: String,
        val actionType: String? = null,
        val actionPayload: String? = null
    )

    private fun generateAiLifeResponse(input: String): AiReplyResult {
        val lower = input.lowercase()
        return when {
            lower.contains("goal") || lower.contains("sprint") || lower.contains("break down") -> {
                val reply = """
                    Here is a strategic 4-Week Sprint Blueprint tailored for high execution velocity:
                    
                    🎯 **Sprint 1 (Week 1): Foundation & Architecture**
                    • Define non-negotiable success metrics and boundary constraints.
                    • Build high-fidelity wireframes or system specs.
                    
                    ⚡ **Sprint 2 (Week 2): Core Implementation**
                    • Execute the 20% core mechanics producing 80% of the impact.
                    • Complete first working internal prototype.
                    
                    🔍 **Sprint 3 (Week 3): Validation & Refinement**
                    • Conduct 5 user or peer feedback sessions.
                    • Eliminate bottlenecks and optimize latency/performance.
                    
                    🚀 **Sprint 4 (Week 4): Launch & Consolidation**
                    • Public release or operational rollout.
                    • Document key takeaways in your LIFE OS Retrospective.
                """.trimIndent()
                AiReplyResult(reply, "GOAL_PROPOSAL", "Execute 4-Week Strategic Sprint")
            }
            lower.contains("routine") || lower.contains("morning") || lower.contains("focus") -> {
                val reply = """
                    Based on behavioral science and circadian biology, here is an optimized High-Leverage Routine:
                    
                    ☀️ **Phase 1: Physiological Activation (0-30 min)**
                    • 500ml hydration + electrolytes immediately upon waking.
                    • 10-15 minutes of outdoor light exposure to anchor cortisol.
                    
                    🧘 **Phase 2: Cognitive Priming (30-60 min)**
                    • 15m mindfulness/breathing to reduce default mode network chatter.
                    • Open LIFE OS to audit your 3 Highest Leverage Tasks of the day.
                    
                    🔥 **Phase 3: The Unbroken Block (60-150 min)**
                    • 90-minute deep work bout with zero notifications, email, or context-switching.
                """.trimIndent()
                AiReplyResult(reply, "TASK_PROPOSAL", "90-Min Deep Work Morning Bout")
            }
            lower.contains("learning") || lower.contains("skill") || lower.contains("plan") || lower.contains("30-day") -> {
                val reply = """
                    Here is an accelerated 30-Day Mastery Framework:
                    
                    📚 **Days 1–7: Conceptual Deconstruction**
                    • Identify the top 5 core principles of the domain.
                    • Set up dedicated practice sandbox and baseline benchmarks.
                    
                    🛠️ **Days 8–20: Deliberate Practice Sprints**
                    • 45 minutes daily focused on weak points rather than comfortable repetitions.
                    • Build real micro-projects to anchor neurological pathways.
                    
                    🏆 **Days 21–30: Synthesis & Real-World Output**
                    • Publish an article, deliver a prototype, or teach the concept to validate mastery.
                    • Track daily XP in the LIFE OS Skill Builder.
                """.trimIndent()
                AiReplyResult(reply, "SKILL_PROPOSAL", "Accelerated 30-Day Skill Accelerator")
            }
            lower.contains("decide") || lower.contains("decision") || lower.contains("10/10/10") -> {
                val reply = """
                    Let's analyze this using Suzy Welch's **10/10/10 Emotional Distance Framework**:
                    
                    ⏱️ **In 10 Minutes:**
                    Immediate relief, anxiety, or emotional adrenaline will dominate. Recognize this as biological reaction, not strategic insight.
                    
                    🗓️ **In 10 Months:**
                    The initial friction will have completely dissolved. Will you regret playing it safe, or will you be grateful for the discipline?
                    
                    🌟 **In 10 Years:**
                    Only compounding choices matter. Does this option build transferable capital, character, and freedom?
                    
                    💡 **Strategic Recommendation:**
                    Bias toward reversible actions that open asymmetric upside. Would you like me to record this decision in your Decision Matrix?
                """.trimIndent()
                AiReplyResult(reply, "DECISION_PROPOSAL", "Record 10/10/10 Strategic Evaluation")
            }
            else -> {
                val reply = """
                    Analyzing your query through the LIFE OS framework...
                    
                    Key Strategic Takeaways:
                    1. **Focus on high-leverage leverage points**: Eliminate low-impact operational drag.
                    2. **Protect non-negotiable blocks**: Guard your energy before managing your time.
                    3. **Iterate rapidly**: Action produces information that planning cannot generate.
                    
                    Would you like to turn this into an active Goal, a Task for today, or add it to your Knowledge Vault?
                """.trimIndent()
                AiReplyResult(reply)
            }
        }
    }

    // Digital Organizer: Note Actions
    suspend fun addNote(note: NoteEntity): Long = dao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)
    suspend fun deleteNote(id: Long) = dao.deleteNoteById(id)
    suspend fun setNotePinned(id: Long, isPinned: Boolean) = dao.setNotePinned(id, isPinned)
    suspend fun setNoteFavorite(id: Long, isFavorite: Boolean) = dao.setNoteFavorite(id, isFavorite)
    suspend fun setNoteArchived(id: Long, isArchived: Boolean) = dao.setNoteArchived(id, isArchived)

    // Digital Organizer: Folder Actions
    suspend fun addFolder(folder: OrganizerFolderEntity): Long = dao.insertFolder(folder)
    suspend fun updateFolder(folder: OrganizerFolderEntity) = dao.updateFolder(folder)
    suspend fun deleteFolder(id: Long) = dao.deleteFolderById(id)

    // Digital Organizer: Document Actions
    suspend fun addDocument(doc: OrganizerDocumentEntity): Long = dao.insertDocument(doc)
    suspend fun updateDocument(doc: OrganizerDocumentEntity) = dao.updateDocument(doc)
    suspend fun deleteDocument(id: Long) = dao.deleteDocumentById(id)

    // User Settings & Personalization
    suspend fun getOrCreateSettings(): UserSettingsEntity {
        val current = dao.getUserSettings()
        if (current != null) return current
        val initial = UserSettingsEntity()
        dao.insertOrUpdateUserSettings(initial)
        return initial
    }

    suspend fun updateSettings(settings: UserSettingsEntity) {
        dao.insertOrUpdateUserSettings(settings.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun clearLocalCacheAndPreserveSettings() {
        dao.clearGoals()
        dao.clearTasks()
        dao.clearRoutines()
        dao.clearSkills()
        dao.clearAccounts()
        dao.clearTransactions()
        dao.clearBudgets()
        dao.clearSavingsGoals()
        dao.clearDecisions()
        dao.clearReflections()
        dao.clearResources()
        dao.clearNotes()
        dao.clearFolders()
        dao.clearDocuments()
        dao.clearChat()
        // Re-seed minimal baseline demo so the app stays functional
        seedDemoData()
    }
}
