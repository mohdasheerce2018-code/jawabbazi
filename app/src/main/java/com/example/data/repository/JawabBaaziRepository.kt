package com.example.data.repository

import com.example.data.local.AppLanguage
import com.example.data.local.AppPreferences
import com.example.data.local.CategoryGroupEntity
import com.example.data.local.DatabaseSeeder
import com.example.data.local.GameMode
import com.example.data.local.GroupWithCount
import com.example.data.local.JawabBaaziDao
import com.example.data.local.MatchSessionEntity
import com.example.data.local.MatchWithPlayers
import com.example.data.local.PackJsonSerializer
import com.example.data.local.PlayerScoreEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
import com.example.data.local.RoundFormat
import com.example.data.local.StealBonusRule
import com.example.data.local.SurveyAnswerEntity
import com.example.data.local.TurnMode
import com.example.data.local.UserSettings
import kotlinx.coroutines.flow.Flow

data class NewPlayerSpec(
    val name: String,
    val colorIndex: Int
)

data class MatchConfig(
    val mode: GameMode,
    val turnMode: TurnMode,
    val stealBonusRule: StealBonusRule,
    val roundFormat: RoundFormat,
    val language: AppLanguage,
    val selectedGroupIds: List<Long>,
    val totalRounds: Int,
    val enableDoubleFinalRound: Boolean,
    val enableRapidFireFinale: Boolean,
    val players: List<NewPlayerSpec>
)

