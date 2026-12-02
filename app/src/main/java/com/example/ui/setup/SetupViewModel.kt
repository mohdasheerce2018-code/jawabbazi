package com.example.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppLanguage
import com.example.data.local.GameMode
import com.example.data.local.GroupWithCount
import com.example.data.local.RoundFormat
import com.example.data.local.StealBonusRule
import com.example.data.local.TurnMode
import com.example.data.repository.JawabBaaziRepository
import com.example.data.repository.MatchConfig
import com.example.data.repository.NewPlayerSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditablePlayer(
    val localId: Int,
    val name: String,
    val colorIndex: Int
)

data class SetupUiState(
    val step: Int = 1,
    val mode: GameMode = GameMode.INDIVIDUAL_SHOWDOWN,
    val players: List<EditablePlayer> = emptyList(),
    val turnMode: TurnMode = TurnMode.PASS_STEAL,
    val stealBonusRule: StealBonusRule = StealBonusRule.FULL_POINTS,
    val language: AppLanguage = AppLanguage.HINGLISH,
    val roundFormat: RoundFormat = RoundFormat.TV_EPISODE_MIX,
    val selectedGroupIds: Set<Long> = emptySet(),
    val totalRounds: Int = 5,
    val turnTimerSeconds: Int = 30, // 0 = Off, 15, 30, 45
    val enableDoubleFinalRound: Boolean = true,
    val enableRapidFireFinale: Boolean = true,
    val availableQuestionCount: Int = 0,
    val unplayedQuestionCount: Int = 0,
    val isLaunching: Boolean = false,
    val errorMessage: String? = null
)

