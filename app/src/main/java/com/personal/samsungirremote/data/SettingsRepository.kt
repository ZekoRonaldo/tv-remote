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
        val remoteTheme = stringPreferencesKey("remote_theme")
        val layouts = stringPreferencesKey("remote_layouts")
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
                remoteTheme = RemoteTheme.fromName(preferences[Keys.remoteTheme]),
                dynamicColor = preferences[Keys.dynamicColor] ?: false,
                haptics = preferences[Keys.haptics] ?: true,
                keepScreenOn = preferences[Keys.keepScreenOn] ?: false,
                volumeKeys = preferences[Keys.volumeKeys] ?: false,
                tvModelCode = preferences[Keys.tvModelCode] ?: ""
            )
        }
        .stateIn(scope, SharingStarted.Eagerly, AppSettings())

    suspend fun setThemeMode(mode: ThemeMode) = dataStore.edit { it[Keys.themeMode] = mode.name }

    suspend fun setRemoteTheme(theme: RemoteTheme) = dataStore.edit { it[Keys.remoteTheme] = theme.name }

    /** Every saved arrangement, keyed "THEME:portrait" or "THEME:landscape". */
    val layouts: StateFlow<Map<String, RemoteLayout>> = dataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { preferences -> decodeLayouts(preferences[Keys.layouts]) }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    suspend fun setLayout(theme: RemoteTheme, landscape: Boolean, page: LayoutPage, layout: RemoteLayout) {
        dataStore.edit { preferences ->
            val current = decodeLayouts(preferences[Keys.layouts]).toMutableMap()
            current[layoutKey(theme, landscape, page)] = layout
            preferences[Keys.layouts] = encodeLayouts(current)
        }
    }

    suspend fun clearLayout(theme: RemoteTheme, landscape: Boolean, page: LayoutPage) {
        dataStore.edit { preferences ->
            val current = decodeLayouts(preferences[Keys.layouts]).toMutableMap()
            current.remove(layoutKey(theme, landscape, page))
            preferences[Keys.layouts] = encodeLayouts(current)
        }
    }

    companion object {
        fun layoutKey(theme: RemoteTheme, landscape: Boolean, page: LayoutPage): String =
            theme.name + (if (landscape) ":landscape" else ":portrait") + ":" + page.key

        private fun encodeLayouts(layouts: Map<String, RemoteLayout>): String =
            layouts.entries.joinToString(separator = "\n") { (key, layout) ->
                key + "|" + RemoteLayout.encode(layout)
            }

        private fun decodeLayouts(text: String?): Map<String, RemoteLayout> {
            if (text.isNullOrBlank()) return emptyMap()
            return text.lineSequence().mapNotNull { line ->
                val split = line.indexOf('|')
                if (split <= 0) return@mapNotNull null
                val key = line.substring(0, split)
                val layout = RemoteLayout.decode(line.substring(split + 1)) ?: return@mapNotNull null
                key to layout
            }.toMap()
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) = dataStore.edit { it[Keys.dynamicColor] = enabled }

    suspend fun setHaptics(enabled: Boolean) = dataStore.edit { it[Keys.haptics] = enabled }

    suspend fun setKeepScreenOn(enabled: Boolean) = dataStore.edit { it[Keys.keepScreenOn] = enabled }

    suspend fun setVolumeKeys(enabled: Boolean) = dataStore.edit { it[Keys.volumeKeys] = enabled }

    suspend fun setTvModelCode(code: String) = dataStore.edit { it[Keys.tvModelCode] = code.trim() }
}
