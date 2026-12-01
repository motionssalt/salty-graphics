package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.effect.*
import org.junit.Assert.*
import org.junit.Test

class EffectThumbnailsTest {
    @Test fun fallbackChain() {
        assertEquals("lighting-preview", ThumbnailTemplates.resolve(ThumbnailRef("lighting-preview"), null))
        assertEquals("lighting-preview", ThumbnailTemplates.resolve(null, "Light & Glow"))
        assertEquals("generic", ThumbnailTemplates.resolve(null, "Blur and Sharpen"))   // reserved, not built yet
        assertEquals("generic", ThumbnailTemplates.resolve(ThumbnailRef("nope"), "Unknown"))
        assertEquals("generic", ThumbnailTemplates.resolve(null, null))
    }
    @Test fun deepGlowThumbnailGlowsAroundShapes() {
        val r = EffectThumbnailRenderer(64)
        val out = r.thumbnail(DeepGlowEffect.DEFINITION, DeepGlowEffect.CATEGORY, DeepGlowEffect.THUMBNAIL)
        val src = ThumbnailTemplates.lighting(64)
        assertEquals(64, out.width); assertEquals(out.width, out.height)
        // dark background just outside the big disc is brighter (cyan-tinted) than the source
        val x = 32 + 12; val y = 32
        assertTrue(out.get(x, y, 2) > src.get(x, y, 2) + 0.01f)
        assertEquals(out.get(x, y, 2), out.get(x, y, 0), 0.02f)   // neutral glow: photo colors survive
    }
    @Test fun cachedAndIndependent() {
        val r = EffectThumbnailRenderer(32)
        val a = r.thumbnail(DeepGlowEffect.DEFINITION, DeepGlowEffect.CATEGORY, DeepGlowEffect.THUMBNAIL)
        val b = r.thumbnail(DeepGlowEffect.DEFINITION, DeepGlowEffect.CATEGORY, DeepGlowEffect.THUMBNAIL)
        assertSame(a, b); assertEquals(1, r.renders)
    }
    @Test fun anyEffectGetsAThumbnail() {
        val r = EffectThumbnailRenderer(16)
        val t = r.thumbnail(EffectRegistry.TEST_EFFECT, null, null)
        assertEquals(16, t.width)
    }
}
