package com.personal.samsungirremote.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context, scope: CoroutineScope) {

    private val dataStore = context.settingsDataStore

    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val haptics = booleanPreferencesKey("haptics")
        val keepScreenOn = booleanPreferencesKey("keep_screen_on")
        val volumeKeys = booleanPreferencesKey("volume_keys")
        val tvModelCode = stringPreferencesKey("tv_model_code")
    }

    val settings: StateFlow<AppSettings> = dataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { preferences ->
            AppSettings(
                themeMode = ThemeMode.fromName(preferences[Keys.themeMode]),
                dynamicColor = preferences[Keys.dynamicColor] ?: false,
                haptics = preferences[Keys.haptics] ?: true,
                keepScreenOn = preferences[Keys.keepScreenOn] ?: false,
                volumeKeys = preferences[Keys.volumeKeys] ?: false,
                tvModelCode = preferences[Keys.tvModelCode] ?: ""
            )
        }
        .stateIn(scope, SharingStarted.Eagerly, AppSettings())

    suspend fun setThemeMode(mode: ThemeMode) = dataStore.edit { it[Keys.themeMode] = mode.name }

    suspend fun setDynamicColor(enabled: Boolean) = dataStore.edit { it[Keys.dynamicColor] = enabled }

    suspend fun setHaptics(enabled: Boolean) = dataStore.edit { it[Keys.haptics] = enabled }

    suspend fun setKeepScreenOn(enabled: Boolean) = dataStore.edit { it[Keys.keepScreenOn] = enabled }

    suspend fun setVolumeKeys(enabled: Boolean) = dataStore.edit { it[Keys.volumeKeys] = enabled }

    suspend fun setTvModelCode(code: String) = dataStore.edit { it[Keys.tvModelCode] = code.trim() }
}
