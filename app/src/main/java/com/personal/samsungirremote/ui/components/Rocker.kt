package com.personal.samsungirremote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.ui.theme.KeyLook

/** A vertical pill rocker: two keys in one rounded column, like the volume bar on a remote. */
@Composable
fun Rocker(
    title: String,
    upIcon: ImageVector,
    downIcon: ImageVector,
    modifier: Modifier = Modifier,
    onUpPress: () -> Unit,
    onDownPress: () -> Unit,
    onRelease: () -> Unit,
    containerLook: KeyLook? = null,
    keyLook: KeyLook? = null,
    enabled: Boolean = true
) {
    val shape = containerLook?.shape ?: RoundedCornerShape(50)
    Column(
        modifier = modifier
            .then(if ((containerLook?.shadow ?: 0.dp) > 0.dp) Modifier.shadow(containerLook!!.shadow, shape) else Modifier)
            .clip(shape)
            .then(if (containerLook?.brush != null) Modifier.background(containerLook.brush) else Modifier.background(containerLook?.color ?: MaterialTheme.colorScheme.surfaceContainer))
            .then(if (containerLook?.borderColor != null) Modifier.border(containerLook.borderWidth, containerLook.borderColor, shape) else Modifier)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        KeyButton(
            label = "$title +",
            onPressStart = onUpPress,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            icon = upIcon,
            shape = RoundedCornerShape(50),
            minHeight = 0.dp,
            labelStyleIsSmall = true,
            onPressEnd = onRelease,
            enabled = enabled,
            look = keyLook
        )
        KeyButton(
            label = "$title -",
            onPressStart = onDownPress,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            icon = downIcon,
            shape = RoundedCornerShape(50),
            minHeight = 0.dp,
            labelStyleIsSmall = true,
            onPressEnd = onRelease,
            enabled = enabled,
            look = keyLook
        )
    }
}
