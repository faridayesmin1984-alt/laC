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

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val hapticFeedback: Boolean = true,
  val decimalPrecision: Int = 4,
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pocketkit_prefs")

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
    val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
  }

  val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
    val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
    val themeMode = runCatching { ThemeMode.valueOf(modeName) }.getOrDefault(ThemeMode.SYSTEM)
    val haptics = prefs[Keys.HAPTIC_FEEDBACK] ?: true
    val precision = (prefs[Keys.DECIMAL_PRECISION] ?: 4).coerceIn(2, 6)
    UserPreferences(
      themeMode = themeMode,
      hapticFeedback = haptics,
      decimalPrecision = precision,
    )
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun setHapticFeedback(enabled: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.HAPTIC_FEEDBACK] = enabled
    }
  }

  suspend fun setDecimalPrecision(precision: Int) {
    context.dataStore.edit { prefs ->
      prefs[Keys.DECIMAL_PRECISION] = precision.coerceIn(2, 6)
    }
  }
}
