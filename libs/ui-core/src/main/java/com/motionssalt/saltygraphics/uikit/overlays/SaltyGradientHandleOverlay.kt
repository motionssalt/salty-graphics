package com.motionssalt.saltygraphics.uikit.overlays

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.controls.LocalScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticEvent
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlin.math.hypot

/**
 * Viewport-space geometry and colours for [SaltyGradientHandleOverlay] (DS row 35).
 */
data class SaltyGradientHandleState(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val isRadial: Boolean,
    val startColorArgb: Long,
    val endColorArgb: Long,
    val isLocked: Boolean = false,
)

/**
 * Domain-free on-canvas linear/radial gradient handle overlay (DS row 35).
 * Dragging either handle reports preview positions and commits once on release.
 */
@Composable
fun SaltyGradientHandleOverlay(
    state: SaltyGradientHandleState,
    onPreview: (startX: Float, startY: Float, endX: Float, endY: Float) -> Unit,
    onCommit: (startX: Float, startY: Float, endX: Float, endY: Float) -> Unit,
    onCancel: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = SaltyTokens.colors
    val sizes = SaltyTokens.sizes
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current
    val latestState by rememberUpdatedState(state)
    val latestPreview by rememberUpdatedState(onPreview)
    val latestCommit by rememberUpdatedState(onCommit)
    val latestCancel by rememberUpdatedState(onCancel)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("salty_gradient_overlay")
                .pointerInput(Unit) {
                    val hitRadius = sizes.touchTargetRadius.toPx() * 1.3f
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val initial = latestState
                        if (initial.isLocked) return@awaitEachGesture
                        val startPos = Offset(initial.startX, initial.startY)
                        val endPos = Offset(initial.endX, initial.endY)
                        val dStart = (down.position - startPos).getDistance()
                        val dEnd = (down.position - endPos).getDistance()
                        val handle = when {
                            dStart <= hitRadius && dStart <= dEnd -> 1
                            dEnd <= hitRadius -> 2
                            else -> 0
                        }
                        if (handle == 0) return@awaitEachGesture
                        down.consume()
                        if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.KEY_TOGGLE, view)

                        var sx = initial.startX
                        var sy = initial.startY
                        var ex = initial.endX
                        var ey = initial.endY
                        var moved = false
                        var cancelled = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            val delta = change.position - change.previousPosition
                            if (delta != Offset.Zero) {
                                moved = true
                                if (handle == 1) {
                                    sx += delta.x
                                    sy += delta.y
                                } else {
                                    ex += delta.x
                                    ey += delta.y
                                }
                                change.consume()
                                latestPreview(sx, sy, ex, ey)
                            }
                        }

                        if (cancelled) {
                            latestCancel()
                        } else if (moved) {
                            if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.SNAP, view)
                            latestCommit(sx, sy, ex, ey)
                        }
                    }
                },
        ) {
            val start = Offset(state.startX, state.startY)
            val end = Offset(state.endX, state.endY)
            val outerStroke = sizes.selectionStrokeOuter.toPx()
            val innerStroke = sizes.selectionStrokeInner.toPx()
            val dashPx = sizes.shapeHandleOuterRadius.toPx()

            drawLine(
                color = colors.selectionOutlineContrast,
                start = start,
                end = end,
                strokeWidth = outerStroke,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx)),
            )
            drawLine(
                color = colors.selectionOutline,
                start = start,
                end = end,
                strokeWidth = innerStroke,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx)),
            )

            if (state.isRadial) {
                val radius = hypot(end.x - start.x, end.y - start.y).coerceAtLeast(1f)
                drawCircle(
                    color = colors.selectionOutline.copy(alpha = 0.45f),
                    radius = radius,
                    center = start,
                    style = Stroke(width = innerStroke),
                )
            }

            val outerR = sizes.selectionCornerHandle.toPx()
            val innerR = sizes.shapeHandleInnerRadius.toPx()
            drawCircle(colors.selectionOutlineContrast, outerR, start)
            drawCircle(Color(state.startColorArgb.toInt()), innerR, start)
            drawCircle(colors.selectionOutlineContrast, outerR, end)
            drawCircle(Color(state.endColorArgb.toInt()), innerR, end)
        }
    }
}
