package com.personal.samsungirremote

import com.personal.samsungirremote.ir.HoldRepeater
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HoldRepeaterTest {

    private val power = 0xE0E040BF.toInt()

    @Test
    fun oneFrameOnPressAndOneEveryHundredAndTenMillisecondsWhileHeld() = runTest {
        val sends = mutableListOf<Long>()
        val repeater = HoldRepeater(
            scope = backgroundScope,
            intervalMs = 110L,
            debounceMs = 60L,
            clock = { testScheduler.currentTime },
            onSend = { sends.add(testScheduler.currentTime) }
        )

        repeater.press(power, repeat = true)
        assertEquals(1, sends.size)

        testScheduler.advanceTimeBy(110)
        testScheduler.runCurrent()
        assertEquals(2, sends.size)

        testScheduler.advanceTimeBy(110)
        testScheduler.runCurrent()
        assertEquals(3, sends.size)

        repeater.release()
        testScheduler.advanceTimeBy(1_000)
        testScheduler.runCurrent()
        assertEquals(3, sends.size)
    }

    @Test
    fun aButtonWithoutRepeatSendsOnceAndStaysQuiet() = runTest {
        var count = 0
        val repeater = HoldRepeater(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            onSend = { count++ }
        )
        repeater.press(power, repeat = false)
        testScheduler.advanceTimeBy(1_000)
        testScheduler.runCurrent()
        assertEquals(1, count)
    }

    @Test
    fun aSecondPressInsideSixtyMillisecondsIsIgnored() = runTest {
        var count = 0
        val repeater = HoldRepeater(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            onSend = { count++ }
        )
        repeater.press(power, repeat = false)
        repeater.release()
        testScheduler.advanceTimeBy(30)
        repeater.press(power, repeat = false)
        assertEquals(1, count)

        testScheduler.advanceTimeBy(40)
        repeater.press(power, repeat = false)
        assertEquals(2, count)
    }

    @Test
    fun differentCodesDoNotDebounceEachOther() = runTest {
        var count = 0
        val repeater = HoldRepeater(
            scope = backgroundScope,
            clock = { testScheduler.currentTime },
            onSend = { count++ }
        )
        repeater.press(power, repeat = false)
        repeater.press(0xE0E0E01F.toInt(), repeat = false)
        assertEquals(2, count)
    }
}
