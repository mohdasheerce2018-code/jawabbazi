package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppLanguage
import com.example.data.local.MatchWithPlayers
import com.example.data.local.UserSettings
import com.example.data.repository.JawabBaaziRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val settings: UserSettings = UserSettings(),
    val activeMatch: MatchWithPlayers? = null,
    val totalGroups: Int = 0,
    val totalQuestions: Int = 0,
    val totalUnplayedQuestions: Int = 0,
    val completedMatchesCount: Int = 0
)

class HomeViewModel(
    private val repository: JawabBaaziRepository
) : ViewModel() {

    private val baseStatsFlow = combine(
        repository.groupsWithCounts,
        repository.totalQuestionCount,
        repository.totalUnplayedCount,
        repository.allMatches
    ) { groups, qCount, unplayedCount, matches ->
        QuadStats(
            totalGroups = groups.size,
            totalQuestions = qCount,
            totalUnplayed = unplayedCount,
            completedMatches = matches.count { it.session.isCompleted }
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        repository.userSettings,
        repository.activeMatch,
        baseStatsFlow
    ) { settings, activeMatch, stats ->
        HomeUiState(
            settings = settings,
            activeMatch = activeMatch,
            totalGroups = stats.totalGroups,
            totalQuestions = stats.totalQuestions,
            totalUnplayedQuestions = stats.totalUnplayed,
            completedMatchesCount = stats.completedMatches
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    val allMatches: StateFlow<List<MatchWithPlayers>> = repository.allMatches
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!uiState.value.settings.isDarkTheme)
        }
    }

    fun toggleMute() {
        viewModelScope.launch {
            repository.setMuted(!uiState.value.settings.isMuted)
        }
    }

    fun toggleVoiceAnnouncer() {
        viewModelScope.launch {
            repository.setVoiceAnnouncerEnabled(!uiState.value.settings.isVoiceAnnouncerEnabled)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setPreferredLanguage(language)
        }
    }

    fun discardMatch(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteMatch(sessionId)
        }
    }

    private data class QuadStats(
        val totalGroups: Int,
        val totalQuestions: Int,
        val totalUnplayed: Int,
        val completedMatches: Int
    )

    class Factory(private val repository: JawabBaaziRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
