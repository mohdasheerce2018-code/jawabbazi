package com.example.data.local

import org.json.JSONArray
import org.json.JSONObject

data class ImportedAnswer(
    val text: String,
    val points: Int,
    val synonymHints: String = ""
)

data class ImportedPack(
    val groupName: String,
    val description: String,
    val iconKey: String,
    val questions: List<ImportedQuestion>
)

data class ImportedQuestion(
    val type: QuestionType,
    val language: AppLanguage,
    val promptText: String,
    val directAnswer: String,
    val basePoints: Int,
    val answers: List<ImportedAnswer>
)

object PackJsonSerializer {

    fun exportPackToJson(
        group: CategoryGroupEntity,
        questions: List<QuestionWithAnswers>
    ): String {
        val root = JSONObject().apply {
            put("format", "jawabbaazi_pack_v2")
            put("groupName", group.name)
            put("description", group.description)
            put("iconKey", group.iconKey)
            val questionsArray = JSONArray()
            for (qwa in questions) {
                val qObj = JSONObject().apply {
                    put("type", qwa.question.type.name)
                    put("language", qwa.question.language.name)
                    put("promptText", qwa.question.promptText)
                    put("directAnswer", qwa.question.directAnswer)
                    put("basePoints", qwa.question.basePoints)
                    val ansArray = JSONArray()
                    qwa.sortedAnswers.forEach { ans ->
                        ansArray.put(
                            JSONObject().apply {
                                put("rank", ans.rank)
                                put("answerText", ans.answerText)
                                put("points", ans.points)
                                if (ans.synonymHints.isNotBlank()) {
                                    put("synonymHints", ans.synonymHints)
                                }
                            }
                        )
                    }
                    put("answers", ansArray)
                }
                questionsArray.put(qObj)
            }
            put("questions", questionsArray)
        }
        return root.toString(2)
    }

    fun parsePackFromJson(rawJson: String): Result<ImportedPack> = runCatching {
        val root = JSONObject(rawJson.trim())
        val groupName = root.optString("groupName", "").trim()
        require(groupName.isNotEmpty()) { "Missing groupName in pack JSON." }
        val description = root.optString("description", "Imported custom pack").trim()
        val iconKey = root.optString("iconKey", "auto_awesome").trim().ifEmpty { "auto_awesome" }

        val questionsArray = root.optJSONArray("questions")
            ?: throw IllegalArgumentException("Missing questions array in pack JSON.")
        val parsedQuestions = mutableListOf<ImportedQuestion>()
        for (i in 0 until questionsArray.length()) {
            val qObj = questionsArray.getJSONObject(i)
            val promptText = qObj.optString("promptText", "").trim()
            if (promptText.isEmpty()) continue
            val type = runCatching {
                QuestionType.valueOf(qObj.optString("type", "SURVEY").uppercase())
            }.getOrDefault(QuestionType.SURVEY)
            val language = runCatching {
                AppLanguage.valueOf(qObj.optString("language", "HINGLISH").uppercase())
            }.getOrDefault(AppLanguage.HINGLISH)
            val directAnswer = qObj.optString("directAnswer", "").trim()
            val basePoints = qObj.optInt("basePoints", 100).coerceIn(10, 500)

            val answersList = mutableListOf<ImportedAnswer>()
            val ansArray = qObj.optJSONArray("answers")
            if (ansArray != null) {
                for (j in 0 until ansArray.length()) {
                    val aObj = ansArray.getJSONObject(j)
                    val text = aObj.optString("answerText", "").trim()
                    val pts = aObj.optInt("points", 15).coerceIn(1, 500)
                    val hints = aObj.optString("synonymHints", "").trim()
                    if (text.isNotEmpty()) {
                        answersList.add(ImportedAnswer(text, pts, hints))
                    }
                }
            }
            if (type == QuestionType.DIRECT_QA && directAnswer.isNotEmpty()) {
                parsedQuestions.add(
                    ImportedQuestion(type, language, promptText, directAnswer, basePoints, emptyList())
                )
            } else if (type != QuestionType.DIRECT_QA && answersList.size >= 3) {
                parsedQuestions.add(
                    ImportedQuestion(type, language, promptText, directAnswer, basePoints, answersList)
                )
            }
        }
        require(parsedQuestions.isNotEmpty()) { "No valid questions found in JSON pack." }
        ImportedPack(
            groupName = groupName,
            description = description,
            iconKey = iconKey,
            questions = parsedQuestions
        )
    }
}
