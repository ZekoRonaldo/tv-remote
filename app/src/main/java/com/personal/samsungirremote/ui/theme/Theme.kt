package com.personal.samsungirremote.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.personal.samsungirremote.data.ThemeMode

private val Accent = Color(0xFF9C7BFF)
private val AccentDark = Color(0xFF6B44E0)

private val DarkScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF14082B),
    primaryContainer = Color(0xFF3A2A66),
    onPrimaryContainer = Color(0xFFE7DEFF),
    secondary = Color(0xFF7FD1C1),
    onSecondary = Color(0xFF00201B),
    background = Color(0xFF0B0B10),
    onBackground = Color(0xFFE7E6EE),
    surface = Color(0xFF12121A),
    onSurface = Color(0xFFE7E6EE),
    surfaceVariant = Color(0xFF1C1C26),
    onSurfaceVariant = Color(0xFFB9B7C6),
    surfaceContainer = Color(0xFF16161F),
    surfaceContainerHigh = Color(0xFF1F1F2A),
    surfaceContainerHighest = Color(0xFF262633),
    outline = Color(0xFF4A4A5A),
    error = Color(0xFFFF8A80)
)

private val AmoledScheme = DarkScheme.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainer = Color(0xFF07070A),
    surfaceContainerHigh = Color(0xFF121216),
    surfaceContainerHighest = Color(0xFF1A1A20)
)

private val LightScheme = lightColorScheme(
    primary = AccentDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6DCFF),
    onPrimaryContainer = Color(0xFF20005F),
    secondary = Color(0xFF00695C),
    background = Color(0xFFFBFAFF),
    onBackground = Color(0xFF12121A),
    surface = Color(0xFFFBFAFF),
    onSurface = Color(0xFF12121A),
    surfaceVariant = Color(0xFFE8E6F0),
    onSurfaceVariant = Color(0xFF47464F),
    surfaceContainer = Color(0xFFF1F0F7),
    surfaceContainerHigh = Color(0xFFEAE8F2),
    surfaceContainerHighest = Color(0xFFE2E0EC),
    outline = Color(0xFF787680)
)

@Composable
fun TvRemoteTheme(
    mode: ThemeMode,
    dynamicColor: Boolean,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        dynamicColor && supportsDynamic && mode != ThemeMode.AMOLED ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        mode == ThemeMode.AMOLED -> AmoledScheme
        dark -> DarkScheme
        else -> LightScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}
