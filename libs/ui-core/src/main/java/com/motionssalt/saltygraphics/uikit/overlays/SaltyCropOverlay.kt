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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.controls.LocalScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticEvent
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlin.math.abs

/**
 * Viewport-space crop rectangle for [SaltyCropOverlay] (DS row 36).
 */
data class SaltyCropRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
)

private enum class CropHandle {
    NONE,
    BODY,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    LEFT,
    RIGHT,
    TOP,
    BOTTOM,
}

/**
 * Domain-free on-canvas crop box overlay (DS row 36) with rule-of-thirds guides, corner/edge handles,
 * and clamping inside [boundsRect].
 */
@Composable
fun SaltyCropOverlay(
    cropRect: SaltyCropRect,
    boundsRect: Rect,
    isLocked: Boolean = false,
    onCropPreview: (SaltyCropRect) -> Unit,
    onCropCommit: (SaltyCropRect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SaltyTokens.colors
    val sizes = SaltyTokens.sizes
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current
    val latestCrop by rememberUpdatedState(cropRect)
    val latestBounds by rememberUpdatedState(boundsRect)
    val latestLocked by rememberUpdatedState(isLocked)
    val latestPreview by rememberUpdatedState(onCropPreview)
    val latestCommit by rememberUpdatedState(onCropCommit)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("salty_crop_overlay")
                .pointerInput(Unit) {
                    val hitRadius = sizes.touchTargetRadius.toPx()
                    val minSizePx = sizes.touchTargetRadius.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (latestLocked) return@awaitEachGesture
                        val rect = latestCrop
                        val bounds = latestBounds
                        val handle = hitCropHandle(down.position, rect, hitRadius)
                        if (handle == CropHandle.NONE) return@awaitEachGesture
                        down.consume()
                        if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.KEY_TOGGLE, view)

                        var current = rect
                        var moved = false
                        while (true) {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                            if (!ch.pressed) { ch.consume(); break }
                            val d = ch.position - ch.previousPosition
                            if (d != Offset.Zero) {
                                moved = true
                                current = applyCropDelta(current, bounds, handle, d.x, d.y, minSizePx)
                                ch.consume()
                                latestPreview(current)
                            }
                        }
                        if (moved) {
                            if (hapticsMode != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.SNAP, view)
                            latestCommit(current)
                        }
                    }
                },
        ) {
            val l = cropRect.left
            val t = cropRect.top
            val r = cropRect.right
            val b = cropRect.bottom
            val w = (r - l).coerceAtLeast(1f)
            val h = (b - t).coerceAtLeast(1f)

            // Dim outside crop rectangle within boundsRect
            val dim = colors.selectionOutlineContrast.copy(alpha = 0.55f)
            if (t > boundsRect.top) {
                drawRect(dim, Offset(boundsRect.left, boundsRect.top), Size(boundsRect.width, t - boundsRect.top))
            }
            if (b < boundsRect.bottom) {
                drawRect(dim, Offset(boundsRect.left, b), Size(boundsRect.width, boundsRect.bottom - b))
            }
            if (l > boundsRect.left) {
                drawRect(dim, Offset(boundsRect.left, t), Size(l - boundsRect.left, h))
            }
            if (r < boundsRect.right) {
                drawRect(dim, Offset(r, t), Size(boundsRect.right - r, h))
            }

            // Frame and rule-of-thirds lines
            val innerStroke = sizes.selectionStrokeInner.toPx()
            val outerStroke = sizes.selectionStrokeOuter.toPx()
            drawRect(colors.selectionOutlineContrast, Offset(l, t), Size(w, h), style = Stroke(width = outerStroke))
            drawRect(colors.selectionOutline, Offset(l, t), Size(w, h), style = Stroke(width = innerStroke))

            val guideColor = colors.selectionOutline.copy(alpha = 0.35f)
            for (k in 1..2) {
                val gx = l + w * (k / 3f)
                val gy = t + h * (k / 3f)
                drawLine(guideColor, Offset(gx, t), Offset(gx, b), strokeWidth = innerStroke)
                drawLine(guideColor, Offset(l, gy), Offset(r, gy), strokeWidth = innerStroke)
            }

            // Corner handles
            val hr = sizes.selectionCornerHandle.toPx()
            val hIn = sizes.shapeHandleInnerRadius.toPx()
            for (pt in listOf(Offset(l, t), Offset(r, t), Offset(l, b), Offset(r, b))) {
                drawCircle(colors.selectionOutlineContrast, hr, pt)
                drawCircle(colors.primary, hIn, pt)
            }
        }
    }
}

