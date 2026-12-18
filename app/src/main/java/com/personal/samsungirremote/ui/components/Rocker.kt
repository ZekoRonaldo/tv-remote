package com.personal.samsungirremote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** A vertical pill rocker: two keys in one rounded column, like the volume bar on a remote. */
@Composable
fun Rocker(
    title: String,
    upIcon: ImageVector,
    downIcon: ImageVector,
    modifier: Modifier = Modifier,
    onUpPress: () -> Unit,
    onDownPress: () -> Unit,
    onRelease: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceContainer)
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
            onPressEnd = onRelease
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
            onPressEnd = onRelease
        )
    }
}
