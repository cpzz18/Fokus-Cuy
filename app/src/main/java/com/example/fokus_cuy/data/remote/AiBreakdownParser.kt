package com.example.fokus_cuy.data.remote

import org.json.JSONArray
import org.json.JSONObject

data class AiBreakdownResult(
    val suggestedTitle: String?,
    val subtasks: List<Pair<String, Int>>
)

/**
 * Parser JSON respons AI untuk memecah tugas menjadi langkah kerja + estimasi sesi (1..4).
 */
object AiBreakdownParser {

    fun parseBreakdownJson(jsonContent: String): AiBreakdownResult {
        val cleaned = jsonContent
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val root = JSONObject(cleaned)
        val suggestedTitle = root.optString("title").trim().takeIf { it.isNotEmpty() }
        val array = root.optJSONArray("subtasks") ?: JSONArray()

        val steps = mutableListOf<Pair<String, Int>>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val stepTitle = item.optString("title").trim().take(255)
            if (stepTitle.isEmpty()) continue
            val estimate = item.optInt("pomodoroEstimate", 1).coerceIn(1, 4)
            steps.add(stepTitle to estimate)
        }

        require(steps.isNotEmpty()) { "AI tidak mengembalikan daftar langkah kerja yang valid." }
        return AiBreakdownResult(suggestedTitle = suggestedTitle, subtasks = steps)
    }
}
