package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects
import com.motionssalt.saltygraphics.engine.effect.EffectInstance
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.render.BlendMath
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import com.motionssalt.saltygraphics.ui.editor.StackLayerCache
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import kotlin.math.hypot

/** W4: transparent PNGs. Border and shadow follow the alpha silhouette; blends leave transparent pixels alone. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TransparentMediaRenderTest {
    private val size = 240
    private val img = 60

    /** 60x60, fully transparent except a soft-edged green disc (radius 20, 4px soft edge). */
    private fun subject(): Bitmap = Bitmap.createBitmap(img, img, Bitmap.Config.ARGB_8888).also { b ->
        for (y in 0 until img) for (x in 0 until img) {
            val d = hypot(x - img / 2f + .5f, y - img / 2f + .5f)
            val a = ((20f - d) / 4f + .5f).coerceIn(0f, 1f)
            b.setPixel(x, y, ((a * 255).toInt() shl 24) or 0x0000AA00)
        }
    }
    private val resolver: (String) -> Bitmap? = { subject() }

    private fun layer(fx: List<EffectInstance> = emptyList(), blend: BlendMode = BlendMode.NORMAL) = Layer(id = "m", type = LayerType.MEDIA,
        mediaAssetPath = "a.png", mediaWidth = img.toFloat(), mediaHeight = img.toFloat(),
        fillData = FillData(type = FillType.MEDIA, mediaAssetPath = "a.png"), effects = fx, blendMode = blend)
    private fun border(a: StrokeAlignment = StrokeAlignment.OUTSIDE) = CoreLayerEffects.strokeToEffect(
        StrokeData(isEnabled = true, color = 0xFFFF0000L, width = 6f, alignment = a)).withId()
    private fun shadowData() = ShadowData(isEnabled = true, color = 0xFF000000L, opacity = 1f, distance = 14f, blurRadius = 0f)
    private fun shadow() = CoreLayerEffects.shadowToEffect(shadowData()).withId()
    private fun doc(l: Layer) = ProjectDocument(canvasSize = CanvasSize(size, size), layers = listOf(l))
    private fun render(l: Layer): Bitmap = StackLayerCache().get(l, doc(l), 1f, resolver)
    private fun alphaAt(b: Bitmap, dx: Int, dy: Int) = (b.getPixel(size / 2 + dx, size / 2 + dy) ushr 24) and 0xFF

    @Test fun borderFollowsTheSilhouetteNotTheRectangle() {
        val plain = render(layer()); val withBorder = render(layer(listOf(border())))
        // Rect corner of the image (28px right/down of centre) is transparent and far from the disc: untouched.
        for ((dx, dy) in listOf(-28 to -28, 28 to -28, -28 to 28, 28 to 28, 29 to 0, 0 to 29)) {
            assertEquals("transparent pixel ($dx,$dy) must not get a border", alphaAt(plain, dx, dy), alphaAt(withBorder, dx, dy))
        }
        // Just outside the disc edge (radius 20 + 3) the outline appears and is red.
        val p = withBorder.getPixel(size / 2 + 23, size / 2)
        assertTrue("outline alpha ${(p ushr 24) and 0xFF}", ((p ushr 24) and 0xFF) > 200)
        assertTrue("outline is red", ((p shr 16) and 0xFF) > 200 && ((p shr 8) and 0xFF) < 60)
        assertEquals("far outside the width nothing", 0, alphaAt(withBorder, 30, 0))
    }

    @Test fun shadowTakesTheShapeOfTheSubject() {
        val plain = render(layer()); val withShadow = render(layer(listOf(shadow())))
        val s = shadowData()
        assertEquals("rect corner has no shadow", alphaAt(plain, 28, 28), alphaAt(withShadow, 28, 28))
        assertEquals("opposite rect corner has no shadow", alphaAt(plain, -28, -28), alphaAt(withShadow, -28, -28))
        // A pixel inside the shifted disc but outside the original disc carries the dark shadow.
        // Find a pixel well inside the shifted disc (r 20) but clearly outside the original disc and inside the 60px image rect.
        val pts = (-29..29).flatMap { x -> (-29..29).map { y -> x to y } }.filter { (x, y) ->
            hypot(x - s.offsetX, y - s.offsetY) < 14f && hypot(x.toFloat(), y.toFloat()) > 25f
        }
        assertTrue("a shadow-only probe point must exist", pts.isNotEmpty())
        val (dx, dy) = pts.first()
        val px = withShadow.getPixel(size / 2 + dx, size / 2 + dy)
        assertTrue("shadow alpha ${(px ushr 24) and 0xFF}", ((px ushr 24) and 0xFF) > 200)
        assertTrue("shadow is dark", ((px shr 8) and 0xFF) < 60)
    }

    @Test fun legacyBorderOnAMediaLayerIsRoutedThroughTheAlphaRenderer() {
        val l = layer().copy(strokeData = StrokeData(isEnabled = true, color = 0xFFFF0000L, width = 6f, alignment = StrokeAlignment.OUTSIDE))
        assertTrue(StackLayerCache.needsStack(l))
        val b = render(l)
        assertEquals("rect corner untouched", 0, alphaAt(b, 28, 28))
        assertTrue(alphaAt(b, 23, 0) > 200)
    }

    @Test fun blendModesLeaveTransparentPixelsAlone() {
        val backdrop = 0xFF668099L
        for (m in BlendMode.entries) {
            if (m == BlendMode.ALPHA_CUTOUT_OUTWARD) continue // by definition removes backdrop outside the layer
            assertEquals("$m: alpha 0 leaves the backdrop untouched", backdrop, BlendMath.blendColor(m, backdrop, 0x00FF00FFL, 1f))
        }
    }

    @Test fun semiTransparentPixelsBlendProportionally() {
        val backdrop = 0xFF668099L; val src = 0xFFB34DCCL
        fun r(v: Long) = ((v shr 16) and 0xFF).toInt()
        for (m in listOf(BlendMode.NORMAL, BlendMode.MULTIPLY, BlendMode.SCREEN, BlendMode.OVERLAY)) {
            val full = r(BlendMath.blendColor(m, backdrop, src, 1f))
            val half = r(BlendMath.blendColor(m, backdrop, (0x80L shl 24) or (src and 0xFFFFFF), 1f))
            val back = r(backdrop)
            assertTrue("$m half-alpha ($half) lies between backdrop ($back) and full ($full)", half >= minOf(back, full) - 2 && half <= maxOf(back, full) + 2)
            if (full != back) assertTrue("$m half differs from both ends", half != full || kotlin.math.abs(full - back) < 3)
        }
    }

    @Test fun blendedMediaLayerLeavesTheBackdropUntouchedWhereTheImageIsTransparent() {
        val bg = Layer(id = "bg", type = LayerType.SHAPE, shapeData = ShapeData(type = ShapeType.RECTANGLE, width = size.toFloat(), height = size.toFloat(), fillColor = 0xFFCC8844L, hasFill = true, hasStroke = false))
        val withBlend = layer(blend = BlendMode.MULTIPLY)
        val d = ProjectDocument(canvasSize = CanvasSize(size, size), layers = listOf(withBlend, bg))
        val only = ProjectDocument(canvasSize = CanvasSize(size, size), layers = listOf(bg))
        val a = LayerCompositor.compositeLayerListToPixels(d.layers, d, size, size, resolver)
        val b = LayerCompositor.compositeLayerListToPixels(only.layers, only, size, size, resolver)
        fun at(p: IntArray, dx: Int, dy: Int) = p[(size / 2 + dy) * size + size / 2 + dx]
        for ((dx, dy) in listOf(-28 to -28, 28 to 28, 29 to 0)) assertEquals("transparent ($dx,$dy)", at(b, dx, dy), at(a, dx, dy))
        assertNotEquals("opaque subject centre does blend", at(b, 0, 0), at(a, 0, 0))
    }

    @Test fun alphaSurvivesThePngImportRoundTrip() {
        val src = subject()
        val out = ByteArrayOutputStream(); src.compress(Bitmap.CompressFormat.PNG, 95, out)
        val bytes = out.toByteArray()
        val back = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 })!!
        assertEquals(Bitmap.Config.ARGB_8888, back.config)
        assertEquals("transparent corner stays transparent", 0, (back.getPixel(0, 0) ushr 24) and 0xFF)
        assertEquals("opaque centre stays opaque", 255, (back.getPixel(img / 2, img / 2) ushr 24) and 0xFF)
        val edge = (back.getPixel(img / 2 + 20, img / 2) ushr 24) and 0xFF
        assertTrue("soft edge keeps partial alpha ($edge)", edge in 20..235)
    }
}
