package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CompilerProvider
import com.example.model.CompilerSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "coderead_settings"
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val PROVIDER = stringPreferencesKey("compiler_provider")
        val JUDGE0_URL = stringPreferencesKey("judge0_url")
        val JUDGE0_KEY = stringPreferencesKey("judge0_api_key")
        val PISTON_URL = stringPreferencesKey("piston_url")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
        val PDF_NIGHT_MODE = booleanPreferencesKey("pdf_night_mode_default")
    }

    val settingsFlow: Flow<CompilerSettings> = context.settingsDataStore.data.map { prefs ->
        CompilerSettings(
            provider = CompilerProvider.fromId(prefs[Keys.PROVIDER] ?: CompilerProvider.WANDBOX.id),
            judge0BaseUrl = prefs[Keys.JUDGE0_URL] ?: "https://ce.judge0.com/",
            judge0ApiKey = prefs[Keys.JUDGE0_KEY] ?: "",
            pistonBaseUrl = prefs[Keys.PISTON_URL] ?: "https://emkc.org/api/v2/piston/",
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
            pdfNightModeDefault = prefs[Keys.PDF_NIGHT_MODE] ?: true
        )
    }

    suspend fun updateProvider(provider: CompilerProvider) {
        context.settingsDataStore.edit { it[Keys.PROVIDER] = provider.id }
    }

    suspend fun updateJudge0Config(baseUrl: String, apiKey: String) {
        context.settingsDataStore.edit {
            it[Keys.JUDGE0_URL] = ensureTrailingSlash(baseUrl.ifBlank { "https://ce.judge0.com/" })
            it[Keys.JUDGE0_KEY] = apiKey.trim()
        }
    }

    suspend fun updatePistonUrl(baseUrl: String) {
        context.settingsDataStore.edit {
            it[Keys.PISTON_URL] = ensureTrailingSlash(baseUrl.ifBlank { "https://emkc.org/api/v2/piston/" })
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setPdfNightModeDefault(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.PDF_NIGHT_MODE] = enabled }
    }

    private fun ensureTrailingSlash(url: String): String =
        if (url.endsWith("/")) url else "$url/"
}
