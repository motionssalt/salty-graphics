package com.motionssalt.saltygraphics.uikit.timeline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineMathTest {
    @Test fun timeToXAndBackAreInverse() {
        val v = TimelineViewport(pxPerSecond = 200f, scrollUs = 500_000L)
        for (t in longArrayOf(0L, 500_000L, 1_234_567L, 9_000_000L)) {
            assertEquals(t.toDouble(), v.xToTime(v.timeToX(t)).toDouble(), 6000.0)
        }
        assertEquals(0f, v.timeToX(500_000L), 1e-4f)
        assertEquals(200f, v.timeToX(1_500_000L), 1e-3f)
    }

    @Test fun zoomKeepsFocusTimeFixed() {
        val v = TimelineViewport(pxPerSecond = 100f, scrollUs = 2_000_000L)
        val focusX = 300f
        val before = v.xToTime(focusX)
        v.zoomAround(focusX, 2f)
        assertEquals(200f, v.pxPerSecond, 1e-3f)
        assertEquals(before.toDouble(), v.xToTime(focusX).toDouble(), 20_000.0)
    }

    @Test fun zoomIsLimited() {
        val v = TimelineViewport(100f, 0L)
        v.zoomAround(0f, 1e9f)
        assertEquals(TimelineViewport.MAX_PX_PER_SEC, v.pxPerSecond, 0f)
        v.zoomAround(0f, 1e-9f)
        assertEquals(TimelineViewport.MIN_PX_PER_SEC, v.pxPerSecond, 0f)
    }

    @Test fun panCannotScrollBeforeZero() {
        val v = TimelineViewport(100f, 0L)
        v.panByPx(500f)
        assertEquals(0L, v.scrollUs)
        v.panByPx(-100f)
        assertEquals(1_000_000L, v.scrollUs)
    }

    @Test fun tickStepKeepsMinimumSpacing() {
        for (pps in floatArrayOf(4f, 30f, 120f, 900f, 8000f)) {
            val s = TimelineViewport.tickStepSeconds(pps)
            assertTrue("pps=$pps step=$s", s * pps >= 64f || s == 3600f)
        }
        assertEquals(1f, TimelineViewport.tickStepSeconds(100f), 0f)
    }

    @Test fun snapToFrameIsExactAt30fps() {
        val f = 1_000_000.0 / 30.0
        assertEquals(Math.round(f * 3), TimelineViewport.snapToFrame(Math.round(f * 3) + 100, 30f))
        assertEquals(0L, TimelineViewport.snapToFrame(10_000L, 30f))
    }

    @Test fun snapToPicksNearestWithinThreshold() {
        val c = longArrayOf(1_000_000L, 1_040_000L, 3_000_000L)
        assertEquals(1_040_000L, TimelineViewport.snapTo(1_030_000L, c, 3, 20_000L))
        assertEquals(TimelineViewport.NO_SNAP, TimelineViewport.snapTo(2_000_000L, c, 3, 20_000L))
        assertEquals(TimelineViewport.NO_SNAP, TimelineViewport.snapTo(1_000_000L, c, 0, 20_000L))
    }

    @Test fun formatTime() {
        assertEquals("00:01.50", TimelineViewport.formatTime(1_500_000L))
        assertEquals("1:01:01.00", TimelineViewport.formatTime(3_661_000_000L))
        assertEquals("-00:00.10", TimelineViewport.formatTime(-100_000L))
    }

    @Test fun hitZonesOnBar() {
        assertEquals(TimelineHit.NONE, TimelineHitTest.hit(5f, 10f, 100f, 20f))
        assertEquals(TimelineHit.TRIM_START, TimelineHitTest.hit(12f, 10f, 100f, 20f))
        assertEquals(TimelineHit.BODY, TimelineHitTest.hit(55f, 10f, 100f, 20f))
        assertEquals(TimelineHit.TRIM_END, TimelineHitTest.hit(95f, 10f, 100f, 20f))
        // tiny bar: zones shrink to a third so the body stays reachable
        assertEquals(TimelineHit.BODY, TimelineHitTest.hit(15f, 10f, 20f, 20f))
    }

    @Test fun fitUsesMostOfTheWidth() {
        val v = TimelineViewport()
        v.fit(10_000_000L, 940f)
        assertEquals(88.36f, v.pxPerSecond, 0.01f)
        assertEquals(0L, v.scrollUs)
    }
}
