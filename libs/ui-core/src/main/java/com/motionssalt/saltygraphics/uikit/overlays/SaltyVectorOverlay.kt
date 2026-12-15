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
import androidx.compose.ui.graphics.Path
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

enum class SaltyVectorMode(val label: String) {
    SELECT("Edit"),
    ADD("Pen +"),
    REMOVE("Delete"),
    SMOOTH("Smooth"),
}

/**
 * Viewport-space vector anchor and cubic Bezier handle coordinates for [SaltyVectorOverlay].
 */
data class SaltyVectorOverlayPoint(
    val x: Float,
    val y: Float,
    val inX: Float = x,
    val inY: Float = y,
    val outX: Float = x,
    val outY: Float = y,
    val hasIn: Boolean = false,
    val hasOut: Boolean = false,
)

/**
 * Domain-free on-canvas vector path & pen-tool overlay (DS row 35).
 */
@Composable
fun SaltyVectorOverlay(
    points: List<SaltyVectorOverlayPoint>,
    isClosed: Boolean,
    selectedIndex: Int?,
    mode: SaltyVectorMode,
    isLocked: Boolean = false,
    onSelectPoint: (Int?) -> Unit,
    onMovePointPreview: (index: Int, x: Float, y: Float) -> Unit,
    onMoveHandlePreview: (index: Int, isOutHandle: Boolean, hx: Float, hy: Float) -> Unit,
    onAddPointOnSegment: (segmentIndex: Int, t: Float, x: Float, y: Float) -> Unit,
    onAppendPoint: (x: Float, y: Float) -> Unit,
    onRemovePoint: (index: Int) -> Unit,
    onToggleSmooth: (index: Int) -> Unit,
    onCommit: (actionLabel: String) -> Unit,
    onCancel: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = SaltyTokens.colors
    val sizes = SaltyTokens.sizes
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current
    val latestPoints by rememberUpdatedState(points)
    val latestClosed by rememberUpdatedState(isClosed)
    val latestSelected by rememberUpdatedState(selectedIndex)
    val latestMode by rememberUpdatedState(mode)
    val latestLocked by rememberUpdatedState(isLocked)
    val latestSelect by rememberUpdatedState(onSelectPoint)
    val latestMovePt by rememberUpdatedState(onMovePointPreview)
    val latestMoveHandle by rememberUpdatedState(onMoveHandlePreview)
    val latestAddOnSeg by rememberUpdatedState(onAddPointOnSegment)
    val latestAppend by rememberUpdatedState(onAppendPoint)
    val latestRemove by rememberUpdatedState(onRemovePoint)
    val latestSmooth by rememberUpdatedState(onToggleSmooth)
    val latestCommit by rememberUpdatedState(onCommit)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("salty_vector_overlay")
                .pointerInput(Unit) {
                    val hitRadius = sizes.touchTargetRadius.toPx() * 1.25f
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (latestLocked) return@awaitEachGesture
                        val pts = latestPoints
                        val activeMode = latestMode
                        val sel = latestSelected

                        // 1. Check handles of currently selected point first in SELECT mode
                        var hitPoint = -1
                        var hitHandle = 0 // -1 in, +1 out, 0 anchor
                        var bestDist = hitRadius

                        if (activeMode == SaltyVectorMode.SELECT && sel != null && sel in pts.indices) {
                            val sp = pts[sel]
                            if (sp.hasIn) {
                                val d = (Offset(sp.inX, sp.inY) - down.position).getDistance()
                                if (d < bestDist) {
                                    bestDist = d
                                    hitPoint = sel
                                    hitHandle = -1
                                }
                            }
                            if (sp.hasOut) {
                                val d = (Offset(sp.outX, sp.outY) - down.position).getDistance()
                                if (d < bestDist) {
                                    bestDist = d
                                    hitPoint = sel
                                    hitHandle = 1
                                }
                            }
                        }

                        // 2. Check anchors
                        if (hitPoint < 0) {
                            bestDist = hitRadius
                            for (i in pts.indices) {
                                val d = (Offset(pts[i].x, pts[i].y) - down.position).getDistance()
                                if (d < bestDist) {
                                    bestDist = d
                                    hitPoint = i
                                    hitHandle = 0
                                }
                            }
                        }

                        if (hitPoint >= 0) {
                            down.consume()
                            when (activeMode) {
                                SaltyVectorMode.REMOVE -> {
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!ch.pressed) { ch.consume(); break }
                                    }
                                    if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.SNAP, view)
                                    latestRemove(hitPoint)
                                    return@awaitEachGesture
                                }
                                SaltyVectorMode.SMOOTH -> {
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!ch.pressed) { ch.consume(); break }
                                    }
                                    if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.SNAP, view)
                                    latestToggleSmoothAndSelect(hitPoint, latestSelect, latestSmooth)
                                    return@awaitEachGesture
                                }
                                SaltyVectorMode.SELECT, SaltyVectorMode.ADD -> {
                                    latestSelect(hitPoint)
                                    if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.KEY_TOGGLE, view)
                                    var curX = when (hitHandle) {
                                        -1 -> pts[hitPoint].inX
                                        1 -> pts[hitPoint].outX
                                        else -> pts[hitPoint].x
                                    }
                                    var curY = when (hitHandle) {
                                        -1 -> pts[hitPoint].inY
                                        1 -> pts[hitPoint].outY
                                        else -> pts[hitPoint].y
                                    }
                                    var moved = false
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!ch.pressed) { ch.consume(); break }
                                        val d = ch.position - ch.previousPosition
                                        if (d != Offset.Zero) {
                                            moved = true
                                            curX += d.x
                                            curY += d.y
                                            ch.consume()
                                            if (hitHandle == 0) {
                                                latestMovePt(hitPoint, curX, curY)
                                            } else {
                                                latestMoveHandle(hitPoint, hitHandle == 1, curX, curY)
                                            }
                                        }
                                    }
                                    if (moved) {
                                        if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.SNAP, view)
                                        latestCommit(if (hitHandle == 0) "Move point" else "Adjust handle")
                                    }
                                    return@awaitEachGesture
                                }
                            }
                        }

                        // 3. No anchor/handle hit: in ADD mode check segment hit or append new point
                        if (activeMode == SaltyVectorMode.ADD) {
                            down.consume()
                            val segMatch = findNearestSegment(pts, latestClosed, down.position, hitRadius)
                            while (true) {
                                val ev = awaitPointerEvent()
                                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                                if (!ch.pressed) { ch.consume(); break }
                            }
                            if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.SNAP, view)
                            if (segMatch != null) {
                                latestAddOnSeg(segMatch.first, segMatch.second, down.position.x, down.position.y)
                            } else {
                                latestAppend(down.position.x, down.position.y)
                            }
                        }
                    }
                },
        ) {
            if (points.isNotEmpty()) {
                val path = Path().apply {
                    moveTo(points[0].x, points[0].y)
                    val segCount = if (isClosed) points.size else points.size - 1
                    for (i in 0 until segCount) {
                        val a = points[i]
                        val b = points[(i + 1) % points.size]
                        if (a.hasOut || b.hasIn) {
                            val c1x = if (a.hasOut) a.outX else a.x
                            val c1y = if (a.hasOut) a.outY else a.y
                            val c2x = if (b.hasIn) b.inX else b.x
                            val c2y = if (b.hasIn) b.inY else b.y
                            cubicTo(c1x, c1y, c2x, c2y, b.x, b.y)
                        } else {
                            lineTo(b.x, b.y)
                        }
                    }
                    if (isClosed) close()
                }
                drawPath(path, colors.selectionOutlineContrast, style = Stroke(width = sizes.selectionStrokeOuter.toPx()))
                drawPath(path, colors.selectionOutline, style = Stroke(width = sizes.selectionStrokeInner.toPx()))
            }

            if (selectedIndex != null && selectedIndex in points.indices) {
                val sp = points[selectedIndex]
                val handleR = sizes.shapeHandleInnerRadius.toPx()
                val handleOuter = sizes.shapeHandleOuterRadius.toPx()
                val anchor = Offset(sp.x, sp.y)
                if (sp.hasIn) {
                    val hIn = Offset(sp.inX, sp.inY)
                    drawLine(colors.selectionOutline, anchor, hIn, strokeWidth = sizes.selectionStrokeInner.toPx())
                    drawCircle(colors.selectionOutlineContrast, handleOuter, hIn)
                    drawCircle(colors.secondary, handleR, hIn)
                }
                if (sp.hasOut) {
                    val hOut = Offset(sp.outX, sp.outY)
                    drawLine(colors.selectionOutline, anchor, hOut, strokeWidth = sizes.selectionStrokeInner.toPx())
                    drawCircle(colors.selectionOutlineContrast, handleOuter, hOut)
                    drawCircle(colors.secondary, handleR, hOut)
                }
            }

            val ptOuter = sizes.shapeHandleOuterRadius.toPx()
            val ptInner = sizes.shapeHandleInnerRadius.toPx()
            for (i in points.indices) {
                val p = Offset(points[i].x, points[i].y)
                val fill = when {
                    i == selectedIndex -> colors.primary
                    i == 0 -> colors.secondary
                    else -> colors.selectionHandle
                }
                drawCircle(colors.selectionOutlineContrast, ptOuter, p)
                drawCircle(fill, ptInner, p)
            }
        }
    }
}

