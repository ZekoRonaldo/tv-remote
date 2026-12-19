package com.personal.samsungirremote.ui.remote

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.personal.samsungirremote.data.ButtonIcon
import com.personal.samsungirremote.data.RemoteKeys
import com.personal.samsungirremote.ui.components.DPad
import com.personal.samsungirremote.ui.components.KeyButton
import com.personal.samsungirremote.ui.components.Rocker
import com.personal.samsungirremote.ui.imageVectorFor
import com.personal.samsungirremote.ui.theme.KeyLook
import com.personal.samsungirremote.ui.theme.RemoteThemeSpec

/** How big one key may get, in dp. Every key uses the same rules; only the numbers differ. */
data class KeyLimits(
    val minW: Float = 40f,
    val minH: Float = 40f,
    val maxW: Float = 160f,
    val maxH: Float = 160f,
    val lockAspect: Boolean = false
)

/**
 * One catalogue for every key in the app, main screen and More Keys alike, so nothing can be
 * left out of the layout model or out of edit mode.
 */
object RemoteKeySpecs {

    val colourKeys = setOf(RemoteKeys.RED, RemoteKeys.GREEN, RemoteKeys.YELLOW, RemoteKeys.BLUE)

    fun label(id: String): String = when (id) {
        RemoteKeys.POWER -> "Power"
        RemoteKeys.SOURCE -> "Source"
        RemoteKeys.MUTE -> "Mute"
        RemoteKeys.BACK -> "Back"
        RemoteKeys.HOME -> "Home"
        RemoteKeys.MENU -> "Menu"
        RemoteKeys.DIGITS -> "123"
        RemoteKeys.MORE -> "More keys"
        RemoteKeys.RED -> "Red"
        RemoteKeys.GREEN -> "Green"
        RemoteKeys.YELLOW -> "Yellow"
        RemoteKeys.BLUE -> "Blue"
        RemoteKeys.REWIND -> "Rew"
        RemoteKeys.PLAY -> "Play"
        RemoteKeys.PAUSE -> "Pause"
        RemoteKeys.STOP -> "Stop"
        RemoteKeys.FORWARD -> "Fwd"
        RemoteKeys.INFO -> "Info"
        RemoteKeys.GUIDE -> "Guide"
        RemoteKeys.TOOLS -> "Tools"
        RemoteKeys.EXIT -> "Exit"
        else -> id
    }

    fun icon(id: String): ButtonIcon? = when (id) {
        RemoteKeys.POWER -> ButtonIcon.POWER
        RemoteKeys.SOURCE -> ButtonIcon.SOURCE
        RemoteKeys.MUTE -> ButtonIcon.MUTE
        RemoteKeys.BACK -> ButtonIcon.BACK
        RemoteKeys.HOME -> ButtonIcon.HOME
        RemoteKeys.MENU -> ButtonIcon.MENU
        RemoteKeys.REWIND -> ButtonIcon.REWIND
        RemoteKeys.PLAY -> ButtonIcon.PLAY
        RemoteKeys.PAUSE -> ButtonIcon.PAUSE
        RemoteKeys.STOP -> ButtonIcon.STOP
        RemoteKeys.FORWARD -> ButtonIcon.FORWARD
        RemoteKeys.INFO -> ButtonIcon.INFO
        RemoteKeys.GUIDE -> ButtonIcon.GUIDE
        RemoteKeys.TOOLS -> ButtonIcon.TOOLS
        RemoteKeys.EXIT -> ButtonIcon.EXIT
        else -> null
    }

    fun colour(id: String): Color? = when (id) {
        RemoteKeys.RED -> Color(0xFFE53935)
        RemoteKeys.GREEN -> Color(0xFF43A047)
        RemoteKeys.YELLOW -> Color(0xFFFDD835)
        RemoteKeys.BLUE -> Color(0xFF1E88E5)
        else -> null
    }

