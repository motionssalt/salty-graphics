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

    private fun same(a: GlowImage, b: GlowImage) = a.width == b.width && a.data.indices.all { Math.abs(a.data[it] - b.data[it]) < 1e-4f }
    private fun maxDiff(a: GlowImage, b: GlowImage) = a.data.indices.maxOf { Math.abs(a.data[it] - b.data[it]) }

    /** W6: every production effect has a REAL preview that differs from the plain sample and from every other tile. */
    @Test fun everyRegisteredEffectHasADistinctRealThumbnail() {
        val r = EffectThumbnailRenderer(48)
        val defs = EffectRegistry.getAvailableEffects(includeDebug = false)
        assertTrue("production effects registered", defs.size >= 4)
        val thumbs = defs.associate { d ->
            assertTrue("${d.id} must have a real preview renderer", r.hasRealPreview(d))
            d.id to r.thumbnail(d, EffectsFlow.categoryOf(d.id), EffectsFlow.thumbnailRefOf(d.id))
        }
        assertTrue("no effect fell back to the plain template: ${r.missingPreview}", r.missingPreview.isEmpty())
        for (d in defs) {
            val t = thumbs.getValue(d.id)
            assertEquals(48, t.width)
            assertTrue("${d.id} thumbnail is not empty", t.data.any { it > 0.01f })
            val plain = ThumbnailTemplates.draw(ThumbnailTemplates.resolve(EffectsFlow.thumbnailRefOf(d.id), EffectsFlow.categoryOf(d.id)), 48)
            assertFalse("${d.id} thumbnail must differ from the plain sample", same(t, plain))
            val plainSubject = CoreEffectPreview.subject(48)
            assertFalse("${d.id} thumbnail must differ from the bare subject", same(t, plainSubject))
        }
        val ids = thumbs.keys.toList()
        for (i in ids.indices) for (j in i + 1 until ids.size)
            assertFalse("${ids[i]} and ${ids[j]} must not look identical", same(thumbs.getValue(ids[i]), thumbs.getValue(ids[j])))
    }

    @Test fun coreThumbnailsReactToTheirOwnParameters() {
        val thin = CoreEffectPreview.render(CoreLayerEffects.BORDER, CoreLayerEffects.strokeToEffect(com.motionssalt.saltygraphics.engine.model.StrokeData(isEnabled = true, width = 1f)), 48)!!
        val thick = CoreEffectPreview.render(CoreLayerEffects.BORDER, CoreLayerEffects.strokeToEffect(com.motionssalt.saltygraphics.engine.model.StrokeData(isEnabled = true, width = 20f)), 48)!!
        assertTrue(maxDiff(thin, thick) > .05f)
        val near = CoreEffectPreview.render(CoreLayerEffects.SHADOW, CoreLayerEffects.shadowToEffect(com.motionssalt.saltygraphics.engine.model.ShadowData(isEnabled = true, distance = 2f, blurRadius = 0f, opacity = 1f)), 48)!!
        val far = CoreEffectPreview.render(CoreLayerEffects.SHADOW, CoreLayerEffects.shadowToEffect(com.motionssalt.saltygraphics.engine.model.ShadowData(isEnabled = true, distance = 40f, blurRadius = 0f, opacity = 1f)), 48)!!
        assertTrue(maxDiff(near, far) > .05f)
    }

    @Test fun anEffectWithoutAPreviewRendererIsReportedNotHidden() {
        val r = EffectThumbnailRenderer(16)
        r.thumbnail(EffectRegistry.TEST_EFFECT, null, null)
        assertTrue(r.missingPreview.contains(EffectRegistry.TEST_EFFECT.id))
        assertFalse(r.hasRealPreview(EffectRegistry.TEST_EFFECT))
    }
}
