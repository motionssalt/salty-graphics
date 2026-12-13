package com.motionssalt.saltygraphics.uikit.structure

import android.graphics.Bitmap
import com.motionssalt.saltygraphics.engine.effect.GlowImage

// SaltyThumbnailTile, ThumbnailTileItem and SaltyThumbnailGrid moved to :ui-core (libs/ui-core), domain free.

/** Converts an engine float image (RGBA, 0..1) to an Android bitmap for display. */
fun GlowImage.toBitmap(): Bitmap {
    val pixels = IntArray(width * height)
    for (y in 0 until height) for (x in 0 until width) {
        fun ch(c: Int) = (get(x, y, c).coerceIn(0f, 1f) * 255f + 0.5f).toInt()
        pixels[y * width + x] = (ch(3) shl 24) or (ch(0) shl 16) or (ch(1) shl 8) or ch(2)
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}
