package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import com.example.data.model.TimerPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.focusDataStore: DataStore<Preferences> by preferencesDataStore(name = "focus_pulse_prefs")

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
    val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
    val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
    val SESSIONS_BEFORE_LONG_BREAK = intPreferencesKey("sessions_before_long_break")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val NOTIFICATION_PROMPT_DISMISSED = booleanPreferencesKey("notification_prompt_dismissed")
  }

  val preferencesFlow: Flow<TimerPreferences> =
    context.focusDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM
        TimerPreferences(
          focusMinutes = (prefs[Keys.FOCUS_MINUTES] ?: 25).coerceIn(5, 90),
          shortBreakMinutes = (prefs[Keys.SHORT_BREAK_MINUTES] ?: 5).coerceIn(1, 30),
          longBreakMinutes = (prefs[Keys.LONG_BREAK_MINUTES] ?: 15).coerceIn(5, 60),
          sessionsBeforeLongBreak = (prefs[Keys.SESSIONS_BEFORE_LONG_BREAK] ?: 4).coerceIn(2, 8),
          soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
          vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
          hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
          themeMode = themeMode,
          notificationPromptDismissed = prefs[Keys.NOTIFICATION_PROMPT_DISMISSED] ?: false
        )
      }

  suspend fun updateFocusMinutes(minutes: Int) {
    context.focusDataStore.edit { it[Keys.FOCUS_MINUTES] = minutes.coerceIn(5, 90) }
  }

  suspend fun updateShortBreakMinutes(minutes: Int) {
    context.focusDataStore.edit { it[Keys.SHORT_BREAK_MINUTES] = minutes.coerceIn(1, 30) }
  }

  suspend fun updateLongBreakMinutes(minutes: Int) {
    context.focusDataStore.edit { it[Keys.LONG_BREAK_MINUTES] = minutes.coerceIn(5, 60) }
  }

  suspend fun updateSessionsBeforeLongBreak(count: Int) {
    context.focusDataStore.edit { it[Keys.SESSIONS_BEFORE_LONG_BREAK] = count.coerceIn(2, 8) }
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.focusDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setVibrationEnabled(enabled: Boolean) {
    context.focusDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.focusDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.focusDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setNotificationPromptDismissed(dismissed: Boolean) {
    context.focusDataStore.edit { it[Keys.NOTIFICATION_PROMPT_DISMISSED] = dismissed }
  }
}
