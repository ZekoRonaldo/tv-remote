package com.personal.samsungirremote

import com.personal.samsungirremote.data.ButtonIcon
import com.personal.samsungirremote.data.CodeCatalogParser
import com.personal.samsungirremote.ir.Samsung32
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CodeCatalogParserTest {

    private val assetText: String by lazy {
        val file = File("src/main/assets/ir_codes.json")
        assertTrue("ir_codes.json is missing at ${file.absolutePath}", file.exists())
        file.readText()
    }

    @Test
    fun theShippedCatalogLoadsAndCoversEveryButtonInTheSpec() {
        val catalog = CodeCatalogParser.parse(assetText)
        assertEquals(38, catalog.all.size)
        assertEquals(0xE0E0, catalog.address)

        val expectedIds = listOf(
            "power", "source", "mute", "volume_up", "volume_down", "channel_up", "channel_down",
            "up", "down", "left", "right", "ok", "back", "exit", "menu", "home", "info", "guide", "tools",
            "digit_0", "digit_1", "digit_2", "digit_3", "digit_4", "digit_5", "digit_6", "digit_7", "digit_8", "digit_9",
            "play", "pause", "stop", "rewind", "fast_forward", "red", "green", "yellow", "blue"
        )
        expectedIds.forEach { id -> assertNotNull("missing button $id", catalog.byId(id)) }
        assertEquals(expectedIds.size, catalog.all.size)
    }

    @Test
    fun documentedCodesAreTheOnesTheSpecLists() {
        val catalog = CodeCatalogParser.parse(assetText)
        assertEquals(0xE0E040BF.toInt(), catalog.byId("power")!!.code)
        assertEquals(0xE0E0807F.toInt(), catalog.byId("source")!!.code)
        assertEquals(0xE0E0F00F.toInt(), catalog.byId("mute")!!.code)
        assertEquals(0xE0E0E01F.toInt(), catalog.byId("volume_up")!!.code)
        assertEquals(0xE0E0D02F.toInt(), catalog.byId("volume_down")!!.code)
        assertEquals(0xE0E048B7.toInt(), catalog.byId("channel_up")!!.code)
        assertEquals(0xE0E008F7.toInt(), catalog.byId("channel_down")!!.code)
        assertEquals(0xE0E016E9.toInt(), catalog.byId("ok")!!.code)
        assertEquals(0xE0E01AE5.toInt(), catalog.byId("back")!!.code)
        assertEquals(0xE0E09E61.toInt(), catalog.byId("home")!!.code)
        assertEquals(0xE0E08877.toInt(), catalog.byId("digit_0")!!.code)
        assertEquals(0xE0E0708F.toInt(), catalog.byId("digit_9")!!.code)
    }

    @Test
    fun everyShippedCodeIsAValidSamsung32Frame() {
        val catalog = CodeCatalogParser.parse(assetText)
        catalog.all.forEach { button ->
            assertTrue("${button.id} fails the inverse check", Samsung32.isChecksumValid(button.code))
            assertEquals("${button.id} is not on address E0E0", 0xE0E0, Samsung32.address(button.code))
            assertEquals(button.code, Samsung32.decode(Samsung32.encode(button.code)))
        }
    }

    @Test
    fun holdIsSetExactlyWhereTheSpecWantsRepeat() {
        val catalog = CodeCatalogParser.parse(assetText)
        val holdIds = catalog.all.filter { it.hold }.map { it.id }.toSet()
        assertEquals(
            setOf("volume_up", "volume_down", "channel_up", "channel_down", "up", "down", "left", "right", "rewind", "fast_forward"),
            holdIds
        )
    }

    @Test
    fun iconsAndLabelsSurviveTheRoundTrip() {
        val catalog = CodeCatalogParser.parse(assetText)
        assertEquals(ButtonIcon.POWER, catalog.byId("power")!!.icon)
        assertEquals(ButtonIcon.VOLUME_UP, catalog.byId("volume_up")!!.icon)
        assertEquals(ButtonIcon.DIGIT, catalog.byId("digit_5")!!.icon)
        assertEquals("OK", catalog.byId("ok")!!.label)
    }

    @Test
    fun aBrokenCodeIsRefusedWithTheButtonNamed() {
        val broken = assetText.replace("\"E0E040BF\"", "\"E0E040BZ\"")
        try {
            CodeCatalogParser.parse(broken)
            fail("a non-hex code should be refused")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("power"))
        }
    }

    @Test
    fun aCodeThatFailsTheInverseCheckIsRefused() {
        val broken = assetText.replace("\"E0E040BF\"", "\"E0E04000\"")
        try {
            CodeCatalogParser.parse(broken)
            fail("a code without its inverse should be refused")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("inverse"))
        }
    }

    @Test
    fun duplicateIdsAreRefused() {
        val broken = assetText.replace("\"id\": \"source\"", "\"id\": \"power\"")
        try {
            CodeCatalogParser.parse(broken)
            fail("duplicate ids should be refused")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message!!.contains("duplicate"))
        }
    }
}
