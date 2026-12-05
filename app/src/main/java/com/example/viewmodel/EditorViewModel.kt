package com.example.viewmodel

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.local.SnippetEntity
import com.example.data.remote.CodeExecutionRepository
import com.example.data.repository.SnippetRepository
import com.example.model.CompilerSettings
import com.example.model.ExecutionState
import com.example.model.LanguageSpec
import com.example.ui.components.AutoIndentHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ConsoleTab {
    OUTPUT, STDIN, WEB_PREVIEW
}

data class EditorUiState(
    val language: LanguageSpec = LanguageSpec.PYTHON,
    val codeField: TextFieldValue = TextFieldValue(LanguageSpec.PYTHON.starterTemplate),
    val stdin: String = "",
    val activeSnippetId: Long? = null,
    val activeSnippetTitle: String = "",
    val executionState: ExecutionState = ExecutionState.Idle,
    val activeConsoleTab: ConsoleTab = ConsoleTab.OUTPUT,
    val isConsoleExpanded: Boolean = true,
    val webRenderVersion: Int = 1,
    val webConsoleLogs: List<String> = emptyList(),
    val statusBanner: String? = null
)

class EditorViewModel(
    private val executionRepository: CodeExecutionRepository,
    private val snippetRepository: SnippetRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    val settings: StateFlow<CompilerSettings> = settingsDataStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CompilerSettings())

    fun selectLanguage(language: LanguageSpec, loadTemplateIfUnmodified: Boolean = true) {
        val current = _uiState.value
        val isCurrentlyTemplate = LanguageSpec.entries.any {
            it.starterTemplate.trim() == current.codeField.text.trim()
        }
        val nextCode = if (loadTemplateIfUnmodified && (current.codeField.text.isBlank() || isCurrentlyTemplate)) {
            TextFieldValue(language.starterTemplate, TextRange(language.starterTemplate.length))
        } else {
            current.codeField
        }
        _uiState.update {
            it.copy(
                language = language,
                codeField = nextCode,
                executionState = ExecutionState.Idle,
                activeConsoleTab = if (language.isOfflineWeb) ConsoleTab.WEB_PREVIEW else ConsoleTab.OUTPUT,
                webRenderVersion = if (language.isOfflineWeb) it.webRenderVersion + 1 else it.webRenderVersion,
                activeSnippetId = if (loadTemplateIfUnmodified && isCurrentlyTemplate) null else it.activeSnippetId
            )
        }
    }

    fun resetToStarterTemplate() {
        val lang = _uiState.value.language
        _uiState.update {
            it.copy(
                codeField = TextFieldValue(lang.starterTemplate, TextRange(lang.starterTemplate.length)),
                activeSnippetId = null,
                activeSnippetTitle = "",
                executionState = ExecutionState.Idle,
                webRenderVersion = if (lang.isOfflineWeb) it.webRenderVersion + 1 else it.webRenderVersion
            )
        }
    }

    fun loadFromBookSample(language: LanguageSpec, sampleCode: String, bookTitle: String) {
        val codeToLoad = sampleCode.ifBlank { language.starterTemplate }
        _uiState.update {
            it.copy(
                language = language,
                codeField = TextFieldValue(codeToLoad, TextRange(codeToLoad.length)),
                activeSnippetId = null,
                activeSnippetTitle = "",
                executionState = ExecutionState.Idle,
                activeConsoleTab = if (language.isOfflineWeb) ConsoleTab.WEB_PREVIEW else ConsoleTab.OUTPUT,
                isConsoleExpanded = true,
                webRenderVersion = if (language.isOfflineWeb) it.webRenderVersion + 1 else it.webRenderVersion,
                statusBanner = "Loaded example from $bookTitle"
            )
        }
    }

    fun loadSnippet(snippet: SnippetEntity) {
        val lang = LanguageSpec.fromId(snippet.languageId)
        _uiState.update {
            it.copy(
                language = lang,
                codeField = TextFieldValue(snippet.code, TextRange(snippet.code.length)),
                stdin = snippet.stdin,
                activeSnippetId = snippet.id,
                activeSnippetTitle = snippet.title,
                executionState = ExecutionState.Idle,
                activeConsoleTab = if (lang.isOfflineWeb) ConsoleTab.WEB_PREVIEW else ConsoleTab.OUTPUT,
                webRenderVersion = if (lang.isOfflineWeb) it.webRenderVersion + 1 else it.webRenderVersion,
                statusBanner = "Opened \"${snippet.title}\""
            )
        }
    }

    fun onCodeChange(newValue: TextFieldValue) {
        val oldValue = _uiState.value.codeField
        val processed = AutoIndentHelper.applyAutoIndentIfNewline(oldValue, newValue)
        _uiState.update { it.copy(codeField = processed) }
    }

    fun insertSymbol(symbol: String) {
        _uiState.update { state ->
            state.copy(codeField = AutoIndentHelper.insertSymbol(state.codeField, symbol))
        }
    }

    fun onStdinChange(newStdin: String) {
        _uiState.update { it.copy(stdin = newStdin) }
    }

    fun selectConsoleTab(tab: ConsoleTab) {
        _uiState.update { it.copy(activeConsoleTab = tab, isConsoleExpanded = true) }
    }

    fun toggleConsoleExpanded() {
        _uiState.update { it.copy(isConsoleExpanded = !it.isConsoleExpanded) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun appendWebConsoleLog(logLine: String) {
        _uiState.update { state ->
            state.copy(webConsoleLogs = (state.webConsoleLogs + logLine).takeLast(40))
        }
    }

    fun runCode() {
        val state = _uiState.value
        if (state.language.isOfflineWeb) {
            _uiState.update {
                it.copy(
                    isConsoleExpanded = true,
                    activeConsoleTab = ConsoleTab.WEB_PREVIEW,
                    webConsoleLogs = emptyList(),
                    webRenderVersion = it.webRenderVersion + 1,
                    executionState = ExecutionState.Success(
                        stdout = "Rendered HTML/CSS/JS offline inside embedded WebView.",
                        stderr = "",
                        compileOutput = "",
                        exitCode = 0,
                        durationMs = 0L,
                        providerName = "Offline WebView"
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            val currentSettings = settingsDataStore.settingsFlow.first()
            _uiState.update {
                it.copy(
                    isConsoleExpanded = true,
                    activeConsoleTab = ConsoleTab.OUTPUT,
                    executionState = ExecutionState.Running(currentSettings.provider.displayName)
                )
            }
            val result = executionRepository.executeCode(
                language = state.language,
                code = state.codeField.text,
                stdin = state.stdin,
                settings = currentSettings
            )
            _uiState.update { it.copy(executionState = result) }
        }
    }

    fun saveCurrentSnippet(title: String, notes: String, overwriteExisting: Boolean) {
        val state = _uiState.value
        viewModelScope.launch {
            val targetId = if (overwriteExisting) state.activeSnippetId else null
            val savedId = snippetRepository.saveSnippet(
                id = targetId,
                title = title,
                language = state.language,
                code = state.codeField.text,
                stdin = state.stdin,
                notes = notes
            )
            _uiState.update {
                it.copy(
                    activeSnippetId = savedId,
                    activeSnippetTitle = title.ifBlank { "${state.language.displayName} Snippet" },
                    statusBanner = "Saved snippet offline"
                )
            }
        }
    }

    class Factory(
        private val executionRepository: CodeExecutionRepository,
        private val snippetRepository: SnippetRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditorViewModel(executionRepository, snippetRepository, settingsDataStore) as T
        }
    }
}
