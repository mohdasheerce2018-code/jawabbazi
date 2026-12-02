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
    val completedMatchesCount: Int = 0
)

class HomeViewModel(
    private val repository: JawabBaaziRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.userSettings,
        repository.activeMatch,
        repository.groupsWithCounts,
        repository.totalQuestionCount,
        repository.allMatches
    ) { settings, activeMatch, groups, qCount, matches ->
        HomeUiState(
            settings = settings,
            activeMatch = activeMatch,
            totalGroups = groups.size,
            totalQuestions = qCount,
            completedMatchesCount = matches.count { it.session.isCompleted }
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

    class Factory(private val repository: JawabBaaziRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
