package com.personal.samsungirremote.data

enum class ThemeMode {
    DARK, LIGHT, AMOLED, SYSTEM;

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: DARK
    }
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val remoteTheme: RemoteTheme = RemoteTheme.GLASS,
    val dynamicColor: Boolean = false,
    val haptics: Boolean = true,
    val keepScreenOn: Boolean = false,
    val volumeKeys: Boolean = false,
    val tvModelCode: String = ""
)
