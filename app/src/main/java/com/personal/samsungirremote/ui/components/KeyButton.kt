package com.personal.samsungirremote.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.ui.theme.KeyLook

/**
 * A remote key: ripple, a small press-scale animation, and press/release callbacks so the
 * caller can repeat while the finger stays down. Minimum touch target is 48dp by default.
 *
 * Pass [look] to paint the key for the active theme; without it the key falls back to the
 * Material colours every other screen uses.
 */
@Composable
fun KeyButton(
    label: String,
    onPressStart: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    shape: Shape = RoundedCornerShape(20.dp),
    minHeight: Dp = 56.dp,
    showLabel: Boolean = true,
    labelStyleIsSmall: Boolean = false,
    enabled: Boolean = true,
    onPressEnd: () -> Unit = {},
    look: KeyLook? = null
) {
    var pressed by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "key-press"
    )

    val effectiveShape = look?.shape ?: shape
    val fill = look?.color ?: containerColor
    val fg = look?.contentColor?.takeIf { it != Color.Unspecified } ?: contentColor
    val baseStyle = if (labelStyleIsSmall) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge
    val textStyle = baseStyle.copy(
        fontFamily = look?.fontFamily ?: baseStyle.fontFamily,
        fontWeight = look?.fontWeight ?: baseStyle.fontWeight,
        fontSize = look?.fontSize ?: baseStyle.fontSize,
        letterSpacing = look?.letterSpacing ?: baseStyle.letterSpacing
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .graphicsLayer { scaleX = scale; scaleY = scale }
    ) {
        look?.hardShadow?.let { shadowColor ->
            Box(
                Modifier
                    .fillMaxSize()
                    .offset(y = 5.dp)
                    .clip(effectiveShape)
                    .background(shadowColor)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if ((look?.shadow ?: 0.dp) > 0.dp) Modifier.shadow(look!!.shadow, effectiveShape) else Modifier)
                .clip(effectiveShape)
                .then(if (look?.brush != null) Modifier.background(look.brush) else Modifier.background(fill))
                .then(
                    if (look?.borderColor != null) Modifier.border(look.borderWidth, look.borderColor, effectiveShape)
                    else Modifier
                )
                .then(if (!enabled) Modifier.background(Color.Black.copy(alpha = 0.25f)) else Modifier)
                .indication(interactionSource, ripple())
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            val press = PressInteraction.Press(Offset.Zero)
                            interactionSource.emit(press)
                            onPressStart()
                            tryAwaitRelease()
                            interactionSource.emit(PressInteraction.Release(press))
                            pressed = false
                            onPressEnd()
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (enabled) fg else fg.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (showLabel) {
                    Text(
                        text = if (look?.uppercase == true) label.uppercase() else label,
                        color = if (enabled) fg else fg.copy(alpha = 0.5f),
                        style = textStyle,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = if (icon != null) 4.dp else 0.dp)
                    )
                }
            }
        }
    }
}
