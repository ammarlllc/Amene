package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookProgressDao {
    @Query("SELECT * FROM book_progress ORDER BY lastReadAt DESC")
    fun observeAllProgress(): Flow<List<BookProgressEntity>>

    @Query("SELECT * FROM book_progress WHERE bookId = :bookId LIMIT 1")
    fun observeBookProgress(bookId: String): Flow<BookProgressEntity?>

    @Query("SELECT * FROM book_progress WHERE bookId = :bookId LIMIT 1")
    suspend fun getBookProgress(bookId: String): BookProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: BookProgressEntity)

    @Query("DELETE FROM book_progress WHERE bookId = :bookId")
    suspend fun deleteProgress(bookId: String)
}
