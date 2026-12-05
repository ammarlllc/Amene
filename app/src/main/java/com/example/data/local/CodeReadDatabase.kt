package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SnippetEntity::class, BookProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CodeReadDatabase : RoomDatabase() {
    abstract fun snippetDao(): SnippetDao
    abstract fun bookProgressDao(): BookProgressDao

    companion object {
        @Volatile
        private var INSTANCE: CodeReadDatabase? = null

        fun getInstance(context: Context): CodeReadDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CodeReadDatabase::class.java,
                    "coderead_ide.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
