package com.personal.samsungirremote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.data.ButtonIcon
import com.personal.samsungirremote.ui.imageVectorFor

/**
 * The ring: four directions and OK in the middle. Sized to whichever of width or height
 * is smaller, so it stays circular in both orientations.
 */
@Composable
fun DPad(
    modifier: Modifier = Modifier,
    onDirectionPress: (String) -> Unit,
    onRelease: () -> Unit
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val diameter = if (maxWidth < maxHeight) maxWidth else maxHeight
        val arrow = diameter * 0.24f
        val center = diameter * 0.32f
        Box(
            modifier = Modifier
                .size(diameter)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                KeyButton(
                    label = "Up",
                    onPressStart = { onDirectionPress("up") },
                    modifier = Modifier.size(arrow),
                    icon = imageVectorFor(ButtonIcon.UP),
                    shape = CircleShape,
                    minHeight = 0.dp,
                    showLabel = false,
                    onPressEnd = onRelease
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KeyButton(
                        label = "Left",
                        onPressStart = { onDirectionPress("left") },
                        modifier = Modifier.size(arrow),
                        icon = imageVectorFor(ButtonIcon.LEFT),
                        shape = CircleShape,
                        minHeight = 0.dp,
                        showLabel = false,
                        onPressEnd = onRelease
                    )
                    KeyButton(
                        label = "OK",
                        onPressStart = { onDirectionPress("ok") },
                        modifier = Modifier.size(center),
                        shape = CircleShape,
                        minHeight = 0.dp,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        labelStyleIsSmall = true,
                        onPressEnd = onRelease
                    )
                    KeyButton(
                        label = "Right",
                        onPressStart = { onDirectionPress("right") },
                        modifier = Modifier.size(arrow),
                        icon = imageVectorFor(ButtonIcon.RIGHT),
                        shape = CircleShape,
                        minHeight = 0.dp,
                        showLabel = false,
                        onPressEnd = onRelease
                    )
                }
                KeyButton(
                    label = "Down",
                    onPressStart = { onDirectionPress("down") },
                    modifier = Modifier.size(arrow),
                    icon = imageVectorFor(ButtonIcon.DOWN),
                    shape = CircleShape,
                    minHeight = 0.dp,
                    showLabel = false,
                    onPressEnd = onRelease
                )
            }
        }
    }
}
