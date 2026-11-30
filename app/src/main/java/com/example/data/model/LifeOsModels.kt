package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class MilestoneItem(
    val id: Int,
    val title: String,
    val completed: Boolean
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("title", title)
            put("completed", completed)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): MilestoneItem {
            return MilestoneItem(
                id = json.optInt("id", 0),
                title = json.optString("title", ""),
                completed = json.optBoolean("completed", false)
            )
        }

        fun parseList(jsonStr: String): List<MilestoneItem> {
            if (jsonStr.isBlank()) return emptyList()
            return try {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<MilestoneItem>()
                for (i in 0 until array.length()) {
                    list.add(fromJson(array.getJSONObject(i)))
                }
                list
            } catch (e: Exception) {
                emptyList()
            }
        }

        fun serializeList(list: List<MilestoneItem>): String {
            val array = JSONArray()
            list.forEach { array.put(it.toJson()) }
            return array.toString()
        }
    }
}

data class PracticeTaskItem(
    val id: Int,
    val title: String,
    val durationMinutes: Int,
    val completed: Boolean,
    val notes: String = ""
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("title", title)
            put("durationMinutes", durationMinutes)
            put("completed", completed)
            put("notes", notes)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): PracticeTaskItem {
            return PracticeTaskItem(
                id = json.optInt("id", 0),
                title = json.optString("title", ""),
                durationMinutes = json.optInt("durationMinutes", 30),
                completed = json.optBoolean("completed", false),
                notes = json.optString("notes", "")
            )
        }

        fun parseList(jsonStr: String): List<PracticeTaskItem> {
            if (jsonStr.isBlank()) return emptyList()
            return try {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<PracticeTaskItem>()
                for (i in 0 until array.length()) {
                    list.add(fromJson(array.getJSONObject(i)))
                }
                list
            } catch (e: Exception) {
                emptyList()
            }
        }

        fun serializeList(list: List<PracticeTaskItem>): String {
            val array = JSONArray()
            list.forEach { array.put(it.toJson()) }
            return array.toString()
        }
    }
}

data class RoadmapStage(
    val stageNumber: Int,
    val title: String,
    val weekRange: String, // "Weeks 1–2"
    val objective: String,
    val topics: List<String>,
    val projectSuggestion: String = "",
    val isCompleted: Boolean = false
) {
    fun toJson(): JSONObject {
        val topicsArray = JSONArray()
        topics.forEach { topicsArray.put(it) }
        return JSONObject().apply {
            put("stageNumber", stageNumber)
            put("title", title)
            put("weekRange", weekRange)
            put("objective", objective)
            put("topics", topicsArray)
            put("projectSuggestion", projectSuggestion)
            put("isCompleted", isCompleted)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): RoadmapStage {
            val topicsList = mutableListOf<String>()
            val arr = json.optJSONArray("topics")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    topicsList.add(arr.optString(i, ""))
                }
            }
            return RoadmapStage(
                stageNumber = json.optInt("stageNumber", 1),
                title = json.optString("title", ""),
                weekRange = json.optString("weekRange", ""),
                objective = json.optString("objective", ""),
                topics = topicsList,
                projectSuggestion = json.optString("projectSuggestion", ""),
                isCompleted = json.optBoolean("isCompleted", false)
            )
        }

        fun parseList(jsonStr: String): List<RoadmapStage> {
            if (jsonStr.isBlank()) return emptyList()
            return try {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<RoadmapStage>()
                for (i in 0 until array.length()) {
                    list.add(fromJson(array.getJSONObject(i)))
                }
                list
            } catch (e: Exception) {
                emptyList()
            }
        }

        fun serializeList(list: List<RoadmapStage>): String {
            val array = JSONArray()
            list.forEach { array.put(it.toJson()) }
            return array.toString()
        }
    }
}

data class SkillProjectItem(
    val id: Int,
    val title: String,
    val description: String,
    val status: String, // "Planned", "In Progress", "Completed"
    val progress: Int, // 0-100
    val nextStep: String
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("title", title)
            put("description", description)
            put("status", status)
            put("progress", progress)
            put("nextStep", nextStep)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): SkillProjectItem {
            return SkillProjectItem(
                id = json.optInt("id", 0),
                title = json.optString("title", ""),
                description = json.optString("description", ""),
                status = json.optString("status", "In Progress"),
                progress = json.optInt("progress", 0),
                nextStep = json.optString("nextStep", "")
            )
        }

        fun parseList(jsonStr: String): List<SkillProjectItem> {
            if (jsonStr.isBlank()) return emptyList()
            return try {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<SkillProjectItem>()
                for (i in 0 until array.length()) {
                    list.add(fromJson(array.getJSONObject(i)))
                }
                list
            } catch (e: Exception) {
                emptyList()
            }
        }

        fun serializeList(list: List<SkillProjectItem>): String {
            val array = JSONArray()
            list.forEach { array.put(it.toJson()) }
            return array.toString()
        }
    }
}

data class SkillActivityItem(
    val id: Int,
    val title: String,
    val dayOfWeek: String, // "Mon", "Wed", "Fri"
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val notes: String = ""
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("title", title)
            put("dayOfWeek", dayOfWeek)
            put("durationMinutes", durationMinutes)
            put("isCompleted", isCompleted)
            put("notes", notes)
        }
    }

    companion object {
        fun fromJson(json: JSONObject): SkillActivityItem {
            return SkillActivityItem(
                id = json.optInt("id", 0),
                title = json.optString("title", ""),
                dayOfWeek = json.optString("dayOfWeek", "Mon"),
                durationMinutes = json.optInt("durationMinutes", 45),
                isCompleted = json.optBoolean("isCompleted", false),
                notes = json.optString("notes", "")
            )
        }

        fun parseList(jsonStr: String): List<SkillActivityItem> {
            if (jsonStr.isBlank()) return emptyList()
            return try {
                val array = JSONArray(jsonStr)
                val list = mutableListOf<SkillActivityItem>()
                for (i in 0 until array.length()) {
                    list.add(fromJson(array.getJSONObject(i)))
                }
                list
            } catch (e: Exception) {
                emptyList()
            }
        }

        fun serializeList(list: List<SkillActivityItem>): String {
            val array = JSONArray()
            list.forEach { array.put(it.toJson()) }
            return array.toString()
        }
    }
}


data class BudgetItem(
    val category: String,
    val spent: Double,
    val budget: Double,
    val iconName: String
)

enum class LifeModule(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconTag: String,
    val statusBadge: String
) {
    LIFE_DIRECTION("goals", "Life Direction", "Vision, OKRs & Goal Milestones", "flag", "3 Active"),
    MONEY_MANAGER("money", "Money Manager", "Net Worth, Accounts & Budgets", "wallet", "$142.5K"),
    SKILL_BUILDER("skills", "Skill Builder", "Mastery Roadmaps & Practice XP", "sparkles", "14d Streak"),
    TIME_ROUTINE("time", "Time & Routine", "Daily Flow, Priorities & Routines", "calendar", "4 Today"),
    DIGITAL_ORGANIZER("organizer", "Digital Organizer", "Knowledge Vault, Prompts & Docs", "folder", "24 Items"),
    DECISION_ASSISTANT("decision", "Decision Assistant", "Mental Models & 10/10/10 Matrix", "balance", "1 Pending"),
    PERSONAL_SUPPORT("reflection", "Personal Support", "Daily Energy, Mood & Retros", "favorite", "88% Vitality")
}