private fun hitCropHandle(pos: Offset, r: SaltyCropRect, hitRadius: Float): CropHandle {
    val corners = listOf(
        CropHandle.TOP_LEFT to Offset(r.left, r.top),
        CropHandle.TOP_RIGHT to Offset(r.right, r.top),
        CropHandle.BOTTOM_LEFT to Offset(r.left, r.bottom),
        CropHandle.BOTTOM_RIGHT to Offset(r.right, r.bottom),
    )
    var best = CropHandle.NONE
    var bestDist = hitRadius
    for ((h, pt) in corners) {
        val d = (pos - pt).getDistance()
        if (d < bestDist) {
            bestDist = d
            best = h
        }
    }
    if (best != CropHandle.NONE) return best
    if (pos.y in (r.top - hitRadius)..(r.bottom + hitRadius)) {
        if (abs(pos.x - r.left) < hitRadius) return CropHandle.LEFT
        if (abs(pos.x - r.right) < hitRadius) return CropHandle.RIGHT
    }
    if (pos.x in (r.left - hitRadius)..(r.right + hitRadius)) {
        if (abs(pos.y - r.top) < hitRadius) return CropHandle.TOP
        if (abs(pos.y - r.bottom) < hitRadius) return CropHandle.BOTTOM
    }
    if (pos.x in r.left..r.right && pos.y in r.top..r.bottom) return CropHandle.BODY
    return CropHandle.NONE
}

private fun applyCropDelta(
    cur: SaltyCropRect,
    bounds: Rect,
    handle: CropHandle,
    dx: Float,
    dy: Float,
    minSize: Float,
): SaltyCropRect {
    val minS = minSize.coerceAtMost(minOf(bounds.width, bounds.height))
    return when (handle) {
        CropHandle.BODY -> {
            val w = cur.right - cur.left
            val h = cur.bottom - cur.top
            val nl = (cur.left + dx).coerceIn(bounds.left, (bounds.right - w).coerceAtLeast(bounds.left))
            val nt = (cur.top + dy).coerceIn(bounds.top, (bounds.bottom - h).coerceAtLeast(bounds.top))
            SaltyCropRect(nl, nt, nl + w, nt + h)
        }
        CropHandle.TOP_LEFT -> SaltyCropRect(
            left = (cur.left + dx).coerceIn(bounds.left, cur.right - minS),
            top = (cur.top + dy).coerceIn(bounds.top, cur.bottom - minS),
            right = cur.right,
            bottom = cur.bottom,
        )
        CropHandle.TOP_RIGHT -> SaltyCropRect(
            left = cur.left,
            top = (cur.top + dy).coerceIn(bounds.top, cur.bottom - minS),
            right = (cur.right + dx).coerceIn(cur.left + minS, bounds.right),
            bottom = cur.bottom,
        )
        CropHandle.BOTTOM_LEFT -> SaltyCropRect(
            left = (cur.left + dx).coerceIn(bounds.left, cur.right - minS),
            top = cur.top,
            right = cur.right,
            bottom = (cur.bottom + dy).coerceIn(cur.top + minS, bounds.bottom),
        )
        CropHandle.BOTTOM_RIGHT -> SaltyCropRect(
            left = cur.left,
            top = cur.top,
            right = (cur.right + dx).coerceIn(cur.left + minS, bounds.right),
            bottom = (cur.bottom + dy).coerceIn(cur.top + minS, bounds.bottom),
        )
        CropHandle.LEFT -> SaltyCropRect(
            left = (cur.left + dx).coerceIn(bounds.left, cur.right - minS),
            top = cur.top,
            right = cur.right,
            bottom = cur.bottom,
        )
        CropHandle.RIGHT -> SaltyCropRect(
            left = cur.left,
            top = cur.top,
            right = (cur.right + dx).coerceIn(cur.left + minS, bounds.right),
            bottom = cur.bottom,
        )
        CropHandle.TOP -> SaltyCropRect(
            left = cur.left,
            top = (cur.top + dy).coerceIn(bounds.top, cur.bottom - minS),
            right = cur.right,
            bottom = cur.bottom,
        )
        CropHandle.BOTTOM -> SaltyCropRect(
            left = cur.left,
            top = cur.top,
            right = cur.right,
            bottom = (cur.bottom + dy).coerceIn(cur.top + minS, bounds.bottom),
        )
        CropHandle.NONE -> cur
    }
}
