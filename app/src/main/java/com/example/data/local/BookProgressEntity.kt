package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_progress")
data class BookProgressEntity(
    @PrimaryKey val bookId: String,
    val title: String,
    val languageId: String,
    val customUri: String? = null,
    val lastPage: Int = 0,
    val totalPages: Int = 1,
    val isBookmarked: Boolean = false,
    val bookmarkedPagesCsv: String = "",
    val lastReadAt: Long = 0L
)