private fun latestToggleSmoothAndSelect(
    index: Int,
    onSelect: (Int?) -> Unit,
    onToggleSmooth: (Int) -> Unit,
) {
    onSelect(index)
    onToggleSmooth(index)
}

private fun findNearestSegment(
    points: List<SaltyVectorOverlayPoint>,
    isClosed: Boolean,
    target: Offset,
    maxDist: Float,
): Pair<Int, Float>? {
    if (points.size < 2) return null
    val segCount = if (isClosed) points.size else points.size - 1
    var bestSeg = -1
    var bestT = 0.5f
    var bestDist = maxDist
    for (i in 0 until segCount) {
        val a = points[i]
        val b = points[(i + 1) % points.size]
        for (step in 1..15) {
            val t = step / 16f
            val u = 1f - t
            val c1x = if (a.hasOut) a.outX else a.x
            val c1y = if (a.hasOut) a.outY else a.y
            val c2x = if (b.hasIn) b.inX else b.x
            val c2y = if (b.hasIn) b.inY else b.y
            val px = u * u * u * a.x + 3 * u * u * t * c1x + 3 * u * t * t * c2x + t * t * t * b.x
            val py = u * u * u * a.y + 3 * u * u * t * c1y + 3 * u * t * t * c2y + t * t * t * b.y
            val d = hypot(px - target.x, py - target.y)
            if (d < bestDist) {
                bestDist = d
                bestSeg = i
                bestT = t
            }
        }
    }
    return if (bestSeg >= 0) bestSeg to bestT else null
}
