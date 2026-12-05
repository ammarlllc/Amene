package com.example.data.repository

import com.example.data.catalog.LibraryCatalog
import com.example.data.local.BookProgressDao
import com.example.data.local.BookProgressEntity
import com.example.model.BookWithProgress
import com.example.model.LanguageSpec
import com.example.model.PdfBook
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LibraryRepository(private val bookProgressDao: BookProgressDao) {

    fun observeLibrary(): Flow<List<BookWithProgress>> {
        return bookProgressDao.observeAllProgress().map { progressList ->
            val progressMap = progressList.associateBy { it.bookId }

            val bundledWithProgress = LibraryCatalog.bundledBooks.map { book ->
                val p = progressMap[book.id]
                BookWithProgress(
                    book = book,
                    lastPage = p?.lastPage ?: 0,
                    totalPages = p?.totalPages ?: book.pageCountEstimate,
                    isBookmarked = p?.isBookmarked ?: false,
                    bookmarkedPages = parsePagesCsv(p?.bookmarkedPagesCsv),
                    lastReadAt = p?.lastReadAt ?: 0L
                )
            }

            // Include user-imported custom local PDFs stored in Room
            val bundledIds = LibraryCatalog.bundledBooks.map { it.id }.toSet()
            val customBooks = progressList
                .filter { it.bookId !in bundledIds && !it.customUri.isNullOrBlank() }
                .map { p ->
                    val lang = LanguageSpec.fromId(p.languageId)
                    BookWithProgress(
                        book = PdfBook(
                            id = p.bookId,
                            title = p.title,
                            subtitle = "Imported Local PDF",
                            language = lang,
                            assetPath = null,
                            customUri = p.customUri,
                            pageCountEstimate = p.totalPages,
                            level = "Custom",
                            topics = listOf("Local PDF"),
                            tryCodeSample = lang.starterTemplate
                        ),
                        lastPage = p.lastPage,
                        totalPages = p.totalPages,
                        isBookmarked = p.isBookmarked,
                        bookmarkedPages = parsePagesCsv(p.bookmarkedPagesCsv),
                        lastReadAt = p.lastReadAt
                    )
                }

            bundledWithProgress + customBooks
        }
    }

    fun observeBookProgress(bookId: String): Flow<BookWithProgress?> {
        return bookProgressDao.observeBookProgress(bookId).map { p ->
            val bundled = LibraryCatalog.findById(bookId)
            if (bundled != null) {
                BookWithProgress(
                    book = bundled,
                    lastPage = p?.lastPage ?: 0,
                    totalPages = p?.totalPages ?: bundled.pageCountEstimate,
                    isBookmarked = p?.isBookmarked ?: false,
                    bookmarkedPages = parsePagesCsv(p?.bookmarkedPagesCsv),
                    lastReadAt = p?.lastReadAt ?: 0L
                )
            } else if (p != null) {
                val lang = LanguageSpec.fromId(p.languageId)
                BookWithProgress(
                    book = PdfBook(
                        id = p.bookId,
                        title = p.title,
                        subtitle = "Imported Local PDF",
                        language = lang,
                        assetPath = null,
                        customUri = p.customUri,
                        pageCountEstimate = p.totalPages,
                        level = "Custom",
                        topics = listOf("Local PDF"),
                        tryCodeSample = lang.starterTemplate
                    ),
                    lastPage = p.lastPage,
                    totalPages = p.totalPages,
                    isBookmarked = p.isBookmarked,
                    bookmarkedPages = parsePagesCsv(p.bookmarkedPagesCsv),
                    lastReadAt = p.lastReadAt
                )
            } else {
                null
            }
        }
    }

    suspend fun recordPageVisit(book: PdfBook, pageIndex: Int, totalPages: Int) {
        val existing = bookProgressDao.getBookProgress(book.id)
        bookProgressDao.upsertProgress(
            BookProgressEntity(
                bookId = book.id,
                title = book.title,
                languageId = book.language.id,
                customUri = book.customUri ?: existing?.customUri,
                lastPage = pageIndex.coerceAtLeast(0),
                totalPages = totalPages.coerceAtLeast(1),
                isBookmarked = existing?.isBookmarked ?: false,
                bookmarkedPagesCsv = existing?.bookmarkedPagesCsv ?: "",
                lastReadAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleBookBookmark(book: PdfBook) {
        val existing = bookProgressDao.getBookProgress(book.id)
        val nextBookmark = !(existing?.isBookmarked ?: false)
        bookProgressDao.upsertProgress(
            BookProgressEntity(
                bookId = book.id,
                title = book.title,
                languageId = book.language.id,
                customUri = book.customUri ?: existing?.customUri,
                lastPage = existing?.lastPage ?: 0,
                totalPages = existing?.totalPages ?: book.pageCountEstimate,
                isBookmarked = nextBookmark,
                bookmarkedPagesCsv = existing?.bookmarkedPagesCsv ?: "",
                lastReadAt = existing?.lastReadAt ?: 0L
            )
        )
    }

    suspend fun togglePageBookmark(book: PdfBook, pageIndex: Int, totalPages: Int) {
        val existing = bookProgressDao.getBookProgress(book.id)
        val pages = parsePagesCsv(existing?.bookmarkedPagesCsv).toMutableSet()
        if (pageIndex in pages) {
            pages.remove(pageIndex)
        } else {
            pages.add(pageIndex)
        }
        val sortedCsv = pages.sorted().joinToString(",")
        bookProgressDao.upsertProgress(
            BookProgressEntity(
                bookId = book.id,
                title = book.title,
                languageId = book.language.id,
                customUri = book.customUri ?: existing?.customUri,
                lastPage = existing?.lastPage ?: pageIndex,
                totalPages = totalPages.coerceAtLeast(1),
                isBookmarked = existing?.isBookmarked ?: false,
                bookmarkedPagesCsv = sortedCsv,
                lastReadAt = existing?.lastReadAt ?: System.currentTimeMillis()
            )
        )
    }

    suspend fun registerCustomPdf(title: String, uriString: String, language: LanguageSpec): String {
        val id = "custom_${uriString.hashCode().toUInt()}"
        val existing = bookProgressDao.getBookProgress(id)
        if (existing == null) {
            bookProgressDao.upsertProgress(
                BookProgressEntity(
                    bookId = id,
                    title = title.removeSuffix(".pdf").ifBlank { "Imported PDF" },
                    languageId = language.id,
                    customUri = uriString,
                    lastPage = 0,
                    totalPages = 1,
                    isBookmarked = false,
                    bookmarkedPagesCsv = "",
                    lastReadAt = System.currentTimeMillis()
                )
            )
        }
        return id
    }

    suspend fun removeCustomPdf(bookId: String) {
        bookProgressDao.deleteProgress(bookId)
    }

    private fun parsePagesCsv(csv: String?): List<Int> {
        if (csv.isNullOrBlank()) return emptyList()
        return csv.split(",").mapNotNull { it.trim().toIntOrNull() }.distinct().sorted()
    }
}
