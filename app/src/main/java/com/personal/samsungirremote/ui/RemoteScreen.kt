package com.personal.samsungirremote.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.data.ButtonIcon
import com.personal.samsungirremote.ir.HoldRepeater
import com.personal.samsungirremote.ui.components.DPad
import com.personal.samsungirremote.ui.components.KeyButton
import com.personal.samsungirremote.ui.components.Rocker
import com.personal.samsungirremote.vm.TvRemoteViewModel

private val RedKey = Color(0xFFE53935)
private val GreenKey = Color(0xFF43A047)
private val YellowKey = Color(0xFFFDD835)
private val BlueKey = Color(0xFF1E88E5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(viewModel: TvRemoteViewModel, settings: AppSettings) {

    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val lastLabel = remember { mutableStateOf("") }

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
    var showExtras by rememberSaveable { mutableStateOf(false) }

    fun press(buttonId: String) {
        val code = viewModel.codeFor(buttonId) ?: return
        lastLabel.value = viewModel.labelFor(buttonId)
        if (settings.haptics) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        repeater.press(code, viewModel.isHoldButton(buttonId))
    }

    val onRelease: () -> Unit = { repeater.release() }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscape = maxWidth > maxHeight
        if (landscape) {
            LandscapeRemote(onPress = ::press, onRelease = onRelease, onDigits = { showDigits = true }, onToggleExtras = { showExtras = !showExtras }, extrasVisible = showExtras)
        } else {
            PortraitRemote(onPress = ::press, onRelease = onRelease, onDigits = { showDigits = true }, onToggleExtras = { showExtras = !showExtras }, extrasVisible = showExtras)
        }
    }

    if (showDigits) {
        ModalBottomSheet(
            onDismissRequest = { showDigits = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            NumberPad(
                onPress = { buttonId ->
                    press(buttonId)
                    repeater.release()
                }
            )
        }
    }
}

@Composable
private fun PortraitRemote(
    onPress: (String) -> Unit,
    onRelease: () -> Unit,
    onDigits: () -> Unit,
    onToggleExtras: () -> Unit,
    extrasVisible: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KeyButton(
                label = "Power",
                onPressStart = { onPress("power") },
                modifier = Modifier.weight(1f),
                icon = imageVectorFor(ButtonIcon.POWER),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onPressEnd = onRelease
            )
            KeyButton(
                label = "Source",
                onPressStart = { onPress("source") },
                modifier = Modifier.weight(1f),
                icon = imageVectorFor(ButtonIcon.SOURCE),
                onPressEnd = onRelease
            )
            KeyButton(
                label = "Mute",
                onPressStart = { onPress("mute") },
                modifier = Modifier.weight(1f),
                icon = imageVectorFor(ButtonIcon.MUTE),
                onPressEnd = onRelease
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Rocker(
                title = "Vol",
                upIcon = imageVectorFor(ButtonIcon.VOLUME_UP)!!,
                downIcon = imageVectorFor(ButtonIcon.VOLUME_DOWN)!!,
                modifier = Modifier
                    .weight(0.24f)
                    .fillMaxHeight(),
                onUpPress = { onPress("volume_up") },
                onDownPress = { onPress("volume_down") },
                onRelease = onRelease
            )
            DPad(
                modifier = Modifier
                    .weight(0.52f)
                    .fillMaxHeight(),
                onDirectionPress = onPress,
                onRelease = onRelease
            )
            Rocker(
                title = "Ch",
                upIcon = imageVectorFor(ButtonIcon.CHANNEL_UP)!!,
                downIcon = imageVectorFor(ButtonIcon.CHANNEL_DOWN)!!,
                modifier = Modifier
                    .weight(0.24f)
                    .fillMaxHeight(),
                onUpPress = { onPress("channel_up") },
                onDownPress = { onPress("channel_down") },
                onRelease = onRelease
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KeyButton("Back", { onPress("back") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.BACK), onPressEnd = onRelease)
            KeyButton("Home", { onPress("home") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.HOME), onPressEnd = onRelease)
            KeyButton("Menu", { onPress("menu") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.MENU), onPressEnd = onRelease)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KeyButton("123", onDigits, Modifier.weight(1f), minHeight = 48.dp)
            KeyButton(
                label = if (extrasVisible) "Fewer keys" else "More keys",
                onPressStart = onToggleExtras,
                modifier = Modifier.weight(1f),
                minHeight = 48.dp,
                labelStyleIsSmall = true
            )
        }

        AnimatedVisibility(visible = extrasVisible) {
            ExtrasKeys(onPress = onPress, onRelease = onRelease)
        }
    }
}

@Composable
private fun LandscapeRemote(
    onPress: (String) -> Unit,
    onRelease: () -> Unit,
    onDigits: () -> Unit,
    onToggleExtras: () -> Unit,
    extrasVisible: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(0.28f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeyButton("Power", { onPress("power") }, Modifier.fillMaxWidth().weight(1f), icon = imageVectorFor(ButtonIcon.POWER), minHeight = 0.dp, containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer, onPressEnd = onRelease)
            KeyButton("Source", { onPress("source") }, Modifier.fillMaxWidth().weight(1f), icon = imageVectorFor(ButtonIcon.SOURCE), minHeight = 0.dp, onPressEnd = onRelease)
            KeyButton("Mute", { onPress("mute") }, Modifier.fillMaxWidth().weight(1f), icon = imageVectorFor(ButtonIcon.MUTE), minHeight = 0.dp, onPressEnd = onRelease)
            KeyButton("Back", { onPress("back") }, Modifier.fillMaxWidth().weight(1f), icon = imageVectorFor(ButtonIcon.BACK), minHeight = 0.dp, onPressEnd = onRelease)
            KeyButton("Home", { onPress("home") }, Modifier.fillMaxWidth().weight(1f), icon = imageVectorFor(ButtonIcon.HOME), minHeight = 0.dp, onPressEnd = onRelease)
            KeyButton("Menu", { onPress("menu") }, Modifier.fillMaxWidth().weight(1f), icon = imageVectorFor(ButtonIcon.MENU), minHeight = 0.dp, onPressEnd = onRelease)
        }

        Box(modifier = Modifier.weight(0.44f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            DPad(modifier = Modifier.fillMaxSize(), onDirectionPress = onPress, onRelease = onRelease)
        }

        Column(
            modifier = Modifier.weight(0.28f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Rocker(
                    title = "Vol",
                    upIcon = imageVectorFor(ButtonIcon.VOLUME_UP)!!,
                    downIcon = imageVectorFor(ButtonIcon.VOLUME_DOWN)!!,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onUpPress = { onPress("volume_up") },
                    onDownPress = { onPress("volume_down") },
                    onRelease = onRelease
                )
                Rocker(
                    title = "Ch",
                    upIcon = imageVectorFor(ButtonIcon.CHANNEL_UP)!!,
                    downIcon = imageVectorFor(ButtonIcon.CHANNEL_DOWN)!!,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onUpPress = { onPress("channel_up") },
                    onDownPress = { onPress("channel_down") },
                    onRelease = onRelease
                )
            }
            KeyButton("123", onDigits, Modifier.fillMaxWidth().weight(0.5f), minHeight = 0.dp)
            KeyButton(
                label = if (extrasVisible) "Fewer keys" else "More keys",
                onPressStart = onToggleExtras,
                modifier = Modifier.fillMaxWidth().weight(0.5f),
                minHeight = 0.dp,
                labelStyleIsSmall = true
            )
        }
    }
}

@Composable
private fun ExtrasKeys(onPress: (String) -> Unit, onRelease: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ColourKey("Red", RedKey, { onPress("red") }, Modifier.weight(1f), onRelease)
            ColourKey("Green", GreenKey, { onPress("green") }, Modifier.weight(1f), onRelease)
            ColourKey("Yellow", YellowKey, { onPress("yellow") }, Modifier.weight(1f), onRelease)
            ColourKey("Blue", BlueKey, { onPress("blue") }, Modifier.weight(1f), onRelease)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KeyButton("Rew", { onPress("rewind") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.REWIND), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
            KeyButton("Play", { onPress("play") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.PLAY), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
            KeyButton("Pause", { onPress("pause") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.PAUSE), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
            KeyButton("Stop", { onPress("stop") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.STOP), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
            KeyButton("Fwd", { onPress("fast_forward") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.FORWARD), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KeyButton("Info", { onPress("info") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.INFO), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
            KeyButton("Guide", { onPress("guide") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.GUIDE), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
            KeyButton("Tools", { onPress("tools") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.TOOLS), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
            KeyButton("Exit", { onPress("exit") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.EXIT), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease)
        }
    }
}

@Composable
private fun ColourKey(
    label: String,
    color: Color,
    onPress: () -> Unit,
    modifier: Modifier = Modifier,
    onRelease: () -> Unit
) {
    KeyButton(
        label = label,
        onPressStart = onPress,
        modifier = modifier,
        containerColor = color,
        contentColor = Color.Black,
        shape = CircleShape,
        minHeight = 48.dp,
        labelStyleIsSmall = true,
        onPressEnd = onRelease
    )
}

@Composable
private fun NumberPad(onPress: (String) -> Unit) {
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
                        shape = RoundedCornerShape(18.dp)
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
                shape = RoundedCornerShape(18.dp)
            )
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.size(8.dp))
    }
}
