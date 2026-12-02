package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import android.graphics.Color
import com.motionssalt.saltygraphics.engine.render.PreviewQuality
import com.motionssalt.saltygraphics.ui.editor.PreviewProxy
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V36-V6: real bitmap render path: proxy target size, and measurable detail loss per level. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PreviewQualityRenderPathTest {
    private fun checker(w: Int, h: Int): Bitmap {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) for (x in 0 until w) b.setPixel(x, y, if ((x + y) % 2 == 0) Color.WHITE else Color.BLACK)
        return b
    }
    private fun error(a: Bitmap, b: Bitmap): Long {
        var e = 0L
        for (y in 0 until a.height) for (x in 0 until a.width) e += Math.abs((a.getPixel(x, y) and 0xFF) - (b.getPixel(x, y) and 0xFF))
        return e
    }

    @Test fun proxyTargetSizeAndDetailLossForEveryLevel() {
        val src = checker(240, 160)
        val levels = listOf(PreviewQuality.FULL, PreviewQuality.TWO_THIRDS, PreviewQuality.HALF, PreviewQuality.QUARTER)
        for (q in levels) {
            val (w, h) = q.proxySize(240, 160)
            val (proxy, up) = PreviewProxy.roundTrip(src, q.scaleFactor, 240, 160)
            assertEquals("render target width at ${q.displayName}", w, proxy.width)
            assertEquals("render target height at ${q.displayName}", h, proxy.height)
            assertEquals(240, up.width)
            if (q == PreviewQuality.FULL) assertEquals("Full is lossless", 0L, error(src, up))
            else assertTrue("detail must drop at ${q.displayName}", error(src, up) > 0L)
        }
        assertEquals(240 to 160, PreviewQuality.FULL.proxySize(240, 160))
        assertEquals(120 to 80, PreviewQuality.HALF.proxySize(240, 160))
        assertEquals(60 to 40, PreviewQuality.QUARTER.proxySize(240, 160))
        assertTrue(PreviewQuality.TWO_THIRDS.proxySize(240, 160).first in 159..161)
    }
}
