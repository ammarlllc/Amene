package com.example.model

data class PdfBook(
    val id: String,
    val title: String,
    val subtitle: String,
    val language: LanguageSpec,
    val assetPath: String?,
    val customUri: String? = null,
    val pageCountEstimate: Int,
    val level: String,
    val topics: List<String>,
    val tryCodeSample: String
)

data class BookWithProgress(
    val book: PdfBook,
    val lastPage: Int,
    val totalPages: Int,
    val isBookmarked: Boolean,
    val bookmarkedPages: List<Int>,
    val lastReadAt: Long
) {
    val progressFraction: Float
        get() = if (totalPages <= 0) 0f else ((lastPage + 1).toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
}
