package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SnippetEntity
import com.example.data.repository.SnippetRepository
import com.example.model.LanguageSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SnippetsUiState(
    val searchQuery: String = "",
    val selectedLanguage: LanguageSpec? = null,
    val snippets: List<SnippetEntity> = emptyList()
)

class SnippetsViewModel(
    private val snippetRepository: SnippetRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedLanguage = MutableStateFlow<LanguageSpec?>(null)

    val uiState: StateFlow<SnippetsUiState> = combine(
        snippetRepository.allSnippets,
        searchQuery,
        selectedLanguage
    ) { all, query, lang ->
        val filtered = all.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.code.contains(query, ignoreCase = true) ||
                item.notes.contains(query, ignoreCase = true)
            val matchesLang = lang == null || item.languageId.equals(lang.id, ignoreCase = true)
            matchesQuery && matchesLang
        }
        SnippetsUiState(
            searchQuery = query,
            selectedLanguage = lang,
            snippets = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SnippetsUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onLanguageSelected(language: LanguageSpec?) {
        selectedLanguage.value = language
    }

    fun deleteSnippet(id: Long) {
        viewModelScope.launch { snippetRepository.deleteSnippet(id) }
    }

    fun updateSnippetMeta(snippet: SnippetEntity, newTitle: String, newNotes: String) {
        viewModelScope.launch {
            snippetRepository.saveSnippet(
                id = snippet.id,
                title = newTitle,
                language = LanguageSpec.fromId(snippet.languageId),
                code = snippet.code,
                stdin = snippet.stdin,
                notes = newNotes
            )
        }
    }

    class Factory(
        private val snippetRepository: SnippetRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SnippetsViewModel(snippetRepository) as T
        }
    }
}
