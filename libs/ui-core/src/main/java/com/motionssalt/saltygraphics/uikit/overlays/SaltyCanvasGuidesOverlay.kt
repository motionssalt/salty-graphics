package com.motionssalt.saltygraphics.uikit.overlays

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * Domain-free canvas guides overlay: composition frame, rule-of-thirds / division grid,
 * high-zoom pixel grid, action/title safe-area rectangles, and smart snapping guides.
 */
@Composable
fun SaltyCanvasGuidesOverlay(
    canvasRect: Rect,
    modifier: Modifier = Modifier,
    showGrid: Boolean = false,
    gridDivisions: Int = 6,
    showPixelGrid: Boolean = false,
    canvasPixelWidth: Int = 0,
    canvasPixelHeight: Int = 0,
    showSafeAreas: Boolean = false,
    snapGuides: List<SnapGuideLine> = emptyList(),
) {
    val colors = SaltyTokens.colors
    val safeDash = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) }

    Box(modifier = modifier.fillMaxSize().testTag("salty_canvas_guides_overlay")) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (canvasRect.width <= 0f || canvasRect.height <= 0f) return@Canvas
            val hairline = 1.dp.toPx()

            // Subtle canvas boundary frame so dark backgrounds stay legible against the viewport.
            drawRect(
                color = colors.outline,
                topLeft = canvasRect.topLeft,
                size = canvasRect.size,
                style = Stroke(width = hairline),
            )

            if (showGrid && gridDivisions > 1) {
                val gridColor = colors.snapGuideGrid.copy(alpha = 0.35f)
                for (i in 1 until gridDivisions) {
                    val fx = canvasRect.left + canvasRect.width * (i.toFloat() / gridDivisions)
                    drawLine(gridColor, Offset(fx, canvasRect.top), Offset(fx, canvasRect.bottom), strokeWidth = hairline)
                    val fy = canvasRect.top + canvasRect.height * (i.toFloat() / gridDivisions)
                    drawLine(gridColor, Offset(canvasRect.left, fy), Offset(canvasRect.right, fy), strokeWidth = hairline)
                }
            }

            if (showPixelGrid && canvasPixelWidth > 0 && canvasPixelHeight > 0) {
                val pxStepX = canvasRect.width / canvasPixelWidth.toFloat()
                val pxStepY = canvasRect.height / canvasPixelHeight.toFloat()
                val minVisiblePx = 4.dp.toPx()
                if (pxStepX >= minVisiblePx && pxStepY >= minVisiblePx) {
                    val pixelColor = colors.outlineVariant.copy(alpha = 0.55f)
                    for (x in 1 until canvasPixelWidth) {
                        val sx = canvasRect.left + x * pxStepX
                        drawLine(pixelColor, Offset(sx, canvasRect.top), Offset(sx, canvasRect.bottom), strokeWidth = hairline)
                    }
                    for (y in 1 until canvasPixelHeight) {
                        val sy = canvasRect.top + y * pxStepY
                        drawLine(pixelColor, Offset(canvasRect.left, sy), Offset(canvasRect.right, sy), strokeWidth = hairline)
                    }
                }
            }

            if (showSafeAreas) {
                val actionColor = colors.snapGuideGrid.copy(alpha = 0.7f)
                val titleColor = colors.selectionStarHandle.copy(alpha = 0.7f)
                drawInsetRect(canvasRect, 0.90f, actionColor, hairline, safeDash)
                drawInsetRect(canvasRect, 0.80f, titleColor, hairline, safeDash)
            }
        }
        if (snapGuides.isNotEmpty()) {
            SaltySnappingGuidesOverlay(guides = snapGuides)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawInsetRect(
    outer: Rect,
    fraction: Float,
    color: androidx.compose.ui.graphics.Color,
    strokeWidth: Float,
    pathEffect: PathEffect,
) {
    val w = outer.width * fraction
    val h = outer.height * fraction
    val left = outer.left + (outer.width - w) * 0.5f
    val top = outer.top + (outer.height - h) * 0.5f
    drawRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(w, h),
        style = Stroke(width = strokeWidth, pathEffect = pathEffect),
    )
}
