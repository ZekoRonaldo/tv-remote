package com.personal.samsungirremote.ui.remote

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.samsungirremote.data.KeyBox
import com.personal.samsungirremote.data.LayoutMath
import com.personal.samsungirremote.data.RemoteLayout
import com.personal.samsungirremote.ui.theme.RemoteThemeSpec

private const val GRID_DP = 8f
private const val TOUCH_DP = 48f

/**
 * Draws a saved arrangement and, in edit mode, lets every key be moved and resized by the same
 * rules: 8 dp grid, per-key limits, kept inside the canvas, never on top of another key.
 */
@Composable
fun EditableCanvas(
    layout: RemoteLayout,
    spec: RemoteThemeSpec,
    editMode: Boolean,
    selected: String?,
    onSelect: (String?) -> Unit,
    onChange: (RemoteLayout) -> Unit,
    modifier: Modifier = Modifier,
    keyContent: @Composable (id: String, isSelected: Boolean) -> Unit
) {
    BoxWithConstraints(modifier) {
        val canvasW: Dp = maxWidth
        val canvasH: Dp = maxHeight
        val density = LocalDensity.current
        val cwPx = with(density) { canvasW.toPx() }
        val chPx = with(density) { canvasH.toPx() }
        val gridX = with(density) { GRID_DP.dp.toPx() }
        val gridY = with(density) { GRID_DP.dp.toPx() }
        val stepX = gridX / cwPx
        val stepY = gridY / chPx

        layout.items.forEach { box ->
            val liveBox by rememberUpdatedState(box)
            val liveLayout by rememberUpdatedState(layout)
            val limits = RemoteKeySpecs.limits(box.id)
            val minW = with(density) { limits.minW.dp.toPx() } / cwPx
            val minH = with(density) { limits.minH.dp.toPx() } / chPx
            val maxW = with(density) { limits.maxW.dp.toPx() } / cwPx
            val maxH = with(density) { limits.maxH.dp.toPx() } / chPx

            val keyW = canvasW * box.w
            val keyH = canvasH * box.h
            val touchW = if (keyW < TOUCH_DP.dp) TOUCH_DP.dp else keyW
            val touchH = if (keyH < TOUCH_DP.dp) TOUCH_DP.dp else keyH
            val touchX = canvasW * box.x - (touchW - keyW) / 2
            val touchY = canvasH * box.y - (touchH - keyH) / 2

            Box(
                Modifier
                    .testTag("key_" + box.id)
                    .offset(x = touchX, y = touchY)
                    .size(width = touchW, height = touchH)
                    .then(
                        if (editMode) {
                            Modifier
                                .pointerInput(box.id) {
                                    // Observe the press without consuming it, so selection and
                                    // the long-press drag below both work on the same touch.
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        onSelect(box.id)
                                    }
                                }
                                .pointerInput(box.id) {
                                    var baseX = 0f
                                    var baseY = 0f
                                    var movedX = 0f
                                    var movedY = 0f
                                    var lastGood = liveBox
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            onSelect(box.id)
                                            baseX = liveBox.x
                                            baseY = liveBox.y
                                            movedX = 0f
                                            movedY = 0f
                                            lastGood = liveBox
                                        },
                                        onDrag = { change, drag ->
                                            change.consume()
                                            movedX += drag.x
                                            movedY += drag.y
                                            val candidate = liveBox.copy(
                                                x = baseX + movedX / cwPx,
                                                y = baseY + movedY / chPx
                                            )
                                            val snapped = LayoutMath.clampAndSnap(candidate, stepX, stepY, minW, minH, candidate.w, candidate.h)
                                            if (!LayoutMath.overlaps(snapped, liveLayout, box.id)) {
                                                lastGood = snapped
                                                onChange(liveLayout.withBox(snapped))
                                            }
                                        },
                                        onDragEnd = { onChange(liveLayout.withBox(lastGood)) }
                                    )
                                }
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(width = keyW, height = keyH)
                ) {
                    keyContent(box.id, editMode && selected == box.id)
                }
                if (editMode) {
                    Box(
                        Modifier
                            .size(width = keyW, height = keyH)
                            .border(
                                width = if (selected == box.id) 2.dp else 1.dp,
                                color = if (selected == box.id) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(18.dp)
                            )
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(if (selected == box.id) 26.dp else 16.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primary)
                            .border(2.dp, MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
                            .pointerInput(box.id) {
                                var baseW = 0f
                                var baseH = 0f
                                var growX = 0f
                                var growY = 0f
                                detectDragGestures(
                                    onDragStart = {
                                        onSelect(box.id)
                                        baseW = liveBox.w
                                        baseH = liveBox.h
                                        growX = 0f
                                        growY = 0f
                                    },
                                    onDrag = { change, drag ->
                                        change.consume()
                                        growX += drag.x
                                        growY += drag.y
                                        val limitsNow = RemoteKeySpecs.limits(box.id)
                                        var w = (baseW + growX / cwPx).coerceIn(minW, maxW)
                                        var h = (baseH + growY / chPx).coerceIn(minH, maxH)
                                        if (limitsNow.lockAspect) {
                                            val scale = maxOf(w / baseW, h / baseH)
                                            w = (baseW * scale).coerceIn(minW, maxW)
                                            h = (baseH * scale).coerceIn(minH, maxH)
                                        }
                                        // Snap the drawn size to the 8 dp grid.
                                        w = LayoutMath.snap(w, stepX).coerceIn(minW, maxW)
                                        h = LayoutMath.snap(h, stepY).coerceIn(minH, maxH)
                                        val candidate = LayoutMath.clampAndSnap(liveBox.copy(w = w, h = h), stepX, stepY, minW, minH, w, h)
                                        if (!LayoutMath.overlaps(candidate, liveLayout, box.id)) {
                                            onChange(liveLayout.withBox(candidate))
                                        }
                                    }
                                )
                            }
                    )
                    if (selected == box.id) {
                        SizeHint(box = liveBox, canvasW = canvasW, canvasH = canvasH, density = density)
                    }
                }
            }
        }
    }
}

@Composable
private fun SizeHint(box: KeyBox, canvasW: Dp, canvasH: Dp, density: androidx.compose.ui.unit.Density) {
    val wDp = (canvasW * box.w).value
    val hDp = (canvasH * box.h).value
    Box(
        Modifier
            .offset(
                x = canvasW * box.x,
                y = (canvasH * box.y) - 26.dp
            )
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = "${wDp.toInt()} × ${hDp.toInt()} dp",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 11.sp
        )
    }
}


