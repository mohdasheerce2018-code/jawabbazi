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
import com.example.data.local.RoundRecordEntity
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
    val turnTimerSeconds: Int,
    val enableDoubleFinalRound: Boolean,
    val enableRapidFireFinale: Boolean,
    val players: List<NewPlayerSpec>
)

data class PoolAvailability(
    val totalMatching: Int,
    val unplayedMatching: Int
)

class JawabBaaziRepository(
    private val dao: JawabBaaziDao,
    private val preferences: AppPreferences
) {
    val userSettings: Flow<UserSettings> = preferences.settingsFlow
    val groupsWithCounts: Flow<List<GroupWithCount>> = dao.observeGroupsWithCounts()
    val totalQuestionCount: Flow<Int> = dao.observeTotalQuestionCount()
    val totalUnplayedCount: Flow<Int> = dao.observeTotalUnplayedCount()
    val activeMatch: Flow<MatchWithPlayers?> = dao.observeActiveMatch()
    val allMatches: Flow<List<MatchWithPlayers>> = dao.observeAllMatches()

    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfEmpty(dao)
    }

    suspend fun setDarkTheme(isDark: Boolean) = preferences.setDarkTheme(isDark)
    suspend fun setMuted(muted: Boolean) = preferences.setMuted(muted)
    suspend fun setVoiceAnnouncerEnabled(enabled: Boolean) =
        preferences.setVoiceAnnouncerEnabled(enabled)
    suspend fun setPreferredLanguage(language: AppLanguage) =
        preferences.setPreferredLanguage(language)

    fun observeQuestionsForGroup(groupId: Long): Flow<List<QuestionWithAnswers>> =
        dao.observeQuestionsByGroup(groupId)

    fun observeMatch(sessionId: Long): Flow<MatchWithPlayers?> =
        dao.observeMatchById(sessionId)

    fun observeRoundRecords(sessionId: Long): Flow<List<RoundRecordEntity>> =
        dao.observeRoundRecords(sessionId)

    suspend fun upsertRoundRecord(record: RoundRecordEntity) =
        dao.upsertRoundRecord(record)

    suspend fun getRoundRecordOnce(sessionId: Long, roundIndex: Int): RoundRecordEntity? =
        dao.getRoundRecordOnce(sessionId, roundIndex)

    suspend fun getQuestionsByIds(ids: List<Long>): List<QuestionWithAnswers> {
        if (ids.isEmpty()) return emptyList()
        val map = dao.getQuestionsByIds(ids).associateBy { it.question.id }
        return ids.mapNotNull { map[it] }
    }

    suspend fun getPoolAvailability(
        groupIds: List<Long>,
        language: AppLanguage,
        roundFormat: RoundFormat
    ): PoolAvailability {
        if (groupIds.isEmpty()) return PoolAvailability(0, 0)
        val pool = filterByFormat(dao.getQuestionsForGroupsAndLanguage(groupIds, language), roundFormat)
        return PoolAvailability(
            totalMatching = pool.size,
            unplayedMatching = pool.count { it.question.timesPlayed == 0 }
        )
    }

    /**
     * Smart Non-Repeating Question Engine:
     * 1. Strictly prioritizes UNPLAYED questions (timesPlayed == 0), shuffled randomly.
     * 2. If unplayed questions run out, flags poolCycleReset = true and picks oldest-played (lastPlayedAt ASC).
     * 3. Supports Full TV Episode Mix (Survey 1x -> Direct Q&A 1.5x -> Double Survey/Top-3 2x -> 60s Rapid-Fire 3x).
     */
    suspend fun createNewMatch(config: MatchConfig): Long {
        val groupIds = config.selectedGroupIds.ifEmpty {
            dao.getAllGroupsOnce().map { it.id }
        }
        val allInScope = dao.getQuestionsForGroupsAndLanguage(groupIds, config.language)
        val targetRounds = config.totalRounds.coerceAtLeast(1)

        var cycleResetTriggered = false
        val pickedQuestions = mutableListOf<QuestionWithAnswers>()
        val pickedMultipliers = mutableListOf<Double>()
        val usedIds = mutableSetOf<Long>()

        fun pickFromCandidates(candidates: List<QuestionWithAnswers>): QuestionWithAnswers? {
            val available = candidates.filter { it.question.id !in usedIds }
            if (available.isEmpty()) return null
            val unplayed = available.filter { it.question.timesPlayed == 0 }
            val chosen = if (unplayed.isNotEmpty()) {
                unplayed.random()
            } else {
                cycleResetTriggered = true
                available.sortedWith(
                    compareBy<QuestionWithAnswers> { it.question.lastPlayedAt }
                        .thenBy { it.question.timesPlayed }
                ).first()
            }
            usedIds.add(chosen.question.id)
            return chosen
        }

        if (config.roundFormat == RoundFormat.TV_EPISODE_MIX) {
            val surveys = allInScope.filter { it.question.type == QuestionType.SURVEY }
            val directs = allInScope.filter { it.question.type == QuestionType.DIRECT_QA }
            val top3s = allInScope.filter { it.question.type == QuestionType.TOP3 }

            for (roundIdx in 0 until targetRounds) {
                val (preferredPool, multiplier) = when {
                    roundIdx == 0 -> surveys to 1.0
                    roundIdx == 1 -> directs to 1.5
                    roundIdx == targetRounds - 1 -> (if (roundIdx % 2 == 0) top3s + surveys else surveys + top3s) to 2.0
                    roundIdx % 3 == 0 -> surveys to 1.0
                    roundIdx % 3 == 1 -> directs to 1.5
                    else -> (top3s + surveys) to 2.0
                }
                val chosen = pickFromCandidates(preferredPool) ?: pickFromCandidates(allInScope)
                if (chosen != null) {
                    pickedQuestions.add(chosen)
                    pickedMultipliers.add(multiplier)
                }
            }
        } else {
            val matching = filterByFormat(allInScope, config.roundFormat)
            for (roundIdx in 0 until targetRounds) {
                val chosen = pickFromCandidates(matching) ?: pickFromCandidates(allInScope)
                if (chosen != null) {
                    pickedQuestions.add(chosen)
                    val mult = if (config.enableDoubleFinalRound && roundIdx == targetRounds - 1 && targetRounds > 1) {
                        2.0
                    } else {
                        1.0
                    }
                    pickedMultipliers.add(mult)
                }
            }
        }

        val actualTotalRounds = pickedQuestions.size.coerceAtLeast(1)

        // Pick 5 Rapid-Fire questions (unplayed prioritized, preferring Direct Q&A & Survey)
        val rapidFirePicked = mutableListOf<QuestionWithAnswers>()
        val rfOrderedPool = allInScope.sortedBy { if (it.question.type == QuestionType.DIRECT_QA) 0 else 1 }
        repeat(5) {
            val chosen = pickFromCandidates(rfOrderedPool)
            if (chosen != null) rapidFirePicked.add(chosen)
        }
        val finalRapidFire = if (rapidFirePicked.isNotEmpty()) {
            rapidFirePicked
        } else {
            allInScope.shuffled().take(5)
        }

        // Mark selected standard round questions as played right away so next session gets fresh questions
        val now = System.currentTimeMillis()
        val idsToMark = pickedQuestions.map { it.question.id }
        if (idsToMark.isNotEmpty()) {
            dao.markQuestionsPlayed(idsToMark, now)
        }

        val enableRapidFire = config.enableRapidFireFinale || config.roundFormat == RoundFormat.TV_EPISODE_MIX

        val session = MatchSessionEntity(
            mode = config.mode,
            turnMode = config.turnMode,
            stealBonusRule = config.stealBonusRule,
            roundFormat = config.roundFormat,
            language = config.language,
            totalRounds = actualTotalRounds,
            currentRoundIndex = 0,
            turnTimerSeconds = config.turnTimerSeconds,
            enableDoubleFinalRound = config.enableDoubleFinalRound || config.roundFormat == RoundFormat.TV_EPISODE_MIX,
            enableRapidFireFinale = enableRapidFire,
            isRapidFireActive = false,
            rapidFireQuestionIndex = 0,
            rapidFireSecondsLeft = 60,
            activePlayerIndex = 0,
            originalControllingPlayerIndex = 0,
            strikes = 0,
            roundPot = 0,
            stealActive = false,
            roundReadyToReveal = false,
            directAnswerRevealed = false,
            tvSafeMode = false,
            poolCycleReset = cycleResetTriggered,
            isCompleted = false,
            questionIdsCsv = pickedQuestions.joinToString(",") { it.question.id.toString() },
            roundMultipliersCsv = pickedMultipliers.joinToString(",") { it.toString() },
            rapidFireQuestionIdsCsv = finalRapidFire.joinToString(",") { it.question.id.toString() },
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
        val sessionId = dao.createMatchWithPlayers(session, playerEntities)

        // Pre-seed RoundRecordEntity for Round 0
        pickedQuestions.firstOrNull()?.let { firstQ ->
            dao.upsertRoundRecord(
                RoundRecordEntity(
                    sessionId = sessionId,
                    roundIndex = 0,
                    questionId = firstQ.question.id
                )
            )
        }
        return sessionId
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
            turnTimerSeconds = prev.session.turnTimerSeconds,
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

    suspend fun resetAllQuestionHistory() = dao.resetAllQuestionHistory()

    suspend fun resetGroupQuestionHistory(groupId: Long) = dao.resetGroupQuestionHistory(groupId)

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
        answers: List<Triple<String, Int, String>>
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
        val answerEntities = answers.mapIndexed { idx, (text, pts, hints) ->
            SurveyAnswerEntity(
                questionId = questionId,
                rank = idx + 1,
                answerText = text.trim(),
                points = pts,
                synonymHints = hints.trim()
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
                answers = q.answers.map { Triple(it.text, it.points, it.synonymHints) }
            )
        }
        return Result.success(groupId)
    }

    private fun filterByFormat(
        pool: List<QuestionWithAnswers>,
        format: RoundFormat
    ): List<QuestionWithAnswers> {
        return when (format) {
            RoundFormat.TV_EPISODE_MIX, RoundFormat.MIXED -> pool
            RoundFormat.SURVEY -> pool.filter { it.question.type == QuestionType.SURVEY }
            RoundFormat.DIRECT_QA -> pool.filter { it.question.type == QuestionType.DIRECT_QA }
            RoundFormat.TOP3 -> pool.filter { it.question.type == QuestionType.TOP3 }
        }
    }
}
