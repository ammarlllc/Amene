package com.example

import android.app.Application
import com.example.data.local.CodeReadDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.remote.CodeExecutionRepository
import com.example.data.repository.LibraryRepository
import com.example.data.repository.SnippetRepository

class AppContainer(application: Application) {
    private val database: CodeReadDatabase = CodeReadDatabase.getInstance(application)
    val settingsDataStore: SettingsDataStore = SettingsDataStore(application)
    val libraryRepository: LibraryRepository = LibraryRepository(database.bookProgressDao())
    val snippetRepository: SnippetRepository = SnippetRepository(database.snippetDao())
    val codeExecutionRepository: CodeExecutionRepository = CodeExecutionRepository()
}

class CodeReadApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
