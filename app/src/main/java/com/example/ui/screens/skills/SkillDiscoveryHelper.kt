package com.example.ui.screens.skills

import com.example.data.model.PracticeTaskItem
import com.example.data.model.RoadmapStage
import com.example.data.model.SkillActivityItem
import com.example.data.model.SkillProjectItem

data class SuggestedSkillInfo(
    val name: String,
    val category: String,
    val description: String,
    val defaultObjective: String
)

object SkillDiscoveryHelper {
    val suggestedSkills: List<SuggestedSkillInfo> = listOf(
        SuggestedSkillInfo(
            name = "AI & Agentic Systems",
            category = "AI",
            description = "Prompt engineering, function calling, autonomous tool loops, and LLM applications.",
            defaultObjective = "Build and deploy production-grade multi-agent autonomous systems."
        ),
        SuggestedSkillInfo(
            name = "Full-Stack Web Development",
            category = "Web Development",
            description = "Modern TypeScript, reactive UI state, REST/GraphQL APIs, and cloud deployments.",
            defaultObjective = "Ship a high-performance modern web application from database to UI."
        ),
        SuggestedSkillInfo(
            name = "System Programming & Kotlin",
            category = "Programming",
            description = "Object-oriented & functional paradigms, coroutines, algorithms, and modular design.",
            defaultObjective = "Master modern architectural patterns, concurrency, and clean code."
        ),
        SuggestedSkillInfo(
            name = "Graphic & UI/UX Design",
            category = "Graphic Design",
            description = "Typography, layout systems, design hierarchy, Figma prototyping, and design tokens.",
            defaultObjective = "Design elegant, accessible, high-conversion user interfaces."
        ),
        SuggestedSkillInfo(
            name = "Cinematic Video Editing",
            category = "Video Editing",
            description = "Story pacing, color grading, audio mixing, motion graphics, and narrative cuts.",
            defaultObjective = "Edit compelling long-form and short-form storytelling video projects."
        ),
        SuggestedSkillInfo(
            name = "Visual Photography & Lighting",
            category = "Photography",
            description = "Exposure triangle, composition, natural & studio lighting, and RAW post-processing.",
            defaultObjective = "Capture high-impact editorial and lifestyle photography portfolios."
        ),
        SuggestedSkillInfo(
            name = "Executive & Persuasive Writing",
            category = "Writing",
            description = "Clear thinking, persuasive essays, storytelling, copy hooks, and technical clarity.",
            defaultObjective = "Publish high-signal essays and strategic memos that influence decisions."
        ),
        SuggestedSkillInfo(
            name = "Professional English & Rhetoric",
            category = "English",
            description = "Advanced vocabulary, international business presentations, and spoken clarity.",
            defaultObjective = "Communicate with effortless authority in executive global settings."
        ),
        SuggestedSkillInfo(
            name = "Growth Marketing & Distribution",
            category = "Marketing",
            description = "Positioning, viral loops, SEO, content engines, and customer acquisition funnels.",
            defaultObjective = "Execute a full-funnel acquisition campaign and drive organic growth."
        ),
        SuggestedSkillInfo(
            name = "Business Strategy & Financial Modeling",
            category = "Business",
            description = "Unit economics, market moats, pricing strategy, cash-flow models, and P&L.",
            defaultObjective = "Model unit economics and evaluate asymmetric business opportunities."
        ),
        SuggestedSkillInfo(
            name = "Data Analysis & Visualization",
            category = "Data Analysis",
            description = "SQL, Python pandas, exploratory data analysis, metrics dashboards, and stats.",
            defaultObjective = "Transform unstructured datasets into actionable business intelligence."
        ),
        SuggestedSkillInfo(
            name = "2D & Motion Animation",
            category = "Animation",
            description = "12 principles of animation, keyframing, timing, kinetic typography, and physics.",
            defaultObjective = "Produce fluid character and kinetic typography animation reels."
        ),
        SuggestedSkillInfo(
            name = "High-Stakes Communication & Negotiation",
            category = "Communication",
            description = "Active listening, non-verbal presence, conflict resolution, and principled bargaining.",
            defaultObjective = "Lead high-stakes discussions and negotiate win-win agreements."
        ),
        SuggestedSkillInfo(
            name = "Custom Skill",
            category = "Other",
            description = "Define your own sovereign domain and customized learning journey.",
            defaultObjective = "Achieve practical deliberate competence through real-world projects."
        )
    )

    val categories: List<String> = listOf(
        "All",
        "AI",
        "Programming",
        "Web Development",
        "Graphic Design",
        "Video Editing",
        "Writing",
        "Business",
        "Data Analysis",
        "Communication",
        "Other"
    )

