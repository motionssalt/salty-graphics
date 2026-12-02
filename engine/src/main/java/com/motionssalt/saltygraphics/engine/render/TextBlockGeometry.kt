package com.motionssalt.saltygraphics.engine.render

import com.motionssalt.saltygraphics.engine.model.*
import kotlin.math.max

/** Local-space rectangle (layer origin at the centre) of the rendered text block. */
data class TextBlockBounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

/**
 * V52: the selection box of a text layer is derived from the LAID-OUT text (wrapped lines, explicit
 * newlines, line spacing), mirroring exactly where [TextLayoutEngine.drawTextLayout] places the lines.
 * The earlier code measured the whole string as one line, which made a multi-line paragraph an
 * ultra-wide, ultra-thin strip. Pure geometry, no Android types, so it is unit-testable on the JVM.
 */
object TextBlockGeometry {
    fun bounds(data: TextLayerData, layout: TextLayoutEngine.TextLayoutResult): TextBlockBounds {
        val textW = max(layout.totalWidth, 1f)
        val boxW = if (data.boxMode == TextBoxMode.FREE) textW else max(textW, data.boxWidth)
        val boxH = if (data.boxMode == TextBoxMode.FREE) layout.totalHeight else max(layout.totalHeight, data.boxHeight)
        val top = when (data.alignment) {
            TextAlignment.TOP -> -boxH / 2f
            TextAlignment.BOTTOM -> boxH / 2f - layout.totalHeight
            TextAlignment.MIDDLE -> -layout.totalHeight / 2f
        }
        val (left, right) = when (data.justification) {
            TextJustification.LEFT -> -boxW / 2f to (-boxW / 2f + textW)
            TextJustification.RIGHT -> (boxW / 2f - textW) to boxW / 2f
            TextJustification.CENTER -> -textW / 2f to textW / 2f
            // Justified lines are stretched to the full box width.
            TextJustification.JUSTIFY -> -boxW / 2f to boxW / 2f
        }
        val pad = if (data.hasOutline) data.outlineWidth / 2f else 0f
        return TextBlockBounds(left - pad, top - pad, right + pad, top + layout.totalHeight + pad)
    }
}
