package com.example.data.repository

import com.example.data.local.SnippetDao
import com.example.data.local.SnippetEntity
import com.example.model.LanguageSpec
import kotlinx.coroutines.flow.Flow

class SnippetRepository(private val snippetDao: SnippetDao) {
    val allSnippets: Flow<List<SnippetEntity>> = snippetDao.observeAllSnippets()

    suspend fun getById(id: Long): SnippetEntity? = snippetDao.getSnippetById(id)

    suspend fun saveSnippet(
        id: Long? = null,
        title: String,
        language: LanguageSpec,
        code: String,
        stdin: String,
        notes: String = ""
    ): Long {
        val entity = SnippetEntity(
            id = id ?: 0L,
            title = title.trim().ifBlank { "${language.displayName} Snippet" },
            languageId = language.id,
            code = code,
            stdin = stdin,
            notes = notes.trim(),
            updatedAt = System.currentTimeMillis()
        )
        return snippetDao.insertSnippet(entity)
    }

    suspend fun deleteSnippet(id: Long) = snippetDao.deleteSnippetById(id)
}