    fun generateRealisticRoadmap(
        skillName: String,
        category: String,
        currentLevel: String,
        targetLevel: String,
        objective: String
    ): Triple<List<RoadmapStage>, List<PracticeTaskItem>, List<SkillProjectItem>> {
        val stages = when (category) {
            "AI" -> listOf(
                RoadmapStage(
                    stageNumber = 1,
                    title = "Foundations & Cognitive Frameworks",
                    weekRange = "Weeks 1–2",
                    objective = "Master model architectures, prompt reasoning schemas, and latent space intuition.",
                    topics = listOf("Tokenomics & Attention Mechanisms", "Chain-of-Thought & Self-Consistency", "System Instruction Calibration", "Evaluation Metrics & Latency"),
                    projectSuggestion = "Prompt Benchmarking Harness",
                    isCompleted = currentLevel != "Beginner"
                ),
                RoadmapStage(
                    stageNumber = 2,
                    title = "Agentic Tool-Use & State Loops",
                    weekRange = "Weeks 3–5",
                    objective = "Implement function calling, reflection loops, and schema-constrained JSON outputs.",
                    topics = listOf("Structured Tool Calling", "Error Recovery & Self-Healing Prompts", "RAG & Vector Retrieval Nuances", "Short-term Memory & Context Compaction"),
                    projectSuggestion = "Autonomous Researcher Agent",
                    isCompleted = currentLevel == "Advanced"
                ),
                RoadmapStage(
                    stageNumber = 3,
                    title = "Multi-Agent Orchestration & Deployment",
                    weekRange = "Weeks 6–8",
                    objective = "Orchestrate heterogeneous agents with specialized sub-tasks and human-in-the-loop controls.",
                    topics = listOf("Leader-Worker Topology", "Shared State & Blackboard Architecture", "Guardrails & Safety Simulation", "Production Telemetry & Caching"),
                    projectSuggestion = "End-to-End Enterprise Operations Assistant",
                    isCompleted = false
                ),
                RoadmapStage(
                    stageNumber = 4,
                    title = "Synthesis, Moats & Production Hardening",
                    weekRange = "Weeks 9–12",
                    objective = "Optimize inference cost, benchmark failure modes, and open-source a tangible module.",
                    topics = listOf("Fine-Tuning vs In-Context Learning", "Adversarial Red-Teaming", "Cost Optimization & Edge Quantization", "Public Demo & Technical Write-up"),
                    projectSuggestion = "Production SaaS Micro-Tool",
                    isCompleted = false
                )
            )
            "Programming", "Web Development" -> listOf(
                RoadmapStage(
                    stageNumber = 1,
                    title = "Core Mechanics & Idiomatic Patterns",
                    weekRange = "Weeks 1–2",
                    objective = "Establish clean syntax fluency, type systems, and debugging workflows.",
                    topics = listOf("Type Safety & Null Handling", "Functional Collections & Streams", "State Immutability Principles", "Clean Unit Testing & Tooling"),
                    projectSuggestion = "CLI Automation Utility",
                    isCompleted = currentLevel != "Beginner"
                ),
                RoadmapStage(
                    stageNumber = 2,
                    title = "Architecture & Asynchronous Flow",
                    weekRange = "Weeks 3–5",
                    objective = "Build scalable modular separation of concerns and async event handling.",
                    topics = listOf("Coroutines & Reactive Flow", "Repository Pattern & Data Persistence", "Network Resilience & Interceptors", "State Management & Unidirectional Data Flow"),
                    projectSuggestion = "Offline-First Data Engine",
                    isCompleted = false
                ),
                RoadmapStage(
                    stageNumber = 3,
                    title = "Full-Scale System Integration",
                    weekRange = "Weeks 6–8",
                    objective = "Design resilient APIs, handle edge cases, and ensure top performance.",
                    topics = listOf("Caching & Memory Profiling", "Security Best Practices & Zero-Trust", "Design Tokens & Adaptive UI", "Continuous Integration Pipelines"),
                    projectSuggestion = "Full-Stack Web/Mobile Application",
                    isCompleted = false
                )
            )
            "Writing", "English", "Communication" -> listOf(
                RoadmapStage(
                    stageNumber = 1,
                    title = "Mental Models & Structural Clarity",
                    weekRange = "Weeks 1–2",
                    objective = "Deconstruct arguments into core premises; eliminate fluff and verbal drag.",
                    topics = listOf("The Pyramid Principle", "Active Voice & Cadence", "Hook Architecture & Emotional Stakes", "Audience Empathy Mapping"),
                    projectSuggestion = "3 High-Signal Core Theses",
                    isCompleted = currentLevel != "Beginner"
                ),
                RoadmapStage(
                    stageNumber = 2,
                    title = "Persuasion, Tension & Storytelling",
                    weekRange = "Weeks 3–4",
                    objective = "Craft compelling narratives that hold attention and drive behavioral change.",
                    topics = listOf("Narrative Tension Arcs", "Metaphor & Analogical Reasoning", "Addressing Counter-Arguments", "Rhetorical Questioning"),
                    projectSuggestion = "Strategic Manifest & Proposal",
                    isCompleted = false
                ),
                RoadmapStage(
                    stageNumber = 3,
                    title = "Public Delivery & Real-World Impact",
                    weekRange = "Weeks 5–8",
                    objective = "Deliver polished presentations and publish thought leadership pieces.",
                    topics = listOf("Impromptu Frameworks", "Executive Q&A Defenses", "Body Language & Vocal Poise", "Receiving & Integrating Critical Feedback"),
                    projectSuggestion = "Keynote Speech / Published Article",
                    isCompleted = false
                )
            )
            else -> listOf(
                RoadmapStage(
                    stageNumber = 1,
                    title = "Deconstruct Core Fundamentals",
                    weekRange = "Weeks 1–2",
                    objective = "Identify the 20% key principles that drive 80% of practical competence.",
                    topics = listOf("Domain Terminology & Core Concepts", "Tooling Setup & Sandbox Environment", "Analyzing World-Class Examples", "Baseline Benchmark Drill"),
                    projectSuggestion = "Foundational Practice Sandbox",
                    isCompleted = currentLevel != "Beginner"
                ),
                RoadmapStage(
                    stageNumber = 2,
                    title = "Deliberate Practice Sprints",
                    weekRange = "Weeks 3–5",
                    objective = "Focus deliberately on weak points with immediate feedback loops.",
                    topics = listOf("Targeted Technique Drills", "Error Identification & Correction", "Time-Constrained Execution", "Peer Review & Benchmark Comparison"),
                    projectSuggestion = "Working Prototype / Draft",
                    isCompleted = false
                ),
                RoadmapStage(
                    stageNumber = 3,
                    title = "Real-World Project & Synthesis",
                    weekRange = "Weeks 6–8",
                    objective = "Build a tangible public artifact demonstrating holistic mastery.",
                    topics = listOf("End-to-End Workflow Execution", "Polish, Refine & Edge-case Handling", "Documenting Key Learnings", "Public Release or Client Delivery"),
                    projectSuggestion = "Portfolio Capstone Artifact",
                    isCompleted = false
                )
            )
        }

        val practiceTasks = listOf(
            PracticeTaskItem(1, "Fundamentals drill & concept breakdown", 30, currentLevel != "Beginner", "Focus on 80/20 leverage points."),
            PracticeTaskItem(2, "Deliberate practice with timer (no distractions)", 45, false, "Track stumbling blocks in learning notes."),
            PracticeTaskItem(3, "Reconstruct top practitioner work from scratch", 40, false, "Reverse engineer design decisions."),
            PracticeTaskItem(4, "Build modular micro-component exercise", 60, false, "Ensure clean error boundaries.")
        )

        val projects = listOf(
            SkillProjectItem(
                id = 1,
                title = "Hands-On Capstone: ${skillName.take(30)}",
                description = if (objective.isNotBlank()) objective else "Apply core methodologies into a complete, standalone project.",
                status = "In Progress",
                progress = 25,
                nextStep = "Finalize system architecture and build initial working prototype."
            ),
            SkillProjectItem(
                id = 2,
                title = "Micro-Experiment & Benchmarking",
                description = "Rapid prototype exploring latency, trade-offs, and failure boundaries.",
                status = "Planned",
                progress = 0,
                nextStep = "Document experimental hypothesis and baseline metrics."
            )
        )

        return Triple(stages, practiceTasks, projects)
    }

    fun generateDefaultWeeklyActivities(preferredDays: String = "Mon, Wed, Fri", minutes: Int = 45): List<SkillActivityItem> {
        val days = if (preferredDays.isNotBlank()) {
            preferredDays.split(",").map { it.trim() }.filter { it.isNotBlank() }
        } else {
            listOf("Mon", "Wed", "Fri")
        }

        return days.mapIndexed { index, day ->
            val title = when (index % 3) {
                0 -> "Deep Deliberate Practice Drill"
                1 -> "Project Implementation & Coding"
                else -> "Review, Synthesis & Notes Reflection"
            }
            SkillActivityItem(
                id = index + 1,
                title = title,
                dayOfWeek = day,
                durationMinutes = minutes,
                isCompleted = false,
                notes = "Protect uninterrupted morning block."
            )
        }
    }
}
