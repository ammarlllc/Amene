package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsDataStore
import com.example.data.repository.LibraryRepository
import com.example.model.BookWithProgress
import com.example.model.PdfBook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class PdfReaderUiState(
    val book: PdfBook? = null,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val currentBitmap: Bitmap? = null,
    val isLoading: Boolean = true,
    val isPageRendering: Boolean = false,
    val errorMessage: String? = null,
    val isNightMode: Boolean = true,
    val isBookBookmarked: Boolean = false,
    val bookmarkedPages: List<Int> = emptyList()
)

class PdfReaderViewModel(
    private val appContext: Context,
    private val libraryRepository: LibraryRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(PdfReaderUiState())
    val uiState: StateFlow<PdfReaderUiState> = _uiState.asStateFlow()

    private val renderMutex = Mutex()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private val pageCache = LinkedHashMap<Int, Bitmap>(6, 0.75f, true)

    fun openBook(bookId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val settings = settingsDataStore.settingsFlow.first()
            val bookWithProgress: BookWithProgress? = libraryRepository.observeBookProgress(bookId).first()
            if (bookWithProgress == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Unable to locate this PDF tutorial.")
                }
                return@launch
            }

            val book = bookWithProgress.book
            _uiState.update {
                it.copy(
                    book = book,
                    isNightMode = settings.pdfNightModeDefault,
                    isBookBookmarked = bookWithProgress.isBookmarked,
                    bookmarkedPages = bookWithProgress.bookmarkedPages
                )
            }

            val openResult = withContext(Dispatchers.IO) {
                runCatching {
                    closeRendererInternal()
                    val pfd = openParcelFileDescriptor(book)
                    val renderer = PdfRenderer(pfd)
                    fileDescriptor = pfd
                    pdfRenderer = renderer
                    renderer.pageCount
                }
            }

            openResult.onSuccess { count ->
                val safeTotal = count.coerceAtLeast(1)
                val startPage = bookWithProgress.lastPage.coerceIn(0, safeTotal - 1)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        totalPages = safeTotal,
                        currentPage = startPage
                    )
                }
                renderPage(startPage)
                libraryRepository.recordPageVisit(book, startPage, safeTotal)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Could not open PDF: ${err.localizedMessage ?: "Unsupported file"}"
                    )
                }
            }

            // Observe bookmark changes reactively
            launch {
                libraryRepository.observeBookProgress(bookId).collect { latest ->
                    if (latest != null) {
                        _uiState.update {
                            it.copy(
                                isBookBookmarked = latest.isBookmarked,
                                bookmarkedPages = latest.bookmarkedPages
                            )
                        }
                    }
                }
            }
        }
    }

    fun goToPage(pageIndex: Int) {
        val state = _uiState.value
        val book = state.book ?: return
        if (state.totalPages <= 0) return
        val target = pageIndex.coerceIn(0, state.totalPages - 1)
        if (target == state.currentPage && state.currentBitmap != null) return

        _uiState.update { it.copy(currentPage = target) }
        renderPage(target)
        viewModelScope.launch {
            libraryRepository.recordPageVisit(book, target, state.totalPages)
        }
    }

    fun nextPage() = goToPage(_uiState.value.currentPage + 1)

    fun previousPage() = goToPage(_uiState.value.currentPage - 1)

    fun toggleNightMode() {
        _uiState.update { it.copy(isNightMode = !it.isNightMode) }
    }

    fun toggleCurrentPageBookmark() {
        val state = _uiState.value
        val book = state.book ?: return
        viewModelScope.launch {
            libraryRepository.togglePageBookmark(book, state.currentPage, state.totalPages)
        }
    }

    fun toggleBookBookmark() {
        val book = _uiState.value.book ?: return
        viewModelScope.launch {
            libraryRepository.toggleBookBookmark(book)
        }
    }

    private fun renderPage(pageIndex: Int) {
        viewModelScope.launch {
            pageCache[pageIndex]?.let { cached ->
                if (!cached.isRecycled) {
                    _uiState.update { it.copy(currentBitmap = cached, isPageRendering = false) }
                    return@launch
                }
            }

            _uiState.update { it.copy(isPageRendering = true) }
            val bitmap = withContext(Dispatchers.IO) {
                renderMutex.withLock {
                    val renderer = pdfRenderer ?: return@withLock null
                    if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withLock null
                    renderer.openPage(pageIndex).use { page ->
                        val targetWidth = 1440
                        val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                        val targetHeight = (targetWidth * aspect).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(android.graphics.Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                }
            }

            if (bitmap != null) {
                if (pageCache.size >= 5) {
                    val oldestKey = pageCache.keys.firstOrNull()
                    if (oldestKey != null && oldestKey != pageIndex) {
                        pageCache.remove(oldestKey)
                    }
                }
                pageCache[pageIndex] = bitmap
                _uiState.update { it.copy(currentBitmap = bitmap, isPageRendering = false) }
            } else {
                _uiState.update { it.copy(isPageRendering = false) }
            }
        }
    }

    private fun openParcelFileDescriptor(book: PdfBook): ParcelFileDescriptor {
        if (!book.customUri.isNullOrBlank()) {
            val uri = Uri.parse(book.customUri)
            return appContext.contentResolver.openFileDescriptor(uri, "r")
                ?: throw IllegalStateException("Cannot open URI $uri")
        }
        val assetPath = book.assetPath ?: throw IllegalStateException("Missing PDF asset path")
        val cacheDir = File(appContext.cacheDir, "pdf_cache").apply { mkdirs() }
        val outFile = File(cacheDir, "${book.id}.pdf")
        if (!outFile.exists() || outFile.length() == 0L) {
            appContext.assets.open(assetPath).use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
        }
        return ParcelFileDescriptor.open(outFile, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    private fun closeRendererInternal() {
        pageCache.clear()
        runCatching { pdfRenderer?.close() }
        runCatching { fileDescriptor?.close() }
        pdfRenderer = null
        fileDescriptor = null
    }

    override fun onCleared() {
        super.onCleared()
        closeRendererInternal()
    }

    class Factory(
        private val appContext: Context,
        private val libraryRepository: LibraryRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PdfReaderViewModel(appContext, libraryRepository, settingsDataStore) as T
        }
    }
}
