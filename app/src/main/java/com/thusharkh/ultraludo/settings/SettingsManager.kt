package com.thusharkh.ultraludo.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ultraludo_settings")

/**
 * Game Settings Model
 */
data class GameSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val highQualityAnim: Boolean = true
)

/**
 * Centralized Settings Repository with Jetpack DataStore Persistence
 */
class SettingsManager(private val context: Context) {

    companion object {
        val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEY_HIGH_QUALITY_ANIM = booleanPreferencesKey("high_quality_anim")
    }

    val settingsFlow: Flow<GameSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            GameSettings(
                soundEnabled = preferences[KEY_SOUND_ENABLED] ?: true,
                musicEnabled = preferences[KEY_MUSIC_ENABLED] ?: true,
                hapticsEnabled = preferences[KEY_HAPTICS_ENABLED] ?: true,
                highQualityAnim = preferences[KEY_HIGH_QUALITY_ANIM] ?: true
            )
        }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_MUSIC_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setHighQualityAnim(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_HIGH_QUALITY_ANIM] = enabled
        }
    }
}
