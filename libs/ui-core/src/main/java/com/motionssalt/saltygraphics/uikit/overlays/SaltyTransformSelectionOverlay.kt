package com.motionssalt.saltygraphics.uikit.overlays

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.controls.LocalScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticEvent
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Screen-space geometry of an active layer bounding box for [SaltyTransformSelectionOverlay].
 * [pivotLocalX] and [pivotLocalY] are offsets from the box center in unrotated viewport pixels.
 */
data class SaltySelectionBox(
    val centerX: Float,
    val centerY: Float,
    val halfWidth: Float,
    val halfHeight: Float,
    val rotationDeg: Float,
    val pivotLocalX: Float = 0f,
    val pivotLocalY: Float = 0f,
    val isLocked: Boolean = false,
)

enum class TransformOverlayHandle {
    NONE,
    BODY,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    EDGE_TOP,
    EDGE_BOTTOM,
    EDGE_LEFT,
    EDGE_RIGHT,
    ROTATE_STEM,
    PIVOT,
}

/**
 * Domain-free selection bounding box overlay with move, corner/edge scale around pivot/center,
 * top rotation stem with 45-degree angle snap + live angle pill, and movable pivot handle.
 */
@Composable
fun SaltyTransformSelectionOverlay(
    box: SaltySelectionBox,
    onTranslate: (dxPx: Float, dyPx: Float) -> Unit,
    onScale: (scaleXFactor: Float, scaleYFactor: Float) -> Unit,
    onRotate: (newAngleDeg: Float) -> Unit,
    onMovePivot: (dxLocalPx: Float, dyLocalPx: Float) -> Unit,
    onCommit: (actionLabel: String) -> Unit,
    modifier: Modifier = Modifier,
    pivotEditMode: Boolean = false,
    snapAngle45: Boolean = true,
    onCancel: () -> Unit = {},
) {
    val colors = SaltyTokens.colors
    val sizes = SaltyTokens.sizes
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current

    val latestBox by rememberUpdatedState(box)
    val latestPivotMode by rememberUpdatedState(pivotEditMode)
    val latestSnap by rememberUpdatedState(snapAngle45)
    val latestTranslate by rememberUpdatedState(onTranslate)
    val latestScale by rememberUpdatedState(onScale)
    val latestRotate by rememberUpdatedState(onRotate)
    val latestMovePivot by rememberUpdatedState(onMovePivot)
    val latestCommit by rememberUpdatedState(onCommit)
    val latestCancel by rememberUpdatedState(onCancel)

    var activeHandle by remember { mutableStateOf(TransformOverlayHandle.NONE) }
    var activeAnglePill by remember { mutableStateOf<Pair<String, Offset>?>(null) }
    var lastSnappedDeg by remember { mutableStateOf<Int?>(null) }

    fun rotateLocalToScreen(localX: Float, localY: Float, b: SaltySelectionBox): Offset {
        val rad = b.rotationDeg * (PI / 180.0)
        val c = cos(rad).toFloat()
        val s = sin(rad).toFloat()
        return Offset(
            b.centerX + localX * c - localY * s,
            b.centerY + localX * s + localY * c,
        )
    }

    fun screenToLocal(screen: Offset, b: SaltySelectionBox): Offset {
        val dx = screen.x - b.centerX
        val dy = screen.y - b.centerY
        val rad = -b.rotationDeg * (PI / 180.0)
        val c = cos(rad).toFloat()
        val s = sin(rad).toFloat()
        return Offset(dx * c - dy * s, dx * s + dy * c)
    }

    Box(modifier = modifier.fillMaxSize().testTag("salty_transform_selection_overlay")) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("salty_transform_selection_canvas")
                .pointerInput(box.isLocked) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startBox = latestBox
                        if (startBox.isLocked) return@awaitEachGesture

                        val hitRadius = maxOf(sizes.touchTargetRadius.toPx(), 24.dp.toPx())
                        val stemLen = sizes.rotateStemLength.toPx()

                        val pivotPt = rotateLocalToScreen(startBox.pivotLocalX, startBox.pivotLocalY, startBox)
                        val stemKnob = rotateLocalToScreen(0f, -startBox.halfHeight - stemLen, startBox)
                        val tl = rotateLocalToScreen(-startBox.halfWidth, -startBox.halfHeight, startBox)
                        val tr = rotateLocalToScreen(startBox.halfWidth, -startBox.halfHeight, startBox)
                        val bl = rotateLocalToScreen(-startBox.halfWidth, startBox.halfHeight, startBox)
                        val br = rotateLocalToScreen(startBox.halfWidth, startBox.halfHeight, startBox)
                        val eTop = rotateLocalToScreen(0f, -startBox.halfHeight, startBox)
                        val eBot = rotateLocalToScreen(0f, startBox.halfHeight, startBox)
                        val eLeft = rotateLocalToScreen(-startBox.halfWidth, 0f, startBox)
                        val eRight = rotateLocalToScreen(startBox.halfWidth, 0f, startBox)

                        val candidates = buildList {
                            if (latestPivotMode) {
                                add(TransformOverlayHandle.PIVOT to (down.position - pivotPt).getDistance())
                            }
                            add(TransformOverlayHandle.ROTATE_STEM to (down.position - stemKnob).getDistance())
                            add(TransformOverlayHandle.TOP_LEFT to (down.position - tl).getDistance())
                            add(TransformOverlayHandle.TOP_RIGHT to (down.position - tr).getDistance())
                            add(TransformOverlayHandle.BOTTOM_LEFT to (down.position - bl).getDistance())
                            add(TransformOverlayHandle.BOTTOM_RIGHT to (down.position - br).getDistance())
                            add(TransformOverlayHandle.EDGE_TOP to (down.position - eTop).getDistance())
                            add(TransformOverlayHandle.EDGE_BOTTOM to (down.position - eBot).getDistance())
                            add(TransformOverlayHandle.EDGE_LEFT to (down.position - eLeft).getDistance())
                            add(TransformOverlayHandle.EDGE_RIGHT to (down.position - eRight).getDistance())
                        }
                        val localDown = screenToLocal(down.position, startBox)
                        val chosen = candidates
                            .filter { it.second <= hitRadius }
                            .minByOrNull { it.second }?.first
                            ?: if (
                                abs(localDown.x) <= startBox.halfWidth &&
                                abs(localDown.y) <= startBox.halfHeight
                            ) {
                                TransformOverlayHandle.BODY
                            } else {
                                TransformOverlayHandle.NONE
                            }

                        if (chosen == TransformOverlayHandle.NONE) return@awaitEachGesture
                        down.consume()
                        activeHandle = chosen
                        lastSnappedDeg = null
                        var prevPos = down.position
                        var moved = false
                        var cancelled = false
                        val rotatePivotScreen = rotateLocalToScreen(startBox.pivotLocalX, startBox.pivotLocalY, startBox)

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.filter { it.pressed }
                                if (pressed.isEmpty()) {
                                    cancelled = event.changes.any { it.isConsumed }
                                    break
                                }
                                if (pressed.size > 1) {
                                    cancelled = true
                                    break
                                }
                                val change = pressed.first()
                                val delta = change.position - prevPos
                                if (delta != Offset.Zero) {
                                    moved = true
                                    val curBox = latestBox
                                    when (chosen) {
                                        TransformOverlayHandle.BODY -> latestTranslate(delta.x, delta.y)
                                        TransformOverlayHandle.PIVOT -> {
                                            val rad = -curBox.rotationDeg * (PI / 180.0)
                                            val c = cos(rad).toFloat()
                                            val s = sin(rad).toFloat()
                                            latestMovePivot(delta.x * c - delta.y * s, delta.x * s + delta.y * c)
                                        }
                                        TransformOverlayHandle.ROTATE_STEM -> {
                                            val angle = Math.toDegrees(
                                                atan2(
                                                    (change.position.y - rotatePivotScreen.y).toDouble(),
                                                    (change.position.x - rotatePivotScreen.x).toDouble(),
                                                )
                                            ).toFloat()
                                            val normalized = ((angle + 90f) % 360f + 360f) % 360f
                                            val snappedMultiple = (normalized / 45f).roundToInt() * 45
                                            val finalAngle = if (latestSnap && abs(normalized - snappedMultiple) < 3.5f) {
                                                val sDeg = snappedMultiple % 360
                                                if (lastSnappedDeg != sDeg && hapticsMode != ScrollHapticsMode.OFF) {
                                                    SaltyHapticTable.fire(SaltyHapticEvent.HANDLE_SNAP, view)
                                                }
                                                lastSnappedDeg = sDeg
                                                sDeg.toFloat()
                                            } else {
                                                lastSnappedDeg = null
                                                normalized
                                            }
                                            latestRotate(finalAngle)
                                            activeAnglePill = "${finalAngle.roundToInt()}°" to (change.position - Offset(0f, sizes.anglePillOffset.toPx()))
                                        }
                                        TransformOverlayHandle.TOP_LEFT,
                                        TransformOverlayHandle.TOP_RIGHT,
                                        TransformOverlayHandle.BOTTOM_LEFT,
                                        TransformOverlayHandle.BOTTOM_RIGHT -> {
                                            val rad = -curBox.rotationDeg * (PI / 180.0)
                                            val c = cos(rad).toFloat()
                                            val s = sin(rad).toFloat()
                                            val lx = delta.x * c - delta.y * s
                                            val ly = delta.x * s + delta.y * c
                                            val sxSign = if (chosen == TransformOverlayHandle.TOP_LEFT || chosen == TransformOverlayHandle.BOTTOM_LEFT) -1f else 1f
                                            val sySign = if (chosen == TransformOverlayHandle.TOP_LEFT || chosen == TransformOverlayHandle.TOP_RIGHT) -1f else 1f
                                            val denom = hypot(curBox.halfWidth.coerceAtLeast(16f), curBox.halfHeight.coerceAtLeast(16f))
                                            val avgDelta = (lx * sxSign + ly * sySign) * 0.7071f
                                            val factor = (1f + avgDelta / denom).coerceIn(0.25f, 4f)
                                            latestScale(factor, factor)
                                        }
                                        TransformOverlayHandle.EDGE_LEFT, TransformOverlayHandle.EDGE_RIGHT -> {
                                            val rad = -curBox.rotationDeg * (PI / 180.0)
                                            val c = cos(rad).toFloat()
                                            val s = sin(rad).toFloat()
                                            val lx = delta.x * c - delta.y * s
                                            val sign = if (chosen == TransformOverlayHandle.EDGE_LEFT) -1f else 1f
                                            val factor = (1f + (lx * sign) / curBox.halfWidth.coerceAtLeast(16f)).coerceIn(0.25f, 4f)
                                            latestScale(factor, 1f)
                                        }
                                        TransformOverlayHandle.EDGE_TOP, TransformOverlayHandle.EDGE_BOTTOM -> {
                                            val rad = -curBox.rotationDeg * (PI / 180.0)
                                            val c = cos(rad).toFloat()
                                            val s = sin(rad).toFloat()
                                            val ly = delta.x * s + delta.y * c
                                            val sign = if (chosen == TransformOverlayHandle.EDGE_TOP) -1f else 1f
                                            val factor = (1f + (ly * sign) / curBox.halfHeight.coerceAtLeast(16f)).coerceIn(0.25f, 4f)
                                            latestScale(1f, factor)
                                        }
                                        TransformOverlayHandle.NONE -> {}
                                    }
                                    prevPos = change.position
                                }
                                change.consume()
                            }
                        } finally {
                            activeHandle = TransformOverlayHandle.NONE
                            activeAnglePill = null
                            lastSnappedDeg = null
                            if (cancelled) {
                                latestCancel()
                            } else if (moved) {
                                val label = when (chosen) {
                                    TransformOverlayHandle.BODY -> "Move layer"
                                    TransformOverlayHandle.ROTATE_STEM -> "Rotate layer"
                                    TransformOverlayHandle.PIVOT -> "Move pivot"
                                    TransformOverlayHandle.NONE -> null
                                    else -> "Scale layer"
                                }
                                if (label != null) latestCommit(label)
                            }
                        }
                    }
                },
        ) {
            val tl = rotateLocalToScreen(-box.halfWidth, -box.halfHeight, box)
            val tr = rotateLocalToScreen(box.halfWidth, -box.halfHeight, box)
            val br = rotateLocalToScreen(box.halfWidth, box.halfHeight, box)
            val bl = rotateLocalToScreen(-box.halfWidth, box.halfHeight, box)
            val eTop = rotateLocalToScreen(0f, -box.halfHeight, box)
            val eBot = rotateLocalToScreen(0f, box.halfHeight, box)
            val eLeft = rotateLocalToScreen(-box.halfWidth, 0f, box)
            val eRight = rotateLocalToScreen(box.halfWidth, 0f, box)
            val stemKnob = rotateLocalToScreen(0f, -box.halfHeight - sizes.rotateStemLength.toPx(), box)
            val pivotPt = rotateLocalToScreen(box.pivotLocalX, box.pivotLocalY, box)

            val boxPath = Path().apply {
                moveTo(tl.x, tl.y)
                lineTo(tr.x, tr.y)
                lineTo(br.x, br.y)
                lineTo(bl.x, bl.y)
                close()
            }
            val outerStroke = sizes.selectionStrokeOuter.toPx()
            val innerStroke = sizes.selectionStrokeInner.toPx()
            val outlineColor = if (box.isLocked) colors.outline else colors.selectionOutline

            drawPath(boxPath, colors.selectionOutlineContrast, style = Stroke(outerStroke))
            drawPath(boxPath, outlineColor, style = Stroke(innerStroke))

            if (!box.isLocked) {
                // Rotate stem & knob
                drawLine(colors.selectionOutlineContrast, eTop, stemKnob, strokeWidth = outerStroke)
                drawLine(outlineColor, eTop, stemKnob, strokeWidth = innerStroke)
                drawCircle(colors.selectionOutlineContrast, radius = sizes.rotateKnobOuterRadius.toPx(), center = stemKnob)
                drawCircle(colors.selectionHandle, radius = sizes.rotateKnobInnerRadius.toPx(), center = stemKnob)

                // Corner square handles
                val cSide = sizes.selectionCornerHandle.toPx()
                val cHalf = cSide * 0.5f
                listOf(tl, tr, bl, br).forEach { pt ->
                    drawRect(colors.selectionOutlineContrast, pt - Offset(cHalf, cHalf), Size(cSide, cSide))
                    drawRect(
                        colors.selectionHandle,
                        pt - Offset(cHalf - innerStroke, cHalf - innerStroke),
                        Size(cSide - innerStroke * 2f, cSide - innerStroke * 2f),
                    )
                }

                // Edge midpoint handles
                val eRadius = sizes.selectionEdgeHandle.toPx() * 0.5f
                listOf(eTop, eBot, eLeft, eRight).forEach { pt ->
                    drawCircle(colors.selectionOutlineContrast, radius = eRadius + innerStroke, center = pt)
                    drawCircle(colors.selectionHandle, radius = eRadius, center = pt)
                }

                // Pivot crosshair handle
                val pRadius = sizes.shapeHandleOuterRadius.toPx()
                val pCross = pRadius * 1.4f
                val pColor = if (pivotEditMode) colors.selectionStarHandle else colors.selectionTextFrame
                drawCircle(colors.selectionOutlineContrast, radius = pRadius + innerStroke, center = pivotPt, style = Stroke(innerStroke))
                drawCircle(pColor, radius = pRadius, center = pivotPt, style = Stroke(innerStroke * 1.5f))
                drawLine(pColor, pivotPt - Offset(pCross, 0f), pivotPt + Offset(pCross, 0f), strokeWidth = innerStroke * 1.5f)
                drawLine(pColor, pivotPt - Offset(0f, pCross), pivotPt + Offset(0f, pCross), strokeWidth = innerStroke * 1.5f)
            }
        }

        val pill = activeAnglePill
        if (pill != null) {
            SaltyAngleReadoutPill(label = pill.first, screenPosition = pill.second)
        }
    }
}
