package com.example.ui.screens.decision

object DecisionAnalysisEngine {

    fun generateAnalysis(payload: DecisionPayload): AiAnalysisReport {
        val ranked = payload.getRankedOptions()
        val topOption = ranked.firstOrNull()?.first
        val topScorePct = ranked.firstOrNull()?.second ?: 0
        val runnerUpOption = if (ranked.size > 1) ranked[1].first else null
        val runnerUpScorePct = if (ranked.size > 1) ranked[1].second else 0

        val topTitle = topOption?.title ?: "Option A"
        val problemText = payload.problem.ifBlank { "this strategic decision" }

        // Extract Facts from Context
        val facts = mutableListOf<String>()
        if (payload.context.isNotBlank()) {
            facts.add("Operating Context: \"${payload.context}\"")
        }
        if (payload.priorities.isNotBlank()) {
            facts.add("Declared Priorities: \"${payload.priorities}\"")
        }
        if (payload.deadline.isNotBlank()) {
            facts.add("Target Decision Horizon: ${payload.deadline}")
        }
        if (payload.relatedGoalTitle.isNotBlank()) {
            facts.add("Benchmark Goal: Linked to active OKR \"${payload.relatedGoalTitle}\"")
        }
        facts.add("Evaluation Matrix: Formulated across ${payload.criteria.size} weighted criteria and ${payload.options.size} alternative pathways.")

        // Identify Assumptions
        val assumptions = mutableListOf<String>()
        assumptions.add("Assumption: The assigned criteria weights accurately reflect your non-negotiable personal values.")
        assumptions.add("Assumption: Score allocations represent your best current estimation of execution friction and upside.")
        if (topOption != null && topOption.risks.isNotEmpty()) {
            assumptions.add("Assumption: Downside risk mitigation for \"${topOption.title}\" (${topOption.risks.first().mitigation.ifBlank { "planned countermeasures" }}) is achievable.")
        } else {
            assumptions.add("Assumption: External environment remains relatively stable throughout the execution horizon.")
        }

        // Identify Missing Information
        val missingInfo = mutableListOf<String>()
        missingInfo.add("Validation Data: Empirical proof or small-scale pilot feedback before full commitment.")
        missingInfo.add("Downside Floor: Exact irreversible capital, time, or emotional cost if hypothesis fails.")
        if (payload.relatedGoalTitle.isBlank()) {
            missingInfo.add("Long-term North Star: Explicit tie-in to a 1-year or 5-year Life Direction milestone.")
        }
        missingInfo.add("Counterparty Intent: Unvalidated commitments or external dependencies outside your direct locus of control.")

        // Strategic AI Suggestions
        val suggestions = mutableListOf<String>()
        suggestions.add("Execute a 2-Week Micro-Test: Test the core assumption of \"$topTitle\" with an irreversible commitment of <5% of resources.")
        suggestions.add("Perform Pre-Mortem: Imagine it is 12 months from now and \"$topTitle\" failed completely—what blind spots caused that outcome?")
        suggestions.add("Define Decision Triggers: Establish clear numeric metrics (e.g., date, revenue, burnout metric) that will trigger a pivot.")

        // Executive Summary
        val summary = if (runnerUpOption != null) {
            val topCritName = topOption?.scores?.maxByOrNull { it.value }?.let { entry ->
                payload.criteria.find { c -> c.id == entry.key }?.name
            } ?: "strategic criteria"
            "Based on your weighted evaluation matrix, \"$topTitle\" leads with an alignment index of $topScorePct% (vs ${runnerUpOption.title} at $runnerUpScorePct%). The primary driving factor is superior performance in $topCritName."
        } else {
            "Based on your weighted evaluation matrix, \"$topTitle\" demonstrates a strong strategic alignment score of $topScorePct%."
        }

        // Alignment Rationale
        val rationale = buildString {
            append("\"$topTitle\" balances your stated priorities (${payload.priorities.ifBlank { "independence, leverage, and durability" }}) with lower irreversible drag. ")
            if (topOption != null && topOption.pros.isNotEmpty()) {
                append("Key decisive advantage: ${topOption.pros.first().text}. ")
            }
            if (topOption != null && topOption.cons.isNotEmpty()) {
                append("Primary vulnerability to monitor: ${topOption.cons.first().text}. ")
            }
            append("Note: This analysis is an analytical advisory model based on your inputs—never delegate final conviction to an algorithm.")
        }

        // Consequences
        val shortTerm = "In 10 days to 10 weeks: Psychological clarity replaces operational anxiety. Initial friction will center on establishing new daily workflows and communicating the decision to key stakeholders."
        val longTerm = "In 10 months to 3 years: The compounding effects of ${if (topScorePct > 70) "high-leverage alignment" else "iterative execution"} take hold, building durable capability and protecting your strategic autonomy."

        return AiAnalysisReport(
            executiveSummary = summary,
            recommendedOptionTitle = topTitle,
            alignmentRationale = rationale,
            facts = facts,
            assumptions = assumptions,
            aiSuggestions = suggestions,
            missingInformation = missingInfo,
            shortTermConsequence = shortTerm,
            longTermConsequence = longTerm,
            generatedAt = System.currentTimeMillis()
        )
    }
}
