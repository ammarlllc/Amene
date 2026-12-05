package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CodeEditorScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PdfReaderScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.SnippetsScreen
import com.example.ui.theme.CodeReadTheme
import com.example.viewmodel.EditorViewModel
import com.example.viewmodel.LibraryViewModel
import com.example.viewmodel.PdfReaderViewModel
import com.example.viewmodel.SnippetsViewModel

object Routes {
    const val LIBRARY = "library"
    const val EDITOR = "editor"
    const val SNIPPETS = "snippets"
    const val PDF_READER = "pdf_reader/{bookId}"

    fun pdfReader(bookId: String): String = "pdf_reader/$bookId"
}

private enum class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LIBRARY(Routes.LIBRARY, "Library", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    EDITOR(Routes.EDITOR, "Editor", Icons.Filled.Code, Icons.Outlined.Code),
    SNIPPETS(Routes.SNIPPETS, "Snippets", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as CodeReadApplication
        setContent {
            CodeReadApp(container = app.container)
        }
    }
}

@Composable
fun CodeReadApp(container: AppContainer) {
    val libraryViewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModel.Factory(container.libraryRepository, container.settingsDataStore)
    )
    val editorViewModel: EditorViewModel = viewModel(
        factory = EditorViewModel.Factory(
            container.codeExecutionRepository,
            container.snippetRepository,
            container.settingsDataStore
        )
    )
    val snippetsViewModel: SnippetsViewModel = viewModel(
        factory = SnippetsViewModel.Factory(container.snippetRepository)
    )

    val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val editorState by editorViewModel.uiState.collectAsStateWithLifecycle()
    val editorSettings by editorViewModel.settings.collectAsStateWithLifecycle()
    val snippetsState by snippetsViewModel.uiState.collectAsStateWithLifecycle()

    var showSettingsSheet by remember { mutableStateOf(false) }

    CodeReadTheme(darkTheme = libraryState.settings.darkThemeEnabled) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val isReaderRoute = currentRoute?.startsWith("pdf_reader/") == true

        fun navigateTopTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!isReaderRoute && !useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            TopTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (!isReaderRoute && useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            TopTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.LIBRARY,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        composable(Routes.LIBRARY) {
                            LibraryScreen(
                                uiState = libraryState,
                                onSearchQueryChange = libraryViewModel::onSearchQueryChange,
                                onCategorySelected = libraryViewModel::onCategorySelected,
                                onToggleBookmarksFilter = libraryViewModel::onToggleBookmarksFilter,
                                onToggleExtraLanguages = libraryViewModel::onToggleExtraLanguages,
                                onOpenBook = { bookId ->
                                    navController.navigate(Routes.pdfReader(bookId))
                                },
                                onToggleBookmark = { item ->
                                    libraryViewModel.toggleBookBookmark(item.book)
                                },
                                onImportPdf = { title, uri, language ->
                                    libraryViewModel.importCustomPdf(title, uri, language) { newBookId ->
                                        navController.navigate(Routes.pdfReader(newBookId))
                                    }
                                },
                                onOpenSettings = { showSettingsSheet = true },
                                onQuickOpenEditor = { lang ->
                                    editorViewModel.selectLanguage(lang)
                                    navigateTopTab(Routes.EDITOR)
                                }
                            )
                        }

                        composable(
                            route = Routes.PDF_READER,
                            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val bookId = backStackEntry.arguments?.getString("bookId").orEmpty()
                            val context = LocalContext.current.applicationContext
                            val readerViewModel: PdfReaderViewModel = viewModel(
                                factory = PdfReaderViewModel.Factory(
                                    context,
                                    container.libraryRepository,
                                    container.settingsDataStore
                                )
                            )
                            LaunchedEffect(bookId) {
                                readerViewModel.openBook(bookId)
                            }
                            val readerState by readerViewModel.uiState.collectAsStateWithLifecycle()

                            PdfReaderScreen(
                                uiState = readerState,
                                onBack = { navController.popBackStack() },
                                onNextPage = readerViewModel::nextPage,
                                onPreviousPage = readerViewModel::previousPage,
                                onGoToPage = readerViewModel::goToPage,
                                onToggleNightMode = readerViewModel::toggleNightMode,
                                onToggleCurrentPageBookmark = readerViewModel::toggleCurrentPageBookmark,
                                onToggleBookBookmark = readerViewModel::toggleBookBookmark,
                                onTryCode = { book ->
                                    editorViewModel.loadFromBookSample(
                                        language = book.language,
                                        sampleCode = book.tryCodeSample,
                                        bookTitle = book.title
                                    )
                                    navController.navigate(Routes.EDITOR) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(Routes.EDITOR) {
                            CodeEditorScreen(
                                uiState = editorState,
                                settings = editorSettings,
                                onSelectLanguage = { editorViewModel.selectLanguage(it) },
                                onCodeChange = editorViewModel::onCodeChange,
                                onInsertSymbol = editorViewModel::insertSymbol,
                                onStdinChange = editorViewModel::onStdinChange,
                                onRunCode = editorViewModel::runCode,
                                onResetTemplate = editorViewModel::resetToStarterTemplate,
                                onSelectConsoleTab = editorViewModel::selectConsoleTab,
                                onToggleConsoleExpanded = editorViewModel::toggleConsoleExpanded,
                                onAppendWebLog = editorViewModel::appendWebConsoleLog,
                                onSaveSnippet = editorViewModel::saveCurrentSnippet,
                                onDismissBanner = editorViewModel::clearStatusBanner,
                                onOpenSettings = { showSettingsSheet = true }
                            )
                        }

                        composable(Routes.SNIPPETS) {
                            SnippetsScreen(
                                uiState = snippetsState,
                                onSearchQueryChange = snippetsViewModel::onSearchQueryChange,
                                onLanguageSelected = snippetsViewModel::onLanguageSelected,
                                onOpenSnippet = { snippet ->
                                    editorViewModel.loadSnippet(snippet)
                                    navigateTopTab(Routes.EDITOR)
                                },
                                onUpdateSnippetMeta = snippetsViewModel::updateSnippetMeta,
                                onDeleteSnippet = snippetsViewModel::deleteSnippet,
                                onNewSnippetInEditor = { navigateTopTab(Routes.EDITOR) }
                            )
                        }
                    }
                }
            }
        }

        if (showSettingsSheet) {
            SettingsSheet(
                settings = libraryState.settings,
                onDismiss = { showSettingsSheet = false },
                onSelectProvider = libraryViewModel::updateProvider,
                onSaveJudge0Config = libraryViewModel::updateJudge0Config,
                onSavePistonUrl = libraryViewModel::updatePistonUrl,
                onToggleDarkTheme = libraryViewModel::setDarkTheme,
                onTogglePdfNightMode = libraryViewModel::setPdfNightModeDefault
            )
        }
    }
}
