package com.personal.samsungirremote.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * One key on the remote canvas. The four numbers are fractions of the canvas, so the same
 * arrangement fits a small phone, a large one, and both orientations.
 */
@Serializable
data class KeyBox(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float
) {
    val right: Float get() = x + w
    val bottom: Float get() = y + h
}

/** The arrangement of the remote's keys. Missing ids fall back to the default box. */
@Serializable
data class RemoteLayout(val items: List<KeyBox> = emptyList()) {

    fun boxFor(id: String): KeyBox? = items.firstOrNull { it.id == id }

    fun withBox(box: KeyBox): RemoteLayout =
        copy(items = items.map { if (it.id == box.id) box else it })

    fun mergedOver(fallback: RemoteLayout): RemoteLayout {
        val known = items.associateBy { it.id }
        val result = fallback.items.map { known[it.id] ?: it }
        // Keep any extra boxes the user has that the fallback does not know about.
        val extra = items.filter { box -> fallback.items.none { it.id == box.id } }
        return RemoteLayout(result + extra)
    }

    companion object {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        fun encode(layout: RemoteLayout): String = json.encodeToString(serializer(), layout)

        fun decode(text: String?): RemoteLayout? =
            text?.takeIf { it.isNotBlank() }?.let {
                runCatching { json.decodeFromString(serializer(), it) }.getOrNull()
            }
    }
}

/** The ids the editor can move and resize, in the order they appear on the screen. */
object RemoteKeys {
    const val POWER = "power"
    const val SOURCE = "source"
    const val MUTE = "mute"
    const val ROCKER_VOL = "rocker_vol"
    const val DPAD = "dpad"
    const val ROCKER_CH = "rocker_ch"
    const val BACK = "back"
    const val HOME = "home"
    const val MENU = "menu"
    const val DIGITS = "key_digits"
    const val MORE = "key_more"

    val all = listOf(
        POWER, SOURCE, MUTE, ROCKER_VOL, DPAD, ROCKER_CH,
        BACK, HOME, MENU, DIGITS, MORE
    )

    /** Composite keys are drawn as one unit, so they are dragged as one unit. */
    fun isComposite(id: String): Boolean = id == ROCKER_VOL || id == ROCKER_CH || id == DPAD
}

/**
 * Where every key sits before the user moves anything. Fractions are of the content canvas:
 * the area under the top bar, above the extra-keys panel.
 */
object DefaultLayouts {

    private const val GAP_X = 0.0305f

    private fun row(cells: List<Pair<String, Float>>, y: Float, h: Float, gap: Float = GAP_X): List<KeyBox> {
        val sum = cells.sumOf { it.second.toDouble() }.toFloat()
        val usable = 1f - gap * (cells.size - 1)
        var x = 0f
        return cells.map { (id, weight) ->
            val w = usable * weight / sum
            val box = KeyBox(id, x, y, w, h)
            x += w + gap
            box
        }
    }

    /** Three keys across, the D-pad band, three keys across, then the two bottom keys. */
    fun portrait(): RemoteLayout {
        val items = mutableListOf<KeyBox>()
        items += row(listOf(RemoteKeys.POWER to 1f, RemoteKeys.SOURCE to 1f, RemoteKeys.MUTE to 1f), 0f, 0.125f)
        items += row(
            listOf(RemoteKeys.ROCKER_VOL to 0.24f, RemoteKeys.DPAD to 0.52f, RemoteKeys.ROCKER_CH to 0.24f),
            0.1685f, 0.533f
        )
        items += row(listOf(RemoteKeys.BACK to 1f, RemoteKeys.HOME to 1f, RemoteKeys.MENU to 1f), 0.7453f, 0.125f)
        items += row(listOf(RemoteKeys.DIGITS to 1f, RemoteKeys.MORE to 1f), 0.9138f, 0.0861f)
        return RemoteLayout(items)
    }

    /** Six keys down the left, the D-pad in the middle, rockers and the two bottom keys on the right. */
    fun landscape(): RemoteLayout {
        val items = mutableListOf<KeyBox>()
        val leftW = 0.271f
        val rightX = 0.7286f
        val gapY = 0.027f
        val leftKeys = listOf(
            RemoteKeys.POWER, RemoteKeys.SOURCE, RemoteKeys.MUTE,
            RemoteKeys.BACK, RemoteKeys.HOME, RemoteKeys.MENU
        )
        val keyH = (1f - gapY * (leftKeys.size - 1)) / leftKeys.size
        leftKeys.forEachIndexed { index, id ->
            items += KeyBox(id, 0f, index * (keyH + gapY), leftW, keyH)
        }
        items += KeyBox(RemoteKeys.DPAD, 0.287f, 0f, 0.426f, 1f)
        val rockerW = (rightW() - 0.0103f) / 2f
        items += KeyBox(RemoteKeys.ROCKER_VOL, rightX, 0f, rockerW, 0.55f)
        items += KeyBox(RemoteKeys.ROCKER_CH, rightX + rockerW + 0.0103f, 0f, rockerW, 0.55f)
        items += KeyBox(RemoteKeys.DIGITS, rightX, 0.58f, rightW(), 0.19f)
        items += KeyBox(RemoteKeys.MORE, rightX, 0.79f, rightW(), 0.19f)
        return RemoteLayout(items)
    }

    private fun rightW(): Float = 1f - 0.7286f

    fun forOrientation(landscape: Boolean): RemoteLayout =
        if (landscape) landscape() else portrait()
}
