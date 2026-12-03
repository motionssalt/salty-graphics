package com.motionssalt.saltygraphics.engine.render

import com.motionssalt.saltygraphics.engine.model.StrokeAlignment
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * W4: alpha-aware outline. Border/stroke on raster layers (imported PNGs with transparency) must follow the
 * SILHOUETTE of the opaque and semi-transparent pixels, never the layer's rectangle.
 *
 * Pure Kotlin on pixel arrays (no android.graphics), so it is unit-testable on the plain JVM.
 * Distances come from a two-pass chamfer transform (weights 1 and sqrt 2), accurate to well under a pixel at the
 * widths used for borders; the ring edge is anti-aliased with a one pixel ramp.
 */
object AlphaOutline {
    private const val SQRT2 = 1.41421356f
    /** A pixel counts as part of the silhouette above this alpha. */
    const val VISIBLE = 0.02f
    /** A pixel counts as fully solid at or above this alpha. */
    const val SOLID = 0.98f

    /** Approximate Euclidean distance from every pixel to the nearest pixel where [inSet] is true (0 inside the set). */
    fun distanceTo(inSet: BooleanArray, w: Int, h: Int): FloatArray {
        val big = 1e9f
        val d = FloatArray(w * h) { if (inSet[it]) 0f else big }
        for (y in 0 until h) for (x in 0 until w) {
            val i = y * w + x
            var v = d[i]
            if (x > 0) v = min(v, d[i - 1] + 1f)
            if (y > 0) {
                v = min(v, d[i - w] + 1f)
                if (x > 0) v = min(v, d[i - w - 1] + SQRT2)
                if (x < w - 1) v = min(v, d[i - w + 1] + SQRT2)
            }
            d[i] = v
        }
        for (y in h - 1 downTo 0) for (x in w - 1 downTo 0) {
            val i = y * w + x
            var v = d[i]
            if (x < w - 1) v = min(v, d[i + 1] + 1f)
            if (y < h - 1) {
                v = min(v, d[i + w] + 1f)
                if (x < w - 1) v = min(v, d[i + w + 1] + SQRT2)
                if (x > 0) v = min(v, d[i + w - 1] + SQRT2)
            }
            d[i] = v
        }
        return d
    }

    private fun cov(reach: Float, dist: Float): Float = if (reach <= 0f) 0f else (reach + 0.5f - dist).coerceIn(0f, 1f)

    /**
     * Coverage (0..1) of the border ring for every pixel. [alpha] is the layer's alpha channel (0..1).
     * OUTSIDE grows [widthPx] beyond the silhouette, INSIDE eats [widthPx] into it, CENTER straddles the edge.
     * Pixels far from the silhouette get exactly 0, so transparent corners are never touched.
     */
    fun ringCoverage(alpha: FloatArray, w: Int, h: Int, widthPx: Float, alignment: StrokeAlignment): FloatArray {
        val out = FloatArray(w * h)
        if (widthPx <= 0f || w <= 0 || h <= 0) return out
        val outReach = when (alignment) { StrokeAlignment.OUTSIDE -> widthPx; StrokeAlignment.CENTER -> widthPx / 2f; else -> 0f }
        val inReach = when (alignment) { StrokeAlignment.INSIDE -> widthPx; StrokeAlignment.CENTER -> widthPx / 2f; else -> 0f }
        val dOut = if (outReach > 0f) distanceTo(BooleanArray(w * h) { alpha[it] > VISIBLE }, w, h) else null
        val dIn = if (inReach > 0f) distanceTo(BooleanArray(w * h) { alpha[it] < SOLID }, w, h) else null
        for (i in 0 until w * h) {
            val a = alpha[i].coerceIn(0f, 1f)
            var c = 0f
            if (dOut != null) c += (1f - a) * cov(outReach, dOut[i])
            if (dIn != null) c += a * cov(inReach, dIn[i])
            out[i] = c.coerceIn(0f, 1f)
        }
        return out
    }

    /**
     * Composites the border ring (colour [strokeArgb], its alpha already includes the stroke opacity) OVER [argb]
     * (non-premultiplied ARGB ints, as Bitmap.getPixels returns them), in place. Returns true if any pixel changed.
     */
    fun applyBorder(argb: IntArray, w: Int, h: Int, widthPx: Float, alignment: StrokeAlignment, strokeArgb: Int): Boolean {
        val strokeA = ((strokeArgb ushr 24) and 0xFF) / 255f
        if (strokeA <= 0f || widthPx <= 0f) return false
        val alpha = FloatArray(w * h) { ((argb[it] ushr 24) and 0xFF) / 255f }
        val ring = ringCoverage(alpha, w, h, widthPx, alignment)
        val sr = ((strokeArgb shr 16) and 0xFF) / 255f
        val sg = ((strokeArgb shr 8) and 0xFF) / 255f
        val sb = (strokeArgb and 0xFF) / 255f
        var changed = false
        for (i in 0 until w * h) {
            val sa = ring[i] * strokeA
            if (sa <= 0.001f) continue
            val p = argb[i]
            val da = ((p ushr 24) and 0xFF) / 255f
            val dr = ((p shr 16) and 0xFF) / 255f
            val dg = ((p shr 8) and 0xFF) / 255f
            val db = (p and 0xFF) / 255f
            val oa = sa + da * (1f - sa)
            if (oa <= 0f) continue
            val orr = (sr * sa + dr * da * (1f - sa)) / oa
            val og = (sg * sa + dg * da * (1f - sa)) / oa
            val ob = (sb * sa + db * da * (1f - sa)) / oa
            argb[i] = ((oa * 255f).roundToInt().coerceIn(0, 255) shl 24) or
                ((orr * 255f).roundToInt().coerceIn(0, 255) shl 16) or
                ((og * 255f).roundToInt().coerceIn(0, 255) shl 8) or
                (ob * 255f).roundToInt().coerceIn(0, 255)
            changed = true
        }
        return changed
    }
}
