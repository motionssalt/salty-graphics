package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.effect.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class DeepGlowReferenceTest {
    private fun spot(w: Int = 64, h: Int = 64, x: Int = 32, y: Int = 32): GlowImage {
        val g = GlowImage(w, h); g.setPixel(x, y, 1f, 1f, 1f, 1f); return g
    }
    private fun glowEnergy(src: GlowImage, p: DeepGlowParams) =
        DeepGlowReference.totalEnergy(DeepGlowReference.render(src, p.copy(glowOnly = true)))

    @Test fun identityAtZeroIntensity() {
        val src = spot(); src.setPixel(5, 5, 0.3f, 0.2f, 0.1f, 0.5f)
        val out = DeepGlowReference.render(src, DeepGlowParams(intensity = 0f))
        assertArrayEquals(src.data, out.data, 0f)
    }

    @Test fun belowThresholdContributesNothing() {
        val src = GlowImage(32, 32)
        for (y in 0 until 32) for (x in 0 until 32) src.setPixel(x, y, 0.05f, 0.05f, 0.05f, 1f)
        assertEquals(0f, glowEnergy(src, DeepGlowParams(threshold = 0.5f)), 1e-6f)
    }

    @Test fun raisingThresholdReducesEnergy() {
        val src = GlowImage(32, 32)
        for (y in 0 until 32) for (x in 0 until 32) { val v = x / 31f; src.setPixel(x, y, v, v, v, 1f) }
        assertTrue(glowEnergy(src, DeepGlowParams(threshold = 0.2f)) > glowEnergy(src, DeepGlowParams(threshold = 0.7f)))
    }

    @Test fun energyMonotonicInIntensity() {
        var prev = -1f
        for (i in listOf(0f, 0.5f, 1f, 2f, 4f, 8f)) {
            val e = glowEnergy(spot(), DeepGlowParams(intensity = i))
            assertTrue(e >= prev); prev = e
        }
    }

    @Test fun largerRadiusSpreadsFarther() {
        // 256px: tiny mip levels must be larger than their kernels or edge leakage hides the effect
        fun far(r: Float): Float {
            val o = DeepGlowReference.render(spot(256, 256, 128, 128), DeepGlowParams(radius = r, glowOnly = true))
            var s = 0f
            for (y in 0 until 256) for (x in 0 until 256) if (abs(x - 128) + abs(y - 128) > 76) s += o.get(x, y, 0)
            return s
        }
        assertTrue(far(2.0f) > far(0.1f))
    }

    @Test fun tintOffIsNeutralTintOnColorsOnlyGlow() {
        val src = spot()
        val off = DeepGlowReference.render(src, DeepGlowParams(tintEnabled = false))
        val on = DeepGlowReference.render(src, DeepGlowParams(tintEnabled = true, tintColor = 0xFFFF0000L))
        assertEquals(off.get(10, 32, 0), off.get(10, 32, 2), 1e-6f)      // neutral
        assertEquals(0f, on.get(10, 32, 2), 1e-6f)                        // blue removed from glow
        assertEquals(off.get(32, 32, 1), 1f, 1e-6f); assertEquals(on.get(32, 32, 1), 1f, 1e-6f) // base untouched (clamped core)
    }

    @Test fun exposureMonotonicAndGlowBelowOne() {
        var prev = -1f
        for (e in listOf(0.2f, 0.8f, 1.6f, 4f)) {
            val o = DeepGlowReference.render(spot(), DeepGlowParams(exposure = e, glowOnly = true))
            var m = 0f; for (i in o.data.indices) m = maxOf(m, o.data[i])
            assertTrue(m <= 1f); assertTrue(m >= prev); prev = m
        }
    }

    @Test fun glowSpreadsIntoTransparentArea() {
        val o = DeepGlowReference.render(spot(), DeepGlowParams())
        assertTrue(o.get(32, 40, 3) > 0f)
    }

    @Test fun expandedBoundsGlowPastEdge() {
        val src = spot(32, 32, 0, 16)
        val pad = DeepGlowReference.expandedPadding(1.2f, 32, 32)
        assertTrue(pad > 0)
        val o = DeepGlowReference.render(src, DeepGlowParams(), pad)
        assertEquals(32 + 2 * pad, o.width)
        assertTrue(o.get(pad - 3, pad + 16, 3) > 0f)
    }

    @Test fun symmetricGlowAxisVsDiagonal() {
        val o = DeepGlowReference.render(spot(), DeepGlowParams(glowOnly = true))
        val axis = o.get(32 + 8, 32, 0); val diag = o.get(32 + 6, 32 + 6, 0) // ~8.5 px
        assertTrue(abs(axis - diag) / maxOf(axis, diag) < 0.35f)
        assertEquals(o.get(32 + 8, 32, 0), o.get(32 - 8 + 0, 32, 0), o.get(40, 32, 0) * 0.35f)
    }
}
