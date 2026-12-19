package com.personal.samsungirremote.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import android.content.res.Configuration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.data.DefaultLayouts
import com.personal.samsungirremote.data.LayoutPage
import com.personal.samsungirremote.data.RemoteKeys
import com.personal.samsungirremote.data.RemoteLayout
import com.personal.samsungirremote.data.SettingsRepository
import com.personal.samsungirremote.ir.HoldRepeater
import com.personal.samsungirremote.ui.components.KeyButton
import com.personal.samsungirremote.ui.remote.EditableCanvas
import com.personal.samsungirremote.ui.remote.RemoteKeyView
import com.personal.samsungirremote.ui.theme.RemoteThemeBackground
import com.personal.samsungirremote.ui.theme.RemoteThemeSpec
import com.personal.samsungirremote.ui.theme.remoteThemeSpec
import com.personal.samsungirremote.vm.TvRemoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(viewModel: TvRemoteViewModel, settings: AppSettings) {

    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val lastLabel = remember { mutableStateOf("") }
    val spec = remoteThemeSpec(settings.remoteTheme)
    val layouts by viewModel.layouts.collectAsStateWithLifecycle()
    val editRequest by viewModel.editRequest.collectAsStateWithLifecycle()

    val repeater = remember {
        HoldRepeater(
            scope = scope,
            onSend = { code -> viewModel.sendCode(code, lastLabel.value) }
        )
    }
    DisposableEffect(Unit) {
        onDispose { repeater.release() }
    }

    var showDigits by rememberSaveable { mutableStateOf(false) }
    var pageName by rememberSaveable { mutableStateOf(LayoutPage.MAIN.key) }
    var editMode by rememberSaveable { mutableStateOf(false) }
    var selected by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    val page = LayoutPage.fromKey(pageName)
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val saved = layouts[SettingsRepository.layoutKey(settings.remoteTheme, landscape, page)]
        ?: DefaultLayouts.forPage(page, landscape)
    var draft by remember(page, landscape, settings.remoteTheme, saved) { mutableStateOf(saved) }
    val shown = if (editMode) draft else saved

    LaunchedEffect(editRequest) {
        if (editRequest) {
            draft = saved
            editMode = true
            selected = null
            viewModel.consumeEditRequest()
        }
    }

    fun press(buttonId: String) {
        if (editMode) return
        val code = viewModel.codeFor(buttonId) ?: return
        lastLabel.value = viewModel.labelFor(buttonId)
        if (settings.haptics) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        repeater.press(code, viewModel.isHoldButton(buttonId))
    }

    val onRelease: () -> Unit = { repeater.release() }

    fun leaveEditMode(save: Boolean) {
        if (save) {
            viewModel.saveLayout(settings.remoteTheme, landscape, page, draft)
        }
        editMode = false
        selected = null
    }

    BackHandler(enabled = editMode) {
        leaveEditMode(save = true)
    }

    Box(Modifier.fillMaxSize()) {
        RemoteThemeBackground(spec) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = if (landscape) 12.dp else 16.dp,
                        vertical = if (landscape) 6.dp else 10.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(if (landscape) 8.dp else 10.dp)
            ) {
                if (editMode) {
                    EditBar(
                        spec = spec,
                        page = page,
                        onDone = { leaveEditMode(save = true) },
                        onCancel = { leaveEditMode(save = false) },
                        onReset = { confirmReset = true }
                    )
                } else if (page == LayoutPage.MORE) {
                    MoreKeysHeader(spec = spec, onBack = { pageName = LayoutPage.MAIN.key })
                }

                EditableCanvas(
                    layout = shown,
                    spec = spec,
                    editMode = editMode,
                    selected = selected,
                    onSelect = { selected = it },
                    onChange = { draft = it },
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) { id, isSelected ->
                    RemoteKeyView(
                        id = id,
                        spec = spec,
                        modifier = Modifier.fillMaxSize(),
                        enabled = !editMode,
                        onPress = { buttonId -> press(buttonId) },
                        onRelease = onRelease,
                        onOpenMoreKeys = {
                            if (!editMode) {
                                pageName = LayoutPage.MORE.key
                                selected = null
                            }
                        },
                        onOpenDigits = { if (!editMode) showDigits = true }
                    )
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset this layout?") },
            text = { Text("Every key on this screen goes back to where it started. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    draft = DefaultLayouts.forPage(page, landscape)
                    viewModel.resetLayout(settings.remoteTheme, landscape, page)
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Keep it") }
            }
        )
    }

    if (showDigits) {
        ModalBottomSheet(
            onDismissRequest = { showDigits = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            NumberPad(spec = spec) { buttonId ->
                press(buttonId)
                repeater.release()
            }
        }
    }
}

@Composable
private fun EditBar(
    spec: RemoteThemeSpec,
    page: LayoutPage,
    onDone: () -> Unit,
    onCancel: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(spec.onBackground.copy(alpha = 0.10f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Editing ${if (page == LayoutPage.MORE) "More keys" else "remote"}",
                style = MaterialTheme.typography.titleSmall,
                color = spec.onBackground
            )
            Text(
                text = "Drag a key, pull its corner handle to resize",
                style = MaterialTheme.typography.bodySmall,
                color = spec.onBackground.copy(alpha = 0.7f)
            )
        }
        TextButton(onClick = onReset) { Text("Reset") }
        TextButton(onClick = onCancel) { Text("Cancel") }
        TextButton(onClick = onDone) { Text("Done", fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun MoreKeysHeader(spec: RemoteThemeSpec, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) {
            Text("‹ Remote", color = spec.onBackground)
        }
        Text(
            text = "More keys",
            style = MaterialTheme.typography.titleSmall,
            color = spec.onBackground.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun NumberPad(spec: RemoteThemeSpec, onPress: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Numbers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { digit ->
                    KeyButton(
                        label = digit,
                        onPressStart = { onPress("digit_$digit") },
                        modifier = Modifier.weight(1f).height(64.dp),
                        minHeight = 0.dp,
                        shape = RoundedCornerShape(18.dp),
                        look = spec.key
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Spacer(Modifier.weight(1f))
            KeyButton(
                label = "0",
                onPressStart = { onPress("digit_0") },
                modifier = Modifier.weight(1f).height(64.dp),
                minHeight = 0.dp,
                shape = RoundedCornerShape(18.dp),
                look = spec.key
            )
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.size(8.dp))
    }
}
