package com.motionssalt.saltygraphics.uikit.timeline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.controls.LocalScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticEvent
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlin.math.hypot

/**
 * Easing curve editor (design-system row 32): a cubic-bezier with two draggable handles whose Y may
 * leave 0..1 (overshoot, anticipation, elastic-like swing) while X stays in 0..1. The visible Y span
 * follows the curve but is frozen while a handle is held so the picture does not jump under the finger.
 *
 * [onHandlesChange] fires continuously during a drag, [onHandlesCommit] once when the finger lifts
 * (one undoable command per gesture). [snapStep] > 0 snaps both coordinates to multiples of the
 * step (haptic when a snap engages).
 */
@Composable
fun SaltyCurveEditor(
    handles: SaltyBezierHandles,
    onHandlesChange: (SaltyBezierHandles) -> Unit,
    modifier: Modifier = Modifier,
    onHandlesCommit: () -> Unit = {},
    snapStep: Float = 0f,
    enabled: Boolean = true,
) {
    val colors = SaltyTokens.colors
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current
    val currentHandles by rememberUpdatedState(handles)
    val onChange by rememberUpdatedState(onHandlesChange)
    val onCommit by rememberUpdatedState(onHandlesCommit)
    val step by rememberUpdatedState(snapStep)
    val isEnabled by rememberUpdatedState(enabled)
    val samples = remember { FloatArray(65) }
    val sampleRange = remember { FloatArray(2) }
    val yRange = remember { FloatArray(2) }
    var frozen by remember { mutableStateOf(false) }
    val path = remember { Path() }

    // Recompute the visible span unless a drag has frozen it.
    if (!frozen) {
        CurveEditorMath.sample(handles, samples, sampleRange)
        CurveEditorMath.visibleYRange(handles, sampleRange[0], sampleRange[1], yRange)
    }

    val gridColor = colors.outlineVariant
    val axisColor = colors.outline
    val curveColor = colors.primary
    val handleColor = colors.secondary
    val surfaceColor = colors.surfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .testTag("salty_curve_editor")
            .semantics { contentDescription = "Easing curve editor" }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!isEnabled) return@awaitEachGesture
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    // Freeze the visible span at the moment of touch.
                    val hs0 = currentHandles
                    CurveEditorMath.sample(hs0, samples, sampleRange)
                    CurveEditorMath.visibleYRange(hs0, sampleRange[0], sampleRange[1], yRange)
                    val yMin = yRange[0]
                    val yMax = yRange[1]
                    val p1 = Offset(CurveEditorMath.xToPx(hs0.x1, w), CurveEditorMath.yToPx(hs0.y1, yMin, yMax, h))
                    val p2 = Offset(CurveEditorMath.xToPx(hs0.x2, w), CurveEditorMath.yToPx(hs0.y2, yMin, yMax, h))
                    val reach = 28.dp.toPx()
                    val d1 = hypot(down.position.x - p1.x, down.position.y - p1.y)
                    val d2 = hypot(down.position.x - p2.x, down.position.y - p2.y)
                    val which = when {
                        d1 <= reach && d1 <= d2 -> 1
                        d2 <= reach -> 2
                        else -> 0
                    }
                    if (which == 0) return@awaitEachGesture
                    frozen = true
                    var snapped = false
                    val threshold = 0.03f
                    drag(down.id) { change ->
                        change.consume()
                        var nx = CurveEditorMath.clampHandleX(CurveEditorMath.pxToX(change.position.x, w))
                        var ny = CurveEditorMath.clampHandleY(CurveEditorMath.pxToY(change.position.y, yMin, yMax, h))
                        val sx = CurveEditorMath.snap(nx, step, threshold)
                        val sy = CurveEditorMath.snap(ny, step, threshold)
                        val nowSnapped = (sx != nx || sy != ny)
                        nx = sx
                        ny = sy
                        if (nowSnapped && !snapped && hapticsMode != ScrollHapticsMode.OFF) {
                            SaltyHapticTable.fire(SaltyHapticEvent.HANDLE_SNAP, view)
                        }
                        snapped = nowSnapped
                        val cur = currentHandles
                        onChange(
                            if (which == 1) SaltyBezierHandles(nx, ny, cur.x2, cur.y2)
                            else SaltyBezierHandles(cur.x1, cur.y1, nx, ny),
                        )
                    }
                    frozen = false
                    onCommit()
                }
            },
    ) {
        drawRect(surfaceColor.copy(alpha = 0.35f))
        val w = size.width
        val h = size.height
        val yMin = yRange[0]
        val yMax = yRange[1]
        fun y(v: Float) = CurveEditorMath.yToPx(v, yMin, yMax, h)
        // unit square: the 0 and 1 lines
        drawLine(axisColor, Offset(0f, y(0f)), Offset(w, y(0f)), 1.dp.toPx())
        drawLine(axisColor, Offset(0f, y(1f)), Offset(w, y(1f)), 1.dp.toPx())
        drawLine(gridColor, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), 1.dp.toPx())
        drawLine(gridColor, Offset(0f, y(0.5f)), Offset(w, y(0.5f)), 1.dp.toPx())
        drawCurve(handles, samples, sampleRange, path, w, ::y, curveColor)
        drawHandles(handles, w, ::y, handleColor, curveColor)
    }
}

private fun DrawScope.drawCurve(
    hs: SaltyBezierHandles,
    samples: FloatArray,
    range: FloatArray,
    path: Path,
    w: Float,
    y: (Float) -> Float,
    color: Color,
) {
    CurveEditorMath.sample(hs, samples, range)
    path.reset()
    val n = samples.size
    for (i in 0 until n) {
        val px = w * i / (n - 1)
        val py = y(samples[i])
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, color, style = Stroke(width = 2.5.dp.toPx()))
}

private fun DrawScope.drawHandles(
    hs: SaltyBezierHandles,
    w: Float,
    y: (Float) -> Float,
    lineColor: Color,
    knobColor: Color,
) {
    val a = Offset(0f, y(0f))
    val b = Offset(w, y(1f))
    val p1 = Offset(hs.x1 * w, y(hs.y1))
    val p2 = Offset(hs.x2 * w, y(hs.y2))
    drawLine(lineColor, a, p1, 1.5.dp.toPx())
    drawLine(lineColor, b, p2, 1.5.dp.toPx())
    drawCircle(knobColor, 9.dp.toPx(), p1)
    drawCircle(knobColor, 9.dp.toPx(), p2)
    drawCircle(Color.White, 3.dp.toPx(), p1)
    drawCircle(Color.White, 3.dp.toPx(), p2)
}