    /**
     * Limits per key. The colour keys are round, so they keep their aspect and get a taller
     * ceiling than a normal key, which keeps them available as tall strips if he wants them.
     */
    fun limits(id: String): KeyLimits = when {
        colourKeys.contains(id) -> KeyLimits(minW = 40f, minH = 40f, maxW = 160f, maxH = 240f, lockAspect = true)
        id == RemoteKeys.DPAD -> KeyLimits(minW = 120f, minH = 120f, maxW = 320f, maxH = 320f)
        id == RemoteKeys.ROCKER_VOL || id == RemoteKeys.ROCKER_CH ->
            KeyLimits(minW = 56f, minH = 120f, maxW = 160f, maxH = 420f)
        else -> KeyLimits(minW = 40f, minH = 40f, maxW = 160f, maxH = 160f)
    }
}

/** Draws any key in the app. The same component for every id, so edit mode can cover all of them. */
@Composable
fun RemoteKeyView(
    id: String,
    spec: RemoteThemeSpec,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onPress: (String) -> Unit = {},
    onRelease: () -> Unit = {},
    onOpenMoreKeys: () -> Unit = {},
    onOpenDigits: () -> Unit = {}
) {
    val colour = RemoteKeySpecs.colour(id)
    val label = RemoteKeySpecs.label(id)
    val icon = RemoteKeySpecs.icon(id)?.let { imageVectorFor(it) }

    when (id) {
        RemoteKeys.ROCKER_VOL -> Rocker(
            title = "Vol",
            upIcon = imageVectorFor(ButtonIcon.VOLUME_UP)!!,
            downIcon = imageVectorFor(ButtonIcon.VOLUME_DOWN)!!,
            modifier = modifier,
            onUpPress = { onPress("volume_up") },
            onDownPress = { onPress("volume_down") },
            onRelease = onRelease,
            containerLook = spec.rocker,
            keyLook = spec.rockerKey,
            enabled = enabled
        )

        RemoteKeys.ROCKER_CH -> Rocker(
            title = "Ch",
            upIcon = imageVectorFor(ButtonIcon.CHANNEL_UP)!!,
            downIcon = imageVectorFor(ButtonIcon.CHANNEL_DOWN)!!,
            modifier = modifier,
            onUpPress = { onPress("channel_up") },
            onDownPress = { onPress("channel_down") },
            onRelease = onRelease,
            containerLook = spec.rocker,
            keyLook = spec.rockerKey,
            enabled = enabled
        )

        RemoteKeys.DPAD -> DPad(
            modifier = modifier,
            onDirectionPress = onPress,
            onRelease = onRelease,
            ringLook = spec.dpadRing,
            arrowLook = spec.dpadArrow,
            okLook = spec.dpadOk,
            enabled = enabled
        )

        RemoteKeys.DIGITS -> KeyButton(
            label = label,
            onPressStart = onOpenDigits,
            modifier = modifier,
            minHeight = 0.dp,
            enabled = enabled,
            look = spec.key
        )

        RemoteKeys.MORE -> KeyButton(
            label = "More keys",
            onPressStart = onOpenMoreKeys,
            modifier = modifier,
            minHeight = 0.dp,
            labelStyleIsSmall = true,
            enabled = enabled,
            look = spec.key
        )

        else -> {
            val look: KeyLook = if (colour != null) {
                spec.key.copy(
                    brush = null,
                    color = colour,
                    contentColor = Color.Black,
                    shape = CircleShape
                )
            } else if (id == RemoteKeys.POWER) {
                spec.accentKey
            } else {
                spec.key
            }
            KeyButton(
                label = label,
                onPressStart = { onPress(id) },
                modifier = modifier,
                icon = icon,
                minHeight = 0.dp,
                labelStyleIsSmall = colour != null || id in setOf(
                    RemoteKeys.REWIND, RemoteKeys.PLAY, RemoteKeys.PAUSE,
                    RemoteKeys.STOP, RemoteKeys.FORWARD, RemoteKeys.INFO,
                    RemoteKeys.GUIDE, RemoteKeys.TOOLS, RemoteKeys.EXIT
                ),
                onPressEnd = onRelease,
                enabled = enabled,
                look = look
            )
        }
    }
}
