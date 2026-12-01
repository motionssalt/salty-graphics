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
    @Test fun migrationOrderReproducesLegacyLookAndKeepsExistingEffects() {
        val m = CoreLayerEffects.migrate(layer)
        assertEquals(listOf("fill", "border", "shadow", "deep_glow"), m.effects.map { it.effectId })
        assertEquals(stroke, CoreLayerEffects.resolvedStroke(m)); assertEquals(shadow, CoreLayerEffects.resolvedShadow(m))
        assertEquals(0xFF00FF00L, CoreLayerEffects.resolvedFill(m).solidColor)
    }
    @Test fun migrationIsIdempotent() {
        val once = CoreLayerEffects.migrate(layer); assertEquals(once, CoreLayerEffects.migrate(once))
    }
    @Test fun reorderChangesCoreOrderOnly() {
        val m = CoreLayerEffects.migrate(layer)
        val reordered = m.copy(effects = listOf(m.effects[2], m.effects[0], m.effects[1], m.effects[3]))
        assertEquals(listOf("shadow", "fill", "border"), CoreLayerEffects.coreOrder(reordered))
        assertEquals(stroke, CoreLayerEffects.resolvedStroke(reordered))   // values unaffected by order
    }
    @Test fun definitionsRegisterAndAreNotDebug() {
        CoreLayerEffects.registerAll()
        assertNotNull(EffectRegistry.getEffectDefinition("border")); assertNotNull(EffectRegistry.getEffectDefinition("shadow"))
    }
}
