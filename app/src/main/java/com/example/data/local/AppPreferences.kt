package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jawabbaazi_prefs")

data class UserSettings(
    val isDarkTheme: Boolean = true,
    val isMuted: Boolean = false,
    val isVoiceAnnouncerEnabled: Boolean = true,
    val preferredLanguage: AppLanguage = AppLanguage.HINGLISH
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val IS_VOICE_ANNOUNCER_ENABLED = booleanPreferencesKey("is_voice_announcer_enabled")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            isMuted = prefs[Keys.IS_MUTED] ?: false,
            isVoiceAnnouncerEnabled = prefs[Keys.IS_VOICE_ANNOUNCER_ENABLED] ?: true,
            preferredLanguage = prefs[Keys.PREFERRED_LANGUAGE]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.HINGLISH
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setMuted(muted: Boolean) {
        context.dataStore.edit { it[Keys.IS_MUTED] = muted }
    }

    suspend fun setVoiceAnnouncerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_VOICE_ANNOUNCER_ENABLED] = enabled }
    }

    suspend fun setPreferredLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.PREFERRED_LANGUAGE] = language.name }
    }
}