class SetupViewModel(
    private val initialMode: GameMode,
    private val repository: JawabBaaziRepository
) : ViewModel() {

    private var nextLocalId = 100

    val groupsWithCounts: StateFlow<List<GroupWithCount>> = repository.groupsWithCounts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(createInitialState(initialMode))
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val settings = repository.userSettings.first()
            val groups = repository.groupsWithCounts.first { it.isNotEmpty() }
            val allIds = groups.map { it.group.id }.toSet()
            _uiState.update { state ->
                state.copy(
                    language = settings.preferredLanguage,
                    selectedGroupIds = allIds
                )
            }
            refreshAvailableCount()
        }
    }

    private fun createInitialState(mode: GameMode): SetupUiState {
        return when (mode) {
            GameMode.INDIVIDUAL_SHOWDOWN -> SetupUiState(
                mode = mode,
                players = listOf(
                    EditablePlayer(1, "Aarav", 0),
                    EditablePlayer(2, "Priya", 1),
                    EditablePlayer(3, "Rohan", 2),
                    EditablePlayer(4, "Meera", 4)
                ),
                turnMode = TurnMode.PASS_STEAL,
                roundFormat = RoundFormat.TV_EPISODE_MIX,
                totalRounds = 3,
                turnTimerSeconds = 30,
                enableDoubleFinalRound = true,
                enableRapidFireFinale = true
            )
            GameMode.SOLO_CHALLENGE -> SetupUiState(
                mode = mode,
                players = listOf(
                    EditablePlayer(1, "Champion", 1)
                ),
                turnMode = TurnMode.SEQUENTIAL,
                roundFormat = RoundFormat.TOP3,
                totalRounds = 5,
                turnTimerSeconds = 45,
                enableDoubleFinalRound = true,
                enableRapidFireFinale = true
            )
            GameMode.TEAM_CLASH -> SetupUiState(
                mode = mode,
                players = listOf(
                    EditablePlayer(1, "Team Shers", 1),
                    EditablePlayer(2, "Team Nawabs", 0)
                ),
                turnMode = TurnMode.PASS_STEAL,
                roundFormat = RoundFormat.TV_EPISODE_MIX,
                totalRounds = 3,
                turnTimerSeconds = 30,
                enableDoubleFinalRound = true,
                enableRapidFireFinale = true
            )
        }
    }

    fun setStep(step: Int) {
        _uiState.update { it.copy(step = step.coerceIn(1, 2), errorMessage = null) }
        if (step == 2) {
            refreshAvailableCount()
        }
    }

    fun updatePlayerName(localId: Int, name: String) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map {
                    if (it.localId == localId) it.copy(name = name.take(22)) else it
                }
            )
        }
    }

    fun cyclePlayerColor(localId: Int) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map {
                    if (it.localId == localId) it.copy(colorIndex = (it.colorIndex + 1) % 12) else it
                }
            )
        }
    }

    fun addPlayer() {
        val state = _uiState.value
        val maxPlayers = when (state.mode) {
            GameMode.SOLO_CHALLENGE -> 1
            GameMode.TEAM_CLASH -> 4
            GameMode.INDIVIDUAL_SHOWDOWN -> 12
        }
        if (state.players.size >= maxPlayers) return
        val nextIdx = state.players.size + 1
        val defaultName = if (state.mode == GameMode.TEAM_CLASH) {
            "Team $nextIdx"
        } else {
            "Player $nextIdx"
        }
        val usedColors = state.players.map { it.colorIndex }.toSet()
        val pickColor = (0 until 12).firstOrNull { it !in usedColors } ?: (nextIdx % 12)
        _uiState.update {
            it.copy(
                players = it.players + EditablePlayer(
                    localId = ++nextLocalId,
                    name = defaultName,
                    colorIndex = pickColor
                )
            )
        }
    }

    fun removePlayer(localId: Int) {
        val state = _uiState.value
        val minPlayers = if (state.mode == GameMode.SOLO_CHALLENGE) 1 else 2
        if (state.players.size <= minPlayers) return
        _uiState.update { it.copy(players = it.players.filterNot { p -> p.localId == localId }) }
    }

    fun movePlayer(localId: Int, delta: Int) {
        val list = _uiState.value.players.toMutableList()
        val index = list.indexOfFirst { it.localId == localId }
        val target = index + delta
        if (index < 0 || target !in list.indices) return
        val item = list.removeAt(index)
        list.add(target, item)
        _uiState.update { it.copy(players = list) }
    }

    fun setTurnMode(mode: TurnMode) {
        _uiState.update { it.copy(turnMode = mode) }
    }

    fun setStealBonusRule(rule: StealBonusRule) {
        _uiState.update { it.copy(stealBonusRule = rule) }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            repository.setPreferredLanguage(language)
        }
        refreshAvailableCount()
    }

    fun setRoundFormat(format: RoundFormat) {
        _uiState.update { state ->
            state.copy(
                roundFormat = format,
                enableRapidFireFinale = if (format == RoundFormat.TV_EPISODE_MIX) true else state.enableRapidFireFinale,
                enableDoubleFinalRound = if (format == RoundFormat.TV_EPISODE_MIX) true else state.enableDoubleFinalRound
            )
        }
        refreshAvailableCount()
    }

    fun setTurnTimerSeconds(seconds: Int) {
        _uiState.update { it.copy(turnTimerSeconds = seconds) }
    }

    fun toggleGroupSelection(groupId: Long) {
        _uiState.update { state ->
            val updated = state.selectedGroupIds.toMutableSet()
            if (groupId in updated) updated.remove(groupId) else updated.add(groupId)
            state.copy(selectedGroupIds = updated, errorMessage = null)
        }
        refreshAvailableCount()
    }

    fun selectAllGroups() {
        val allIds = groupsWithCounts.value.map { it.group.id }.toSet()
        _uiState.update { it.copy(selectedGroupIds = allIds, errorMessage = null) }
        refreshAvailableCount()
    }

    fun clearGroupSelection() {
        _uiState.update { it.copy(selectedGroupIds = emptySet()) }
        refreshAvailableCount()
    }

    fun setTotalRounds(rounds: Int) {
        _uiState.update { it.copy(totalRounds = rounds) }
    }

    fun setDoubleFinalRound(enabled: Boolean) {
        _uiState.update { it.copy(enableDoubleFinalRound = enabled) }
    }

    fun setRapidFireFinale(enabled: Boolean) {
        _uiState.update { it.copy(enableRapidFireFinale = enabled) }
    }

    private fun refreshAvailableCount() {
        val current = _uiState.value
        viewModelScope.launch {
            val availability = repository.getPoolAvailability(
                groupIds = current.selectedGroupIds.toList(),
                language = current.language,
                roundFormat = current.roundFormat
            )
            _uiState.update {
                it.copy(
                    availableQuestionCount = availability.totalMatching,
                    unplayedQuestionCount = availability.unplayedMatching
                )
            }
        }
    }

    fun launchMatch(onLaunched: (Long) -> Unit) {
        val state = _uiState.value
        if (state.isLaunching) return
        if (state.selectedGroupIds.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Select at least one category group.") }
            return
        }
        if (state.availableQuestionCount == 0) {
            _uiState.update {
                it.copy(errorMessage = "No questions match the selected groups, format, and language. Try TV Episode Mix or more groups.")
            }
            return
        }
        _uiState.update { it.copy(isLaunching = true, errorMessage = null) }
        viewModelScope.launch {
            val sessionId = repository.createNewMatch(
                MatchConfig(
                    mode = state.mode,
                    turnMode = state.turnMode,
                    stealBonusRule = state.stealBonusRule,
                    roundFormat = state.roundFormat,
                    language = state.language,
                    selectedGroupIds = state.selectedGroupIds.toList(),
                    totalRounds = state.totalRounds,
                    turnTimerSeconds = state.turnTimerSeconds,
                    enableDoubleFinalRound = state.enableDoubleFinalRound,
                    enableRapidFireFinale = state.enableRapidFireFinale,
                    players = state.players.mapIndexed { idx, p ->
                        NewPlayerSpec(
                            name = p.name.trim().ifEmpty {
                                if (state.mode == GameMode.TEAM_CLASH) "Team ${idx + 1}" else "Player ${idx + 1}"
                            },
                            colorIndex = p.colorIndex
                        )
                    }
                )
            )
            _uiState.update { it.copy(isLaunching = false) }
            onLaunched(sessionId)
        }
    }

    class Factory(
        private val initialMode: GameMode,
        private val repository: JawabBaaziRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SetupViewModel(initialMode, repository) as T
        }
    }
}
