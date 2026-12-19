package com.personal.samsungirremote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.data.ButtonIcon
import com.personal.samsungirremote.ui.imageVectorFor
import com.personal.samsungirremote.ui.theme.KeyLook

/**
 * The ring: four directions and OK in the middle. Sized to whichever of width or height
 * is smaller, so it stays circular in both orientations.
 */
@Composable
fun DPad(
    modifier: Modifier = Modifier,
    onDirectionPress: (String) -> Unit,
    onRelease: () -> Unit,
    ringLook: KeyLook? = null,
    arrowLook: KeyLook? = null,
    okLook: KeyLook? = null,
    enabled: Boolean = true
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val diameter = if (maxWidth < maxHeight) maxWidth else maxHeight
        val arrow = diameter * 0.24f
        val center = diameter * 0.32f
        val ringShape = ringLook?.shape ?: CircleShape
        Box(
            modifier = Modifier
                .size(diameter)
                .then(
                    if ((ringLook?.shadow ?: 0.dp) > 0.dp) Modifier.shadow(ringLook!!.shadow, ringShape)
                    else Modifier
                )
                .clip(ringShape)
                .then(
                    if (ringLook?.brush != null) Modifier.background(ringLook.brush)
                    else Modifier.background(ringLook?.color ?: MaterialTheme.colorScheme.surfaceContainer)
                )
                .then(
                    if (ringLook?.borderColor != null) Modifier.border(ringLook.borderWidth, ringLook.borderColor, ringShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                DirectionKey("Up", ButtonIcon.UP, arrow, onDirectionPress, onRelease, arrowLook, enabled)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DirectionKey("Left", ButtonIcon.LEFT, arrow, onDirectionPress, onRelease, arrowLook, enabled)
                    KeyButton(
                        label = "OK",
                        onPressStart = { onDirectionPress("ok") },
                        modifier = Modifier.size(center),
                        shape = CircleShape,
                        minHeight = 0.dp,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        labelStyleIsSmall = true,
                        onPressEnd = onRelease,
                        enabled = enabled,
                        look = okLook
                    )
                    DirectionKey("Right", ButtonIcon.RIGHT, arrow, onDirectionPress, onRelease, arrowLook, enabled)
                }
                DirectionKey("Down", ButtonIcon.DOWN, arrow, onDirectionPress, onRelease, arrowLook, enabled)
            }
        }
    }
}

@Composable
private fun DirectionKey(
    label: String,
    icon: ButtonIcon,
    size: androidx.compose.ui.unit.Dp,
    onDirectionPress: (String) -> Unit,
    onRelease: () -> Unit,
    look: KeyLook?,
    enabled: Boolean
) {
    KeyButton(
        label = label,
        onPressStart = { onDirectionPress(label.lowercase()) },
        modifier = Modifier.size(size),
        icon = imageVectorFor(icon),
        shape = CircleShape,
        minHeight = 0.dp,
        showLabel = false,
        onPressEnd = onRelease,
        enabled = enabled,
        look = look
    )
}
