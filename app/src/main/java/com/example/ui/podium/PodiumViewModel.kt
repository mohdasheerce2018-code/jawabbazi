package com.example.ui.podium

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.audio.VoiceAnnouncer
import com.example.data.local.MatchWithPlayers
import com.example.data.local.PlayerScoreEntity
import com.example.data.repository.JawabBaaziRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PodiumAward(
    val title: String,
    val subtitle: String,
    val player: PlayerScoreEntity,
    val iconKey: String
)

data class PodiumUiState(
    val match: MatchWithPlayers? = null,
    val awards: List<PodiumAward> = emptyList()
)

class PodiumViewModel(
    private val sessionId: Long,
    private val repository: JawabBaaziRepository,
    private val soundEngine: SoundEngine,
    private val voiceAnnouncer: VoiceAnnouncer
) : ViewModel() {

    private var fanfarePlayed = false

    val uiState: StateFlow<PodiumUiState> = repository.observeMatch(sessionId)
        .map { match ->
            if (match != null && !fanfarePlayed) {
                fanfarePlayed = true
                soundEngine.playFanfare()
                val winner = match.rankedPlayers.firstOrNull()
                if (winner != null) {
                    voiceAnnouncer.announcePodiumWinner(
                        winnerName = winner.name,
                        winnerScore = winner.score,
                        isSolo = match.players.size == 1,
                        language = match.session.language
                    )
                }
            }
            PodiumUiState(
                match = match,
                awards = buildAwards(match?.rankedPlayers.orEmpty())
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PodiumUiState()
        )

    fun announceWinnerAgain() {
        val match = uiState.value.match ?: return
        val winner = match.rankedPlayers.firstOrNull() ?: return
        voiceAnnouncer.announcePodiumWinner(
            winnerName = winner.name,
            winnerScore = winner.score,
            isSolo = match.players.size == 1,
            language = match.session.language
        )
    }

    fun createRematch(onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val newId = repository.createRematch(sessionId)
            if (newId != null) {
                onCreated(newId)
            }
        }
    }

    private fun buildAwards(ranked: List<PlayerScoreEntity>): List<PodiumAward> {
        if (ranked.isEmpty()) return emptyList()
        val awards = mutableListOf<PodiumAward>()

        val topScorer = ranked.first()
        awards.add(
            PodiumAward(
                title = "Top Scorer",
                subtitle = "${topScorer.score} pts total",
                player = topScorer,
                iconKey = "trophy"
            )
        )

        val stealMaster = ranked.filter { it.stealsCount > 0 }.maxByOrNull { it.stealsCount }
        if (stealMaster != null) {
            awards.add(
                PodiumAward(
                    title = "Steal Master",
                    subtitle = "${stealMaster.stealsCount} clutch steal${if (stealMaster.stealsCount == 1) "" else "s"}",
                    player = stealMaster,
                    iconKey = "bolt"
                )
            )
        }

        val streakKing = ranked.filter { it.bestStreak > 0 }.maxByOrNull { it.bestStreak }
        if (streakKing != null) {
            awards.add(
                PodiumAward(
                    title = "Longest Streak",
                    subtitle = "${streakKing.bestStreak} in a row",
                    player = streakKing,
                    iconKey = "streak"
                )
            )
        }
        return awards
    }

    override fun onCleared() {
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
            return PodiumViewModel(sessionId, repository, soundEngine, voiceAnnouncer) as T
        }
    }
}
