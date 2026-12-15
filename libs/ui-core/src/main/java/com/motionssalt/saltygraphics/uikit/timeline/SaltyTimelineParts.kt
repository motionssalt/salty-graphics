package com.motionssalt.saltygraphics.uikit.timeline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlin.math.hypot

/**
 * A strip of keyframe diamonds aligned with the timeline's zoom and scroll (design-system row 29),
 * used under a property in the graph/curve panel. A diamond at [selectedUs] is drawn filled in the accent.
 */
@Composable
fun SaltyKeyframeLane(
    keyframesUs: LongArray,
    state: SaltyTimelineState,
    modifier: Modifier = Modifier,
    selectedUs: Long = TimelineViewport.NO_SNAP,
) {
    val colors = SaltyTokens.colors
    val accent = colors.primary
    val idle = colors.textSecondary
    val edge = colors.outline
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .testTag("salty_keyframe_lane")
            .semantics { contentDescription = "Keyframes" },
    ) {
        if (state.version < 0) return@Canvas
        val cy = size.height / 2f
        val r = 5.dp.toPx()
        for (k in keyframesUs) {
            val x = state.viewport.timeToX(k)
            if (x < -r || x > size.width + r) continue
            drawKeyframeDiamond(x, cy, r, if (k == selectedUs) accent else idle, edge)
        }
    }
}

/** A coloured marker flag with an optional label, for the markers panel and lists. */
@Composable
fun SaltyMarkerFlag(
    colorArgb: Int,
    modifier: Modifier = Modifier,
    label: String = "",
) {
    val c = Color(colorArgb)
    Row(modifier = modifier.testTag("salty_marker_flag"), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(width = 16.dp, height = 20.dp)) {
            drawMarkerFlag(3.dp.toPx(), 0f, size.height, c, size.height)
        }
        if (label.isNotEmpty()) {
            SaltyText(text = label, style = SaltyTextStyle.BODY_MEDIUM, tone = SaltyTextTone.PRIMARY, maxLines = 1)
        }
    }
}

/**
 * Motion path overlay (design-system row 37): the keyframed position path over the preview, with
 * a draggable dot per keyframe. [pathPoints] is the dense polyline (x0,y0,x1,y1,...) of the real
 * animated path in canvas pixels; if null, the key positions are joined by straight segments.
 * [onKeyMoved] fires continuously, [onKeyMoveEnd] once on release (one command per drag).
 */
@Composable
fun SaltyMotionPathOverlay(
    keyPositions: List<Offset>,
    modifier: Modifier = Modifier,
    currentIndex: Int = -1,
    pathPoints: FloatArray? = null,
    onKeyMoved: (index: Int, position: Offset) -> Unit = { _, _ -> },
    onKeyMoveEnd: (index: Int) -> Unit = {},
) {
    val colors = SaltyTokens.colors
    val keysNow by rememberUpdatedState(keyPositions)
    val movedNow by rememberUpdatedState(onKeyMoved)
    val endNow by rememberUpdatedState(onKeyMoveEnd)
    val path = remember { Path() }
    val lineColor = colors.selectionTextFrame
    val dotColor = colors.selectionHandle
    val currentColor = colors.primary
    Canvas(
        modifier = modifier
            .testTag("salty_motion_path_overlay")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val reach = 24.dp.toPx()
                    var best = -1
                    var bestD = Float.MAX_VALUE
                    val ks = keysNow
                    for (i in ks.indices) {
                        val d = hypot(ks[i].x - down.position.x, ks[i].y - down.position.y)
                        if (d <= reach && d < bestD) { bestD = d; best = i }
                    }
                    if (best < 0) return@awaitEachGesture
                    down.consume()
                    drag(down.id) { change ->
                        change.consume()
                        movedNow(best, change.position)
                    }
                    endNow(best)
                }
            },
    ) {
        path.reset()
        if (pathPoints != null && pathPoints.size >= 4) {
            path.moveTo(pathPoints[0], pathPoints[1])
            var i = 2
            while (i + 1 < pathPoints.size) { path.lineTo(pathPoints[i], pathPoints[i + 1]); i += 2 }
        } else if (keyPositions.size >= 2) {
            path.moveTo(keyPositions[0].x, keyPositions[0].y)
            for (i in 1 until keyPositions.size) path.lineTo(keyPositions[i].x, keyPositions[i].y)
        }
        drawPath(path, lineColor, style = Stroke(width = 1.5.dp.toPx()))
        for (i in keyPositions.indices) {
            val c = if (i == currentIndex) currentColor else dotColor
            drawCircle(Color.Black.copy(alpha = 0.6f), 7.dp.toPx(), keyPositions[i])
            drawCircle(c, 5.dp.toPx(), keyPositions[i])
        }
    }
}
