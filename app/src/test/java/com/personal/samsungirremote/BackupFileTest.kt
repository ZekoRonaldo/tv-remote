package com.personal.samsungirremote

import com.personal.samsungirremote.data.BackupFile
import com.personal.samsungirremote.data.ButtonOverride
import com.personal.samsungirremote.data.CustomButton
import com.personal.samsungirremote.data.Macro
import com.personal.samsungirremote.data.MacroStep
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupFileTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

    @Test
    fun exportImportRoundTripKeepsOverridesCustomButtonsAndMacros() {
        val original = BackupFile(
            overrides = mapOf(
                "power" to ButtonOverride(code = "E0E040BF", works = true, testedAt = 1_700_000_000_000L),
                "guide" to ButtonOverride(works = false)
            ),
            customButtons = listOf(CustomButton(id = "custom_1", label = "Netflix", code = "E0E0A25D")),
            macros = listOf(
                Macro(
                    id = "macro_1",
                    name = "Watch TV",
                    steps = listOf(
                        MacroStep(code = "E0E040BF", label = "Power", delayMsAfter = 1500),
                        MacroStep(code = "E0E0807F", label = "Source", delayMsAfter = 300)
                    )
                )
            )
        )

        val text = json.encodeToString(BackupFile.serializer(), original)
        val restored = json.decodeFromString(BackupFile.serializer(), text)

        assertEquals(original, restored)
        assertEquals(true, restored.overrides["power"]?.works)
        assertEquals(false, restored.overrides["guide"]?.works)
        assertEquals(1500L, restored.macros.first().steps.first().delayMsAfter)
    }

    @Test
    fun unknownKeysFromANewerVersionDoNotBreakImport() {
        val text = """{"version":9,"overrides":{"power":{"code":"E0E040BF","works":true}},"somethingNew":[1,2,3]}"""
        val restored = json.decodeFromString(BackupFile.serializer(), text)
        assertEquals(1, restored.overrides.size)
    }
}
