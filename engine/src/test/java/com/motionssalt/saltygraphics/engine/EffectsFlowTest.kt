package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.effect.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** V53: library grouping, multi-expand, reorder and drag-landing maths behind the Effects flow. */
class EffectsFlowTest {
    private fun def(id: String, name: String) = EffectDefinition(id = id, name = name, glslShader = "", controls = emptyList())
    private fun stack(vararg ids: String) = ids.map { EffectInstance(it) }

    @Test fun libraryGroupsByCategoryInOrderAndNeverHidesAppliedEffects() {
        val defs = listOf(def("shadow", "Shadow"), def("fill", "Fill"), def(DeepGlowEffect.ID, "Deep Glow"), def("zzz", "Zed"), def("border", "Border"))
        val groups = EffectsFlow.libraryGroups(defs, stack("border"))
        assertEquals(listOf("Layer Style", "Light & Glow", "Other"), groups.map { it.category })
        assertEquals(listOf("border", "fill", "shadow"), groups[0].effects.map { it.id })
        assertEquals(listOf(DeepGlowEffect.ID), groups[1].effects.map { it.id })
    }

    @Test fun everyRegisteredEffectLandsInAKnownGroupAndAppearsOnce() {
        CoreLayerEffects.registerAll()
        val all = EffectRegistry.getAvailableEffects()
        val groups = EffectsFlow.libraryGroups(all, emptyList())
        assertEquals(all.map { it.id }.sorted(), groups.flatMap { g -> g.effects.map { it.id } }.sorted())
    }

    @Test fun severalRowsCanBeExpandedAtOnce() {
        assertEquals(setOf("a", "b"), EffectsFlow.toggleExpanded(setOf("a"), "b"))
        assertEquals(setOf("b"), EffectsFlow.toggleExpanded(setOf("a", "b"), "a"))
    }

    @Test fun moveToReordersClampsAndIsANoOpWhenUnchanged() {
        val s = stack("a", "b", "c", "d")
        assertEquals(listOf("b", "c", "a", "d"), EffectsFlow.moveTo(s, "a", 2).map { it.effectId })
        assertEquals(listOf("d", "a", "b", "c"), EffectsFlow.moveTo(s, "d", 0).map { it.effectId })
        assertEquals(listOf("a", "c", "d", "b"), EffectsFlow.moveTo(s, "b", 99).map { it.effectId })
        assertSame(s, EffectsFlow.moveTo(s, "zz", 1))
        assertSame(s, EffectsFlow.moveTo(s, "b", 1))
    }

    @Test fun dropIndexHandlesMixedCollapsedAndExpandedRows() {
        val h = listOf(50f, 50f, 200f, 50f)
        assertEquals(0, EffectsFlow.dropIndex(h, 0, 0f))
        assertEquals(0, EffectsFlow.dropIndex(h, 0, 10f))
        assertEquals(1, EffectsFlow.dropIndex(h, 0, 60f))
        assertEquals(2, EffectsFlow.dropIndex(h, 0, 200f))
        assertEquals(3, EffectsFlow.dropIndex(h, 0, 400f))
        assertEquals(0, EffectsFlow.dropIndex(h, 3, -400f))
        assertEquals(1, EffectsFlow.dropIndex(h, 2, -60f))
        assertEquals(0, EffectsFlow.dropIndex(emptyList(), 0, 5f))
    }

    @Test fun thumbnailRefsAreDataOnlyAndDeepGlowUsesItsLightingPreset() {
        assertSame(DeepGlowEffect.THUMBNAIL, EffectsFlow.thumbnailRefOf(DeepGlowEffect.ID))
        assertEquals(null, EffectsFlow.thumbnailRefOf("fill"))
    }
}
