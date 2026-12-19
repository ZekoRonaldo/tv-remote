package com.personal.samsungirremote.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.samsungirremote.BuildConfig
import com.personal.samsungirremote.data.LayoutPage
import com.personal.samsungirremote.data.RemoteTheme
import com.personal.samsungirremote.data.ThemeMode
import com.personal.samsungirremote.ui.theme.remoteThemeSpec
import com.personal.samsungirremote.vm.TvRemoteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(viewModel: TvRemoteViewModel, onEditLayout: () -> Unit = {}) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var modelCode by remember(settings.tvModelCode) { mutableStateOf(settings.tvModelCode) }
    var exportNote by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(viewModel.exportJson().toByteArray())
                    } ?: error("could not open the file")
                }.isSuccess
            }
            exportNote = if (ok) "Exported" else "Export failed"
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
            }
            if (text == null) {
                exportNote = "Could not read that file"
            } else {
                viewModel.importJson(text)
                exportNote = "Imported"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = "One theme covers the whole app: the remote, this screen, macros, learn and the scanner. Each theme keeps its own key layout.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        RemoteTheme.entries.forEach { theme ->
            ThemeRow(
                theme = theme,
                selected = settings.remoteTheme == theme,
                onClick = { viewModel.setRemoteTheme(theme) }
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onEditLayout) { Text("Edit layout") }
            OutlinedButton(onClick = {
                listOf(false, true).forEach { landscape ->
                    listOf(LayoutPage.MAIN, LayoutPage.MORE).forEach { page ->
                        viewModel.resetLayout(settings.remoteTheme, landscape, page)
                    }
                }
            }) {
                Text("Reset layout")
            }
        }

        HorizontalDivider()

        Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.themeMode == mode,
                    onClick = { viewModel.setThemeMode(mode) },
                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        Text(
            text = "Tap a theme name to switch. Dark is the default; AMOLED is pure black.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        Text("Feel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        SwitchRow(
            title = "Haptic feedback",
            subtitle = "A short buzz on every key press",
            checked = settings.haptics,
            onCheckedChange = { enabled -> viewModel.setHaptics(enabled) }
        )
        SwitchRow(
            title = "Keep the screen awake",
            subtitle = "While the app is in front",
            checked = settings.keepScreenOn,
            onCheckedChange = { enabled -> viewModel.setKeepScreenOn(enabled) }
        )
        SwitchRow(
            title = "Use the phone's volume keys",
            subtitle = "Volume up and down send Vol +/- to the TV while this app is open",
            checked = settings.volumeKeys,
            onCheckedChange = { enabled -> viewModel.setVolumeKeys(enabled) }
        )
        SwitchRow(
            title = "Dynamic colour",
            subtitle = "Follow the system wallpaper colours on Android 12 and newer",
            checked = settings.dynamicColor,
            onCheckedChange = { enabled -> viewModel.setDynamicColor(enabled) }
        )

        HorizontalDivider()

        Text("Your TV", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = modelCode,
            onValueChange = { modelCode = it },
            label = { Text("Model code, for example UE55CU7000UXZT") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(onClick = { viewModel.setTvModelCode(modelCode) }) { Text("Save model code") }
        Text(
            text = "The model code is only stored for your reference. Nothing in the app is sent anywhere.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        Text("Your codes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { exportLauncher.launch("tv-remote-backup.json") }) { Text("Export JSON") }
            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }) { Text("Import JSON") }
        }
        TextButton(onClick = { viewModel.resetAllOverrides() }) { Text("Clear every code override") }
        exportNote?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        HorizontalDivider()

        Text(
            text = "TV Remote ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "This app has no INTERNET permission and no network code of any kind. Everything it knows stays on this phone.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ThemeRow(theme: RemoteTheme, selected: Boolean, onClick: () -> Unit) {
    val spec = remoteThemeSpec(theme)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (selected) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            )
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(spec.background)
                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
        )
        Column(Modifier.weight(1f)) {
            Text(theme.label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(
                theme.blurb,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        RadioButton(selected = selected, onClick = onClick)
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
