package com.motionssalt.saltygraphics.uikit.controls

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Pure (Android-free) colour maths and swatch rules for the modern colour picker (V33).
 * Colours are ARGB longs (0xAARRGGBB), the app's colour format.
 */
object SaltyColorMath {
    /** Returns [hue 0..360, saturation 0..1, value 0..1] for an ARGB colour (alpha ignored). */
    fun argbToHsv(argb: Long): FloatArray {
        val r = ((argb ushr 16) and 0xFF) / 255f
        val g = ((argb ushr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        val mx = max(r, max(g, b)); val mn = min(r, min(g, b)); val d = mx - mn
        val h = when {
            d == 0f -> 0f
            mx == r -> 60f * (((g - b) / d) % 6f)
            mx == g -> 60f * (((b - r) / d) + 2f)
            else -> 60f * (((r - g) / d) + 4f)
        }.let { if (it < 0f) it + 360f else it }
        return floatArrayOf(h, if (mx == 0f) 0f else d / mx, mx)
    }

    fun hsvToArgb(hue: Float, sat: Float, value: Float, alpha: Float = 1f): Long {
        val h = ((hue % 360f) + 360f) % 360f
        val s = sat.coerceIn(0f, 1f); val v = value.coerceIn(0f, 1f)
        val c = v * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = v - c
        val (r, g, b) = when (floor(h / 60f).toInt()) {
            0 -> Triple(c, x, 0f); 1 -> Triple(x, c, 0f); 2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c); 4 -> Triple(x, 0f, c); else -> Triple(c, 0f, x)
        }
        fun ch(f: Float) = ((f + m) * 255f).roundToInt().coerceIn(0, 255).toLong()
        val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().toLong()
        return (a shl 24) or (ch(r) shl 16) or (ch(g) shl 8) or ch(b)
    }

    /** Hue (0..360) of a point relative to the ring centre; 0 = right, increasing clockwise (screen y down). */
    fun hueFromOffset(dx: Float, dy: Float): Float {
        val deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        return ((deg % 360f) + 360f) % 360f
    }

    fun distance(dx: Float, dy: Float): Float = sqrt(dx * dx + dy * dy)

    /** "#RRGGBB" (alpha excluded; shown separately as a percentage). */
    fun hexRgb(argb: Long): String = String.format(java.util.Locale.US, "#%06X", argb and 0xFFFFFFL)

    /** "(NN%)" alpha label. */
    fun alphaPercentLabel(argb: Long): String = "(${(((argb ushr 24) and 0xFF) / 255f * 100f).roundToInt()}%)"

    /** Header text of the swatch palette: "#RRGGBB (NN%)". */
    fun swatchHeader(argb: Long): String = "${hexRgb(argb)} ${alphaPercentLabel(argb)}"
}

/** Saved-swatch rules: newest first, no duplicates, bounded size. Immutable so it is easy to test and persist. */
data class SaltySwatches(val colors: List<Long> = emptyList(), val max: Int = 42) {
    fun add(argb: Long): SaltySwatches {
        val c = argb and 0xFFFFFFFFL
        return copy(colors = (listOf(c) + colors.filter { it != c }).take(max))
    }
    fun remove(argb: Long): SaltySwatches = copy(colors = colors.filter { it != (argb and 0xFFFFFFFFL) })
    fun rows(columns: Int = COLUMNS): List<List<Long>> = colors.chunked(columns)
    companion object { const val COLUMNS = 7 }
}
