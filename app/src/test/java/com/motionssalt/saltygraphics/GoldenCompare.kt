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
    const val maxChannelDelta = 24
    const val maxDiffFraction = 0.002

    fun same(baseline: Bitmap, actual: Bitmap): Boolean = describe(baseline, actual) == null

    /** null when equal within tolerance, else a short reason. */
    fun describe(baseline: Bitmap, actual: Bitmap): String? {
        if (baseline.width != actual.width || baseline.height != actual.height) return "size differs"
        val n = baseline.width * baseline.height
        val a = IntArray(n); val b = IntArray(n)
        baseline.getPixels(a, 0, baseline.width, 0, 0, baseline.width, baseline.height)
        actual.getPixels(b, 0, actual.width, 0, 0, actual.width, actual.height)
        var differing = 0
        for (i in 0 until n) {
            if (a[i] == b[i]) continue
            val dA = abs((a[i] ushr 24) - (b[i] ushr 24)); val dR = abs(((a[i] shr 16) and 255) - ((b[i] shr 16) and 255))
            val dG = abs(((a[i] shr 8) and 255) - ((b[i] shr 8) and 255)); val dB = abs((a[i] and 255) - (b[i] and 255))
            if (maxOf(dA, dR, dG, dB) > maxChannelDelta) return "pixel $i differs by more than $maxChannelDelta"
            differing++
        }
        return if (differing.toDouble() / n > maxDiffFraction) "$differing of $n pixels differ" else null
    }
}
