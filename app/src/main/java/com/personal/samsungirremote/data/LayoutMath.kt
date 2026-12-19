package com.personal.samsungirremote.data

/**
 * The rules the editor applies to every key, kept as pure functions so they can be tested
 * without a screen: snap to the grid, stay inside the canvas, never sit on top of another key.
 */
object LayoutMath {

    private const val EPS = 0.0005f

    fun snap(value: Float, step: Float): Float =
        if (step <= 0f) value else Math.round(value / step) * step

    /** Clamps a key to the canvas and the grid, using [width] and [height] as its new size. */
    fun clampAndSnap(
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
        x = snap(x, stepX).coerceIn(0f, 1f - w)
        y = snap(y, stepY).coerceIn(0f, 1f - h)
        return box.copy(x = x, y = y, w = w, h = h)
    }

    fun overlaps(candidate: KeyBox, layout: RemoteLayout, id: String): Boolean =
        layout.items.any { other ->
            other.id != id &&
                candidate.x < other.right - EPS &&
                candidate.right > other.x + EPS &&
                candidate.y < other.bottom - EPS &&
                candidate.bottom > other.y + EPS
        }
}