class JawabBaaziRepository(
    private val dao: JawabBaaziDao,
    private val preferences: AppPreferences
) {
    val userSettings: Flow<UserSettings> = preferences.settingsFlow
    val groupsWithCounts: Flow<List<GroupWithCount>> = dao.observeGroupsWithCounts()
    val totalQuestionCount: Flow<Int> = dao.observeTotalQuestionCount()
    val activeMatch: Flow<MatchWithPlayers?> = dao.observeActiveMatch()
    val allMatches: Flow<List<MatchWithPlayers>> = dao.observeAllMatches()

    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfEmpty(dao)
    }

    suspend fun setDarkTheme(isDark: Boolean) = preferences.setDarkTheme(isDark)
    suspend fun setMuted(muted: Boolean) = preferences.setMuted(muted)
    suspend fun setPreferredLanguage(language: AppLanguage) =
        preferences.setPreferredLanguage(language)

    fun observeQuestionsForGroup(groupId: Long): Flow<List<QuestionWithAnswers>> =
        dao.observeQuestionsByGroup(groupId)

    fun observeAllQuestions(): Flow<List<QuestionWithAnswers>> =
        dao.observeAllQuestionsWithAnswers()

    fun observeMatch(sessionId: Long): Flow<MatchWithPlayers?> =
        dao.observeMatchById(sessionId)

    suspend fun getMatchOnce(sessionId: Long): MatchWithPlayers? =
        dao.getMatchByIdOnce(sessionId)

    suspend fun getQuestionsByIds(ids: List<Long>): List<QuestionWithAnswers> {
        if (ids.isEmpty()) return emptyList()
        val map = dao.getQuestionsByIds(ids).associateBy { it.question.id }
        return ids.mapNotNull { map[it] }
    }

    suspend fun getMatchingQuestionsCount(
        groupIds: List<Long>,
        language: AppLanguage,
        roundFormat: RoundFormat
    ): Int {
        if (groupIds.isEmpty()) return 0
        val pool = dao.getQuestionsForGroupsAndLanguage(groupIds, language)
        return filterByFormat(pool, roundFormat).size
    }

    suspend fun createNewMatch(config: MatchConfig): Long {
        val groupIds = config.selectedGroupIds.ifEmpty {
            dao.getAllGroupsOnce().map { it.id }
        }
        val primaryPool = dao.getQuestionsForGroupsAndLanguage(groupIds, config.language)
        val filtered = filterByFormat(primaryPool, config.roundFormat)

        // Fallback if narrow filter had fewer questions than totalRounds
        val combinedPool = if (filtered.size >= config.totalRounds) {
            filtered.shuffled()
        } else {
            val extra = primaryPool.filter { q -> filtered.none { it.question.id == q.question.id } }.shuffled()
            (filtered.shuffled() + extra)
        }
        val selectedQuestions = combinedPool.take(config.totalRounds.coerceAtLeast(1))
        val actualTotalRounds = selectedQuestions.size.coerceAtLeast(1)

        // Pick up to 5 Rapid-Fire questions (preferring Direct Q&A or Survey from selected groups)
        val usedIds = selectedQuestions.map { it.question.id }.toSet()
        val rapidFireCandidates = primaryPool
            .filter { it.question.id !in usedIds }
            .sortedBy { if (it.question.type == QuestionType.DIRECT_QA) 0 else 1 }
            .shuffled()
            .ifEmpty { primaryPool.shuffled() }
            .take(5)

        val session = MatchSessionEntity(
            mode = config.mode,
            turnMode = config.turnMode,
            stealBonusRule = config.stealBonusRule,
            roundFormat = config.roundFormat,
            language = config.language,
            totalRounds = actualTotalRounds,
            currentRoundIndex = 0,
            enableDoubleFinalRound = config.enableDoubleFinalRound,
            enableRapidFireFinale = config.enableRapidFireFinale,
            isRapidFireActive = false,
            rapidFireQuestionIndex = 0,
            rapidFireSecondsLeft = 60,
            activePlayerIndex = 0,
            strikes = 0,
            roundPot = 0,
            stealActive = false,
            directAnswerRevealed = false,
            isCompleted = false,
            questionIdsCsv = selectedQuestions.joinToString(",") { it.question.id.toString() },
            rapidFireQuestionIdsCsv = rapidFireCandidates.joinToString(",") { it.question.id.toString() },
            revealedAnswerIdsCsv = "",
            playedTurnIndicesCsv = "0",
            selectedGroupIdsCsv = groupIds.joinToString(","),
            top3LockedCsv = "",
            top3Submitted = false
        )
        val playerEntities = config.players.mapIndexed { idx, spec ->
            PlayerScoreEntity(
                sessionId = 0,
                seatIndex = idx,
                name = spec.name.trim().ifEmpty { "Player ${idx + 1}" },
                colorIndex = spec.colorIndex
            )
        }
        return dao.createMatchWithPlayers(session, playerEntities)
    }

    suspend fun createRematch(previousSessionId: Long): Long? {
        val prev = dao.getMatchByIdOnce(previousSessionId) ?: return null
        val groupIds = prev.session.selectedGroupIdsCsv
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
        val config = MatchConfig(
            mode = prev.session.mode,
            turnMode = prev.session.turnMode,
            stealBonusRule = prev.session.stealBonusRule,
            roundFormat = prev.session.roundFormat,
            language = prev.session.language,
            selectedGroupIds = groupIds,
            totalRounds = prev.session.totalRounds,
            enableDoubleFinalRound = prev.session.enableDoubleFinalRound,
            enableRapidFireFinale = prev.session.enableRapidFireFinale,
            players = prev.orderedPlayers.map { NewPlayerSpec(it.name, it.colorIndex) }
        )
        return createNewMatch(config)
    }

    suspend fun updateMatchSession(session: MatchSessionEntity) {
        dao.updateMatchSession(session.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun updatePlayer(player: PlayerScoreEntity) = dao.updatePlayer(player)

    suspend fun updatePlayers(players: List<PlayerScoreEntity>) = dao.updatePlayers(players)

    suspend fun deleteMatch(sessionId: Long) = dao.deleteMatchById(sessionId)

    // Custom Pack Studio operations
    suspend fun createCustomGroup(name: String, description: String, iconKey: String): Long {
        return dao.insertGroup(
            CategoryGroupEntity(
                name = name.trim(),
                description = description.trim().ifEmpty { "Custom family & friends question pack" },
                iconKey = iconKey,
                isCustom = true
            )
        )
    }

    suspend fun deleteCustomGroup(group: CategoryGroupEntity) {
        if (group.isCustom) {
            dao.deleteGroup(group)
        }
    }

    suspend fun saveQuestion(
        questionId: Long = 0,
        groupId: Long,
        type: QuestionType,
        language: AppLanguage,
        promptText: String,
        directAnswer: String,
        basePoints: Int,
        answers: List<Pair<String, Int>>
    ): Long {
        val entity = QuestionEntity(
            id = questionId,
            groupId = groupId,
            type = type,
            language = language,
            promptText = promptText.trim(),
            directAnswer = directAnswer.trim(),
            basePoints = basePoints
        )
        val answerEntities = answers.mapIndexed { idx, (text, pts) ->
            SurveyAnswerEntity(
                questionId = questionId,
                rank = idx + 1,
                answerText = text.trim(),
                points = pts
            )
        }
        return dao.upsertQuestionWithAnswers(entity, answerEntities)
    }

    suspend fun deleteQuestion(questionId: Long) = dao.deleteQuestionById(questionId)

    suspend fun exportGroupAsJson(groupId: Long): String? {
        val group = dao.getGroupById(groupId) ?: return null
        val questions = dao.getQuestionsByGroupOnce(groupId)
        return PackJsonSerializer.exportPackToJson(group, questions)
    }

    suspend fun importPackFromJson(rawJson: String): Result<Long> {
        val parsed = PackJsonSerializer.parsePackFromJson(rawJson).getOrElse {
            return Result.failure(it)
        }
        val groupId = dao.insertGroup(
            CategoryGroupEntity(
                name = parsed.groupName,
                description = parsed.description,
                iconKey = parsed.iconKey,
                isCustom = true
            )
        )
        for (q in parsed.questions) {
            saveQuestion(
                groupId = groupId,
                type = q.type,
                language = q.language,
                promptText = q.promptText,
                directAnswer = q.directAnswer,
                basePoints = q.basePoints,
                answers = q.answers
            )
        }
        return Result.success(groupId)
    }

    private fun filterByFormat(
        pool: List<QuestionWithAnswers>,
        format: RoundFormat
    ): List<QuestionWithAnswers> {
        return when (format) {
            RoundFormat.MIXED -> pool
            RoundFormat.SURVEY -> pool.filter { it.question.type == QuestionType.SURVEY }
            RoundFormat.DIRECT_QA -> pool.filter { it.question.type == QuestionType.DIRECT_QA }
            RoundFormat.TOP3 -> pool.filter { it.question.type == QuestionType.TOP3 }
        }
    }
}
