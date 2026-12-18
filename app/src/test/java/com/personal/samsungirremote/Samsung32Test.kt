package com.personal.samsungirremote

import com.personal.samsungirremote.ir.Samsung32
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Samsung32Test {

    private val samples = listOf(
        0xE0E040BF.toInt(), // power
        0xE0E0807F.toInt(), // source
        0xE0E0E01F.toInt(), // volume up
        0xE0E006F9.toInt(), // up
        0xE0E08877.toInt(), // digit 0
        0xE0E036C9.toInt(), // red
        0xE0E000FF.toInt()  // command 0x00, inverse 0xFF
    )

    @Test
    fun patternLengthIsTwoPlusThirtyTwoBitsPlusTrailingMark() {
        assertEquals(67, Samsung32.PATTERN_LENGTH)
        assertEquals(67, Samsung32.encode(0xE0E040BF.toInt()).size)
    }

    @Test
    fun encodeDecodeRoundTrip() {
        for (code in samples) {
            val pattern = Samsung32.encode(code)
            assertEquals("round trip failed for ${Samsung32.format(code)}", code, Samsung32.decode(pattern))
        }
    }

    @Test
    fun headerAndTrailingTimingsAreTheSamsung32Ones() {
        val pattern = Samsung32.encode(0xE0E040BF.toInt())
        assertEquals(4500, pattern[0])
        assertEquals(4500, pattern[1])
        assertEquals(560, pattern[pattern.size - 1])
        assertEquals(560, pattern[2])
    }

    @Test
    fun everyBitIsAMarkThenTheSpaceThatCarriesTheBit() {
        val code = 0xE0E040BF.toInt()
        val pattern = Samsung32.encode(code)
        for (bit in 0 until 32) {
            val shift = 31 - bit
            val markIndex = 2 + bit * 2
            val spaceIndex = markIndex + 1
            assertEquals(560, pattern[markIndex])
            val expectedSpace = if ((code ushr shift) and 1 == 1) 1690 else 560
            assertEquals("bit $shift space", expectedSpace, pattern[spaceIndex])
        }
    }

    @Test
    fun commandAndInverseXorTo0xFF() {
        for (code in samples) {
            assertEquals(0xFF, Samsung32.command(code) xor Samsung32.inverse(code))
            assertTrue(Samsung32.isChecksumValid(code))
        }
    }

    @Test
    fun aCodeWithoutItsInverseIsReportedAsInvalid() {
        // 0xFFFF as the low half is command 0xFF with inverse 0xFF, which cannot be right.
        assertTrue(!Samsung32.isChecksumValid(0xE0E0FFFF.toInt()))
        assertTrue(!Samsung32.isChecksumValid(0xE0E04000.toInt()))
    }

    @Test
    fun buildPutsAddressCommandAndInverseTogether() {
        val built = Samsung32.build(0xE0E0, 0x40)
        assertEquals(0xE0E040BF.toInt(), built)
        assertEquals(0xE0E0, Samsung32.address(built))
        assertEquals(0x40, Samsung32.command(built))
        assertEquals(0xBF, Samsung32.inverse(built))
    }

    @Test
    fun decodeRejectsAnythingThatIsNotAFrame() {
        assertNull(Samsung32.decode(intArrayOf(1, 2, 3)))
        val good = Samsung32.encode(0xE0E040BF.toInt())
        val badHeader = good.copyOf().also { it[0] = 4000 }
        assertNull(Samsung32.decode(badHeader))
        val badSpace = good.copyOf().also { it[3] = 900 }
        assertNull(Samsung32.decode(badSpace))
        val badTail = good.copyOf().also { it[it.size - 1] = 0 }
        assertNull(Samsung32.decode(badTail))
    }

    @Test
    fun parseAcceptsTheFormsAPersonWouldType() {
        assertEquals(0xE0E040BF.toInt(), Samsung32.parse("E0E040BF"))
        assertEquals(0xE0E040BF.toInt(), Samsung32.parse("0xE0E040BF"))
        assertEquals(0xE0E040BF.toInt(), Samsung32.parse("e0e0 40bf"))
        assertEquals(0xE0E040BF.toInt(), Samsung32.parse(" E0E0_40BF "))
        assertNull(Samsung32.parse(""))
        assertNull(Samsung32.parse("nope"))
        assertNull(Samsung32.parse("E0E040BF00"))
    }

    @Test
    fun formatIsEightUpperCaseDigits() {
        assertEquals("E0E040BF", Samsung32.format(0xE0E040BF.toInt()))
        assertEquals("000000FF", Samsung32.format(0xFF))
    }
}
