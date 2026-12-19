package com.personal.samsungirremote

import com.personal.samsungirremote.data.DefaultLayouts
import com.personal.samsungirremote.data.KeyBox
import com.personal.samsungirremote.data.RemoteKeys
import com.personal.samsungirremote.data.RemoteLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteLayoutTest {

    private val layouts = listOf(
        "portrait" to DefaultLayouts.portrait(),
        "landscape" to DefaultLayouts.landscape()
    )

    @Test
    fun everyKeyAppearsExactlyOnce() {
        layouts.forEach { (name, layout) ->
            val ids = layout.items.map { it.id }
            assertEquals("$name has duplicates", ids.size, ids.toSet().size)
            RemoteKeys.main.forEach { id ->
                assertNotNull("$name is missing $id", layout.boxFor(id))
            }
        }
    }

    @Test
    fun everyBoxStaysInsideTheCanvas() {
        layouts.forEach { (name, layout) ->
            layout.items.forEach { box ->
                assertTrue("$name ${box.id} starts left of the canvas", box.x >= -0.0001f)
                assertTrue("$name ${box.id} starts above the canvas", box.y >= -0.0001f)
                assertTrue("$name ${box.id} runs off the right", box.right <= 1.0001f)
                assertTrue("$name ${box.id} runs off the bottom", box.bottom <= 1.0001f)
                assertTrue("$name ${box.id} has no width", box.w > 0.01f)
                assertTrue("$name ${box.id} has no height", box.h > 0.01f)
            }
        }
    }

    @Test
    fun keysInTheSameRowDoNotOverlap() {
        val portrait = DefaultLayouts.portrait()
        val top = portrait.items.filter { it.y < 0.1f }.sortedBy { it.x }
        assertEquals(3, top.size)
        top.zipWithNext().forEach { (a, b) ->
            assertTrue("${a.id} and ${b.id} overlap", a.right <= b.x + 0.0001f)
        }
    }

    @Test
    fun roundTripsThroughJson() {
        val original = DefaultLayouts.portrait()
        val restored = RemoteLayout.decode(RemoteLayout.encode(original))
        assertEquals(original, restored)
    }

    @Test
    fun missingKeysFallBackToTheDefault() {
        val moved = DefaultLayouts.portrait().withBox(KeyBox(RemoteKeys.HOME, 0.1f, 0.1f, 0.2f, 0.1f))
        val partial = RemoteLayout(moved.items.filter { it.id == RemoteKeys.HOME })
        val merged = partial.mergedOver(DefaultLayouts.portrait())
        assertEquals(0.1f, merged.boxFor(RemoteKeys.HOME)!!.x, 0.0001f)
        assertNotNull(merged.boxFor(RemoteKeys.POWER))
    }

    @Test
    fun decodeRejectsGarbage() {
        assertEquals(null, RemoteLayout.decode("not json"))
        assertEquals(null, RemoteLayout.decode(""))
    }
}
