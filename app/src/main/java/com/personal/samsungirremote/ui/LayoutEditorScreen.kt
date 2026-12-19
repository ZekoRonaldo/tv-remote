package com.personal.samsungirremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.data.DefaultLayouts
import com.personal.samsungirremote.data.KeyBox
import com.personal.samsungirremote.data.RemoteLayout
import com.personal.samsungirremote.data.SettingsRepository
import com.personal.samsungirremote.ui.theme.RemoteThemeBackground
import com.personal.samsungirremote.ui.theme.remoteThemeSpec
import com.personal.samsungirremote.vm.TvRemoteViewModel

private const val SNAP_DP = 8f
private const val MIN_SIZE_DP = 44f

/**
 * Move and resize the remote's keys. Long press a key to pick it up, drag it, or pull the
 * corner handle to make that key bigger or smaller. Everything snaps to an 8 dp grid and
 * the arrangement is saved for the theme and the orientation it was made in.
 */
@Composable
fun LayoutEditorScreen(
    viewModel: TvRemoteViewModel,
    settings: AppSettings,
    onDone: () -> Unit
) {
    val spec = remoteThemeSpec(settings.remoteTheme)
    val layouts by viewModel.layouts.collectAsStateWithLifecycle()
    val density = LocalDensity.current

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val landscape = maxWidth > maxHeight
        val stored = layouts[SettingsRepository.layoutKey(settings.remoteTheme, landscape)]
        var draft by remember(settings.remoteTheme, landscape, stored) {
            mutableStateOf(stored ?: DefaultLayouts.forOrientation(landscape))
        }
        var selected by remember { mutableStateOf<String?>(null) }
        var snap by remember { mutableStateOf(true) }

        RemoteThemeBackground(spec) {
            Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Layout", style = MaterialTheme.typography.titleLarge, color = spec.onBackground)
                    Text(
                        settings.remoteTheme.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = spec.onBackground.copy(alpha = 0.6f)
                    )
                    Box(Modifier.weight(1f))
                    Button(
                        onClick = {
                            viewModel.saveLayout(settings.remoteTheme, landscape, draft)
                            onDone()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) { Text("Done") }
                }

                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp)) {
                    val canvasWidth: Dp = maxWidth
                    val canvasHeight: Dp = maxHeight
                    val cwPx = with(density) { canvasWidth.toPx() }
                    val chPx = with(density) { canvasHeight.toPx() }
                    val stepX = with(density) { SNAP_DP.dp.toPx() } / cwPx
                    val stepY = with(density) { SNAP_DP.dp.toPx() } / chPx
                    val minW = with(density) { MIN_SIZE_DP.dp.toPx() } / cwPx
                    val minH = with(density) { MIN_SIZE_DP.dp.toPx() } / chPx

                    GridOverlay(spec)

                    draft.items.forEach { box ->
                        val isSelected = selected == box.id
                        Box(
                            Modifier
                                .offset(x = canvasWidth * box.x, y = canvasHeight * box.y)
                                .size(width = canvasWidth * box.w, height = canvasHeight * box.h)
                                .pointerInput(box.id, snap) {
                                    detectTapGestures(onTap = { selected = box.id })
                                }
                                .pointerInput(box.id, snap) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { selected = box.id },
                                        onDrag = { change, drag ->
                                            change.consume()
                                            val moved = box.copy(
                                                x = box.x + drag.x / cwPx,
                                                y = box.y + drag.y / chPx
                                            )
                                            draft = draft.withBox(clampAndSnap(moved, stepX, stepY, minW, minH, box.w, box.h))
                                        }
                                    )
                                }
                        ) {
                            LayoutSlot(
                                box = box,
                                canvasWidth = canvasWidth,
                                canvasHeight = canvasHeight,
                                spec = spec,
                                landscape = landscape,
                                extrasVisible = false,
                                onPress = {},
                                onRelease = {},
                                onDigits = {},
                                onToggleExtras = {}
                            )
                            if (isSelected) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
                                )
                                Box(
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                        .border(2.dp, Color.White, RoundedCornerShape(13.dp))
                                        .pointerInput(box.id, snap) {
                                            detectDragGestures { change, drag ->
                                                change.consume()
                                                val resized = box.copy(
                                                    w = (box.w + drag.x / cwPx).coerceAtLeast(minW),
                                                    h = (box.h + drag.y / chPx).coerceAtLeast(minH)
                                                )
                                                draft = draft.withBox(clampAndSnap(resized, stepX, stepY, minW, minH, resized.w, resized.h))
                                            }
                                        }
                                )
                            }
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (selected == null) {
                            "Long press a key to move it, then pull the corner to resize."
                        } else {
                            "Move: drag. Resize: the corner handle."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = spec.onBackground.copy(alpha = 0.75f),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = snap,
                        onClick = { snap = !snap },
                        label = { Text("Snap 8 dp") }
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            selected?.let { id ->
                                draft.boxFor(id)?.let { current ->
                                    val fallback = DefaultLayouts.forOrientation(landscape).boxFor(id)
                                    if (fallback != null) draft = draft.withBox(fallback)
                                }
                            }
                        },
                        enabled = selected != null
                    ) { Text("Reset key") }
                    TextButton(
                        onClick = {
                            draft = DefaultLayouts.forOrientation(landscape)
                            selected = null
                        }
                    ) { Text("Reset layout") }
                    Box(Modifier.weight(1f))
                    TextButton(onClick = {
                        draft = viewModel.layoutFor(settings.remoteTheme, landscape)
                        selected = null
                    }) { Text("Cancel") }
                }
            }
        }
    }
}

private fun clampAndSnap(
    box: KeyBox,
    stepX: Float,
    stepY: Float,
    minW: Float,
    minH: Float,
    width: Float,
    height: Float
): KeyBox {
    val w = width.coerceIn(minW, 1f)
    val h = height.coerceIn(minH, 1f)
    var x = box.x.coerceIn(0f, 1f - w)
    var y = box.y.coerceIn(0f, 1f - h)
    if (stepX > 0f) x = (Math.round(x / stepX) * stepX).coerceIn(0f, 1f - w)
    if (stepY > 0f) y = (Math.round(y / stepY) * stepY).coerceIn(0f, 1f - h)
    return box.copy(x = x, y = y, w = w, h = h)
}

@Composable
private fun GridOverlay(spec: com.personal.samsungirremote.ui.theme.RemoteThemeSpec) {
    val line = spec.onBackground.copy(alpha = 0.10f)
    Box(Modifier.fillMaxSize()) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val step = 8.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }
    }
}
