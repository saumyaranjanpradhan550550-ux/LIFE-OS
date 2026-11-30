package com.example.ui.screens.decision

import org.json.JSONArray
import org.json.JSONObject

enum class DecisionFrameworkType(val label: String, val description: String) {
    WEIGHTED_MATRIX("Weighted Matrix", "Score options against weighted criteria with algorithmic totals"),
    PROS_CONS("Pros & Cons", "Compare positive and negative vectors with impact scores"),
    OPPORTUNITY_COST("Opportunity Cost", "Uncover forgone upside and secondary resource drag"),
    RISK_BENEFIT("Risk & Benefit", "Map probability vs severity matrix and define mitigations"),
    GOAL_ALIGNMENT("Goal Alignment", "Benchmark alternatives against active LIFE OS goals"),
    WHAT_IF_SCENARIOS("What-If Scenarios", "Stress-test best-case, base-case, and worst-case outcomes"),
    PERSPECTIVE_10_10_10("10/10/10 Rule", "Assess visceral feelings across 10m, 10mo, and 10yr horizons");

    companion object {
        fun fromString(str: String): DecisionFrameworkType {
            return values().find { it.label.equals(str, ignoreCase = true) }
                ?: if (str.contains("10/10/10", ignoreCase = true)) PERSPECTIVE_10_10_10
                else if (str.contains("Pros", ignoreCase = true)) PROS_CONS
                else if (str.contains("Risk", ignoreCase = true)) RISK_BENEFIT
                else if (str.contains("Cost", ignoreCase = true)) OPPORTUNITY_COST
                else if (str.contains("Goal", ignoreCase = true)) GOAL_ALIGNMENT
                else if (str.contains("What", ignoreCase = true)) WHAT_IF_SCENARIOS
                else WEIGHTED_MATRIX
        }
    }
}

data class ScoredPoint(
    val text: String,
    val score: Int = 3 // 1 to 5
)

data class RiskPoint(
    val risk: String,
    val severity: String = "Medium", // "Low", "Medium", "High", "Critical"
    val mitigation: String = ""
)

data class ScenarioTriple(
    val bestCase: String = "",
    val baseCase: String = "",
    val worstCase: String = ""
)

data class DecisionOptionData(
    val id: String,
    val title: String,
    val description: String = "",
    val scores: Map<String, Int> = emptyMap(), // criterionId -> score (1..10)
    val pros: List<ScoredPoint> = emptyList(),
    val cons: List<ScoredPoint> = emptyList(),
    val opportunityCosts: List<String> = emptyList(),
    val risks: List<RiskPoint> = emptyList(),
    val scenario: ScenarioTriple = ScenarioTriple(),
    val isChosen: Boolean = false
)

data class DecisionCriterionData(
    val id: String,
    val name: String,
    val weight: Int = 3, // 1 to 5
    val description: String = ""
)

data class AiAnalysisReport(
    val executiveSummary: String,
    val recommendedOptionTitle: String,
    val alignmentRationale: String,
    val facts: List<String> = emptyList(),
    val assumptions: List<String> = emptyList(),
    val aiSuggestions: List<String> = emptyList(),
    val missingInformation: List<String> = emptyList(),
    val shortTermConsequence: String = "",
    val longTermConsequence: String = "",
    val generatedAt: Long = System.currentTimeMillis()
)

