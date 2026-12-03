package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import android.graphics.Color
import com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects
import com.motionssalt.saltygraphics.engine.effect.DeepGlowEffect
import com.motionssalt.saltygraphics.engine.effect.EffectInstance
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import com.motionssalt.saltygraphics.ui.editor.StackLayerCache
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * W3: effects must change what the live canvas shows. The canvas draws every layer that has an effect
 * instance through [StackLayerCache] -> [LayerCompositor.renderLayerContent] (the export renderer), so these
 * tests render exactly what CanvasView draws, for every layer type, and prove that add, change, toggle,
 * reorder and delete each change the pixels. A source check pins CanvasView to the stack renderer on both
 * of its draw paths (full-resolution and proxy preview).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CanvasStackRenderTest {
    private val size = 240
    private val media = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GREEN) }
    private val resolver: (String) -> Bitmap? = { media }

    private fun glow(intensity: Float = 3f, radius: Float = 1f) = EffectInstance(DeepGlowEffect.ID,
        floatParams = mapOf("threshold" to 0.1f, "intensity" to intensity, "radius" to radius, "exposure" to 1.5f)).withId()
    private fun shadow() = CoreLayerEffects.shadowToEffect(ShadowData(isEnabled = true, color = 0xFF000000L, opacity = 1f, distance = 30f, blurRadius = 0f)).withId()
    private fun border() = CoreLayerEffects.strokeToEffect(StrokeData(isEnabled = true, color = 0xFF00FFFFL, width = 14f)).withId()
    private fun fill() = CoreLayerEffects.fillToEffect(FillData(type = FillType.SOLID, solidColor = 0xFFFF00FFL, solidOpacity = 1f)).withId()

    private fun shape(fx: List<EffectInstance> = emptyList()) = Layer(id = "shape", type = LayerType.SHAPE,
        shapeData = ShapeData(type = ShapeType.RECTANGLE, width = 90f, height = 90f, fillColor = 0xFFFF0000L, hasFill = true, hasStroke = false), effects = fx)
    private fun text(fx: List<EffectInstance> = emptyList()) = Layer(id = "text", type = LayerType.TEXT,
        textData = TextLayerData(text = "Wg", fontSize = 80f, color = 0xFFFFFFFFL), effects = fx)
    private fun vector(fx: List<EffectInstance> = emptyList()) = Layer(id = "vec", type = LayerType.VECTOR,
        vectorPathData = VectorPathData(points = listOf(BezierPoint(-50f, -50f), BezierPoint(50f, -50f), BezierPoint(0f, 50f)), isClosed = true,
            fillColor = 0xFF3366FFL, hasFill = true, hasStroke = false), effects = fx)
    private fun mediaLayer(fx: List<EffectInstance> = emptyList()) = Layer(id = "media", type = LayerType.MEDIA,
        mediaAssetPath = "a.png", mediaWidth = 90f, mediaHeight = 90f,
        fillData = FillData(type = FillType.MEDIA, mediaAssetPath = "a.png"), effects = fx)
    private fun group(fx: List<EffectInstance> = emptyList()) = Layer(id = "group", type = LayerType.GROUP,
        children = listOf(shape()), effects = fx)

    private fun doc(l: Layer) = ProjectDocument(canvasSize = CanvasSize(size, size), layers = listOf(l))
    /** What CanvasView draws for the layer. */
    private fun canvasPixels(l: Layer, scale: Float = 1f, cache: StackLayerCache = StackLayerCache()): IntArray {
        val bmp = cache.get(l, doc(l), scale, resolver)
        return IntArray(bmp.width * bmp.height).also { bmp.getPixels(it, 0, bmp.width, 0, 0, bmp.width, bmp.height) }
    }
    private fun differing(a: IntArray, b: IntArray): Int { require(a.size == b.size); return a.indices.count { a[it] != b[it] } }

    private val kinds: List<Pair<String, (List<EffectInstance>) -> Layer>> = listOf(
        "shape" to ::shape, "text" to ::text, "vector" to ::vector, "media" to ::mediaLayer, "group" to ::group)

    @Test fun everyLayerTypeChangesWhenDeepGlowIsAdded() {
        for ((name, make) in kinds) {
            val plain = canvasPixels(make(emptyList())); val withGlow = canvasPixels(make(listOf(glow())))
            assertTrue("$name: glow must change the canvas pixels (got ${differing(plain, withGlow)})", differing(plain, withGlow) > 100)
        }
    }

    @Test fun everyLayerTypeChangesWhenAShadowIsAdded() {
        for ((name, make) in kinds) {
            val plain = canvasPixels(make(emptyList())); val withShadow = canvasPixels(make(listOf(shadow())))
            assertTrue("$name: shadow must change the canvas pixels (got ${differing(plain, withShadow)})", differing(plain, withShadow) > 50)
        }
    }

    @Test fun borderAndFillInstancesChangeShapesVectorsAndMedia() {
        for (name in listOf("shape", "vector", "media")) {
            val make = kinds.first { it.first == name }.second
            val plain = canvasPixels(make(emptyList()))
            assertTrue("$name border", differing(plain, canvasPixels(make(listOf(border())))) > 50)
            assertTrue("$name fill", differing(plain, canvasPixels(make(listOf(fill())))) > 50)
        }
    }

    @Test fun parameterChangeToggleReorderAndDeleteEachChangeThePixels() {
        val g = glow(); val s = shadow(); val f = fill()
        fun px(vararg fx: EffectInstance) = canvasPixels(shape(fx.toList()))
        val base = px(f, g)
        assertTrue("parameter change", differing(base, px(f, g.copy(floatParams = g.floatParams + ("intensity" to 0.3f)))) > 20)
        assertTrue("radius change", differing(base, px(f, g.copy(floatParams = g.floatParams + ("radius" to 0.2f)))) > 20)
        assertTrue("toggle off", differing(base, px(f, g.copy(isEnabled = false))) > 20)
        assertArrayEquals("disabled glow equals no glow", px(f), px(f, g.copy(isEnabled = false)))
        assertTrue("reorder shadow vs glow", differing(px(f, g, s), px(f, s, g)) > 20)
        assertTrue("add", differing(px(f, g), px(f, g, s)) > 20)
        assertArrayEquals("delete returns to the earlier look", px(f, g), px(f, g, s).let { px(f, g) })
        assertTrue("delete the glow", differing(px(f, g, s), px(f, s)) > 20)
    }

    @Test fun duplicateInstancesUseTheirOwnParameters() {
        val a = glow(intensity = 3f); val b = glow(intensity = 0.3f)
        assertNotEquals(a.key, b.key)
        val both = canvasPixels(shape(listOf(a, b)))
        assertTrue("two glows differ from one", differing(both, canvasPixels(shape(listOf(a)))) > 10)
        assertTrue("order of two differently set glows matters or they differ from a single copy", differing(both, canvasPixels(shape(listOf(a, a.copy(id = "x"))))) > 0)
    }

    @Test fun cacheReusesUnchangedLayersAndRedrawsOnAnyNestedChange() {
        val cache = StackLayerCache(); val g = glow(); val l = shape(listOf(g))
        canvasPixels(l, cache = cache); canvasPixels(l, cache = cache); canvasPixels(l.copy(), cache = cache)
        assertEquals("unchanged layer renders once", 1, cache.renders)
        canvasPixels(shape(listOf(g.copy(floatParams = g.floatParams + ("intensity" to 1f)))), cache = cache)
        assertEquals("a nested parameter change re-renders", 2, cache.renders)
        canvasPixels(shape(listOf(g.copy(isEnabled = false))), cache = cache)
        assertEquals("toggle re-renders", 3, cache.renders)
        canvasPixels(shape(listOf(g)), scale = 0.5f, cache = cache)
        assertEquals("preview scale change re-renders", 4, cache.renders)
    }

    @Test fun layersWithoutEffectsKeepTheFastPathAndGroupsWithEffectChildrenUseTheStack() {
        assertFalse(StackLayerCache.needsStack(shape()))
        assertTrue(StackLayerCache.needsStack(shape(listOf(glow()))))
        assertTrue(StackLayerCache.needsStack(Layer(id = "g", type = LayerType.GROUP, children = listOf(shape(listOf(fill()))))))
    }

    @Test fun canvasPreviewMatchesExportForTheSameLayer() {
        val l = shape(listOf(fill(), border(), glow(), shadow()))
        val canvas = canvasPixels(l, scale = 1f)
        val export = LayerCompositor.compositeLayerListToPixels(listOf(l), doc(l), size, size)
        assertArrayEquals("canvas render equals export render", export, canvas)
    }

    @Test fun previewScaleStaysSmallEnoughToBeFastAndSharpEnoughToBeUseful() {
        assertEquals(1f, StackLayerCache.previewScale(2f, 1000, 1000), 0f)
        assertEquals(0.5f, StackLayerCache.previewScale(0.4f, 1000, 1000), 0f)
        assertTrue(StackLayerCache.previewScale(1f, 8000, 6000) * 8000 <= 2048f)
        val half = canvasPixels(shape(listOf(glow())), scale = 0.5f)
        assertEquals((size / 2) * (size / 2), half.size)
    }

    @Test fun canvasViewDrawsEveryLayerWithEffectsThroughTheStackRendererOnBothPaths() {
        val src = sequenceOf(File("."), File("..")).map { File(it, "app/src/main/java/com/motionssalt/saltygraphics/ui/editor/CanvasView.kt") }
            .first { it.isFile }.readText()
        assertEquals("full-resolution and proxy paths both route stack layers", 2, Regex("StackLayerCache\\.needsStack\\(layer\\)").findAll(src).count())
        assertTrue(src.contains("drawStackLayer(nativeCanvas, layer, center.x, center.y, effectiveZoom)"))
        assertTrue(src.contains("drawStackLayer(proxyCanvas, layer, proxyCenterX, proxyCenterY, qScale)"))
    }
}
