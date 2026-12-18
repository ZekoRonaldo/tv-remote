package com.personal.samsungirremote.ir

import kotlin.math.abs

/** Picks the carrier frequency to send on, given what the phone's IR HAL reports. */
object FrequencySelection {

    const val DESIRED = 38000

    /**
     * 38 kHz when a reported range covers it, otherwise the nearest reported edge.
     * With no reported ranges at all, 38 kHz is used and the app says so in Diagnostics.
     */
    fun choose(desired: Int, ranges: List<IntRange>): Int {
        val usable = ranges.filter { it.first > 0 && it.last >= it.first }
        if (usable.isEmpty()) return desired
        if (usable.any { desired in it }) return desired
        var best = usable.first().first
        var bestDistance = Int.MAX_VALUE
        for (range in usable) {
            for (candidate in intArrayOf(range.first, range.last)) {
                val distance = abs(candidate - desired)
                if (distance < bestDistance) {
                    bestDistance = distance
                    best = candidate
                }
            }
        }
        return best
    }

    fun describe(ranges: List<IntRange>): String =
        if (ranges.isEmpty()) "none reported by the IR HAL" else ranges.joinToString(", ") { "${it.first}-${it.last} Hz" }
}
