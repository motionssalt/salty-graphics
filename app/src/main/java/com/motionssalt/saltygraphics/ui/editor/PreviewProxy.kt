package com.motionssalt.saltygraphics.ui.editor

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

/** V6: shared preview-proxy blit. Nearest sampling on purpose so lower quality levels are visibly blockier. */
object PreviewProxy {
    fun blit(canvas: Canvas, proxy: Bitmap, dest: RectF) {
        val paint = Paint().apply { isFilterBitmap = false }
        canvas.drawBitmap(proxy, null, dest, paint)
    }

    /** Renders [source] into a proxy-sized target (same scale step as the editor) and blits it back at full size. */
    fun roundTrip(source: Bitmap, scale: Float, targetW: Int, targetH: Int): Pair<Bitmap, Bitmap> {
        val pw = maxOf(1, Math.round(source.width * scale))
        val ph = maxOf(1, Math.round(source.height * scale))
        val proxy = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
        val c = Canvas(proxy)
        c.scale(pw.toFloat() / source.width, ph.toFloat() / source.height)
        c.drawBitmap(source, 0f, 0f, Paint().apply { isFilterBitmap = false })
        val up = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        blit(Canvas(up), proxy, RectF(0f, 0f, targetW.toFloat(), targetH.toFloat()))
        return proxy to up
    }
}
