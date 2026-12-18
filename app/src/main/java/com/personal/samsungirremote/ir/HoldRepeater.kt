package com.personal.samsungirremote.ir

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Turns a press-and-hold into one frame per [intervalMs] while the finger stays down.
 *
 * The first frame goes out immediately on press. A second press of the same code inside
 * [debounceMs] is ignored, which is what stops a fast double tap from firing twice.
 * Release stops the repeats at once.
 */
class HoldRepeater(
    private val scope: CoroutineScope,
    private val intervalMs: Long = 110L,
    private val debounceMs: Long = 60L,
    private val clock: () -> Long = { SystemClock.elapsedRealtime() },
    private val onSend: (Int) -> Unit
) {
    private val lastSent = HashMap<Int, Long>()
    private var job: Job? = null

    val isHolding: Boolean get() = job?.isActive == true

    fun press(code: Int, repeat: Boolean) {
        val now = clock()
        val previous = lastSent[code]
        if (previous != null && now - previous < debounceMs) return
        lastSent[code] = now
        onSend(code)
        job?.cancel()
        job = null
        if (!repeat) return
        job = scope.launch {
            while (isActive) {
                delay(intervalMs)
                lastSent[code] = clock()
                onSend(code)
            }
        }
    }

    fun release() {
        job?.cancel()
        job = null
    }
}
