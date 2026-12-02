package com.example.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.local.CategoryGroupEntity
import com.example.data.local.GameMode
import com.example.data.local.MatchSessionEntity
import com.example.data.local.PlayerScoreEntity
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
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
    val eventId: Long = System.currentTimeMillis()
)

data class Top3Evaluation(
    val exactMatches: Int,
    val partialMatches: Int,
    val totalPointsEarned: Int
)

data class GameStageUiState(
    val isLoading: Boolean = true,
    val session: MatchSessionEntity? = null,
    val players: List<PlayerScoreEntity> = emptyList(),
    val roundQuestions: List<QuestionWithAnswers> = emptyList(),
    val rapidFireQuestions: List<QuestionWithAnswers> = emptyList(),
    val groupMap: Map<Long, CategoryGroupEntity> = emptyMap(),
    val isHostPeekOpen: Boolean = false,
    val strikeOverlay: StrikeOverlayEvent? = null,
    val lastAwardToast: String? = null,
    val isSpinningTurn: Boolean = false,
    val top3Evaluation: Top3Evaluation? = null,
    val rapidFireRunning: Boolean = false,
    val rapidFireRoundScore: Int = 0,
    val soloTimerSeconds: Int = 45,
    val soloTimerRunning: Boolean = false
) {
    val orderedPlayers: List<PlayerScoreEntity>
        get() = players.sortedBy { it.seatIndex }

    val rankedPlayers: List<PlayerScoreEntity>
        get() = players.sortedWith(
            compareByDescending<PlayerScoreEntity> { it.score }
                .thenByDescending { it.correctCount }
                .thenBy { it.seatIndex }
        )

    val activePlayer: PlayerScoreEntity?
        get() {
            val s = session ?: return null
            val list = orderedPlayers
            if (list.isEmpty()) return null
            return list[s.activePlayerIndex.coerceIn(0, list.lastIndex)]
        }

    val nextPlayer: PlayerScoreEntity?
        get() {
            val s = session ?: return null
            val list = orderedPlayers
            if (list.size <= 1) return null
            val nextIdx = (s.activePlayerIndex + 1) % list.size
            return list[nextIdx]
        }

    val currentQuestion: QuestionWithAnswers?
        get() {
            val s = session ?: return null
            if (s.isRapidFireActive) {
                return rapidFireQuestions.getOrNull(s.rapidFireQuestionIndex)
            }
            return roundQuestions.getOrNull(s.currentRoundIndex)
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

    val roundMultiplier: Int
        get() {
            val s = session ?: return 1
            return if (!s.isRapidFireActive && s.enableDoubleFinalRound && s.currentRoundIndex == s.totalRounds - 1 && s.totalRounds > 1) {
                2
            } else {
                1
            }
        }

    val revealedAnswerIds: Set<Long>
        get() = session?.revealedAnswerIdsCsv
            ?.split(",")
            ?.mapNotNull { it.trim().toLongOrNull() }
            ?.toSet()
            ?: emptySet()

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
    private val soundEngine: SoundEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameStageUiState())
    val uiState: StateFlow<GameStageUiState> = _uiState.asStateFlow()

    private var rapidFireTimerJob: Job? = null
    private var soloTimerJob: Job? = null
    private var strikeDismissJob: Job? = null
    private var toastDismissJob: Job? = null
    private var loadedQuestionIds: String? = null
    private var loadedRapidFireIds: String? = null

    init {
        viewModelScope.launch {
            repository.groupsWithCounts.collect { groups ->
                _uiState.update { state ->
                    state.copy(groupMap = groups.associate { it.group.id to it.group })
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
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        session = session,
                        players = matchWithPlayers.players,
                        roundQuestions = roundQs,
                        rapidFireQuestions = rfQs
                    )
                }
            }
        }
    }

    fun setHostPeekOpen(open: Boolean) {
        _uiState.update { it.copy(isHostPeekOpen = open) }
    }

    fun dismissStrikeOverlay() {
        strikeDismissJob?.cancel()
        _uiState.update { it.copy(strikeOverlay = null) }
    }

    private fun showToast(message: String) {
        toastDismissJob?.cancel()
        _uiState.update { it.copy(lastAwardToast = message) }
        toastDismissJob = viewModelScope.launch {
            delay(2200)
            _uiState.update { it.copy(lastAwardToast = null) }
        }
    }

    private fun triggerStrikeOverlay(count: Int) {
        strikeDismissJob?.cancel()
        _uiState.update { it.copy(strikeOverlay = StrikeOverlayEvent(strikeCount = count.coerceIn(1, 3))) }
        strikeDismissJob = viewModelScope.launch {
            delay(950)
            _uiState.update { it.copy(strikeOverlay = null) }
        }
    }

    // --- SURVEY FLIP-BOARD ACTIONS ---

    fun flipSurveyTile(answer: SurveyAnswerEntity) {
        val state = _uiState.value
        val session = state.session ?: return
        val activePlayer = state.activePlayer ?: return
        val revealed = state.revealedAnswerIds
        if (answer.id in revealed) return

        val basePts = answer.points * state.roundMultiplier
        val earnedPts = if (session.stealActive && session.stealBonusRule == StealBonusRule.PLUS_FIFTY_PERCENT) {
            (basePts * 1.5).roundToInt()
        } else {
            basePts
        }

        val updatedRevealedCsv = (revealed + answer.id).joinToString(",")
        soundEngine.playTileReveal()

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
                    repository.updateMatchSession(
                        session.copy(
                            revealedAnswerIdsCsv = updatedRevealedCsv,
                            roundPot = 0,
                            stealActive = false,
                            strikes = 0
                        )
                    )
                    soundEngine.playCorrect()
                    showToast("${activePlayer.name} STOLE +$totalStealAward pts!")
                } else {
                    val newPot = session.roundPot + earnedPts
                    repository.updateMatchSession(
                        session.copy(
                            revealedAnswerIdsCsv = updatedRevealedCsv,
                            roundPot = newPot
                        )
                    )
                    showToast("Added +$earnedPts pts to Round Pot ($newPot pts)")
                }
            } else {
                // Individual Showdown & Solo Challenge award directly to active player
                val newStreak = activePlayer.currentStreak + 1
                val updatedPlayer = activePlayer.copy(
                    score = activePlayer.score + earnedPts,
                    stealsCount = activePlayer.stealsCount + if (session.stealActive) 1 else 0,
                    currentStreak = newStreak,
                    bestStreak = maxOf(activePlayer.bestStreak, newStreak),
                    correctCount = activePlayer.correctCount + 1
                )
                repository.updatePlayer(updatedPlayer)

                // Rotate turn automatically in Individual Showdown after scoring if > 1 player
                val nextSession = if (session.mode == GameMode.INDIVIDUAL_SHOWDOWN && state.orderedPlayers.size > 1) {
                    val nextIndex = computeNextTurnIndex(session, state.orderedPlayers.size)
                    val played = parsePlayedIndices(session.playedTurnIndicesCsv, state.orderedPlayers.size, nextIndex)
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
                showToast("${activePlayer.name} +$earnedPts pts")
            }
        }
    }

    fun awardRoundPotToActive() {
        val state = _uiState.value
        val session = state.session ?: return
        val activePlayer = state.activePlayer ?: return
        if (session.roundPot <= 0) return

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
            repository.updateMatchSession(session.copy(roundPot = 0, stealActive = false))
            showToast("${activePlayer.name} banked +$pot pts from Round Pot")
        }
    }

    fun revealAllRemainingNoPoints() {
        val state = _uiState.value
        val session = state.session ?: return
        val qwa = state.currentQuestion ?: return
        val allIds = qwa.sortedAnswers.map { it.id }.joinToString(",")
        soundEngine.playTileReveal()
        viewModelScope.launch {
            repository.updateMatchSession(session.copy(revealedAnswerIdsCsv = allIds))
        }
    }

    // --- DIRECT Q&A ACTIONS ---

    fun toggleDirectAnswerRevealed() {
        val session = _uiState.value.session ?: return
        viewModelScope.launch {
            repository.updateMatchSession(session.copy(directAnswerRevealed = !session.directAnswerRevealed))
        }
    }

    fun awardDirectQa(fullCredit: Boolean) {
        val state = _uiState.value
        val session = state.session ?: return
        val activePlayer = state.activePlayer ?: return
        val q = state.currentQuestion?.question ?: return

        val rawBase = if (fullCredit) q.basePoints else q.basePoints / 2
        val multiplied = rawBase * state.roundMultiplier
        val earned = if (session.stealActive && session.stealBonusRule == StealBonusRule.PLUS_FIFTY_PERCENT) {
            (multiplied * 1.5).roundToInt()
        } else {
            multiplied
        }

        soundEngine.playCorrect()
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
            repository.updateMatchSession(
                session.copy(
                    directAnswerRevealed = true,
                    stealActive = false,
                    activePlayerIndex = nextIdx,
                    playedTurnIndicesCsv = played
                )
            )
            val label = if (fullCredit) "Correct" else "Bonus"
            showToast("${activePlayer.name} $label (+$earned pts)")
        }
    }

    // --- TOP-3 RANK CHALLENGE ACTIONS ---

    fun toggleTop3Pick(answerId: Long) {
        val state = _uiState.value
        val session = state.session ?: return
        if (session.top3Submitted) return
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
        if (session.top3Submitted) return
        viewModelScope.launch {
            repository.updateMatchSession(session.copy(top3LockedCsv = ""))
        }
    }

    fun submitTop3Picks() {
        val state = _uiState.value
        val session = state.session ?: return
        val activePlayer = state.activePlayer ?: return
        val qwa = state.currentQuestion ?: return
        if (session.top3Submitted) return

        val picks = state.lockedTop3AnswerIds
        if (picks.size < 3) return

        val officialTop3Ids = qwa.sortedAnswers.take(3).map { it.id }
        var exactMatches = 0
        var partialMatches = 0
        picks.forEachIndexed { idx, pickedId ->
            when {
                officialTop3Ids.getOrNull(idx) == pickedId -> exactMatches++
                pickedId in officialTop3Ids -> partialMatches++
            }
        }
        // Up to 500 pts (3 exact = 450 + 50 clean-sweep bonus)
        val rawPoints = (exactMatches * 150) + (partialMatches * 65) + if (exactMatches == 3) 50 else 0
        val totalEarned = rawPoints * state.roundMultiplier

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
            repository.updateMatchSession(
                session.copy(
                    top3Submitted = true,
                    revealedAnswerIdsCsv = qwa.sortedAnswers.joinToString(",") { it.id.toString() }
                )
            )
            showToast("${activePlayer.name} scored +$totalEarned pts ($exactMatches exact)")
        }
    }

    // --- STRIKE, PASS / STEAL & TURN ENGINE ---

    fun triggerStrike() {
        val state = _uiState.value
        val session = state.session ?: return
        val activePlayer = state.activePlayer ?: return

        val nextStrikes = (session.strikes + 1).coerceAtMost(3)
        soundEngine.playStrike()
        triggerStrikeOverlay(nextStrikes)

        viewModelScope.launch {
            repository.updatePlayer(activePlayer.copy(currentStreak = 0))
            if (session.mode == GameMode.TEAM_CLASH && nextStrikes >= 3 && state.orderedPlayers.size > 1 && !session.stealActive) {
                val stealIdx = (session.activePlayerIndex + 1) % state.orderedPlayers.size
                repository.updateMatchSession(
                    session.copy(
                        strikes = nextStrikes,
                        activePlayerIndex = stealIdx,
                        stealActive = true
                    )
                )
                showToast("3 Strikes! Steal opportunity for ${state.orderedPlayers[stealIdx].name}")
            } else if (session.turnMode == TurnMode.PASS_STEAL && state.orderedPlayers.size > 1 && session.mode == GameMode.INDIVIDUAL_SHOWDOWN) {
                val stealIdx = (session.activePlayerIndex + 1) % state.orderedPlayers.size
                repository.updateMatchSession(
                    session.copy(
                        strikes = nextStrikes,
                        activePlayerIndex = stealIdx,
                        stealActive = true
                    )
                )
                showToast("Strike! Steal pass to ${state.orderedPlayers[stealIdx].name}")
            } else {
                repository.updateMatchSession(session.copy(strikes = nextStrikes))
            }
        }
    }

    fun passOrStealTurn() {
        val state = _uiState.value
        val session = state.session ?: return
        val players = state.orderedPlayers
        if (players.size <= 1) return

        val nextIdx = (session.activePlayerIndex + 1) % players.size
        soundEngine.playPassSteal()
        viewModelScope.launch {
            val played = parsePlayedIndices(session.playedTurnIndicesCsv, players.size, nextIdx)
            repository.updateMatchSession(
                session.copy(
                    activePlayerIndex = nextIdx,
                    stealActive = true,
                    playedTurnIndicesCsv = played
                )
            )
            showToast("STEAL TURN: ${players[nextIdx].name}")
        }
    }

    fun advanceTurnNext() {
        val state = _uiState.value
        val session = state.session ?: return
        val players = state.orderedPlayers
        if (players.size <= 1) return

        if (session.turnMode == TurnMode.RANDOM_SPIN) {
            spinRandomPlayer()
            return
        }

        val nextIdx = (session.activePlayerIndex + 1) % players.size
        soundEngine.playSpinTick()
        viewModelScope.launch {
            val played = parsePlayedIndices(session.playedTurnIndicesCsv, players.size, nextIdx)
            repository.updateMatchSession(
                session.copy(
                    activePlayerIndex = nextIdx,
                    stealActive = false,
                    playedTurnIndicesCsv = played
                )
            )
        }
    }

    fun spinRandomPlayer() {
        val state = _uiState.value
        val session = state.session ?: return
        val players = state.orderedPlayers
        if (players.size <= 1 || state.isSpinningTurn) return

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

            // Crisp animated spotlight hop before landing
            repeat(6) { step ->
                soundEngine.playSpinTick()
                val previewIdx = (session.activePlayerIndex + step + 1) % players.size
                repository.updateMatchSession(session.copy(activePlayerIndex = previewIdx))
                delay(75L + (step * 18L))
            }
            alreadyPlayed.add(winnerIdx)
            repository.updateMatchSession(
                session.copy(
                    activePlayerIndex = winnerIdx,
                    stealActive = false,
                    playedTurnIndicesCsv = alreadyPlayed.joinToString(",")
                )
            )
            soundEngine.playPassSteal()
            _uiState.update { it.copy(isSpinningTurn = false) }
            showToast("Spotlight landed on ${players[winnerIdx].name}")
        }
    }

    fun jumpTurnToPlayer(seatIndex: Int) {
        val state = _uiState.value
        val session = state.session ?: return
        val players = state.orderedPlayers
        if (seatIndex !in players.indices) return
        soundEngine.playSpinTick()
        viewModelScope.launch {
            val played = parsePlayedIndices(session.playedTurnIndicesCsv, players.size, seatIndex)
            repository.updateMatchSession(
                session.copy(
                    activePlayerIndex = seatIndex,
                    stealActive = false,
                    playedTurnIndicesCsv = played
                )
            )
        }
    }

    fun adjustPlayerScore(player: PlayerScoreEntity, delta: Int) {
        viewModelScope.launch {
            val newScore = (player.score + delta).coerceAtLeast(0)
            repository.updatePlayer(player.copy(score = newScore))
            val sign = if (delta >= 0) "+$delta" else "$delta"
            showToast("${player.name} $sign pts")
        }
    }

    // --- SOLO TIMED SURVEY TIMER ---

    fun toggleSoloTimer() {
        val running = _uiState.value.soloTimerRunning
        if (running) {
            soloTimerJob?.cancel()
            _uiState.update { it.copy(soloTimerRunning = false) }
        } else {
            _uiState.update { it.copy(soloTimerRunning = true) }
            soloTimerJob?.cancel()
            soloTimerJob = viewModelScope.launch {
                while (_uiState.value.soloTimerSeconds > 0 && _uiState.value.soloTimerRunning) {
                    delay(1000)
                    val nextSec = (_uiState.value.soloTimerSeconds - 1).coerceAtLeast(0)
                    _uiState.update { it.copy(soloTimerSeconds = nextSec) }
                    if (nextSec in 1..10) soundEngine.playTimerTick()
                    if (nextSec == 0) {
                        soundEngine.playTimerEnd()
                        _uiState.update { it.copy(soloTimerRunning = false) }
                    }
                }
            }
        }
    }

    fun resetSoloTimer() {
        soloTimerJob?.cancel()
        _uiState.update { it.copy(soloTimerSeconds = 45, soloTimerRunning = false) }
    }

    // --- ROUND PROGRESSION & 60-SECOND RAPID-FIRE FINALE ---

    fun nextRoundOrFinish(onMatchCompleted: (Long) -> Unit) {
        val state = _uiState.value
        val session = state.session ?: return
        soloTimerJob?.cancel()
        _uiState.update { it.copy(top3Evaluation = null, soloTimerSeconds = 45, soloTimerRunning = false) }

        viewModelScope.launch {
            // If Team Clash still has unbanked pot, award to active team before moving on
            if (session.mode == GameMode.TEAM_CLASH && session.roundPot > 0) {
                val active = state.activePlayer
                if (active != null) {
                    repository.updatePlayer(active.copy(score = active.score + session.roundPot))
                }
            }

            if (session.currentRoundIndex < session.totalRounds - 1) {
                val nextRound = session.currentRoundIndex + 1
                val nextPlayerIdx = if (state.orderedPlayers.size > 1) {
                    (session.activePlayerIndex + 1) % state.orderedPlayers.size
                } else 0
                repository.updateMatchSession(
                    session.copy(
                        currentRoundIndex = nextRound,
                        strikes = 0,
                        roundPot = 0,
                        stealActive = false,
                        directAnswerRevealed = false,
                        revealedAnswerIdsCsv = "",
                        top3LockedCsv = "",
                        top3Submitted = false,
                        activePlayerIndex = nextPlayerIdx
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
                if (updated in 1..10) soundEngine.playTimerTick()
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

        val pointsAward = if (correct) 100 else 0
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

    fun finishMatchEarly(onMatchCompleted: (Long) -> Unit) {
        rapidFireTimerJob?.cancel()
        soloTimerJob?.cancel()
        viewModelScope.launch {
            completeMatch(onMatchCompleted)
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
        soloTimerJob?.cancel()
        strikeDismissJob?.cancel()
        toastDismissJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val sessionId: Long,
        private val repository: JawabBaaziRepository,
        private val soundEngine: SoundEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameStageViewModel(sessionId, repository, soundEngine) as T
        }
    }
}
