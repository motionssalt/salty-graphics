package com.motionssalt.saltygraphics.uikit.timeline

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Cubic-bezier easing handles in unit-time space. X of both handles is limited to 0..1 (a function
 * of time must stay a function), Y is deliberately NOT limited so a curve can overshoot, anticipate
 * and spring back (values below 0 and above 1 reach the caller untouched).
 */
data class SaltyBezierHandles(val x1: Float, val y1: Float, val x2: Float, val y2: Float) {
    companion object {
        val Linear = SaltyBezierHandles(0f, 0f, 1f, 1f)
        val EaseInOut = SaltyBezierHandles(0.42f, 0f, 0.58f, 1f)
        val Overshoot = SaltyBezierHandles(0.34f, 1.56f, 0.64f, 1f)
    }
}

/** Pure geometry and maths of the curve editor; no Android types so it is JVM-testable. */
object CurveEditorMath {
    /** Hard editing limit for handle Y (curve space). Far beyond any useful overshoot. */
    const val HANDLE_Y_MIN = -8f
    const val HANDLE_Y_MAX = 9f

    fun clampHandleX(x: Float): Float = min(1f, max(0f, x))
    fun clampHandleY(y: Float): Float = min(HANDLE_Y_MAX, max(HANDLE_Y_MIN, y))

    /** Value of the bezier at curve time [t] in 0..1 (Newton with bisection fallback, no allocation). */
    fun valueAt(h: SaltyBezierHandles, t: Float): Float {
        if (t <= 0f) return 0f
        if (t >= 1f) return 1f
        var u = t
        for (i in 0 until 8) {
            val x = bez(h.x1, h.x2, u) - t
            if (abs(x) < 1e-6f) return bez(h.y1, h.y2, u)
            val d = dBez(h.x1, h.x2, u)
            if (abs(d) < 1e-6f) break
            u -= x / d
        }
        var lo = 0f
        var hi = 1f
        u = t
        for (i in 0 until 40) {
            val x = bez(h.x1, h.x2, u)
            if (abs(x - t) < 1e-6f) break
            if (x < t) lo = u else hi = u
            u = (lo + hi) * 0.5f
        }
        return bez(h.y1, h.y2, u)
    }

    private fun bez(a: Float, b: Float, u: Float): Float {
        val v = 1f - u
        return 3f * v * v * u * a + 3f * v * u * u * b + u * u * u
    }

    private fun dBez(a: Float, b: Float, u: Float): Float {
        val v = 1f - u
        return 3f * v * v * a + 6f * v * u * (b - a) + 3f * u * u * (1f - b)
    }

    /** Fills [out] (size n) with the curve sampled at i/(n-1) and returns the sampled min..max packed in [range]. */
    fun sample(h: SaltyBezierHandles, out: FloatArray, range: FloatArray) {
        val n = out.size
        var lo = 0f
        var hi = 1f
        for (i in 0 until n) {
            val v = valueAt(h, i.toFloat() / (n - 1))
            out[i] = v
            if (v < lo) lo = v
            if (v > hi) hi = v
        }
        range[0] = lo
        range[1] = hi
    }

    /** Visible Y span for the editor: always includes 0..1, the curve and both handles, plus padding. */
    fun visibleYRange(h: SaltyBezierHandles, curveMin: Float, curveMax: Float, out: FloatArray) {
        var lo = min(min(0f, curveMin), min(h.y1, h.y2))
        var hi = max(max(1f, curveMax), max(h.y1, h.y2))
        val pad = max(0.08f, (hi - lo) * 0.08f)
        lo -= pad
        hi += pad
        out[0] = lo
        out[1] = hi
    }

    fun xToPx(x: Float, width: Float): Float = x * width
    fun yToPx(y: Float, yMin: Float, yMax: Float, height: Float): Float = (1f - (y - yMin) / (yMax - yMin)) * height
    fun pxToX(px: Float, width: Float): Float = px / width
    fun pxToY(py: Float, yMin: Float, yMax: Float, height: Float): Float = yMin + (1f - py / height) * (yMax - yMin)

    /** Snaps to the nearest multiple of [step] when within [threshold]; otherwise returns [v] unchanged. */
    fun snap(v: Float, step: Float, threshold: Float): Float {
        if (step <= 0f) return v
        val s = (v / step).roundToInt() * step
        return if (abs(s - v) <= threshold) s else v
    }

    fun didSnap(before: Float, after: Float): Boolean = before != after
}
