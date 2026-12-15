package com.motionssalt.saltygraphics.uikit.timeline

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurveEditorMathTest {
    @Test fun linearIsIdentity() {
        for (i in 0..10) {
            val t = i / 10f
            assertEquals(t, CurveEditorMath.valueAt(SaltyBezierHandles.Linear, t), 1e-4f)
        }
    }

    @Test fun endpointsAreExact() {
        val h = SaltyBezierHandles(0.2f, -3f, 0.8f, 4f)
        assertEquals(0f, CurveEditorMath.valueAt(h, 0f), 0f)
        assertEquals(1f, CurveEditorMath.valueAt(h, 1f), 0f)
    }

    @Test fun overshootCurveExceedsOneAndIsNotClamped() {
        val h = SaltyBezierHandles.Overshoot
        val out = FloatArray(101)
        val r = FloatArray(2)
        CurveEditorMath.sample(h, out, r)
        assertTrue("max=${r[1]}", r[1] > 1.05f)
        assertTrue(out.any { it > 1f })
    }

    @Test fun anticipationCurveGoesBelowZero() {
        val h = SaltyBezierHandles(0.36f, -0.6f, 0.64f, 1f)
        val out = FloatArray(101)
        val r = FloatArray(2)
        CurveEditorMath.sample(h, out, r)
        assertTrue("min=${r[0]}", r[0] < -0.05f)
    }

    @Test fun matchesHandComputedEaseInOut() {
        // cubic-bezier(.42,0,.58,1) at t=0.5 is exactly 0.5 by symmetry
        assertEquals(0.5f, CurveEditorMath.valueAt(SaltyBezierHandles.EaseInOut, 0.5f), 1e-4f)
        // and at 0.25 equals the independent reference value 0.12915 (css ease-in-out)
        assertEquals(0.1291f, CurveEditorMath.valueAt(SaltyBezierHandles.EaseInOut, 0.25f), 2e-3f)
    }

    @Test fun handleXClampedButYIsNot() {
        assertEquals(0f, CurveEditorMath.clampHandleX(-0.5f), 0f)
        assertEquals(1f, CurveEditorMath.clampHandleX(7f), 0f)
        assertEquals(2.5f, CurveEditorMath.clampHandleY(2.5f), 0f)
        assertEquals(-3f, CurveEditorMath.clampHandleY(-3f), 0f)
        assertEquals(CurveEditorMath.HANDLE_Y_MAX, CurveEditorMath.clampHandleY(100f), 0f)
    }

    @Test fun visibleRangeContainsUnitSquareCurveAndHandles() {
        val out = FloatArray(2)
        CurveEditorMath.visibleYRange(SaltyBezierHandles(0.3f, 2f, 0.7f, -1f), -0.4f, 1.3f, out)
        assertTrue(out[0] < -1f && out[1] > 2f)
        CurveEditorMath.visibleYRange(SaltyBezierHandles.Linear, 0f, 1f, out)
        assertTrue(out[0] < 0f && out[1] > 1f)
    }

    @Test fun pixelMappingRoundTrips() {
        val yMin = -0.5f; val yMax = 1.5f; val h = 200f; val w = 300f
        for (y in floatArrayOf(-0.5f, 0f, 0.37f, 1f, 1.5f)) {
            assertEquals(y, CurveEditorMath.pxToY(CurveEditorMath.yToPx(y, yMin, yMax, h), yMin, yMax, h), 1e-4f)
        }
        assertEquals(0.4f, CurveEditorMath.pxToX(CurveEditorMath.xToPx(0.4f, w), w), 1e-5f)
        assertEquals(h, CurveEditorMath.yToPx(yMin, yMin, yMax, h), 1e-3f)
    }

    @Test fun snapWorksWithinThresholdOnly() {
        assertEquals(0.5f, CurveEditorMath.snap(0.51f, 0.25f, 0.02f), 0f)
        assertEquals(0.4f, CurveEditorMath.snap(0.4f, 0.25f, 0.02f), 0f)
        assertEquals(0.4f, CurveEditorMath.snap(0.4f, 0f, 0.5f), 0f)
    }
}
