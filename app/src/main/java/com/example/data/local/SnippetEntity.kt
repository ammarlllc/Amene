package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "snippets")
data class SnippetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val languageId: String,
    val code: String,
    val stdin: String = "",
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
