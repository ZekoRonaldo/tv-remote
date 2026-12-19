package com.personal.samsungirremote.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.data.ButtonIcon
import com.personal.samsungirremote.data.KeyBox
import com.personal.samsungirremote.data.RemoteKeys
import com.personal.samsungirremote.data.DefaultLayouts
import com.personal.samsungirremote.data.RemoteLayout
import com.personal.samsungirremote.data.SettingsRepository
import com.personal.samsungirremote.ir.HoldRepeater
import com.personal.samsungirremote.ui.components.DPad
import com.personal.samsungirremote.ui.components.KeyButton
import com.personal.samsungirremote.ui.components.Rocker
import com.personal.samsungirremote.ui.theme.RemoteThemeBackground
import com.personal.samsungirremote.ui.theme.RemoteThemeSpec
import com.personal.samsungirremote.ui.theme.remoteThemeSpec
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
    val spec = remoteThemeSpec(settings.remoteTheme)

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
    val layouts by viewModel.layouts.collectAsStateWithLifecycle()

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
        val layout = layouts[SettingsRepository.layoutKey(settings.remoteTheme, landscape)]
            ?: DefaultLayouts.forOrientation(landscape)
        val horizontal = if (landscape) 12.dp else 16.dp
        val vertical = if (landscape) 6.dp else 10.dp

        RemoteThemeBackground(spec) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontal, vertical = vertical),
                verticalArrangement = Arrangement.spacedBy(if (landscape) 8.dp else 10.dp)
            ) {
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                    val canvasWidth = maxWidth
                    val canvasHeight = maxHeight
                    layout.items.forEach { box ->
                        LayoutSlot(
                            box = box,
                            canvasWidth = canvasWidth,
                            canvasHeight = canvasHeight,
                            spec = spec,
                            landscape = landscape,
                            extrasVisible = showExtras,
                            onPress = ::press,
                            onRelease = onRelease,
                            onDigits = { showDigits = true },
                            onToggleExtras = { showExtras = !showExtras }
                        )
                    }
                }
                AnimatedVisibility(visible = showExtras) {
                    ExtrasKeys(onPress = ::press, onRelease = onRelease, spec = spec)
                }
            }
        }
    }

    if (showDigits) {
        ModalBottomSheet(
            onDismissRequest = { showDigits = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            NumberPad(
                spec = spec,
                onPress = { buttonId ->
                    press(buttonId)
                    repeater.release()
                }
            )
        }
    }
}

