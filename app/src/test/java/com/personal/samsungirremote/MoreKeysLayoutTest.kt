package com.personal.samsungirremote

import com.personal.samsungirremote.data.DefaultLayouts
import com.personal.samsungirremote.data.KeyBox
import com.personal.samsungirremote.data.LayoutMath
import com.personal.samsungirremote.data.LayoutPage
import com.personal.samsungirremote.data.RemoteKeys
import com.personal.samsungirremote.data.RemoteLayout
import com.personal.samsungirremote.ui.remote.RemoteKeySpecs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every key, on both canvases, is in the layout model and has limits the editor can apply. */
class MoreKeysLayoutTest {

    private val pages = listOf(LayoutPage.MAIN, LayoutPage.MORE)
    private val orientations = listOf(false, true)

    @Test
    fun everyKeyIsInExactlyOneLayout() {
        pages.forEach { page ->
            orientations.forEach { landscape ->
                val layout = DefaultLayouts.forPage(page, landscape)
                val ids = layout.items.map { it.id }
                assertEquals("$page/$landscape has duplicates", ids.size, ids.toSet().size)
                val expected = if (page == LayoutPage.MAIN) RemoteKeys.main else RemoteKeys.more
                assertEquals("$page/$landscape keys", expected.toSet(), ids.toSet())
            }
        }
    }

    @Test
    fun everyKeyHasALabelAndLimits() {
        RemoteKeys.all.forEach { id ->
            assertTrue("$id has no label", RemoteKeySpecs.label(id).isNotBlank())
            val limits = RemoteKeySpecs.limits(id)
            assertTrue("$id min width", limits.minW > 0f)
            assertTrue("$id max width", limits.maxW >= limits.minW)
            assertTrue("$id max height", limits.maxH >= limits.minH)
        }
    }

    @Test
    fun moreKeysLayoutHasNoOverlaps() {
        orientations.forEach { landscape ->
            val layout = DefaultLayouts.forPage(LayoutPage.MORE, landscape)
            layout.items.forEach { box ->
                assertFalse(
                    "landscape=$landscape ${box.id} overlaps another key",
                    LayoutMath.overlaps(box, layout, box.id)
                )
            }
        }
    }

    @Test
    fun keysStayInsideTheCanvas() {
        pages.forEach { page ->
            orientations.forEach { landscape ->
                DefaultLayouts.forPage(page, landscape).items.forEach { box ->
                    assertTrue("${box.id} x", box.x >= -0.0001f)
                    assertTrue("${box.id} y", box.y >= -0.0001f)
                    assertTrue("${box.id} right", box.right <= 1.0001f)
                    assertTrue("${box.id} bottom", box.bottom <= 1.0001f)
                }
            }
        }
    }

    @Test
    fun moveSnapsToTheGridAndStaysInside() {
        val layout = DefaultLayouts.forPage(LayoutPage.MAIN, false)
        val key = layout.items.first { it.id == RemoteKeys.HOME }
        val step = 0.02f
        val moved = LayoutMath.clampAndSnap(key.copy(x = 0.333f, y = 0.777f), step, step, 0.1f, 0.05f, key.w, key.h)
        assertEquals(0.34f, moved.x, 0.0001f)
        assertEquals(0.78f, moved.y, 0.0001f)

        val pushedOff = LayoutMath.clampAndSnap(key.copy(x = 5f, y = -3f), step, step, 0.1f, 0.05f, key.w, key.h)
        assertTrue(pushedOff.right <= 1.0001f)
        assertTrue(pushedOff.y >= -0.0001f)
    }

    @Test
    fun resizeIsClampedToTheLimits() {
        val key = KeyBox(RemoteKeys.PLAY, 0.2f, 0.2f, 0.2f, 0.1f)
        val tiny = LayoutMath.clampAndSnap(key, 0.01f, 0.01f, 0.15f, 0.08f, 0.01f, 0.01f)
        assertEquals(0.15f, tiny.w, 0.0001f)
        assertEquals(0.08f, tiny.h, 0.0001f)

        val huge = LayoutMath.clampAndSnap(key, 0.01f, 0.01f, 0.15f, 0.08f, 4f, 4f)
        assertEquals(1f, huge.w, 0.0001f)
        assertEquals(1f, huge.h, 0.0001f)
        assertTrue(huge.x >= 0f && huge.y >= 0f)
    }

    @Test
    fun overlapIsDetectedAndTheSameKeyDoesNotCount() {
        val layout = DefaultLayouts.forPage(LayoutPage.MORE, false)
        val first = layout.items.first()
        val second = layout.items[1]
        assertTrue(LayoutMath.overlaps(second, layout, first.id))
        assertFalse(LayoutMath.overlaps(first, layout, first.id))
    }

    @Test
    fun aSavedLayoutRestoresAfterRotationAndReload() {
        val moved = DefaultLayouts.forPage(LayoutPage.MORE, false)
            .withBox(KeyBox(RemoteKeys.RED, 0.4f, 0.5f, 0.2f, 0.2f))
        val restored = RemoteLayout.decode(RemoteLayout.encode(moved))
        assertNotNull(restored)
        assertEquals(0.4f, restored!!.boxFor(RemoteKeys.RED)!!.x, 0.0001f)
        assertEquals(moved, restored)
    }
}
