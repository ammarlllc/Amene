package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.repository.LibraryRepository
import com.example.model.BookWithProgress
import com.example.model.CompilerProvider
import com.example.model.CompilerSettings
import com.example.model.LanguageSpec
import com.example.model.PdfBook
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val searchQuery: String = "",
    val selectedCategory: LanguageSpec? = null,
    val showBookmarksOnly: Boolean = false,
    val isExtraLanguagesExpanded: Boolean = false,
    val allBooks: List<BookWithProgress> = emptyList(),
    val filteredBooks: List<BookWithProgress> = emptyList(),
    val recentlyRead: List<BookWithProgress> = emptyList(),
    val bookmarkedBooks: List<BookWithProgress> = emptyList(),
    val settings: CompilerSettings = CompilerSettings()
)

class LibraryViewModel(
    private val libraryRepository: LibraryRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<LanguageSpec?>(null)
    private val showBookmarksOnly = MutableStateFlow(false)
    private val isExtraLanguagesExpanded = MutableStateFlow(false)

    val uiState: StateFlow<LibraryUiState> = combine(
        libraryRepository.observeLibrary(),
        searchQuery,
        selectedCategory,
        showBookmarksOnly,
        isExtraLanguagesExpanded,
        settingsDataStore.settingsFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val books = values[0] as List<BookWithProgress>
        val query = values[1] as String
        val category = values[2] as LanguageSpec?
        val bookmarksOnly = values[3] as Boolean
        val extraExpanded = values[4] as Boolean
        val settings = values[5] as CompilerSettings

        val filtered = books.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.book.title.contains(query, ignoreCase = true) ||
                item.book.subtitle.contains(query, ignoreCase = true) ||
                item.book.language.displayName.contains(query, ignoreCase = true) ||
                item.book.topics.any { it.contains(query, ignoreCase = true) }
            val matchesCategory = category == null || item.book.language == category
            val matchesBookmark = !bookmarksOnly || item.isBookmarked || item.bookmarkedPages.isNotEmpty()
            matchesQuery && matchesCategory && matchesBookmark
        }

        val recent = books
            .filter { it.lastReadAt > 0L }
            .sortedByDescending { it.lastReadAt }
            .take(6)

        val bookmarked = books.filter { it.isBookmarked || it.bookmarkedPages.isNotEmpty() }

        LibraryUiState(
            searchQuery = query,
            selectedCategory = category,
            showBookmarksOnly = bookmarksOnly,
            isExtraLanguagesExpanded = extraExpanded,
            allBooks = books,
            filteredBooks = filtered,
            recentlyRead = recent,
            bookmarkedBooks = bookmarked,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LibraryUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onCategorySelected(language: LanguageSpec?) {
        selectedCategory.value = language
        if (language != null && !language.isPrimaryCategory) {
            isExtraLanguagesExpanded.value = true
        }
    }

    fun onToggleBookmarksFilter() {
        showBookmarksOnly.value = !showBookmarksOnly.value
    }

    fun onToggleExtraLanguages() {
        isExtraLanguagesExpanded.value = !isExtraLanguagesExpanded.value
    }

    fun toggleBookBookmark(book: PdfBook) {
        viewModelScope.launch {
            libraryRepository.toggleBookBookmark(book)
        }
    }

    fun importCustomPdf(title: String, uriString: String, language: LanguageSpec, onImported: (String) -> Unit) {
        viewModelScope.launch {
            val id = libraryRepository.registerCustomPdf(title, uriString, language)
            onImported(id)
        }
    }

    fun updateProvider(provider: CompilerProvider) {
        viewModelScope.launch { settingsDataStore.updateProvider(provider) }
    }

    fun updateJudge0Config(url: String, key: String) {
        viewModelScope.launch { settingsDataStore.updateJudge0Config(url, key) }
    }

    fun updatePistonUrl(url: String) {
        viewModelScope.launch { settingsDataStore.updatePistonUrl(url) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setDarkTheme(enabled) }
    }

    fun setPdfNightModeDefault(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setPdfNightModeDefault(enabled) }
    }

    class Factory(
        private val libraryRepository: LibraryRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LibraryViewModel(libraryRepository, settingsDataStore) as T
        }
    }
}
