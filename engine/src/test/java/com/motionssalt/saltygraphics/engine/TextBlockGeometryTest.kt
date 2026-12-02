package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.render.TextBlockGeometry
import com.motionssalt.saltygraphics.engine.render.TextLayoutEngine.TextLayoutResult
import com.motionssalt.saltygraphics.engine.render.TextLayoutEngine.TextLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** V52: the box follows the laid-out block (6 wrapped lines), not a single measured line. */
class TextBlockGeometryTest {
    private fun sixLines() = TextLayoutResult(
        lines = List(6) { TextLine("line $it", 300f, it == 5) },
        totalWidth = 300f, totalHeight = 6 * 40f, lineHeight = 40f, baselineOffset = 30f
    )

    @Test fun sixLineCenteredParagraphIsTallAndNotWiderThanItsText() {
        val data = TextLayerData(text = "x", boxMode = TextBoxMode.PARAGRAPH, boxWidth = 300f, boxHeight = 100f, justification = TextJustification.CENTER)
        val b = TextBlockGeometry.bounds(data, sixLines())
        assertEquals(300f, b.width, 0.01f)
        assertEquals(240f, b.height, 0.01f)
        assertTrue("block is not a thin strip", b.height > b.width / 3f)
    }

    @Test fun middleAlignedBlockIsVerticallyCentred() {
        val data = TextLayerData(text = "x", boxMode = TextBoxMode.PARAGRAPH, boxWidth = 300f, boxHeight = 100f, alignment = TextAlignment.MIDDLE)
        val b = TextBlockGeometry.bounds(data, sixLines())
        assertEquals(-120f, b.top, 0.01f); assertEquals(120f, b.bottom, 0.01f)
    }

    @Test fun justifyAndLeftAndRightFollowTheBoxEdges() {
        val base = TextLayerData(text = "x", boxMode = TextBoxMode.PARAGRAPH, boxWidth = 400f, boxHeight = 100f)
        val l = TextBlockGeometry.bounds(base.copy(justification = TextJustification.LEFT), sixLines())
        assertEquals(-200f, l.left, 0.01f); assertEquals(100f, l.right, 0.01f)
        val r = TextBlockGeometry.bounds(base.copy(justification = TextJustification.RIGHT), sixLines())
        assertEquals(-100f, r.left, 0.01f); assertEquals(200f, r.right, 0.01f)
        val j = TextBlockGeometry.bounds(base.copy(justification = TextJustification.JUSTIFY), sixLines())
        assertEquals(400f, j.width, 0.01f)
    }

    @Test fun freeModeHugsTheText() {
        val data = TextLayerData(text = "x", boxMode = TextBoxMode.FREE, boxWidth = 900f, boxHeight = 900f)
        val b = TextBlockGeometry.bounds(data, sixLines())
        assertEquals(300f, b.width, 0.01f); assertEquals(240f, b.height, 0.01f)
    }
}
