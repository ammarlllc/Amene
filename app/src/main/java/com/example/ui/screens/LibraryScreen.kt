package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BookWithProgress
import com.example.model.LanguageSpec
import com.example.ui.components.LanguageBadge
import com.example.viewmodel.LibraryUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (LanguageSpec?) -> Unit,
    onToggleBookmarksFilter: () -> Unit,
    onToggleExtraLanguages: () -> Unit,
    onOpenBook: (String) -> Unit,
    onToggleBookmark: (BookWithProgress) -> Unit,
    onImportPdf: (title: String, uri: String, language: LanguageSpec) -> Unit,
    onOpenSettings: () -> Unit,
    onQuickOpenEditor: (LanguageSpec) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingImportUri by remember { mutableStateOf<Pair<String, String>?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val fileName = resolveFileName(context, uri)
            pendingImportUri = fileName to uri.toString()
        }
    }

    val isFiltering = uiState.searchQuery.isNotBlank() ||
        uiState.selectedCategory != null ||
        uiState.showBookmarksOnly

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "CodeRead IDE",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Offline Study & Multi-Lang Compiler",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            actions = {
                OutlinedButton(
                    onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("import_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Import local PDF",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("PDF", style = MaterialTheme.typography.labelLarge)
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Compiler and theme settings"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            item {
                LibraryHeroBanner(
                    totalBooks = uiState.allBooks.size,
                    bookmarkedCount = uiState.bookmarkedBooks.size,
                    onOpenPlayground = { onQuickOpenEditor(LanguageSpec.PYTHON) }
                )
            }

            // Search & Filter Bar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input"),
                        placeholder = { Text("Search tutorials, topics, or languages...") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Search")
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = uiState.selectedCategory == null && !uiState.showBookmarksOnly,
                            onClick = {
                                onCategorySelected(null)
                                if (uiState.showBookmarksOnly) onToggleBookmarksFilter()
                            },
                            label = { Text("All") },
                            modifier = Modifier.testTag("filter_all")
                        )
                        FilterChip(
                            selected = uiState.showBookmarksOnly,
                            onClick = onToggleBookmarksFilter,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Bookmarks (${uiState.bookmarkedBooks.size})") },
                            modifier = Modifier.testTag("filter_bookmarks")
                        )
                        LanguageSpec.entries.forEach { lang ->
                            FilterChip(
                                selected = uiState.selectedCategory == lang,
                                onClick = {
                                    onCategorySelected(if (uiState.selectedCategory == lang) null else lang)
                                },
                                label = { Text(lang.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = lang.accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = lang.accentColor
                                ),
                                modifier = Modifier.testTag("filter_${lang.id}")
                            )
                        }
                    }
                }
            }

            // Recently Read Section
            if (!isFiltering && uiState.recentlyRead.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Recently Read",
                        icon = { Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.recentlyRead, key = { "recent_${it.book.id}" }) { item ->
                            RecentBookCard(
                                item = item,
                                onClick = { onOpenBook(item.book.id) }
                            )
                        }
                    }
                }
            }

            // Bookmarks Section
            if (!isFiltering && uiState.bookmarkedBooks.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Bookmarks",
                        icon = { Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.bookmarkedBooks, key = { "bm_${it.book.id}" }) { item ->
                            BookmarkQuickCard(
                                item = item,
                                onClick = { onOpenBook(item.book.id) }
                            )
                        }
                    }
                }
            }

            if (isFiltering) {
                if (uiState.filteredBooks.isEmpty()) {
                    item {
                        EmptySearchState(
                            onReset = {
                                onSearchQueryChange("")
                                onCategorySelected(null)
                                if (uiState.showBookmarksOnly) onToggleBookmarksFilter()
                            }
                        )
                    }
                } else {
                    item {
                        SectionHeader(
                            title = "Matching Tutorials (${uiState.filteredBooks.size})",
                            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        )
                    }
                    items(uiState.filteredBooks, key = { "filtered_${it.book.id}" }) { item ->
                        PdfBookCard(
                            item = item,
                            onClick = { onOpenBook(item.book.id) },
                            onToggleBookmark = { onToggleBookmark(item) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
                // Primary Categories: Python, Go (Golang), HTML
                val primaryLangs = listOf(LanguageSpec.PYTHON, LanguageSpec.GO, LanguageSpec.HTML)
                primaryLangs.forEach { lang ->
                    val booksForLang = uiState.allBooks.filter { it.book.language == lang }
                    if (booksForLang.isNotEmpty()) {
                        item(key = "header_${lang.id}") {
                            CategoryHeader(
                                language = lang,
                                count = booksForLang.size,
                                onPracticeClick = { onQuickOpenEditor(lang) }
                            )
                        }
                        items(booksForLang, key = { it.book.id }) { item ->
                            PdfBookCard(
                                item = item,
                                onClick = { onOpenBook(item.book.id) },
                                onToggleBookmark = { onToggleBookmark(item) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                // Expandable Section for Additional Languages (C++, Java, JavaScript)
                val extraLangs = listOf(LanguageSpec.CPP, LanguageSpec.JAVA, LanguageSpec.JAVASCRIPT)
                val extraBooks = uiState.allBooks.filter { it.book.language in extraLangs }
                item(key = "extra_languages_toggle") {
                    ExpandableLanguagesHeader(
                        expanded = uiState.isExtraLanguagesExpanded,
                        totalBooks = extraBooks.size,
                        onToggle = onToggleExtraLanguages
                    )
                }

                item(key = "extra_languages_body") {
                    AnimatedVisibility(
                        visible = uiState.isExtraLanguagesExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            extraLangs.forEach { lang ->
                                val booksForLang = uiState.allBooks.filter { it.book.language == lang }
                                if (booksForLang.isNotEmpty()) {
                                    CategoryHeader(
                                        language = lang,
                                        count = booksForLang.size,
                                        onPracticeClick = { onQuickOpenEditor(lang) }
                                    )
                                    booksForLang.forEach { item ->
                                        PdfBookCard(
                                            item = item,
                                            onClick = { onOpenBook(item.book.id) },
                                            onToggleBookmark = { onToggleBookmark(item) },
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Choose language tag for user-imported local PDF
    pendingImportUri?.let { (fileName, uriString) ->
        var chosenLang by remember { mutableStateOf(LanguageSpec.PYTHON) }
        AlertDialog(
            onDismissRequest = { pendingImportUri = null },
            title = { Text("Import Local PDF") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = fileName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Select the programming language associated with this PDF (for 'Try Code' quick launch):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageSpec.entries.forEach { lang ->
                            FilterChip(
                                selected = chosenLang == lang,
                                onClick = { chosenLang = lang },
                                label = { Text(lang.shortLabel) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onImportPdf(fileName, uriString, chosenLang)
                        pendingImportUri = null
                    }
                ) {
                    Text("Import & Open")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportUri = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LibraryHeroBanner(
    totalBooks: Int,
    bookmarkedCount: Int,
    onOpenPlayground: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenPlayground)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_library_hero_1796437220637),
            contentDescription = "Developer study workspace banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xE60B0F17),
                            Color(0x990B0F17),
                            Color(0x400B0F17)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "$totalBooks Offline Guides  •  $bookmarkedCount Bookmarked",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Column {
                Text(
                    text = "Read Docs. Compile Live.",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap any guide to study offline or jump straight into the IDE.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        icon()
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CategoryHeader(
    language: LanguageSpec,
    count: Int,
    onPracticeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LanguageBadge(language = language)
            Text(
                text = language.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "($count)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onPracticeClick) {
            Text("Open ${language.shortLabel} IDE")
        }
    }
}

@Composable
private fun ExpandableLanguagesHeader(
    expanded: Boolean,
    totalBooks: Int,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onToggle)
            .testTag("expand_extra_languages"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "More Languages",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "C++, Java, JavaScript • $totalBooks offline guides",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Collapse additional languages" else "Expand additional languages",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun RecentBookCard(
    item: BookWithProgress,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(210.dp)
            .clickable(onClick = onClick)
            .testTag("recent_book_${item.book.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageBadge(language = item.book.language)
                Text(
                    text = "P.${item.lastPage + 1}/${item.totalPages}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = item.book.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            LinearProgressIndicator(
                progress = { item.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = item.book.language.accentColor
            )
        }
    }
}

@Composable
private fun BookmarkQuickCard(
    item: BookWithProgress,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(195.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageBadge(language = item.book.language)
                Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = item.book.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val pagesText = if (item.bookmarkedPages.isNotEmpty()) {
                "Pages: ${item.bookmarkedPages.joinToString(", ") { (it + 1).toString() }}"
            } else {
                "Bookmarked guide"
            }
            Text(
                text = pagesText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PdfBookCard(
    item: BookWithProgress,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("book_card_${item.book.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguageBadge(language = item.book.language)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${item.book.level} • ${item.totalPages}p",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (item.lastReadAt > 0L) {
                        Text(
                            text = "Page ${item.lastPage + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = item.book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = item.book.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_toggle_${item.book.id}")
            ) {
                Icon(
                    imageVector = if (item.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = if (item.isBookmarked) "Remove bookmark" else "Bookmark tutorial",
                    tint = if (item.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptySearchState(onReset: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = "No matching tutorials found",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Try clearing your search or category filter, or import your own PDF.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onReset) {
            Text("Reset Filters")
        }
    }
}

private fun resolveFileName(context: android.content.Context, uri: Uri): String {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIdx >= 0 && cursor.moveToFirst()) {
            return cursor.getString(nameIdx) ?: "Imported.pdf"
        }
    }
    return uri.lastPathSegment ?: "Imported.pdf"
}
