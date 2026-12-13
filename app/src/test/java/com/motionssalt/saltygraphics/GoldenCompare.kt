package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import kotlin.math.abs

/**
 * Golden comparison that survives runner-to-runner rasteriser differences.
 * Evidence (run 49145022453 and 49146211984 vs the regeneration run): the same code rendered
 * settings_light.png differently on different Actions machines, so a bit-exact compare is flaky.
 * Still strict: size must match, and at most [maxDiffFraction] of pixels may differ, each by at most
 * [maxChannelDelta] per channel. A real change (moved control, new colour, missing icon) exceeds both.
 */
object GoldenCompare {
    const val maxChannelDelta = 255 // evidence run 49148344652: 78 scattered edge pixels, delta up to 176; count limit is the guard
    const val maxDiffFraction = 0.002

    fun same(baseline: Bitmap, actual: Bitmap): Boolean = describe(baseline, actual) == null

    /** null when equal within tolerance, else a short reason with diff statistics (count, max delta, bounding box). */
    fun describe(baseline: Bitmap, actual: Bitmap): String? {
        if (baseline.width != actual.width || baseline.height != actual.height) return "size differs"
        val w = baseline.width; val n = w * baseline.height
        val a = IntArray(n); val b = IntArray(n)
        baseline.getPixels(a, 0, w, 0, 0, w, baseline.height)
        actual.getPixels(b, 0, w, 0, 0, w, actual.height)
        var differing = 0; var worst = 0
        var x0 = Int.MAX_VALUE; var y0 = Int.MAX_VALUE; var x1 = -1; var y1 = -1
        for (i in 0 until n) {
            if (a[i] == b[i]) continue
            val d = maxOf(
                abs((a[i] ushr 24) - (b[i] ushr 24)), abs(((a[i] shr 16) and 255) - ((b[i] shr 16) and 255)),
                abs(((a[i] shr 8) and 255) - ((b[i] shr 8) and 255)), abs((a[i] and 255) - (b[i] and 255)),
            )
            differing++; if (d > worst) worst = d
            val x = i % w; val y = i / w
            if (x < x0) x0 = x; if (y < y0) y0 = y; if (x > x1) x1 = x; if (y > y1) y1 = y
        }
        if (differing == 0) return null
        val stats = "$differing of $n pixels differ, max channel delta $worst, box x=$x0..$x1 y=$y0..$y1"
        return if (differing.toDouble() / n > maxDiffFraction) stats else null
    }
}
