package com.personal.samsungirremote

import com.personal.samsungirremote.ir.FrequencySelection
import org.junit.Assert.assertEquals
import org.junit.Test

class FrequencySelectionTest {

    @Test
    fun uses38kWhenARangeCoversIt() {
        assertEquals(38000, FrequencySelection.choose(38000, listOf(30000..56000)))
    }

    @Test
    fun picksTheNearestEdgeWhen38kIsOutsideEveryRange() {
        assertEquals(40000, FrequencySelection.choose(38000, listOf(40000..56000)))
        assertEquals(36000, FrequencySelection.choose(38000, listOf(30000..36000)))
        assertEquals(36000, FrequencySelection.choose(38000, listOf(30000..36000, 40000..56000)))
    }

    @Test
    fun assumes38kWhenTheHalReportsNothing() {
        assertEquals(38000, FrequencySelection.choose(38000, emptyList()))
        assertEquals(38000, FrequencySelection.choose(38000, listOf(0..0)))
    }
}
