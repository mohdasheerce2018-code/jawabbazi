package com.example.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.audio.VoiceAnnouncer
import com.example.data.local.CategoryGroupEntity
import com.example.data.local.GameMode
import com.example.data.local.MatchSessionEntity
import com.example.data.local.PlayerScoreEntity
import com.example.data.local.QuestionWithAnswers
import com.example.data.local.RoundFormat
import com.example.data.local.RoundRecordEntity
import com.example.data.local.StealBonusRule
import com.example.data.local.SurveyAnswerEntity
import com.example.data.local.TurnMode
import com.example.data.repository.JawabBaaziRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

data class StrikeOverlayEvent(
    val strikeCount: Int,
    val label: String = "",
    val eventId: Long = System.currentTimeMillis()
)

data class Top3Evaluation(
    val exactMatches: Int,
    val partialMatches: Int,
    val totalPointsEarned: Int
)

private data class UndoSnapshot(
    val label: String,
    val session: MatchSessionEntity,
    val players: List<PlayerScoreEntity>,
    val roundRecord: RoundRecordEntity?
)

data class GameStageUiState(
    val isLoading: Boolean = true,
    val session: MatchSessionEntity? = null,
    val players: List<PlayerScoreEntity> = emptyList(),
    val roundQuestions: List<QuestionWithAnswers> = emptyList(),
    val rapidFireQuestions: List<QuestionWithAnswers> = emptyList(),
    val roundRecords: Map<Int, RoundRecordEntity> = emptyMap(),
    val groupMap: Map<Long, CategoryGroupEntity> = emptyMap(),
    val isHostPeekOpen: Boolean = false,
    val isStageMaximized: Boolean = false,
    val viewingRoundIndex: Int? = null, // null means live active round; non-null means reviewing a past/selected round
    val spinPreviewPlayerIndex: Int? = null, // pure in-memory animation state (never spams Room DB)
    val strikeOverlay: StrikeOverlayEvent? = null,
    val lastAwardToast: String? = null,
    val showCycleResetBanner: Boolean = false,
    val isSpinningTurn: Boolean = false,
    val canUndo: Boolean = false,
    val undoLabel: String = "",
    val top3Evaluation: Top3Evaluation? = null,
    val rapidFireRunning: Boolean = false,
    val rapidFireRoundScore: Int = 0,
    val turnTimerSecondsLeft: Int = 0,
    val turnTimerRunning: Boolean = false
) {
    val orderedPlayers: List<PlayerScoreEntity>
        get() = players.sortedBy { it.seatIndex }

    val rankedPlayers: List<PlayerScoreEntity>
        get() = players.sortedWith(
            compareByDescending<PlayerScoreEntity> { it.score }
                .thenByDescending { it.correctCount }
                .thenBy { it.seatIndex }
        )

    val effectiveActivePlayerIndex: Int
        get() {
            val s = session ?: return 0
            val list = orderedPlayers
            if (list.isEmpty()) return 0
            return (spinPreviewPlayerIndex ?: s.activePlayerIndex).coerceIn(0, list.lastIndex)
        }

    val activePlayer: PlayerScoreEntity?
        get() {
            val list = orderedPlayers
            if (list.isEmpty()) return null
            return list[effectiveActivePlayerIndex]
        }

    val nextPlayer: PlayerScoreEntity?
        get() {
            val list = orderedPlayers
            if (list.size <= 1) return null
            val nextIdx = (effectiveActivePlayerIndex + 1) % list.size
            return list[nextIdx]
        }

    val isReviewingPastRound: Boolean
        get() {
            val s = session ?: return false
            val viewIdx = viewingRoundIndex ?: return false
            return !s.isRapidFireActive && viewIdx != s.currentRoundIndex
        }

    val displayedRoundIndex: Int
        get() {
            val s = session ?: return 0
            return (viewingRoundIndex ?: s.currentRoundIndex).coerceIn(0, (s.totalRounds - 1).coerceAtLeast(0))
        }

    val currentQuestion: QuestionWithAnswers?
        get() {
            val s = session ?: return null
            if (s.isRapidFireActive && viewingRoundIndex == null) {
                return rapidFireQuestions.getOrNull(s.rapidFireQuestionIndex)
            }
            return roundQuestions.getOrNull(displayedRoundIndex)
        }

    val currentGroupName: String
        get() {
            val q = currentQuestion?.question ?: return "Stage Round"
            return groupMap[q.groupId]?.name ?: "JawabBaazi"
        }

    val currentGroupIconKey: String
        get() {
            val q = currentQuestion?.question ?: return "auto_awesome"
            return groupMap[q.groupId]?.iconKey ?: "auto_awesome"
        }

    val roundMultiplier: Double
        get() {
            val s = session ?: return 1.0
            if (s.isRapidFireActive && viewingRoundIndex == null) {
                return if (s.roundFormat == RoundFormat.TV_EPISODE_MIX) 3.0 else 1.0
            }
            val parsed = s.roundMultipliersCsv
                .split(",")
                .mapNotNull { it.trim().toDoubleOrNull() }
            if (displayedRoundIndex in parsed.indices) {
                return parsed[displayedRoundIndex]
            }
            return if (s.enableDoubleFinalRound && displayedRoundIndex == s.totalRounds - 1 && s.totalRounds > 1) {
                2.0
            } else {
                1.0
            }
        }

    val multiplierLabel: String
        get() {
            val m = roundMultiplier
            return if (m % 1.0 == 0.0) "${m.toInt()}X" else "${m}X"
        }

    val revealedAnswerIds: Set<Long>
        get() {
            val s = session ?: return emptySet()
            val csv = if (isReviewingPastRound) {
                roundRecords[displayedRoundIndex]?.revealedAnswerIdsCsv ?: ""
            } else {
                s.revealedAnswerIdsCsv
            }
            return csv.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
        }

    val viewedRoundAwardEntries: List<String>
        get() {
            val rec = roundRecords[displayedRoundIndex] ?: return emptyList()
            return rec.awardLogCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        }

    val lockedTop3AnswerIds: List<Long>
        get() = session?.top3LockedCsv
            ?.split(",")
            ?.mapNotNull { it.trim().toLongOrNull() }
            ?: emptyList()

    val shuffledTop3Options: List<SurveyAnswerEntity>
        get() {
            val qwa = currentQuestion ?: return emptyList()
            val seed = qwa.question.id * 31L + (session?.id ?: 1L)
            return qwa.sortedAnswers.shuffled(Random(seed))
        }

    val isLastStandardRound: Boolean
        get() {
            val s = session ?: return false
            return s.currentRoundIndex >= s.totalRounds - 1
        }
}

