package com.example.ui.packs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppLanguage
import com.example.data.local.CategoryGroupEntity
import com.example.data.local.GroupWithCount
import com.example.data.local.QuestionType
import com.example.data.local.QuestionWithAnswers
import com.example.data.repository.JawabBaaziRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PackStudioFeedback(
    val message: String,
    val isError: Boolean = false
)

class PackStudioViewModel(
    private val repository: JawabBaaziRepository
) : ViewModel() {

    val groupsWithCounts: StateFlow<List<GroupWithCount>> = repository.groupsWithCounts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedGroupId = MutableStateFlow<Long?>(null)
    val selectedGroupId: StateFlow<Long?> = _selectedGroupId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _languageFilter = MutableStateFlow<AppLanguage?>(null)
    val languageFilter: StateFlow<AppLanguage?> = _languageFilter.asStateFlow()

    private val _feedback = MutableStateFlow<PackStudioFeedback?>(null)
    val feedback: StateFlow<PackStudioFeedback?> = _feedback.asStateFlow()

    private val _exportedJson = MutableStateFlow<Pair<String, String>?>(null)
    val exportedJson: StateFlow<Pair<String, String>?> = _exportedJson.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedGroupQuestions: StateFlow<List<QuestionWithAnswers>> = _selectedGroupId
        .flatMapLatest { groupId ->
            if (groupId == null) flowOf(emptyList())
            else repository.observeQuestionsForGroup(groupId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectGroup(groupId: Long?) {
        _selectedGroupId.value = groupId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setLanguageFilter(language: AppLanguage?) {
        _languageFilter.value = language
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun clearExportedJson() {
        _exportedJson.value = null
    }

    fun resetAllHistory() {
        viewModelScope.launch {
            repository.resetAllQuestionHistory()
            _feedback.value = PackStudioFeedback("Question history reset. All questions are fresh again.")
        }
    }

    fun resetGroupHistory(group: CategoryGroupEntity) {
        viewModelScope.launch {
            repository.resetGroupQuestionHistory(group.id)
            _feedback.value = PackStudioFeedback("Reset play history for \"${group.name}\".")
        }
    }

    fun createGroup(name: String, description: String, iconKey: String) {
        if (name.trim().isEmpty()) {
            _feedback.value = PackStudioFeedback("Group name cannot be empty.", isError = true)
            return
        }
        viewModelScope.launch {
            val id = repository.createCustomGroup(name, description, iconKey)
            _selectedGroupId.value = id
            _feedback.value = PackStudioFeedback("Created custom group \"$name\".")
        }
    }

    fun deleteCustomGroup(group: CategoryGroupEntity) {
        viewModelScope.launch {
            repository.deleteCustomGroup(group)
            if (_selectedGroupId.value == group.id) {
                _selectedGroupId.value = null
            }
            _feedback.value = PackStudioFeedback("Deleted custom group \"${group.name}\".")
        }
    }

    fun saveQuestion(
        questionId: Long = 0,
        groupId: Long,
        type: QuestionType,
        language: AppLanguage,
        promptText: String,
        directAnswer: String,
        basePoints: Int,
        answers: List<Triple<String, Int, String>>
    ) {
        if (promptText.trim().isEmpty()) {
            _feedback.value = PackStudioFeedback("Question prompt is required.", isError = true)
            return
        }
        if (type == QuestionType.DIRECT_QA && directAnswer.trim().isEmpty()) {
            _feedback.value = PackStudioFeedback("Direct answer is required for Direct Q&A.", isError = true)
            return
        }
        if (type != QuestionType.DIRECT_QA && answers.size < 3) {
            _feedback.value = PackStudioFeedback("Add at least 3 ranked answers.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.saveQuestion(
                questionId = questionId,
                groupId = groupId,
                type = type,
                language = language,
                promptText = promptText,
                directAnswer = directAnswer,
                basePoints = basePoints,
                answers = answers
            )
            _feedback.value = PackStudioFeedback(
                if (questionId == 0L) "Question added to group." else "Question updated."
            )
        }
    }

    fun deleteQuestion(questionId: Long) {
        viewModelScope.launch {
            repository.deleteQuestion(questionId)
            _feedback.value = PackStudioFeedback("Question removed.")
        }
    }

    fun exportGroup(group: CategoryGroupEntity) {
        viewModelScope.launch {
            val json = repository.exportGroupAsJson(group.id)
            if (json != null) {
                _exportedJson.value = group.name to json
            } else {
                _feedback.value = PackStudioFeedback("Failed to export pack.", isError = true)
            }
        }
    }

    fun importPackJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importPackFromJson(rawJson)
            result.fold(
                onSuccess = { newGroupId ->
                    _selectedGroupId.value = newGroupId
                    _feedback.value = PackStudioFeedback("Pack imported successfully.")
                },
                onFailure = { err ->
                    _feedback.value = PackStudioFeedback(
                        err.message ?: "Invalid JSON pack format.",
                        isError = true
                    )
                }
            )
        }
    }

    class Factory(private val repository: JawabBaaziRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PackStudioViewModel(repository) as T
        }
    }
}
