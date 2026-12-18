package com.personal.samsungirremote.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.ui.graphics.vector.ImageVector
import com.personal.samsungirremote.data.ButtonIcon

/** Material icon per catalog icon name. Digits and colour keys are drawn as text, not icons. */
fun imageVectorFor(icon: ButtonIcon): ImageVector? = when (icon) {
    ButtonIcon.POWER -> Icons.Filled.PowerSettingsNew
    ButtonIcon.SOURCE -> Icons.Filled.Input
    ButtonIcon.MUTE -> Icons.Filled.VolumeOff
    ButtonIcon.VOLUME_UP -> Icons.Filled.VolumeUp
    ButtonIcon.VOLUME_DOWN -> Icons.Filled.VolumeDown
    ButtonIcon.CHANNEL_UP -> Icons.Filled.KeyboardArrowUp
    ButtonIcon.CHANNEL_DOWN -> Icons.Filled.KeyboardArrowDown
    ButtonIcon.UP -> Icons.Filled.KeyboardArrowUp
    ButtonIcon.DOWN -> Icons.Filled.KeyboardArrowDown
    ButtonIcon.LEFT -> Icons.Filled.KeyboardArrowLeft
    ButtonIcon.RIGHT -> Icons.Filled.KeyboardArrowRight
    ButtonIcon.OK -> Icons.Filled.Check
    ButtonIcon.BACK -> Icons.Filled.ArrowBack
    ButtonIcon.EXIT -> Icons.Filled.Close
    ButtonIcon.MENU -> Icons.Filled.Menu
    ButtonIcon.HOME -> Icons.Filled.Home
    ButtonIcon.INFO -> Icons.Filled.Info
    ButtonIcon.GUIDE -> Icons.Filled.HelpOutline
    ButtonIcon.TOOLS -> Icons.Filled.Build
    ButtonIcon.PLAY -> Icons.Filled.PlayArrow
    ButtonIcon.PAUSE -> Icons.Filled.Pause
    ButtonIcon.STOP -> Icons.Filled.Stop
    ButtonIcon.REWIND -> Icons.Filled.FastRewind
    ButtonIcon.FORWARD -> Icons.Filled.FastForward
    ButtonIcon.DIGIT, ButtonIcon.RED, ButtonIcon.GREEN, ButtonIcon.YELLOW, ButtonIcon.BLUE, ButtonIcon.GENERIC -> null
}