class GameStageViewModel(
    private val sessionId: Long,
    private val repository: JawabBaaziRepository,
    private val soundEngine: SoundEngine,
    private val voiceAnnouncer: VoiceAnnouncer
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameStageUiState())
    val uiState: StateFlow<GameStageUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<UndoSnapshot>()
    private var rapidFireTimerJob: Job? = null
    private var turnTimerJob: Job? = null
    private var strikeDismissJob: Job? = null
    private var toastDismissJob: Job? = null
    private var loadedQuestionIds: String? = null
    private var loadedRapidFireIds: String? = null
    private var initializedTimerForSession = false
    private var dismissedCycleBanner = false

    init {
        viewModelScope.launch {
            repository.groupsWithCounts.collect { groups ->
                _uiState.update { state ->
                    state.copy(groupMap = groups.associate { it.group.id to it.group })
                }
            }
        }
        viewModelScope.launch {
            repository.observeRoundRecords(sessionId).collect { records ->
                _uiState.update { state ->
                    state.copy(roundRecords = records.associateBy { it.roundIndex })
                }
            }
        }
        viewModelScope.launch {
            repository.observeMatch(sessionId).collect { matchWithPlayers ->
                if (matchWithPlayers == null) {
                    _uiState.update { it.copy(isLoading = false) }
                    return@collect
                }
                val session = matchWithPlayers.session
                val roundQs = if (loadedQuestionIds != session.questionIdsCsv) {
                    loadedQuestionIds = session.questionIdsCsv
                    val ids = session.questionIdsCsv.split(",").mapNotNull { it.trim().toLongOrNull() }
                    repository.getQuestionsByIds(ids)
                } else {
                    _uiState.value.roundQuestions
                }
                val rfQs = if (loadedRapidFireIds != session.rapidFireQuestionIdsCsv) {
                    loadedRapidFireIds = session.rapidFireQuestionIdsCsv
                    val ids = session.rapidFireQuestionIdsCsv.split(",").mapNotNull { it.trim().toLongOrNull() }
                    repository.getQuestionsByIds(ids)
                } else {
                    _uiState.value.rapidFireQuestions
                }
                val initTimerSec = if (!initializedTimerForSession) {
                    initializedTimerForSession = true
                    session.turnTimerSeconds
                } else {
                    _uiState.value.turnTimerSecondsLeft
                }
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        session = session,
                        players = matchWithPlayers.players,
                        roundQuestions = roundQs,
                        rapidFireQuestions = rfQs,
                        turnTimerSecondsLeft = initTimerSec,
                        showCycleResetBanner = session.poolCycleReset && !dismissedCycleBanner
                    )
                }
            }
        }
    }

    // --- UI MODES: MAXIMIZE, HOST SHEET, TV-SAFE, VOICE, UNDO ---

    fun toggleStageMaximized() {
        _uiState.update { it.copy(isStageMaximized = !it.isStageMaximized) }
    }

    fun dismissCycleResetBanner() {
        dismissedCycleBanner = true
        _uiState.update { it.copy(showCycleResetBanner = false) }
    }

    fun setHostPeekOpen(open: Boolean) {
        val session = _uiState.value.session
        if (open && session?.tvSafeMode == true) {
            showToast("TV Safe Mode is locked ON. Unlock to view private Host Sheet.")
            return
        }
        _uiState.update { it.copy(isHostPeekOpen = open) }
    }

    fun toggleTvSafeMode() {
        val session = _uiState.value.session ?: return
        val nextSafe = !session.tvSafeMode
        if (nextSafe) {
            _uiState.update { it.copy(isHostPeekOpen = false) }
        }
        viewModelScope.launch {
            repository.updateMatchSession(session.copy(tvSafeMode = nextSafe))
            showToast(if (nextSafe) "Audience / TV Safe Mode LOCKED" else "TV Safe Mode unlocked for Host")
        }
    }

    fun readCurrentQuestionAloud() {
        val state = _uiState.value
        val q = state.currentQuestion?.question ?: return
        val lang = state.session?.language ?: q.language
        voiceAnnouncer.speak(q.promptText, language = lang, force = true)
    }

    private fun pushUndoSnapshot(actionLabel: String) {
        val state = _uiState.value
        val session = state.session ?: return
        val rec = state.roundRecords[session.currentRoundIndex]
        undoStack.addLast(
            UndoSnapshot(
                label = actionLabel,
                session = session,
                players = state.players,
                roundRecord = rec
            )
        )
        while (undoStack.size > 15) undoStack.removeFirst()
        _uiState.update { it.copy(canUndo = undoStack.isNotEmpty(), undoLabel = actionLabel) }
    }

    fun undoLastAction() {
        if (undoStack.isEmpty()) return
        val snapshot = undoStack.removeLast()
        soundEngine.playSpinTick()
        viewModelScope.launch {
            repository.updateMatchSession(snapshot.session)
            repository.updatePlayers(snapshot.players)
            snapshot.roundRecord?.let { repository.upsertRoundRecord(it) }
            _uiState.update {
                it.copy(
                    canUndo = undoStack.isNotEmpty(),
                    undoLabel = undoStack.lastOrNull()?.label ?: "",
                    top3Evaluation = null,
                    viewingRoundIndex = null
                )
            }
            showToast("Undid: ${snapshot.label}")
        }
    }

    fun dismissStrikeOverlay() {
        strikeDismissJob?.cancel()
        _uiState.update { it.copy(strikeOverlay = null) }
    }

    private fun showToast(message: String) {
        toastDismissJob?.cancel()
        _uiState.update { it.copy(lastAwardToast = message) }
        toastDismissJob = viewModelScope.launch {
            delay(2400)
            _uiState.update { it.copy(lastAwardToast = null) }
        }
    }

    private fun triggerStrikeOverlay(count: Int, customLabel: String = "") {
        strikeDismissJob?.cancel()
        _uiState.update {
            it.copy(strikeOverlay = StrikeOverlayEvent(strikeCount = count.coerceIn(1, 3), label = customLabel))
        }
        strikeDismissJob = viewModelScope.launch {
            delay(1000)
            _uiState.update { it.copy(strikeOverlay = null) }
        }
    }

    private suspend fun recordRoundActivity(
        session: MatchSessionEntity,
        revealedCsv: String,
        awardEntry: String? = null,
        strikes: Int = session.strikes,
        isFinished: Boolean = false
    ) {
        val qId = _uiState.value.roundQuestions.getOrNull(session.currentRoundIndex)?.question?.id ?: 0L
        val existing = repository.getRoundRecordOnce(session.id, session.currentRoundIndex)
        val mergedLog = listOfNotNull(
            existing?.awardLogCsv?.takeIf { it.isNotBlank() },
            awardEntry?.takeIf { it.isNotBlank() }
        ).joinToString("|")
        repository.upsertRoundRecord(
            RoundRecordEntity(
                id = existing?.id ?: 0L,
                sessionId = session.id,
                roundIndex = session.currentRoundIndex,
                questionId = qId,
                revealedAnswerIdsCsv = revealedCsv,
                awardLogCsv = mergedLog,
                strikes = strikes,
                isFinished = isFinished || (existing?.isFinished == true)
            )
        )
    }

    // --- ROUND NAVIGATOR (AAGE-PEECHE & REVIEW) ---

    fun stepRoundNavigator(delta: Int) {
        val state = _uiState.value
        val session = state.session ?: return
        if (session.isRapidFireActive) return
        val target = (state.displayedRoundIndex + delta).coerceIn(0, session.currentRoundIndex)
        _uiState.update {
            it.copy(viewingRoundIndex = if (target == session.currentRoundIndex) null else target)
        }
    }

    fun selectRoundForReview(roundIndex: Int) {
        val session = _uiState.value.session ?: return
        if (session.isRapidFireActive) return
        val clamped = roundIndex.coerceIn(0, session.currentRoundIndex)
        _uiState.update {
            it.copy(viewingRoundIndex = if (clamped == session.currentRoundIndex) null else clamped)
        }
    }

    fun returnToActiveRound() {
        _uiState.update { it.copy(viewingRoundIndex = null) }
    }

    // --- PER-TURN COUNTDOWN TIMER ---

    fun toggleTurnTimer() {
        val state = _uiState.value
        val maxSec = state.session?.turnTimerSeconds ?: 0
        if (maxSec <= 0) return

        if (state.turnTimerRunning) {
            turnTimerJob?.cancel()
            _uiState.update { it.copy(turnTimerRunning = false) }
        } else {
            val startFrom = if (state.turnTimerSecondsLeft <= 0) maxSec else state.turnTimerSecondsLeft
            _uiState.update { it.copy(turnTimerSecondsLeft = startFrom, turnTimerRunning = true) }
            turnTimerJob?.cancel()
            turnTimerJob = viewModelScope.launch {
                while (_uiState.value.turnTimerRunning && _uiState.value.turnTimerSecondsLeft > 0) {
                    delay(1000)
                    val nextSec = (_uiState.value.turnTimerSecondsLeft - 1).coerceAtLeast(0)
                    _uiState.update { it.copy(turnTimerSecondsLeft = nextSec) }
                    if (nextSec in 1..5) {
                        soundEngine.playTimerTick()
                    } else if (nextSec == 0) {
                        soundEngine.playTimerEnd()
                        _uiState.update { it.copy(turnTimerRunning = false) }
                        showToast("Time's up!")
                    }
                }
            }
        }
    }

    fun resetTurnTimer() {
        turnTimerJob?.cancel()
        val configured = _uiState.value.session?.turnTimerSeconds ?: 0
        _uiState.update { it.copy(turnTimerSecondsLeft = configured, turnTimerRunning = false) }
    }

    // --- SURVEY FLIP-BOARD ACTIONS ---

    fun flipSurveyTile(answer: SurveyAnswerEntity) {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val activePlayer = state.activePlayer ?: return
        val revealed = state.revealedAnswerIds
        if (answer.id in revealed) return

        pushUndoSnapshot("Reveal #${answer.rank} (${answer.answerText})")

        val basePts = (answer.points * state.roundMultiplier).roundToInt()
        val earnedPts = if (session.stealActive && session.stealBonusRule == StealBonusRule.PLUS_FIFTY_PERCENT) {
            (basePts * 1.5).roundToInt()
        } else {
            basePts
        }

        val updatedRevealedCsv = (revealed + answer.id).joinToString(",")
        soundEngine.playTileReveal()
        resetTurnTimer()

        viewModelScope.launch {
            if (session.mode == GameMode.TEAM_CLASH) {
                if (session.stealActive) {
                    val totalStealAward = session.roundPot + earnedPts
                    val updatedPlayer = activePlayer.copy(
                        score = activePlayer.score + totalStealAward,
                        stealsCount = activePlayer.stealsCount + 1,
                        currentStreak = activePlayer.currentStreak + 1,
                        bestStreak = maxOf(activePlayer.bestStreak, activePlayer.currentStreak + 1),
                        correctCount = activePlayer.correctCount + 1
                    )
                    repository.updatePlayer(updatedPlayer)
                    val updatedSession = session.copy(
                        revealedAnswerIdsCsv = updatedRevealedCsv,
                        roundPot = 0,
                        stealActive = false,
                        strikes = 0,
                        roundReadyToReveal = true
                    )
                    repository.updateMatchSession(updatedSession)
                    recordRoundActivity(updatedSession, updatedRevealedCsv, "${activePlayer.name}:+$totalStealAward (Steal)")
                    soundEngine.playCorrect()
                    showToast("${activePlayer.name} STOLE +$totalStealAward pts! Ready to reveal board.")
                } else {
                    val newPot = session.roundPot + earnedPts
                    val updatedSession = session.copy(
                        revealedAnswerIdsCsv = updatedRevealedCsv,
                        roundPot = newPot,
                        originalControllingPlayerIndex = session.activePlayerIndex
                    )
                    repository.updateMatchSession(updatedSession)
                    recordRoundActivity(updatedSession, updatedRevealedCsv)
                    showToast("Added +$earnedPts pts to Round Pot ($newPot pts)")
                }
            } else {
                val newStreak = activePlayer.currentStreak + 1
                val updatedPlayer = activePlayer.copy(
                    score = activePlayer.score + earnedPts,
                    stealsCount = activePlayer.stealsCount + if (session.stealActive) 1 else 0,
                    currentStreak = newStreak,
                    bestStreak = maxOf(activePlayer.bestStreak, newStreak),
                    correctCount = activePlayer.correctCount + 1
                )
                repository.updatePlayer(updatedPlayer)

                val nextSession = if (session.mode == GameMode.INDIVIDUAL_SHOWDOWN && state.orderedPlayers.size > 1) {
                    val nextIndex = computeNextTurnIndex(session, state.orderedPlayers.size)
                    val played = parsePlayedIndices(session.playedTurnIndicesCsv, state.orderedPlayers.size, nextIndex)
                    val nextName = state.orderedPlayers[nextIndex].name
                    voiceAnnouncer.announceTurn(nextName, isSteal = false, language = session.language)
                    session.copy(
                        revealedAnswerIdsCsv = updatedRevealedCsv,
                        stealActive = false,
                        activePlayerIndex = nextIndex,
                        playedTurnIndicesCsv = played
                    )
                } else {
                    session.copy(
                        revealedAnswerIdsCsv = updatedRevealedCsv,
                        stealActive = false
                    )
                }
                repository.updateMatchSession(nextSession)
                recordRoundActivity(nextSession, updatedRevealedCsv, "${activePlayer.name}:+$earnedPts")
                showToast("${activePlayer.name} +$earnedPts pts")
            }
        }
    }

    fun awardRoundPotToActive() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val activePlayer = state.activePlayer ?: return
        if (session.roundPot <= 0) return

        pushUndoSnapshot("Award Pot (+${session.roundPot})")
        val pot = session.roundPot
        soundEngine.playCorrect()
        viewModelScope.launch {
            val newStreak = activePlayer.currentStreak + 1
            repository.updatePlayer(
                activePlayer.copy(
                    score = activePlayer.score + pot,
                    currentStreak = newStreak,
                    bestStreak = maxOf(activePlayer.bestStreak, newStreak),
                    correctCount = activePlayer.correctCount + 1
                )
            )
            val updated = session.copy(roundPot = 0, stealActive = false, roundReadyToReveal = true)
            repository.updateMatchSession(updated)
            recordRoundActivity(updated, updated.revealedAnswerIdsCsv, "${activePlayer.name}:+$pot (Pot)")
            showToast("${activePlayer.name} banked +$pot pts from Round Pot")
        }
    }

    fun revealAllRemainingNoPoints() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val qwa = state.currentQuestion ?: return

        pushUndoSnapshot("Reveal remaining tiles")
        val allIds = qwa.sortedAnswers.map { it.id }.joinToString(",")
        soundEngine.playTileReveal()
        viewModelScope.launch {
            val updated = session.copy(revealedAnswerIdsCsv = allIds, roundReadyToReveal = false)
            repository.updateMatchSession(updated)
            recordRoundActivity(updated, allIds)
        }
    }

    // --- DIRECT Q&A ACTIONS ---

    fun toggleDirectAnswerRevealed() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        if (session.tvSafeMode && !session.directAnswerRevealed) {
            showToast("Unlock TV Safe Mode to reveal answer on main screen.")
            return
        }
        viewModelScope.launch {
            repository.updateMatchSession(session.copy(directAnswerRevealed = !session.directAnswerRevealed))
        }
    }

    fun awardDirectQa(fullCredit: Boolean) {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val activePlayer = state.activePlayer ?: return
        val q = state.currentQuestion?.question ?: return

        val rawBase = if (fullCredit) q.basePoints else q.basePoints / 2
        val multiplied = (rawBase * state.roundMultiplier).roundToInt()
        val earned = if (session.stealActive && session.stealBonusRule == StealBonusRule.PLUS_FIFTY_PERCENT) {
            (multiplied * 1.5).roundToInt()
        } else {
            multiplied
        }

        pushUndoSnapshot("${activePlayer.name} +$earned")
        soundEngine.playCorrect()
        resetTurnTimer()

        viewModelScope.launch {
            val newStreak = activePlayer.currentStreak + 1
            repository.updatePlayer(
                activePlayer.copy(
                    score = activePlayer.score + earned,
                    stealsCount = activePlayer.stealsCount + if (session.stealActive) 1 else 0,
                    currentStreak = newStreak,
                    bestStreak = maxOf(activePlayer.bestStreak, newStreak),
                    correctCount = activePlayer.correctCount + 1
                )
            )
            val nextIdx = if (state.orderedPlayers.size > 1) {
                computeNextTurnIndex(session, state.orderedPlayers.size)
            } else {
                session.activePlayerIndex
            }
            val played = parsePlayedIndices(session.playedTurnIndicesCsv, state.orderedPlayers.size, nextIdx)
            val updatedSession = session.copy(
                directAnswerRevealed = true,
                stealActive = false,
                activePlayerIndex = nextIdx,
                playedTurnIndicesCsv = played
            )
            repository.updateMatchSession(updatedSession)
            recordRoundActivity(updatedSession, updatedSession.revealedAnswerIdsCsv, "${activePlayer.name}:+$earned")
            val label = if (fullCredit) "Correct" else "Bonus"
            showToast("${activePlayer.name} $label (+$earned pts)")
        }
    }

    // --- TOP-3 RANK CHALLENGE ACTIONS ---

    fun toggleTop3Pick(answerId: Long) {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound || session.top3Submitted) return
        val currentPicks = state.lockedTop3AnswerIds.toMutableList()
        if (answerId in currentPicks) {
            currentPicks.remove(answerId)
        } else if (currentPicks.size < 3) {
            currentPicks.add(answerId)
        } else {
            return
        }
        soundEngine.playSpinTick()
        viewModelScope.launch {
            repository.updateMatchSession(session.copy(top3LockedCsv = currentPicks.joinToString(",")))
        }
    }

    fun clearTop3Picks() {
        val session = _uiState.value.session ?: return
        if (session.top3Submitted || _uiState.value.isReviewingPastRound) return
        viewModelScope.launch {
            repository.updateMatchSession(session.copy(top3LockedCsv = ""))
        }
    }

    fun submitTop3Picks() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound || session.top3Submitted) return
        val activePlayer = state.activePlayer ?: return
        val qwa = state.currentQuestion ?: return
        val picks = state.lockedTop3AnswerIds
        if (picks.size < 3) return

        pushUndoSnapshot("Top-3 Lock")
        val officialTop3Ids = qwa.sortedAnswers.take(3).map { it.id }
        var exactMatches = 0
        var partialMatches = 0
        picks.forEachIndexed { idx, pickedId ->
            when {
                officialTop3Ids.getOrNull(idx) == pickedId -> exactMatches++
                pickedId in officialTop3Ids -> partialMatches++
            }
        }
        val rawPoints = (exactMatches * 150) + (partialMatches * 65) + if (exactMatches == 3) 50 else 0
        val totalEarned = (rawPoints * state.roundMultiplier).roundToInt()

        _uiState.update {
            it.copy(
                top3Evaluation = Top3Evaluation(
                    exactMatches = exactMatches,
                    partialMatches = partialMatches,
                    totalPointsEarned = totalEarned
                )
            )
        }

        if (totalEarned > 0) soundEngine.playCorrect() else soundEngine.playStrike()
        resetTurnTimer()

        viewModelScope.launch {
            val newStreak = if (exactMatches >= 2) activePlayer.currentStreak + 1 else 0
            repository.updatePlayer(
                activePlayer.copy(
                    score = activePlayer.score + totalEarned,
                    currentStreak = newStreak,
                    bestStreak = maxOf(activePlayer.bestStreak, newStreak),
                    correctCount = activePlayer.correctCount + if (totalEarned > 0) 1 else 0
                )
            )
            val allCsv = qwa.sortedAnswers.joinToString(",") { it.id.toString() }
            val updated = session.copy(
                top3Submitted = true,
                revealedAnswerIdsCsv = allCsv
            )
            repository.updateMatchSession(updated)
            recordRoundActivity(updated, allCsv, "${activePlayer.name}:+$totalEarned (Top-3)")
            showToast("${activePlayer.name} scored +$totalEarned pts ($exactMatches exact)")
        }
    }

    // --- STRIKE, PASS / STEAL & TURN ENGINE (WITH BUG FIXES #1 & #2) ---

    fun triggerStrike() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val activePlayer = state.activePlayer ?: return

        pushUndoSnapshot("Strike on ${activePlayer.name}")
        soundEngine.playStrike()
        resetTurnTimer()

        viewModelScope.launch {
            repository.updatePlayer(activePlayer.copy(currentStreak = 0))

            // BUG FIX #1: TEAM_CLASH Steal-Fail returns roundPot to original controlling team!
            if (session.mode == GameMode.TEAM_CLASH && session.stealActive) {
                val origIdx = session.originalControllingPlayerIndex.coerceIn(0, state.orderedPlayers.lastIndex)
                val originalTeam = state.orderedPlayers[origIdx]
                val returnedPot = session.roundPot
                triggerStrikeOverlay(1, "STEAL FAILED — POT BACK TO ${originalTeam.name.uppercase()}")
                if (returnedPot > 0) {
                    repository.updatePlayer(
                        originalTeam.copy(
                            score = originalTeam.score + returnedPot,
                            correctCount = originalTeam.correctCount + 1
                        )
                    )
                }
                val updatedSession = session.copy(
                    roundPot = 0,
                    stealActive = false,
                    strikes = 3,
                    activePlayerIndex = origIdx,
                    roundReadyToReveal = true
                )
                repository.updateMatchSession(updatedSession)
                if (returnedPot > 0) {
                    recordRoundActivity(
                        updatedSession,
                        updatedSession.revealedAnswerIdsCsv,
                        "${originalTeam.name}:+$returnedPot (Defended)"
                    )
                }
                showToast("Steal failed! +$returnedPot pts awarded back to ${originalTeam.name}. Reveal remaining tiles.")
                return@launch
            }

            val nextStrikes = (session.strikes + 1).coerceAtMost(3)
            triggerStrikeOverlay(nextStrikes)

            if (session.mode == GameMode.TEAM_CLASH && nextStrikes >= 3 && state.orderedPlayers.size > 1) {
                val stealIdx = (session.activePlayerIndex + 1) % state.orderedPlayers.size
                val stealingTeam = state.orderedPlayers[stealIdx]
                val updated = session.copy(
                    strikes = nextStrikes,
                    originalControllingPlayerIndex = session.activePlayerIndex,
                    activePlayerIndex = stealIdx,
                    stealActive = true
                )
                repository.updateMatchSession(updated)
                recordRoundActivity(updated, updated.revealedAnswerIdsCsv, strikes = nextStrikes)
                voiceAnnouncer.announceTurn(stealingTeam.name, isSteal = true, language = session.language)
                showToast("3 Strikes! Steal opportunity for ${stealingTeam.name}")
            } else if (session.turnMode == TurnMode.PASS_STEAL && state.orderedPlayers.size > 1 && session.mode == GameMode.INDIVIDUAL_SHOWDOWN) {
                val stealIdx = (session.activePlayerIndex + 1) % state.orderedPlayers.size
                val stealPlayer = state.orderedPlayers[stealIdx]
                val updated = session.copy(
                    strikes = nextStrikes,
                    originalControllingPlayerIndex = session.activePlayerIndex,
                    activePlayerIndex = stealIdx,
                    stealActive = true
                )
                repository.updateMatchSession(updated)
                recordRoundActivity(updated, updated.revealedAnswerIdsCsv, strikes = nextStrikes)
                voiceAnnouncer.announceTurn(stealPlayer.name, isSteal = true, language = session.language)
                showToast("Strike! Steal pass to ${stealPlayer.name}")
            } else {
                val updated = session.copy(strikes = nextStrikes)
                repository.updateMatchSession(updated)
                recordRoundActivity(updated, updated.revealedAnswerIdsCsv, strikes = nextStrikes)
            }
        }
    }

    fun passOrStealTurn() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val players = state.orderedPlayers
        if (players.size <= 1) return

        pushUndoSnapshot("Pass / Steal")
        val nextIdx = (session.activePlayerIndex + 1) % players.size
        val nextPlayer = players[nextIdx]
        soundEngine.playPassSteal()
        resetTurnTimer()

        viewModelScope.launch {
            val played = parsePlayedIndices(session.playedTurnIndicesCsv, players.size, nextIdx)
            repository.updateMatchSession(
                session.copy(
                    originalControllingPlayerIndex = if (session.stealActive) session.originalControllingPlayerIndex else session.activePlayerIndex,
                    activePlayerIndex = nextIdx,
                    stealActive = true,
                    playedTurnIndicesCsv = played
                )
            )
            voiceAnnouncer.announceTurn(nextPlayer.name, isSteal = true, language = session.language)
            showToast("STEAL TURN: ${nextPlayer.name}")
        }
    }

    fun advanceTurnNext() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val players = state.orderedPlayers
        if (players.size <= 1) return

        if (session.turnMode == TurnMode.RANDOM_SPIN) {
            spinRandomPlayer()
            return
        }

        val nextIdx = (session.activePlayerIndex + 1) % players.size
        val nextPlayer = players[nextIdx]
        soundEngine.playSpinTick()
        resetTurnTimer()
        viewModelScope.launch {
            val played = parsePlayedIndices(session.playedTurnIndicesCsv, players.size, nextIdx)
            repository.updateMatchSession(
                session.copy(
                    activePlayerIndex = nextIdx,
                    originalControllingPlayerIndex = nextIdx,
                    stealActive = false,
                    playedTurnIndicesCsv = played
                )
            )
            voiceAnnouncer.announceTurn(nextPlayer.name, isSteal = false, language = session.language)
        }
    }

    // BUG FIX #2: 6-step spotlight hop runs purely in in-memory StateFlow; writes Room DB ONLY ONCE at landing!
    fun spinRandomPlayer() {
        val state = _uiState.value
        val session = state.session ?: return
        if (state.isReviewingPastRound) return
        val players = state.orderedPlayers
        if (players.size <= 1 || state.isSpinningTurn) return

        resetTurnTimer()
        viewModelScope.launch {
            _uiState.update { it.copy(isSpinningTurn = true) }
            val alreadyPlayed = session.playedTurnIndicesCsv
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableSet()
            var eligible = players.indices.filter { it !in alreadyPlayed }
            if (eligible.isEmpty()) {
                alreadyPlayed.clear()
                eligible = players.indices.filter { it != session.activePlayerIndex }
            }
            val winnerIdx = eligible.random()

            // Pure in-memory StateFlow animation (zero intermediate DB writes)
            repeat(6) { step ->
                soundEngine.playSpinTick()
                val previewIdx = (session.activePlayerIndex + step + 1) % players.size
                _uiState.update { it.copy(spinPreviewPlayerIndex = previewIdx) }
                delay(75L + (step * 18L))
            }

            alreadyPlayed.add(winnerIdx)
            val landedPlayer = players[winnerIdx]
            repository.updateMatchSession(
                session.copy(
                    activePlayerIndex = winnerIdx,
                    originalControllingPlayerIndex = winnerIdx,
                    stealActive = false,
                    playedTurnIndicesCsv = alreadyPlayed.joinToString(",")
                )
            )
            soundEngine.playPassSteal()
            _uiState.update { it.copy(isSpinningTurn = false, spinPreviewPlayerIndex = null) }
            voiceAnnouncer.announceTurn(landedPlayer.name, isSteal = false, language = session.language)
            showToast("Spotlight landed on ${landedPlayer.name}")
        }
    }

    fun jumpTurnToPlayer(seatIndex: Int) {
        val state = _uiState.value
        val session = state.session ?: return
        val players = state.orderedPlayers
        if (seatIndex !in players.indices) return
        soundEngine.playSpinTick()
        resetTurnTimer()
        viewModelScope.launch {
            val played = parsePlayedIndices(session.playedTurnIndicesCsv, players.size, seatIndex)
            repository.updateMatchSession(
                session.copy(
                    activePlayerIndex = seatIndex,
                    originalControllingPlayerIndex = seatIndex,
                    stealActive = false,
                    playedTurnIndicesCsv = played
                )
            )
            voiceAnnouncer.announceTurn(players[seatIndex].name, isSteal = false, language = session.language)
        }
    }

    fun adjustPlayerScore(player: PlayerScoreEntity, delta: Int) {
        pushUndoSnapshot("Score ${player.name} ($delta)")
        viewModelScope.launch {
            val newScore = (player.score + delta).coerceAtLeast(0)
            repository.updatePlayer(player.copy(score = newScore))
            val sign = if (delta >= 0) "+$delta" else "$delta"
            showToast("${player.name} $sign pts")
        }
    }

    // --- ROUND PROGRESSION & 60-SECOND RAPID-FIRE FINALE ---

    fun nextRoundOrFinish(onMatchCompleted: (Long) -> Unit) {
        val state = _uiState.value
        val session = state.session ?: return
        turnTimerJob?.cancel()
        _uiState.update {
            it.copy(
                top3Evaluation = null,
                viewingRoundIndex = null,
                turnTimerSecondsLeft = session.turnTimerSeconds,
                turnTimerRunning = false
            )
        }

        viewModelScope.launch {
            // Bank any remaining unbanked Team Clash pot before leaving round
            if (session.mode == GameMode.TEAM_CLASH && session.roundPot > 0) {
                val active = state.activePlayer
                if (active != null) {
                    repository.updatePlayer(active.copy(score = active.score + session.roundPot))
                    recordRoundActivity(
                        session,
                        session.revealedAnswerIdsCsv,
                        "${active.name}:+${session.roundPot} (Pot)",
                        isFinished = true
                    )
                }
            } else {
                recordRoundActivity(session, session.revealedAnswerIdsCsv, isFinished = true)
            }

            // Announce round completion via offline Voice Announcer
            val leader = state.rankedPlayers.firstOrNull()
            voiceAnnouncer.announceRoundComplete(
                roundNumber = session.currentRoundIndex + 1,
                leaderName = leader?.name,
                leaderScore = leader?.score ?: 0,
                language = session.language
            )

            if (session.currentRoundIndex < session.totalRounds - 1) {
                val nextRound = session.currentRoundIndex + 1
                val nextPlayerIdx = if (state.orderedPlayers.size > 1) {
                    (session.activePlayerIndex + 1) % state.orderedPlayers.size
                } else 0
                val nextSession = session.copy(
                    currentRoundIndex = nextRound,
                    strikes = 0,
                    roundPot = 0,
                    stealActive = false,
                    roundReadyToReveal = false,
                    directAnswerRevealed = false,
                    revealedAnswerIdsCsv = "",
                    top3LockedCsv = "",
                    top3Submitted = false,
                    activePlayerIndex = nextPlayerIdx,
                    originalControllingPlayerIndex = nextPlayerIdx
                )
                repository.updateMatchSession(nextSession)
                // Seed RoundRecord for new round
                val nextQId = state.roundQuestions.getOrNull(nextRound)?.question?.id ?: 0L
                repository.upsertRoundRecord(
                    RoundRecordEntity(
                        sessionId = session.id,
                        roundIndex = nextRound,
                        questionId = nextQId
                    )
                )
                soundEngine.playPassSteal()
            } else if (session.enableRapidFireFinale && !session.isRapidFireActive && state.rapidFireQuestions.isNotEmpty()) {
                repository.updateMatchSession(
                    session.copy(
                        isRapidFireActive = true,
                        rapidFireQuestionIndex = 0,
                        rapidFireSecondsLeft = 60,
                        strikes = 0,
                        roundPot = 0,
                        stealActive = false,
                        roundReadyToReveal = false,
                        directAnswerRevealed = false,
                        revealedAnswerIdsCsv = ""
                    )
                )
                _uiState.update { it.copy(rapidFireRunning = false, rapidFireRoundScore = 0) }
                soundEngine.playFanfare()
            } else {
                completeMatch(onMatchCompleted)
            }
        }
    }

    fun startOrPauseRapidFire(onMatchCompleted: (Long) -> Unit) {
        val state = _uiState.value
        val session = state.session ?: return
        if (!session.isRapidFireActive) return

        if (state.rapidFireRunning) {
            rapidFireTimerJob?.cancel()
            _uiState.update { it.copy(rapidFireRunning = false) }
            return
        }

        _uiState.update { it.copy(rapidFireRunning = true) }
        rapidFireTimerJob?.cancel()
        rapidFireTimerJob = viewModelScope.launch {
            while (_uiState.value.rapidFireRunning) {
                val currentSession = _uiState.value.session ?: break
                val left = currentSession.rapidFireSecondsLeft
                if (left <= 0) {
                    soundEngine.playTimerEnd()
                    _uiState.update { it.copy(rapidFireRunning = false) }
                    completeMatch(onMatchCompleted)
                    break
                }
                delay(1000)
                val updated = (_uiState.value.session ?: break).rapidFireSecondsLeft - 1
                if (updated in 1..5) soundEngine.playTimerTick()
                repository.updateMatchSession(
                    (_uiState.value.session ?: break).copy(rapidFireSecondsLeft = updated.coerceAtLeast(0))
                )
                if (updated <= 0) {
                    soundEngine.playTimerEnd()
                    _uiState.update { it.copy(rapidFireRunning = false) }
                    completeMatch(onMatchCompleted)
                    break
                }
            }
        }
    }

    fun rapidFireVerdict(correct: Boolean, onMatchCompleted: (Long) -> Unit) {
        val state = _uiState.value
        val session = state.session ?: return
        val activePlayer = state.activePlayer ?: return
        if (!session.isRapidFireActive) return

        val mult = state.roundMultiplier
        val pointsAward = if (correct) (100 * mult).roundToInt() else 0
        if (correct) soundEngine.playCorrect() else soundEngine.playStrike()

        viewModelScope.launch {
            if (correct) {
                val newStreak = activePlayer.currentStreak + 1
                repository.updatePlayer(
                    activePlayer.copy(
                        score = activePlayer.score + pointsAward,
                        currentStreak = newStreak,
                        bestStreak = maxOf(activePlayer.bestStreak, newStreak),
                        correctCount = activePlayer.correctCount + 1
                    )
                )
                _uiState.update { it.copy(rapidFireRoundScore = it.rapidFireRoundScore + pointsAward) }
            }
            val nextIdx = session.rapidFireQuestionIndex + 1
            if (nextIdx >= state.rapidFireQuestions.size) {
                rapidFireTimerJob?.cancel()
                _uiState.update { it.copy(rapidFireRunning = false) }
                completeMatch(onMatchCompleted)
            } else {
                val nextPlayerIdx = if (state.orderedPlayers.size > 1) {
                    (session.activePlayerIndex + 1) % state.orderedPlayers.size
                } else 0
                repository.updateMatchSession(
                    session.copy(
                        rapidFireQuestionIndex = nextIdx,
                        activePlayerIndex = nextPlayerIdx
                    )
                )
            }
        }
    }

    private suspend fun completeMatch(onMatchCompleted: (Long) -> Unit) {
        val session = _uiState.value.session ?: return
        if (!session.isCompleted) {
            repository.updateMatchSession(
                session.copy(
                    isCompleted = true,
                    isRapidFireActive = false
                )
            )
        }
        onMatchCompleted(session.id)
    }

    private fun computeNextTurnIndex(session: MatchSessionEntity, playerCount: Int): Int {
        if (playerCount <= 1) return 0
        return when (session.turnMode) {
            TurnMode.RANDOM_SPIN -> {
                val alreadyPlayed = session.playedTurnIndicesCsv
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toSet()
                val remaining = (0 until playerCount).filter { it !in alreadyPlayed }
                if (remaining.isNotEmpty()) remaining.random()
                else (0 until playerCount).filter { it != session.activePlayerIndex }.random()
            }
            else -> (session.activePlayerIndex + 1) % playerCount
        }
    }

    private fun parsePlayedIndices(csv: String, playerCount: Int, newlyAdded: Int): String {
        val set = csv.split(",").mapNotNull { it.trim().toIntOrNull() }.toMutableSet()
        if (set.size >= playerCount) set.clear()
        set.add(newlyAdded)
        return set.joinToString(",")
    }

    override fun onCleared() {
        rapidFireTimerJob?.cancel()
        turnTimerJob?.cancel()
        strikeDismissJob?.cancel()
        toastDismissJob?.cancel()
        voiceAnnouncer.stop()
        super.onCleared()
    }

    class Factory(
        private val sessionId: Long,
        private val repository: JawabBaaziRepository,
        private val soundEngine: SoundEngine,
        private val voiceAnnouncer: VoiceAnnouncer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameStageViewModel(sessionId, repository, soundEngine, voiceAnnouncer) as T
        }
    }
}