data class DecisionPayload(
    val problem: String,
    val context: String = "",
    val priorities: String = "",
    val deadline: String = "",
    val relatedGoalId: Long? = null,
    val relatedGoalTitle: String = "",
    val chosenOptionTitle: String = "",
    val reflectionNotes: String = "",
    val options: List<DecisionOptionData> = emptyList(),
    val criteria: List<DecisionCriterionData> = emptyList(),
    val aiAnalysis: AiAnalysisReport? = null
) {
    fun calculateScore(optionId: String): Double {
        val opt = options.find { it.id == optionId } ?: return 0.0
        var total = 0.0
        criteria.forEach { crit ->
            val score = opt.scores[crit.id] ?: 5
            total += score * crit.weight
        }
        return total
    }

    fun calculateMaxPossibleScore(): Double {
        if (criteria.isEmpty()) return 100.0
        return criteria.sumOf { 10.0 * it.weight }
    }

    fun calculateScorePercentage(optionId: String): Int {
        val maxScore = calculateMaxPossibleScore()
        if (maxScore <= 0.0) return 0
        val actual = calculateScore(optionId)
        return ((actual / maxScore) * 100).toInt().coerceIn(0, 100)
    }

    fun getRankedOptions(): List<Pair<DecisionOptionData, Int>> {
        return options.map { opt ->
            opt to calculateScorePercentage(opt.id)
        }.sortedByDescending { it.second }
    }

    fun serialize(): String {
        val json = JSONObject()
        json.put("problem", problem)
        json.put("context", context)
        json.put("priorities", priorities)
        json.put("deadline", deadline)
        if (relatedGoalId != null) json.put("relatedGoalId", relatedGoalId)
        json.put("relatedGoalTitle", relatedGoalTitle)
        json.put("chosenOptionTitle", chosenOptionTitle)
        json.put("reflectionNotes", reflectionNotes)

        // Options
        val optArr = JSONArray()
        options.forEach { opt ->
            val optObj = JSONObject()
            optObj.put("id", opt.id)
            optObj.put("title", opt.title)
            optObj.put("description", opt.description)
            optObj.put("isChosen", opt.isChosen)

            // Scores
            val scoresObj = JSONObject()
            opt.scores.forEach { (k, v) -> scoresObj.put(k, v) }
            optObj.put("scores", scoresObj)

            // Pros
            val prosArr = JSONArray()
            opt.pros.forEach {
                val p = JSONObject()
                p.put("text", it.text)
                p.put("score", it.score)
                prosArr.put(p)
            }
            optObj.put("pros", prosArr)

            // Cons
            val consArr = JSONArray()
            opt.cons.forEach {
                val c = JSONObject()
                c.put("text", it.text)
                c.put("score", it.score)
                consArr.put(c)
            }
            optObj.put("cons", consArr)

            // Opportunity Costs
            val oppArr = JSONArray()
            opt.opportunityCosts.forEach { oppArr.put(it) }
            optObj.put("opportunityCosts", oppArr)

            // Risks
            val risksArr = JSONArray()
            opt.risks.forEach {
                val r = JSONObject()
                r.put("risk", it.risk)
                r.put("severity", it.severity)
                r.put("mitigation", it.mitigation)
                risksArr.put(r)
            }
            optObj.put("risks", risksArr)

            // Scenario
            val scnObj = JSONObject()
            scnObj.put("bestCase", opt.scenario.bestCase)
            scnObj.put("baseCase", opt.scenario.baseCase)
            scnObj.put("worstCase", opt.scenario.worstCase)
            optObj.put("scenario", scnObj)

            optArr.put(optObj)
        }
        json.put("options", optArr)

        // Criteria
        val critArr = JSONArray()
        criteria.forEach { c ->
            val cObj = JSONObject()
            cObj.put("id", c.id)
            cObj.put("name", c.name)
            cObj.put("weight", c.weight)
            cObj.put("description", c.description)
            critArr.put(cObj)
        }
        json.put("criteria", critArr)

        // AI Analysis
        aiAnalysis?.let { ai ->
            val aiObj = JSONObject()
            aiObj.put("executiveSummary", ai.executiveSummary)
            aiObj.put("recommendedOptionTitle", ai.recommendedOptionTitle)
            aiObj.put("alignmentRationale", ai.alignmentRationale)
            aiObj.put("facts", JSONArray(ai.facts))
            aiObj.put("assumptions", JSONArray(ai.assumptions))
            aiObj.put("aiSuggestions", JSONArray(ai.aiSuggestions))
            aiObj.put("missingInformation", JSONArray(ai.missingInformation))
            aiObj.put("shortTermConsequence", ai.shortTermConsequence)
            aiObj.put("longTermConsequence", ai.longTermConsequence)
            aiObj.put("generatedAt", ai.generatedAt)
            json.put("aiAnalysis", aiObj)
        }

        return json.toString()
    }

    companion object {
        fun parse(jsonStr: String, fallbackTitle: String = ""): DecisionPayload {
            if (jsonStr.isBlank() || jsonStr == "{}") {
                return createDefaultPayload(fallbackTitle)
            }
            return try {
                val json = JSONObject(jsonStr)
                val problem = json.optString("problem", fallbackTitle)
                val context = json.optString("context", "")
                val priorities = json.optString("priorities", "")
                val deadline = json.optString("deadline", "")
                val relatedGoalId = if (json.has("relatedGoalId")) json.getLong("relatedGoalId") else null
                val relatedGoalTitle = json.optString("relatedGoalTitle", "")
                val chosenOptionTitle = json.optString("chosenOptionTitle", "")
                val reflectionNotes = json.optString("reflectionNotes", "")

                // Options
                val optList = mutableListOf<DecisionOptionData>()
                val optArr = json.optJSONArray("options")
                if (optArr != null) {
                    for (i in 0 until optArr.length()) {
                        val item = optArr.get(i)
                        if (item is JSONObject) {
                            val id = item.optString("id", "opt_${i + 1}")
                            val title = item.optString("title", "Option ${i + 1}")
                            val desc = item.optString("description", "")
                            val isChosen = item.optBoolean("isChosen", false)

                            val scoresMap = mutableMapOf<String, Int>()
                            val scoresObj = item.optJSONObject("scores")
                            scoresObj?.keys()?.forEach { k ->
                                scoresMap[k] = scoresObj.getInt(k)
                            }

                            val pros = mutableListOf<ScoredPoint>()
                            val prosArr = item.optJSONArray("pros")
                            if (prosArr != null) {
                                for (p in 0 until prosArr.length()) {
                                    val pObj = prosArr.optJSONObject(p)
                                    if (pObj != null) {
                                        pros.add(ScoredPoint(pObj.optString("text"), pObj.optInt("score", 3)))
                                    } else {
                                        pros.add(ScoredPoint(prosArr.getString(p), 3))
                                    }
                                }
                            }

                            val cons = mutableListOf<ScoredPoint>()
                            val consArr = item.optJSONArray("cons")
                            if (consArr != null) {
                                for (c in 0 until consArr.length()) {
                                    val cObj = consArr.optJSONObject(c)
                                    if (cObj != null) {
                                        cons.add(ScoredPoint(cObj.optString("text"), cObj.optInt("score", 3)))
                                    } else {
                                        cons.add(ScoredPoint(consArr.getString(c), 3))
                                    }
                                }
                            }

                            val opps = mutableListOf<String>()
                            val oppArr = item.optJSONArray("opportunityCosts")
                            if (oppArr != null) {
                                for (o in 0 until oppArr.length()) opps.add(oppArr.getString(o))
                            }

                            val risks = mutableListOf<RiskPoint>()
                            val risksArr = item.optJSONArray("risks")
                            if (risksArr != null) {
                                for (r in 0 until risksArr.length()) {
                                    val rObj = risksArr.optJSONObject(r)
                                    if (rObj != null) {
                                        risks.add(RiskPoint(rObj.optString("risk"), rObj.optString("severity", "Medium"), rObj.optString("mitigation", "")))
                                    } else {
                                        risks.add(RiskPoint(risksArr.getString(r)))
                                    }
                                }
                            }

                            val scnObj = item.optJSONObject("scenario")
                            val scenario = if (scnObj != null) {
                                ScenarioTriple(
                                    scnObj.optString("bestCase", ""),
                                    scnObj.optString("baseCase", ""),
                                    scnObj.optString("worstCase", "")
                                )
                            } else ScenarioTriple()

                            optList.add(DecisionOptionData(id, title, desc, scoresMap, pros, cons, opps, risks, scenario, isChosen))
                        } else if (item is String) {
                            optList.add(DecisionOptionData("opt_${i + 1}", item))
                        }
                    }
                }

                // Criteria
                val critList = mutableListOf<DecisionCriterionData>()
                val critArr = json.optJSONArray("criteria")
                if (critArr != null) {
                    for (i in 0 until critArr.length()) {
                        val cObj = critArr.optJSONObject(i)
                        if (cObj != null) {
                            val id = cObj.optString("id", "crit_${i + 1}")
                            val name = cObj.optString("name", "Criterion ${i + 1}")
                            val weight = cObj.optInt("weight", 3)
                            val desc = cObj.optString("description", "")
                            critList.add(DecisionCriterionData(id, name, weight, desc))
                        }
                    }
                }

                // AI Analysis
                val aiObj = json.optJSONObject("aiAnalysis")
                val aiAnalysis = if (aiObj != null) {
                    val facts = mutableListOf<String>()
                    val fArr = aiObj.optJSONArray("facts")
                    if (fArr != null) for (i in 0 until fArr.length()) facts.add(fArr.getString(i))

                    val assumptions = mutableListOf<String>()
                    val aArr = aiObj.optJSONArray("assumptions")
                    if (aArr != null) for (i in 0 until aArr.length()) assumptions.add(aArr.getString(i))

                    val suggestions = mutableListOf<String>()
                    val sArr = aiObj.optJSONArray("aiSuggestions")
                    if (sArr != null) for (i in 0 until sArr.length()) suggestions.add(sArr.getString(i))

                    val missing = mutableListOf<String>()
                    val mArr = aiObj.optJSONArray("missingInformation")
                    if (mArr != null) for (i in 0 until mArr.length()) missing.add(mArr.getString(i))

                    AiAnalysisReport(
                        executiveSummary = aiObj.optString("executiveSummary"),
                        recommendedOptionTitle = aiObj.optString("recommendedOptionTitle"),
                        alignmentRationale = aiObj.optString("alignmentRationale"),
                        facts = facts,
                        assumptions = assumptions,
                        aiSuggestions = suggestions,
                        missingInformation = missing,
                        shortTermConsequence = aiObj.optString("shortTermConsequence"),
                        longTermConsequence = aiObj.optString("longTermConsequence"),
                        generatedAt = aiObj.optLong("generatedAt", System.currentTimeMillis())
                    )
                } else null

                if (optList.isEmpty()) {
                    createDefaultPayload(fallbackTitle)
                } else {
                    DecisionPayload(
                        problem = problem,
                        context = context,
                        priorities = priorities,
                        deadline = deadline,
                        relatedGoalId = relatedGoalId,
                        relatedGoalTitle = relatedGoalTitle,
                        chosenOptionTitle = chosenOptionTitle,
                        reflectionNotes = reflectionNotes,
                        options = optList,
                        criteria = if (critList.isEmpty()) defaultCriteria() else critList,
                        aiAnalysis = aiAnalysis
                    )
                }
            } catch (e: Exception) {
                createDefaultPayload(fallbackTitle)
            }
        }

        fun defaultCriteria(): List<DecisionCriterionData> {
            return listOf(
                DecisionCriterionData("crit_1", "Strategic Autonomy", 5, "Degree of control, independence, and flexibility preserved."),
                DecisionCriterionData("crit_2", "Long-term Asymmetric Upside", 5, "Magnitude of potential compounding return over 3-5 years."),
                DecisionCriterionData("crit_3", "Execution Speed & Feasibility", 4, "How rapidly team can execute without operational paralysis."),
                DecisionCriterionData("crit_4", "Capital & Resource Efficiency", 4, "Runway required and financial burn rate impact."),
                DecisionCriterionData("crit_5", "Downside Risk & Reversibility", 3, "Ability to unwind decision if initial assumptions prove invalid.")
            )
        }

        fun createDefaultPayload(title: String): DecisionPayload {
            val crit = defaultCriteria()
            val opt1 = DecisionOptionData(
                id = "opt_1",
                title = "Option A: Asymmetric High-Leverage Approach",
                description = "Focus on direct control, self-reliance, and organic compounding.",
                scores = mapOf("crit_1" to 9, "crit_2" to 9, "crit_3" to 8, "crit_4" to 8, "crit_5" to 7),
                pros = listOf(
                    ScoredPoint("100% equity and creative governance maintained", 5),
                    ScoredPoint("No external dilution or board misalignment", 4),
                    ScoredPoint("High execution agility with low overhead", 4)
                ),
                cons = listOf(
                    ScoredPoint("Slower initial capital injection", -3),
                    ScoredPoint("Requires disciplined organic cash flow management", -3)
                ),
                opportunityCosts = listOf("Forgone aggressive land-grab marketing blitz"),
                risks = listOf(
                    RiskPoint("Slower early scale", "Medium", "Focus on high-ticket enterprise contracts to self-fund growth")
                ),
                scenario = ScenarioTriple(
                    bestCase = "Reach $2M ARR profitably with zero dilution and enterprise dominance.",
                    baseCase = "Steady 40% YoY compounding growth with positive cash flow.",
                    worstCase = "Growth slows; will require opportunistic debt or bridge funding later."
                )
            )

            val opt2 = DecisionOptionData(
                id = "opt_2",
                title = "Option B: External Capital & Accelerated Scale",
                description = "Trade equity for blitzscaling velocity and market dominance.",
                scores = mapOf("crit_1" to 5, "crit_2" to 8, "crit_3" to 6, "crit_4" to 5, "crit_5" to 4),
                pros = listOf(
                    ScoredPoint("Immediate $1.5M capital infusion for aggressive hiring", 5),
                    ScoredPoint("High-profile tier-1 investor network and board mentorship", 4)
                ),
                cons = listOf(
                    ScoredPoint("20% dilution and fiduciary pressure on growth velocity", -5),
                    ScoredPoint("High irreversible commitment to a venture-scale outcome", -4)
                ),
                opportunityCosts = listOf("Loss of private optionality and lifestyle freedom"),
                risks = listOf(
                    RiskPoint("Burn rate acceleration leads to runway cliff", "High", "Enforce strict 18-month hiring freeze triggers")
                ),
                scenario = ScenarioTriple(
                    bestCase = "10x market dominance and unicorn status within 4 years.",
                    baseCase = "Series A milestone reached with 25% dilution.",
                    worstCase = "Fundraising market freezes; high fixed burn rate forces down-round."
                )
            )

            return DecisionPayload(
                problem = if (title.isBlank()) "Strategic Direction & Resource Allocation" else title,
                context = "Evaluating capital strategy and speed-to-market priorities for next phase.",
                priorities = "Long-term independence, operational resilience, and capital efficiency.",
                deadline = "Dec 15, 2026",
                options = listOf(opt1, opt2),
                criteria = crit
            )
        }
    }
}
