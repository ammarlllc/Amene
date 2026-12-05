package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerSettings
import com.example.model.ExecutionState
import com.example.model.LanguageSpec
import com.example.ui.components.CodeEditorPanel
import com.example.ui.components.HtmlPreviewWebView
import com.example.ui.components.LanguageBadge
import com.example.ui.components.SymbolToolbar
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.ConsoleTab
import com.example.viewmodel.EditorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeEditorScreen(
    uiState: EditorUiState,
    settings: CompilerSettings,
    onSelectLanguage: (LanguageSpec) -> Unit,
    onCodeChange: (TextFieldValue) -> Unit,
    onInsertSymbol: (String) -> Unit,
    onStdinChange: (String) -> Unit,
    onRunCode: () -> Unit,
    onResetTemplate: () -> Unit,
    onSelectConsoleTab: (ConsoleTab) -> Unit,
    onToggleConsoleExpanded: () -> Unit,
    onAppendWebLog: (String) -> Unit,
    onSaveSnippet: (title: String, notes: String, overwrite: Boolean) -> Unit,
    onDismissBanner: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var langMenuExpanded by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        TopAppBar(
            title = {
                Box {
                    Surface(
                        onClick = { langMenuExpanded = true },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.testTag("language_selector_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LanguageBadge(language = uiState.language)
                            Text(
                                text = uiState.language.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Select language")
                        }
                    }

                    DropdownMenu(
                        expanded = langMenuExpanded,
                        onDismissRequest = { langMenuExpanded = false }
                    ) {
                        LanguageSpec.entries.forEach { lang ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        LanguageBadge(language = lang)
                                        Column {
                                            Text(lang.displayName, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = if (lang.isOfflineWeb) "100% Offline WebView" else settings.provider.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    langMenuExpanded = false
                                    onSelectLanguage(lang)
                                }
                            )
                        }
                    }
                }
            },
            actions = {
                IconButton(
                    onClick = onResetTemplate,
                    modifier = Modifier.testTag("reset_template_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset to Hello World template")
                }
                IconButton(
                    onClick = { showSaveDialog = true },
                    modifier = Modifier.testTag("save_snippet_button")
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save snippet offline")
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Compiler settings")
                }

                val isRunning = uiState.executionState is ExecutionState.Running
                Button(
                    onClick = onRunCode,
                    enabled = !isRunning,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldTertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("run_code_button")
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Run code",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isRunning) "Running" else "Run",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        AnimatedVisibility(visible = uiState.statusBanner != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.statusBanner.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissBanner, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Dismiss notice",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Main Code Editor Area
        Box(
            modifier = Modifier
                .weight(if (uiState.isConsoleExpanded) 0.56f else 1f)
                .fillMaxWidth()
        ) {
            CodeEditorPanel(
                codeField = uiState.codeField,
                language = uiState.language,
                onCodeChange = onCodeChange
            )
        }

        // Quick-access Symbol Toolbar above keyboard / console
        SymbolToolbar(onInsertSymbol = onInsertSymbol)

        // Console / Output / Stdin / Offline WebView Panel
        ConsolePanel(
            uiState = uiState,
            onStdinChange = onStdinChange,
            onSelectTab = onSelectConsoleTab,
            onToggleExpanded = onToggleConsoleExpanded,
            onAppendWebLog = onAppendWebLog,
            modifier = if (uiState.isConsoleExpanded) {
                Modifier
                    .weight(0.44f)
                    .fillMaxWidth()
            } else {
                Modifier.fillMaxWidth()
            }
        )
    }

    if (showSaveDialog) {
        SaveSnippetDialog(
            initialTitle = uiState.activeSnippetTitle.ifBlank { "${uiState.language.displayName} Practice" },
            hasExisting = uiState.activeSnippetId != null,
            onDismiss = { showSaveDialog = false },
            onSave = { title, notes, overwrite ->
                onSaveSnippet(title, notes, overwrite)
                showSaveDialog = false
            }
        )
    }
}

@Composable
private fun ConsolePanel(
    uiState: EditorUiState,
    onStdinChange: (String) -> Unit,
    onSelectTab: (ConsoleTab) -> Unit,
    onToggleExpanded: () -> Unit,
    onAppendWebLog: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.language.isOfflineWeb) {
                        ConsoleTabPill(
                            label = "Live Web",
                            selected = uiState.activeConsoleTab == ConsoleTab.WEB_PREVIEW,
                            onClick = { onSelectTab(ConsoleTab.WEB_PREVIEW) }
                        )
                    }
                    ConsoleTabPill(
                        label = "Output",
                        selected = uiState.activeConsoleTab == ConsoleTab.OUTPUT,
                        onClick = { onSelectTab(ConsoleTab.OUTPUT) }
                    )
                    if (!uiState.language.isOfflineWeb) {
                        ConsoleTabPill(
                            label = "Stdin",
                            selected = uiState.activeConsoleTab == ConsoleTab.STDIN,
                            onClick = { onSelectTab(ConsoleTab.STDIN) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExecutionStatusBadge(uiState.executionState)
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("toggle_console_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isConsoleExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                            contentDescription = if (uiState.isConsoleExpanded) "Collapse console" else "Expand console"
                        )
                    }
                }
            }

            if (uiState.isConsoleExpanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                ) {
                    when (uiState.activeConsoleTab) {
                        ConsoleTab.WEB_PREVIEW -> {
                            HtmlPreviewWebView(
                                htmlContent = uiState.codeField.text,
                                renderVersion = uiState.webRenderVersion,
                                onConsoleLog = onAppendWebLog,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("offline_webview_preview")
                            )
                        }
                        ConsoleTab.STDIN -> {
                            OutlinedTextField(
                                value = uiState.stdin,
                                onValueChange = onStdinChange,
                                placeholder = { Text("Enter standard input (stdin) lines passed to program...") },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                                    .testTag("stdin_input")
                            )
                        }
                        ConsoleTab.OUTPUT -> {
                            OutputConsoleView(
                                state = uiState.executionState,
                                webLogs = uiState.webConsoleLogs,
                                isWeb = uiState.language.isOfflineWeb
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ExecutionStatusBadge(state: ExecutionState) {
    val (text, color) = when (state) {
        is ExecutionState.Idle -> "Ready" to MaterialTheme.colorScheme.onSurfaceVariant
        is ExecutionState.Running -> "Running..." to AmberWarning
        is ExecutionState.Success -> {
            if (state.exitCode == 0) {
                val time = if (state.durationMs > 0) " • ${state.durationMs}ms" else " • Offline"
                "OK$time" to EmeraldTertiary
            } else {
                "Exit ${state.exitCode}" to CoralError
            }
        }
        is ExecutionState.Error -> (if (state.isTimeout) "Timeout" else "Error") to CoralError
    }

    Text(
        text = text,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = color
    )
}

@Composable
private fun OutputConsoleView(
    state: ExecutionState,
    webLogs: List<String>,
    isWeb: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .testTag("console_output_text"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isWeb && webLogs.isNotEmpty()) {
            Text(
                text = "WebView Console:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = webLogs.joinToString("\n"),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        when (state) {
            is ExecutionState.Idle -> {
                Text(
                    text = if (isWeb) "Tap Run to refresh the offline HTML/CSS/JS WebView."
                    else "Tap Run to compile and execute your code.",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is ExecutionState.Running -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Executing on ${state.providerName}...",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        color = AmberWarning
                    )
                }
            }
            is ExecutionState.Success -> {
                Text(
                    text = "Engine: ${state.providerName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.compileOutput.isNotBlank()) {
                    Text(
                        text = "Compiler Output:\n${state.compileOutput.trimEnd()}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        color = AmberWarning
                    )
                }
                if (state.stdout.isNotBlank()) {
                    Text(
                        text = state.stdout.trimEnd(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = EmeraldTertiary
                    )
                }
                if (state.stderr.isNotBlank()) {
                    Text(
                        text = "Stderr:\n${state.stderr.trimEnd()}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        color = CoralError
                    )
                }
                if (state.stdout.isBlank() && state.stderr.isBlank() && state.compileOutput.isBlank()) {
                    Text(
                        text = "(Program finished with exit code ${state.exitCode} and no output)",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            is ExecutionState.Error -> {
                Text(
                    text = state.message,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CoralError
                )
                if (state.details.isNotBlank()) {
                    Text(
                        text = state.details,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveSnippetDialog(
    initialTitle: String,
    hasExisting: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, notes: String, overwrite: Boolean) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var notes by remember { mutableStateOf("") }
    var overwrite by remember { mutableStateOf(hasExisting) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Snippet Offline") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Snippet Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (hasExisting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { overwrite = !overwrite }
                    ) {
                        Checkbox(checked = overwrite, onCheckedChange = { overwrite = it })
                        Text("Update existing snippet", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, notes, overwrite) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
