package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.effect.*
import com.motionssalt.saltygraphics.engine.model.*
import org.junit.Assert.*
import org.junit.Test

class CoreLayerEffectsTest {
    private val stroke = StrokeData(true, 0xFFFF0000L, 0.7f, 9f, StrokeAlignment.OUTSIDE, VectorCap.SQUARE, VectorJoin.BEVEL, true, 5f, 3f)
    private val shadow = ShadowData(true, 0xFF112233L, 0.4f, BlendMode.MULTIPLY, 120f, 22f, 7f, 2f)
    private val layer = Layer(type = LayerType.SHAPE, strokeData = stroke, shadowData = shadow,
        fillData = FillData(FillType.SOLID, 0xFF00FF00L), effects = listOf(EffectInstance("deep_glow")))

    @Test fun strokeAndShadowRoundTrip() {
        assertEquals(stroke, CoreLayerEffects.effectToStroke(CoreLayerEffects.strokeToEffect(stroke)))
        assertEquals(shadow, CoreLayerEffects.effectToShadow(CoreLayerEffects.shadowToEffect(shadow)))
    }
    @Test fun fillRoundTripIncludingGradient() {
        val fd = FillData(type = FillType.GRADIENT, solidColor = 0x80112233L)
        assertEquals(fd, CoreLayerEffects.effectToFill(CoreLayerEffects.fillToEffect(fd)))
    }
    @Test fun newLayerStackIsEmptyAndNothingIsInjectedOnRead() {
        val fresh = Layer(type = LayerType.SHAPE)
        assertTrue(fresh.effects.isEmpty())
        // reading accessors / render stack never writes into the layer's own list
        fresh.effectiveFill; fresh.effectiveStroke; fresh.effectiveShadow; CoreLayerEffects.renderStack(fresh)
        assertTrue(fresh.effects.isEmpty())
        // blend, opacity and mask are never stack entries
        assertTrue(fresh.effects.none { it.effectId in setOf("blend", "blending", "opacity", "mask") })
    }
    @Test fun addEffectAllowsDuplicatesWithUniqueIdsAndIndependentParams() {
        var l = Layer(type = LayerType.SHAPE)
        repeat(3) { l = CoreLayerEffects.addEffect(l, "deep_glow") }
        assertEquals(3, l.effects.size)
        assertEquals(3, l.effects.map { it.id }.toSet().size)
        assertTrue(l.effects.all { it.id.isNotEmpty() })
        val mid = l.effects[1]
        val edited = l.copy(effects = l.effects.map { if (it.key == mid.key) it.copy(floatParams = mapOf("intensity" to 0.9f)) else it })
        assertEquals(0.9f, edited.effects[1].getFloat("intensity"), 0f)
        assertNull(edited.effects[0].floatParams["intensity"]); assertNull(edited.effects[2].floatParams["intensity"])
        val removed = edited.copy(effects = edited.effects.filter { it.key != mid.key })
        assertEquals(listOf(l.effects[0].id, l.effects[2].id), removed.effects.map { it.id })
    }
    @Test fun removedCoreEffectStaysRemovedAndDoesNotComeBack() {
        var l = Layer(type = LayerType.SHAPE)
        l = CoreLayerEffects.addEffect(l, "border"); l = CoreLayerEffects.addEffect(l, "shadow")
        l = l.copy(effects = emptyList())
        assertTrue(l.effects.isEmpty())
        assertTrue(CoreLayerEffects.normalizeLoaded(l).effects.isEmpty())   // reload does not re-inject
        assertFalse(l.effectiveStroke.isEnabled); assertFalse(l.effectiveShadow.isEnabled)
    }
    @Test fun visibleLegacyBorderMovesIntoTheInstanceSoRemovingItRemovesTheLook() {
        val l = CoreLayerEffects.addEffect(layer.copy(effects = emptyList()), "border")
        assertEquals(1, l.effects.size)
        assertEquals(stroke.width, l.effectiveStroke.width, 0f)
        val removed = l.copy(effects = emptyList())
        assertFalse(removed.effectiveStroke.isEnabled)
    }
    @Test fun normalizeLoadedAssignsIdsAndDropsThePhantomTrio() {
        val base = Layer(type = LayerType.SHAPE)
        val phantom = listOf(
            CoreLayerEffects.fillToEffect(base.legacyFill),
            CoreLayerEffects.strokeToEffect(base.legacyStroke).copy(boolParams = mapOf("data_enabled" to false)),
            CoreLayerEffects.shadowToEffect(base.legacyShadow).copy(boolParams = mapOf("data_enabled" to false)),
            EffectInstance("deep_glow"))
        val n = CoreLayerEffects.normalizeLoaded(base.copy(effects = phantom))
        assertEquals(listOf("deep_glow"), n.effects.map { it.effectId })
        assertTrue(n.effects.all { it.id.isNotEmpty() })
        assertEquals(n, CoreLayerEffects.normalizeLoaded(n))   // idempotent
    }
    @Test fun reorderChangesCoreOrderOnly() {
        var m = Layer(type = LayerType.SHAPE)
        listOf("fill", "border", "shadow").forEach { m = CoreLayerEffects.addEffect(m, it) }
        val reordered = m.copy(effects = listOf(m.effects[2], m.effects[0], m.effects[1]))
        assertEquals(listOf("shadow", "fill", "border"), CoreLayerEffects.coreOrder(reordered))
        val moved = CoreLayerEffects.move(m.effects, m.effects[2].key, -2)
        assertEquals(listOf("shadow", "fill", "border"), moved.map { it.effectId })
    }
    @Test fun definitionsRegisterAndAreNotDebug() {
        CoreLayerEffects.registerAll()
        assertNotNull(EffectRegistry.getEffectDefinition("border")); assertNotNull(EffectRegistry.getEffectDefinition("shadow"))
    }
}
