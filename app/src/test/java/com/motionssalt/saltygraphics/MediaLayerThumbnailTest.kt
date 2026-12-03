package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects
import com.motionssalt.saltygraphics.engine.effect.DeepGlowEffect
import com.motionssalt.saltygraphics.engine.effect.EffectInstance
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.media.MediaCache
import com.motionssalt.saltygraphics.render.LayerThumbnailRenderer
import com.motionssalt.saltygraphics.ui.editor.LayerThumbnailView
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** W7: media (and effect) layers show a downscaled preview of their ACTUAL content, never a flat gray stub. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaLayerThumbnailTest {
    @get:Rule val compose = createEmptyComposeRule()
    @Before fun setup() { LayerThumbnailRenderer.clearCache() }

    /** 40x40: left half red, right half blue. */
    private fun source() = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888).also { b ->
        for (y in 0 until 40) for (x in 0 until 40) b.setPixel(x, y, if (x < 20) Color.RED else Color.BLUE)
    }
    private fun media(id: String = "m1", fx: List<EffectInstance> = emptyList()) = Layer(id = id, name = "Photo", type = LayerType.MEDIA,
        mediaAssetPath = "assets/p.png", mediaWidth = 100f, mediaHeight = 100f,
        fillData = FillData(type = FillType.MEDIA, mediaAssetPath = "assets/p.png"), effects = fx)

    @Test fun mediaThumbnailMatchesTheDownscaledSourceNotGray() {
        val src = source()
        val t = LayerThumbnailRenderer.renderThumbnail(media(), 72) { src }
        assertNotNull(t)
        val left = t!!.getPixel(22, 36); val right = t.getPixel(50, 36)
        assertTrue("left half is red (was ${Integer.toHexString(left)})", Color.red(left) > 200 && Color.blue(left) < 60)
        assertTrue("right half is blue (was ${Integer.toHexString(right)})", Color.blue(right) > 200 && Color.red(right) < 60)
        assertNotEquals("not the old gray stub", 0xFF888888.toInt(), left)
    }

    @Test fun aMissingBitmapIsNotRenderedAsGrayAndNotCached() {
        val l = media("m2")
        assertNull("no media available => no preview (icon fallback)", LayerThumbnailRenderer.renderThumbnail(l, 72) { null })
        assertNull("nothing cached while the bitmap was missing", LayerThumbnailRenderer.getCached(l))
        assertNull("no resolver at all for a media layer", LayerThumbnailRenderer.renderThumbnail(l, 72))
        val src = source()
        assertNotNull("once the bitmap exists it renders", LayerThumbnailRenderer.renderThumbnail(l, 72) { src })
    }

    @Test fun thumbnailUpdatesAfterAnEffectIsAdded() {
        val src = source()
        val plain = LayerThumbnailRenderer.renderThumbnail(media("m3"), 72) { src }!!
        val shadow = CoreLayerEffects.shadowToEffect(ShadowData(isEnabled = true, color = 0xFF000000L, opacity = 1f, distance = 20f, blurRadius = 0f)).withId()
        val withShadow = LayerThumbnailRenderer.renderThumbnail(media("m3", listOf(shadow)), 72) { src }!!
        val a = IntArray(72 * 72); plain.getPixels(a, 0, 72, 0, 0, 72, 72)
        val b = IntArray(72 * 72); withShadow.getPixels(b, 0, 72, 0, 0, 72, 72)
        assertTrue("effect changes the thumbnail (${a.indices.count { a[it] != b[it] }} px)", a.indices.count { a[it] != b[it] } > 30)
        val glow = EffectInstance(DeepGlowEffect.ID).withId()
        val withGlow = LayerThumbnailRenderer.renderThumbnail(media("m3", listOf(glow)), 72) { src }!!
        val c = IntArray(72 * 72); withGlow.getPixels(c, 0, 72, 0, 0, 72, 72)
        assertTrue("glow changes the thumbnail", a.indices.count { a[it] != c[it] } > 30)
    }

    @Test fun theRealLayerViewResolvesTheMediaAndCachesAnActualPreview() {
        val src = source()
        MediaCache.put("proj-w7:assets/p.png", src)
        val l = media("m4")
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        activity.get().setContent { MaterialTheme { LayerThumbnailView(layer = l, isSelected = false, projectId = "proj-w7") } }
        compose.waitUntil(15000) { LayerThumbnailRenderer.getCached(l) != null }
        val t = LayerThumbnailRenderer.getCached(l)!!
        val left = t.getPixel(22, 36)
        assertTrue("view-produced thumbnail shows the red half (was ${Integer.toHexString(left)})", Color.red(left) > 200)
        activity.pause().stop().destroy()
    }
}
