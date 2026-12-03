package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.model.StrokeAlignment
import com.motionssalt.saltygraphics.engine.render.AlphaOutline
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.hypot

/** W4: the outline follows the alpha silhouette, never the rectangle. Pure JVM. */
class AlphaOutlineTest {
    private val n = 80
    private fun disc(r: Float, soft: Float = 1f) = FloatArray(n * n) {
        val d = hypot((it % n) - n / 2f + .5f, (it / n) - n / 2f + .5f)
        ((r - d) / soft + .5f).coerceIn(0f, 1f)
    }
    private fun argbOf(alpha: FloatArray) = IntArray(alpha.size) { ((alpha[it] * 255).toInt() shl 24) or 0x00FF0000 }

    @Test fun outsideRingFollowsTheSilhouetteAndLeavesCornersUntouched() {
        val a = disc(15f)
        val ring = AlphaOutline.ringCoverage(a, n, n, 6f, StrokeAlignment.OUTSIDE)
        assertEquals("corner is far from the subject", 0f, ring[0], 0f)
        assertEquals("opposite corner", 0f, ring[n * n - 1], 0f)
        assertTrue("just outside the disc edge is drawn", ring[(n / 2) * n + (n / 2 + 15 + 3)] > .9f)
        assertEquals("inside the disc stays clean for OUTSIDE", 0f, ring[(n / 2) * n + n / 2], 0f)
        assertEquals("beyond the width nothing", 0f, ring[(n / 2) * n + (n / 2 + 15 + 10)], 0f)
    }

    @Test fun insideAndCenterAlignments() {
        val a = disc(20f)
        val inside = AlphaOutline.ringCoverage(a, n, n, 6f, StrokeAlignment.INSIDE)
        assertTrue(inside[(n / 2) * n + (n / 2 + 18)] > .9f)
        assertEquals(0f, inside[(n / 2) * n + (n / 2 + 20 + 3)], 0f)
        assertEquals(0f, inside[(n / 2) * n + n / 2], 0f)
        val center = AlphaOutline.ringCoverage(a, n, n, 6f, StrokeAlignment.CENTER)
        assertTrue(center[(n / 2) * n + (n / 2 + 18)] > .9f)
        assertTrue(center[(n / 2) * n + (n / 2 + 22)] > .9f)
        assertEquals(0f, center[0], 0f)
    }

    @Test fun applyBorderOnlyChangesPixelsNearTheSubject() {
        val a = disc(15f, soft = 4f)
        val px = argbOf(a)
        val before = px.copyOf()
        assertTrue(AlphaOutline.applyBorder(px, n, n, 5f, StrokeAlignment.OUTSIDE, 0xFF00FF00.toInt()))
        assertEquals("transparent corner untouched", before[0], px[0])
        assertEquals("far transparent pixel untouched", before[n * 3 + 3], px[n * 3 + 3])
        val edge = px[(n / 2) * n + (n / 2 + 15 + 3)]
        assertTrue("outline pixel is green and visible", ((edge ushr 24) and 0xFF) > 200 && ((edge shr 8) and 0xFF) > 200)
    }

    @Test fun strokeOpacityScalesTheRing() {
        val a = disc(15f)
        val px = argbOf(a)
        AlphaOutline.applyBorder(px, n, n, 5f, StrokeAlignment.OUTSIDE, 0x80FFFFFF.toInt())
        val edge = (px[(n / 2) * n + (n / 2 + 15 + 3)] ushr 24) and 0xFF
        assertTrue("half opacity stroke: $edge", edge in 110..145)
    }

    @Test fun zeroWidthOrInvisibleStrokeDoesNothing() {
        val px = argbOf(disc(15f)); val before = px.copyOf()
        assertFalse(AlphaOutline.applyBorder(px, n, n, 0f, StrokeAlignment.OUTSIDE, 0xFFFFFFFF.toInt()))
        assertFalse(AlphaOutline.applyBorder(px, n, n, 5f, StrokeAlignment.OUTSIDE, 0x00FFFFFF))
        assertArrayEquals(before, px)
    }
}
