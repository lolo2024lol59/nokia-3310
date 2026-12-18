package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bunkerDataStore: DataStore<Preferences> by preferencesDataStore(name = "bunker_horror_prefs")

data class UserPreferences(
    val language: GameLanguage = GameLanguage.ENGLISH,
    val savedChapter: Int = 1,
    val highestChapter: Int = 1,
    val touchControlsMode: TouchControlsMode = TouchControlsMode.AUTO_DETECT,
    val autoScale: Boolean = true,
    val soundEnabled: Boolean = true
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val SAVED_CHAPTER = intPreferencesKey("saved_chapter")
        val HIGHEST_CHAPTER = intPreferencesKey("highest_chapter")
        val TOUCH_MODE = stringPreferencesKey("touch_controls_mode")
        val AUTO_SCALE = booleanPreferencesKey("auto_scale")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val preferences: Flow<UserPreferences> = context.bunkerDataStore.data.map { prefs ->
        val saved = (prefs[Keys.SAVED_CHAPTER] ?: 1).coerceIn(1, 13)
        val highest = (prefs[Keys.HIGHEST_CHAPTER] ?: saved).coerceIn(saved, 13)
        val touchMode = prefs[Keys.TOUCH_MODE]?.let { name ->
            runCatching { TouchControlsMode.valueOf(name) }.getOrNull()
        } ?: TouchControlsMode.AUTO_DETECT
        UserPreferences(
            language = GameLanguage.fromCode(prefs[Keys.LANGUAGE] ?: GameLanguage.ENGLISH.code),
            savedChapter = saved,
            highestChapter = highest,
            touchControlsMode = touchMode,
            autoScale = prefs[Keys.AUTO_SCALE] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true
        )
    }

    suspend fun setLanguage(language: GameLanguage) {
        context.bunkerDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveChapterProgress(chapter: Int) {
        val clamped = chapter.coerceIn(1, 13)
        context.bunkerDataStore.edit { prefs ->
            prefs[Keys.SAVED_CHAPTER] = clamped
            val currentMax = prefs[Keys.HIGHEST_CHAPTER] ?: 1
            if (clamped > currentMax) {
                prefs[Keys.HIGHEST_CHAPTER] = clamped
            }
        }
    }

    suspend fun setTouchControlsMode(mode: TouchControlsMode) {
        context.bunkerDataStore.edit { it[Keys.TOUCH_MODE] = mode.name }
    }

    suspend fun setAutoScale(enabled: Boolean) {
        context.bunkerDataStore.edit { it[Keys.AUTO_SCALE] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.bunkerDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }
}
