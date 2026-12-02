package com.example.data.local

data class SeedGroupSpec(
    val name: String,
    val description: String,
    val iconKey: String,
    val questions: List<SeedQuestionSpec>
)

data class SeedQuestionSpec(
    val type: QuestionType,
    val language: AppLanguage,
    val promptText: String,
    val directAnswer: String = "",
    val basePoints: Int = 100,
    val answers: List<Pair<String, Int>> = emptyList()
)

object DatabaseSeeder {
    suspend fun seedIfEmpty(dao: JawabBaaziDao) {
        if (dao.getGroupCount() > 0) return
        val allGroups = SeedQuestionsPart1.groups + SeedQuestionsPart2.groups
        for (groupSpec in allGroups) {
            val groupId = dao.insertGroup(
                CategoryGroupEntity(
                    name = groupSpec.name,
                    description = groupSpec.description,
                    iconKey = groupSpec.iconKey,
                    isCustom = false
                )
            )
            for (qSpec in groupSpec.questions) {
                val qId = dao.insertQuestion(
                    QuestionEntity(
                        groupId = groupId,
                        type = qSpec.type,
                        language = qSpec.language,
                        promptText = qSpec.promptText,
                        directAnswer = qSpec.directAnswer,
                        basePoints = qSpec.basePoints
                    )
                )
                if (qSpec.answers.isNotEmpty()) {
                    dao.insertSurveyAnswers(
                        qSpec.answers.mapIndexed { idx, (text, pts) ->
                            SurveyAnswerEntity(
                                questionId = qId,
                                rank = idx + 1,
                                answerText = text,
                                points = pts
                            )
                        }
                    )
                }
            }
        }
    }
}
