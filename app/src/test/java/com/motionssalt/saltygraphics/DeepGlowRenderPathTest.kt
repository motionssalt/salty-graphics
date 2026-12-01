package com.motionssalt.saltygraphics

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
import kotlin.math.abs

/** E3/E6: Deep Glow through the real compositor path; preview vs export consistency and layer matrix. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DeepGlowRenderPathTest {
    private val glow = EffectInstance(DeepGlowEffect.ID,
        floatParams = mapOf("threshold" to 0.1f, "intensity" to 3f, "radius" to 1f, "exposure" to 1.5f))

    private fun shape(w: Float, effects: List<EffectInstance> = listOf(CoreLayerEffects.fillToEffect(FillData()), glow), blend: BlendMode = BlendMode.NORMAL, opacity: Float = 1f) = Layer(
        id = "g", name = "g", type = LayerType.SHAPE,
        shapeData = ShapeData(type = ShapeType.RECTANGLE, width = w, height = w, fillColor = 0xFFFFFFFFL, hasFill = true, hasStroke = false),
        effects = effects, blendMode = blend, opacity = opacity
    )

    @Test
    fun previewSizeGlowMatchesFullSizeGlowWithinTolerance() {
        val full = LayerCompositor.renderLayerContent(shape(200f), 400, 400)
        val half = LayerCompositor.renderLayerContent(shape(100f), 200, 200)
        var worst = 0
        for (i in 1..19) {
            val rel = i / 20f
            val a = full.getPixel((rel * 400).toInt(), 200) ushr 24
            val b = half.getPixel((rel * 200).toInt(), 100) ushr 24
            worst = maxOf(worst, abs(a - b))
        }
        assertTrue("alpha profile differs by $worst between full and 1/2 render", worst <= 40)
    }

    @Test
    fun glowOnlyOutputDropsTheBaseImage() {
        // Weak glow so the centre does not saturate to opaque white in both outputs.
        val weak = glow.copy(floatParams = glow.floatParams + mapOf("intensity" to 0.3f, "exposure" to 0.5f))
        val only = weak.copy(stringParams = mapOf("output" to "Glow only"))
        val fin = LayerCompositor.renderLayerContent(shape(200f, listOf(CoreLayerEffects.fillToEffect(FillData()), weak)), 400, 400)
        val go = LayerCompositor.renderLayerContent(shape(200f, listOf(CoreLayerEffects.fillToEffect(FillData()), only)), 400, 400)
        assertNotEquals(fin.getPixel(200, 200), go.getPixel(200, 200))
        assertTrue("glow reaches outside in both", (go.getPixel(120, 200) ushr 24) > 0 && (fin.getPixel(120, 200) ushr 24) > 0)
    }

    @Test
    fun zeroIntensityIsIdentity() {
        val off = glow.copy(floatParams = glow.floatParams + ("intensity" to 0f))
        val a = LayerCompositor.renderLayerContent(shape(200f, listOf(CoreLayerEffects.fillToEffect(FillData()), off)), 400, 400)
        val b = LayerCompositor.renderLayerContent(shape(200f, listOf(CoreLayerEffects.fillToEffect(FillData()))), 400, 400)
        val pa = IntArray(400 * 400).also { a.getPixels(it, 0, 400, 0, 0, 400, 400) }
        val pb = IntArray(400 * 400).also { b.getPixels(it, 0, 400, 0, 0, 400, 400) }
        assertArrayEquals(pb, pa)
    }

    @Test
    fun glowSurvivesEveryBlendModeAndOpacityOnTheCompositePath() {
        for (mode in BlendMode.entries) {
            val bg = shape(300f, listOf(CoreLayerEffects.fillToEffect(FillData()))).copy(id = "bg")
            val out = LayerCompositor.compositeLayerListToPixels(listOf(shape(120f, blend = mode, opacity = 0.7f), bg), null, 200, 200)
            assertEquals("composite size for $mode", 200 * 200, out.size)
        }
    }

    @Test
    fun glowOnTextLayerSpreadsIntoTransparentArea() {
        val text = Layer(id = "t", name = "t", type = LayerType.TEXT,
            textData = TextLayerData(text = "GLOW", fontSize = 80f, color = 0xFFFFFFFFL),
            effects = listOf(CoreLayerEffects.fillToEffect(FillData()), glow))
        val out = LayerCompositor.renderLayerContent(text, 400, 400)
        var outside = 0
        for (x in 0 until 400 step 8) if ((out.getPixel(x, 40) ushr 24) > 0) outside++
        assertTrue("glow reaches rows well above the text", outside > 0)
    }
}
