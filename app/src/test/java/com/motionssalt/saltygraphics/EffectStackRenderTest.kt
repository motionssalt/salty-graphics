package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects
import com.motionssalt.saltygraphics.engine.effect.DeepGlowEffect
import com.motionssalt.saltygraphics.engine.effect.EffectInstance
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V30/V31: the effect stack order drives rendering; opacity applies after the whole stack. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EffectStackRenderTest {
    private val size = 200
    private val fillFx get() = CoreLayerEffects.fillToEffect(FillData(type = FillType.SOLID, solidColor = 0xFFFF0000L, solidOpacity = 1f))
    private val borderFx get() = CoreLayerEffects.strokeToEffect(StrokeData(isEnabled = true, color = 0xFFFFFFFFL, width = 20f, alignment = StrokeAlignment.CENTER))
    private val shadowFx get() = CoreLayerEffects.shadowToEffect(ShadowData(isEnabled = true, color = 0xFF000000L, opacity = 1f, distance = 40f, blurRadius = 0f))
    private val glowFx get() = EffectInstance(
        DeepGlowEffect.ID,
        floatParams = mapOf("threshold" to 0.1f, "intensity" to 3f, "radius" to 1f, "exposure" to 1.5f)
    )

    private fun layer(effects: List<EffectInstance>, opacity: Float = 1f, shadow: Boolean = false) = Layer(
        id = "s", name = "s", type = LayerType.SHAPE,
        shapeData = ShapeData(type = ShapeType.RECTANGLE, width = 100f, height = 100f, fillColor = 0xFFFF0000L, hasFill = true, hasStroke = false),
        strokeData = StrokeData(isEnabled = true, color = 0xFFFFFFFFL, width = 20f, alignment = StrokeAlignment.CENTER),
        shadowData = if (shadow) ShadowData(isEnabled = true, color = 0xFF000000L, opacity = 1f, distance = 40f, blurRadius = 0f) else null,
        opacity = opacity,
        effects = effects
    )

    private fun render(l: Layer): Bitmap = LayerCompositor.renderLayerContent(l, size, size)
    private fun px(b: Bitmap): IntArray = IntArray(size * size).also { b.getPixels(it, 0, size, 0, 0, size, size) }

    @Test
    fun borderAfterFillCoversInnerEdgeBorderBeforeFillDoesNot() {
        val after = render(layer(listOf(fillFx, borderFx)))
        val before = render(layer(listOf(borderFx, fillFx)))
        // 4 px inside the left edge (x = 50): inside the stroke's inner half.
        assertEquals("border after fill paints white over the fill", 0xFFFFFFFF.toInt(), after.getPixel(54, 100))
        assertEquals("fill after border paints red over the inner half", 0xFFFF0000.toInt(), before.getPixel(54, 100))
        // outer half of the stroke is visible in both orders
        assertEquals(0xFFFFFFFF.toInt(), after.getPixel(46, 100))
        assertEquals(0xFFFFFFFF.toInt(), before.getPixel(46, 100))
    }

    @Test
    fun disabledOrRemovedFillDrawsNoFill() {
        val disabled = render(layer(listOf(fillFx.copy(isEnabled = false))))
        assertEquals(0, disabled.getPixel(100, 100))
        // no Fill instance at all = the layer's own base fill (an empty stack must still show the layer)
        val noInstance = render(layer(listOf(borderFx)))
        assertEquals("base fill remains without a Fill instance", 0xFFFF0000.toInt(), noInstance.getPixel(100, 100))
        assertEquals(0xFFFFFFFF.toInt(), noInstance.getPixel(46, 100))
    }

    @Test
    fun layerWithEmptyStackStillDrawsItsBaseContent() {
        val img = render(layer(emptyList()).copy(strokeData = null))
        assertEquals(0xFFFF0000.toInt(), img.getPixel(100, 100))
        assertEquals("no border without a Border instance", 0, img.getPixel(46, 100))
    }

    @Test
    fun shadowIsBehindFillAndBorderWhenListedAfterThem() {
        val img = render(layer(listOf(fillFx, borderFx, shadowFx), shadow = true))
        // shadow offset 40,40 (45 deg): visible below-right of the shape, black
        val shadowPx = img.getPixel(170, 170)
        assertEquals("shadow pixel is black and opaque", 0xFF000000.toInt(), shadowPx)
        assertEquals("shape fill stays on top", 0xFFFF0000.toInt(), img.getPixel(100, 100))
    }

    @Test
    fun shadowBeforeFillHasNoSilhouetteYet() {
        val img = render(layer(listOf(shadowFx, fillFx, borderFx), shadow = true))
        assertEquals("nothing precedes the shadow, so it casts nothing", 0, img.getPixel(170, 170))
    }

    @Test
    fun reorderingShadowAndDeepGlowChangesTheResult() {
        val glowThenShadow = px(render(layer(listOf(fillFx, borderFx, glowFx, shadowFx), shadow = true)))
        val shadowThenGlow = px(render(layer(listOf(fillFx, borderFx, shadowFx, glowFx), shadow = true)))
        val noGlow = px(render(layer(listOf(fillFx, borderFx, shadowFx), shadow = true)))
        assertFalse("glow changes the render", noGlow.contentEquals(shadowThenGlow))
        assertFalse("glow before vs after shadow differs", glowThenShadow.contentEquals(shadowThenGlow))
    }

    @Test
    fun deepGlowSpreadsPastTheLayerShape() {
        val with = render(layer(listOf(fillFx, glowFx)))
        // 20 px outside the left edge there is no shape, but glow adds alpha
        assertTrue("glow reaches outside the shape", (with.getPixel(30, 100) ushr 24) > 0)
        val without = render(layer(listOf(fillFx)))
        assertEquals(0, without.getPixel(30, 100))
    }

    @Test
    fun opacityIsAppliedAfterTheWholeEffectStack() {
        val l = layer(listOf(fillFx, glowFx), opacity = 0.5f)
        val out = LayerCompositor.compositeLayerListToPixels(listOf(l), null, size, size)
        val maxA = out.maxOf { it ushr 24 }
        assertTrue("alpha never exceeds layer opacity (got $maxA)", maxA <= 129)
        assertTrue("layer is visible", maxA >= 120)
    }
}