@Composable
fun LayoutSlot(
    box: KeyBox,
    canvasWidth: Dp,
    canvasHeight: Dp,
    spec: RemoteThemeSpec,
    landscape: Boolean,
    extrasVisible: Boolean,
    onPress: (String) -> Unit,
    onRelease: () -> Unit,
    onDigits: () -> Unit,
    onToggleExtras: () -> Unit
) {
    Box(
        Modifier
            .offset(x = canvasWidth * box.x, y = canvasHeight * box.y)
            .size(width = canvasWidth * box.w, height = canvasHeight * box.h)
    ) {
        when (box.id) {
            RemoteKeys.POWER -> KeyButton(
                label = "Power",
                onPressStart = { onPress(RemoteKeys.POWER) },
                modifier = Modifier.fillMaxSize(),
                icon = imageVectorFor(ButtonIcon.POWER),
                minHeight = 0.dp,
                onPressEnd = onRelease,
                look = spec.accentKey
            )

            RemoteKeys.SOURCE -> KeyButton(
                label = "Source",
                onPressStart = { onPress(RemoteKeys.SOURCE) },
                modifier = Modifier.fillMaxSize(),
                icon = imageVectorFor(ButtonIcon.SOURCE),
                minHeight = 0.dp,
                onPressEnd = onRelease,
                look = spec.key
            )

            RemoteKeys.MUTE -> KeyButton(
                label = "Mute",
                onPressStart = { onPress(RemoteKeys.MUTE) },
                modifier = Modifier.fillMaxSize(),
                icon = imageVectorFor(ButtonIcon.MUTE),
                minHeight = 0.dp,
                onPressEnd = onRelease,
                look = spec.key
            )

            RemoteKeys.BACK -> KeyButton(
                label = "Back",
                onPressStart = { onPress(RemoteKeys.BACK) },
                modifier = Modifier.fillMaxSize(),
                icon = imageVectorFor(ButtonIcon.BACK),
                minHeight = 0.dp,
                onPressEnd = onRelease,
                look = spec.key
            )

            RemoteKeys.HOME -> KeyButton(
                label = "Home",
                onPressStart = { onPress(RemoteKeys.HOME) },
                modifier = Modifier.fillMaxSize(),
                icon = imageVectorFor(ButtonIcon.HOME),
                minHeight = 0.dp,
                onPressEnd = onRelease,
                look = spec.key
            )

            RemoteKeys.MENU -> KeyButton(
                label = "Menu",
                onPressStart = { onPress(RemoteKeys.MENU) },
                modifier = Modifier.fillMaxSize(),
                icon = imageVectorFor(ButtonIcon.MENU),
                minHeight = 0.dp,
                onPressEnd = onRelease,
                look = spec.key
            )

            RemoteKeys.ROCKER_VOL -> Rocker(
                title = "Vol",
                upIcon = imageVectorFor(ButtonIcon.VOLUME_UP)!!,
                downIcon = imageVectorFor(ButtonIcon.VOLUME_DOWN)!!,
                modifier = Modifier.fillMaxSize(),
                onUpPress = { onPress("volume_up") },
                onDownPress = { onPress("volume_down") },
                onRelease = onRelease,
                containerLook = spec.rocker,
                keyLook = spec.rockerKey
            )

            RemoteKeys.ROCKER_CH -> Rocker(
                title = "Ch",
                upIcon = imageVectorFor(ButtonIcon.CHANNEL_UP)!!,
                downIcon = imageVectorFor(ButtonIcon.CHANNEL_DOWN)!!,
                modifier = Modifier.fillMaxSize(),
                onUpPress = { onPress("channel_up") },
                onDownPress = { onPress("channel_down") },
                onRelease = onRelease,
                containerLook = spec.rocker,
                keyLook = spec.rockerKey
            )

            RemoteKeys.DPAD -> DPad(
                modifier = Modifier.fillMaxSize(),
                onDirectionPress = onPress,
                onRelease = onRelease,
                ringLook = spec.dpadRing,
                arrowLook = spec.dpadArrow,
                okLook = spec.dpadOk
            )

            RemoteKeys.DIGITS -> KeyButton(
                label = "123",
                onPressStart = onDigits,
                modifier = Modifier.fillMaxSize(),
                minHeight = 0.dp,
                look = spec.key
            )

            RemoteKeys.MORE -> KeyButton(
                label = if (extrasVisible) "Fewer keys" else "More keys",
                onPressStart = onToggleExtras,
                modifier = Modifier.fillMaxSize(),
                minHeight = 0.dp,
                labelStyleIsSmall = true,
                look = spec.key
            )
        }
    }
}

@Composable
private fun ExtrasKeys(onPress: (String) -> Unit, onRelease: () -> Unit, spec: RemoteThemeSpec) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ColourKey("Red", RedKey, { onPress("red") }, Modifier.weight(1f), onRelease)
            ColourKey("Green", GreenKey, { onPress("green") }, Modifier.weight(1f), onRelease)
            ColourKey("Yellow", YellowKey, { onPress("yellow") }, Modifier.weight(1f), onRelease)
            ColourKey("Blue", BlueKey, { onPress("blue") }, Modifier.weight(1f), onRelease)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KeyButton("Rew", { onPress("rewind") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.REWIND), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
            KeyButton("Play", { onPress("play") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.PLAY), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
            KeyButton("Pause", { onPress("pause") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.PAUSE), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
            KeyButton("Stop", { onPress("stop") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.STOP), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
            KeyButton("Fwd", { onPress("fast_forward") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.FORWARD), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KeyButton("Info", { onPress("info") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.INFO), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
            KeyButton("Guide", { onPress("guide") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.GUIDE), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
            KeyButton("Tools", { onPress("tools") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.TOOLS), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
            KeyButton("Exit", { onPress("exit") }, Modifier.weight(1f), icon = imageVectorFor(ButtonIcon.EXIT), minHeight = 48.dp, labelStyleIsSmall = true, onPressEnd = onRelease, look = spec.key)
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
