package com.motionssalt.saltygraphics.uikit.timeline

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

/**
 * Timeline viewport maths. Time is in microseconds (Long) so frame-exact edits never drift; screen
 * is in pixels. Pure Kotlin: no Android types, no allocation in the per-frame functions.
 */
class TimelineViewport(
    var pxPerSecond: Float = 120f,
    var scrollUs: Long = 0L,
) {
    fun timeToX(tUs: Long): Float = (tUs - scrollUs) / 1_000_000f * pxPerSecond
    fun xToTime(x: Float): Long = scrollUs + (x / pxPerSecond * 1_000_000f).roundToLong()

    /** Zoom keeping the time under [focusX] fixed. Result limited to [MIN_PX_PER_SEC]..[MAX_PX_PER_SEC]. */
    fun zoomAround(focusX: Float, factor: Float) {
        val anchor = xToTime(focusX)
        pxPerSecond = min(MAX_PX_PER_SEC, max(MIN_PX_PER_SEC, pxPerSecond * factor))
        scrollUs = anchor - (focusX / pxPerSecond * 1_000_000f).roundToLong()
        clampScroll()
    }

    fun panByPx(dx: Float) {
        scrollUs -= (dx / pxPerSecond * 1_000_000f).roundToLong()
        clampScroll()
    }

    /** Scroll may not go before zero; there is no upper limit so the user can place clips past the end. */
    fun clampScroll() {
        if (scrollUs < 0L) scrollUs = 0L
    }

    /** Fits [durationUs] into [widthPx] with a small margin. */
    fun fit(durationUs: Long, widthPx: Float) {
        val sec = max(0.1f, durationUs / 1_000_000f)
        pxPerSecond = min(MAX_PX_PER_SEC, max(MIN_PX_PER_SEC, widthPx * 0.94f / sec))
        scrollUs = 0L
    }

    companion object {
        const val MIN_PX_PER_SEC = 4f
        const val MAX_PX_PER_SEC = 20_000f

        private val STEPS_SEC = floatArrayOf(
            0.01f, 0.02f, 0.05f, 0.1f, 0.2f, 0.5f, 1f, 2f, 5f, 10f, 15f, 30f, 60f, 120f, 300f, 600f, 1800f, 3600f,
        )

        /** Smallest 1-2-5 style tick step whose spacing is at least [minPx] pixels. */
        fun tickStepSeconds(pxPerSecond: Float, minPx: Float = 64f): Float {
            for (s in STEPS_SEC) if (s * pxPerSecond >= minPx) return s
            return STEPS_SEC.last()
        }

        /** Snaps [tUs] to a whole frame of [fps] (halves up). */
        fun snapToFrame(tUs: Long, fps: Float): Long {
            val frameUs = 1_000_000.0 / fps
            return (floor(tUs / frameUs + 0.5) * frameUs).roundToLong()
        }

        /**
         * Finds the candidate in [candidates] (first [count] entries) nearest to [tUs] within
         * [thresholdUs]; returns [NO_SNAP] when none is in range. Allocation free.
         */
        fun snapTo(tUs: Long, candidates: LongArray, count: Int, thresholdUs: Long): Long {
            var best = NO_SNAP
            var bestD = Long.MAX_VALUE
            for (i in 0 until count) {
                val d = abs(candidates[i] - tUs)
                if (d <= thresholdUs && d < bestD) {
                    bestD = d
                    best = candidates[i]
                }
            }
            return best
        }

        const val NO_SNAP = Long.MIN_VALUE

        /** "mm:ss.cc" / "h:mm:ss.cc" timecode for rulers and readouts. */
        fun formatTime(tUs: Long): String {
            val neg = tUs < 0
            val cs = abs(tUs) / 10_000L
            val c = cs % 100
            val s = (cs / 100) % 60
            val m = (cs / 6000) % 60
            val h = cs / 360000
            val body = if (h > 0) "%d:%02d:%02d.%02d".format(h, m, s, c) else "%02d:%02d.%02d".format(m, s, c)
            return if (neg) "-$body" else body
        }
    }
}

/** What a press on a timeline bar hit. */
enum class TimelineHit { NONE, BODY, TRIM_START, TRIM_END }

object TimelineHitTest {
    /** [handlePx] is the half-width of the trim zones; the zones never exceed a third of the bar. */
    fun hit(x: Float, barStartX: Float, barEndX: Float, handlePx: Float): TimelineHit {
        if (x < barStartX || x > barEndX) return TimelineHit.NONE
        val zone = min(handlePx, (barEndX - barStartX) / 3f)
        return when {
            x <= barStartX + zone -> TimelineHit.TRIM_START
            x >= barEndX - zone -> TimelineHit.TRIM_END
            else -> TimelineHit.BODY
        }
    }
}
