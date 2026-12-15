package com.motionssalt.saltygraphics.uikit.timeline

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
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
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** One layer bar. Times are composition microseconds. Domain-free: the app maps layers to rows. */
class SaltyTimelineRow(
    val id: Long,
    val label: String,
    val startUs: Long,
    val endUs: Long,
    val colorArgb: Int,
    val locked: Boolean = false,
    val hidden: Boolean = false,
    val selected: Boolean = false,
    /** Keyframe times (composition time), drawn as diamonds in the bar when [showKeyframes]. */
    val keyframesUs: LongArray = EMPTY_LONGS,
    /** Earliest start / latest end the bar may be trimmed to (the media limits). */
    val trimMinUs: Long = 0L,
    val trimMaxUs: Long = Long.MAX_VALUE,
)

class SaltyTimelineMarker(val id: Long, val timeUs: Long, val colorArgb: Int, val label: String = "")

enum class TimelineEdge { START, END }

private val EMPTY_LONGS = LongArray(0)
const val SALTY_TIMELINE_NO_ROW: Long = -1L

/** Scroll/zoom state of one timeline. Reads inside draw re-draw on change through [version]. */
@Stable
class SaltyTimelineState(initialPxPerSecond: Float = 120f) {
    internal val viewport = TimelineViewport(initialPxPerSecond, 0L)
    var version by mutableIntStateOf(0)
        private set
    var scrollYPx by mutableStateOf(0f)
        private set
    internal var dragRowId by mutableLongStateOf(SALTY_TIMELINE_NO_ROW)
    internal var dragStartUs by mutableLongStateOf(0L)
    internal var dragEndUs by mutableLongStateOf(0L)
    internal var dragMarkerId by mutableLongStateOf(SALTY_TIMELINE_NO_ROW)
    internal var dragMarkerUs by mutableLongStateOf(0L)
    internal var snapLineUs by mutableLongStateOf(TimelineViewport.NO_SNAP)

    val pxPerSecond: Float get() = if (version < 0) 0f else viewport.pxPerSecond
    val scrollUs: Long get() = if (version < 0) 0L else viewport.scrollUs

    fun timeToX(tUs: Long): Float = if (version < 0) 0f else viewport.timeToX(tUs)
    fun xToTime(x: Float): Long = if (version < 0) 0L else viewport.xToTime(x)
    fun zoomAround(focusX: Float, factor: Float) { viewport.zoomAround(focusX, factor); version++ }
    fun panByPx(dx: Float) { viewport.panByPx(dx); version++ }
    fun scrollYBy(dy: Float, maxScroll: Float) { scrollYPx = min(max(0f, scrollYPx - dy), max(0f, maxScroll)) }
    fun fit(durationUs: Long, widthPx: Float) { viewport.fit(durationUs, widthPx); version++ }
    fun setScrollUs(us: Long) { viewport.scrollUs = us; viewport.clampScroll(); version++ }
}

@Composable
fun rememberSaltyTimelineState(initialPxPerSecond: Float = 120f): SaltyTimelineState =
    remember { SaltyTimelineState(initialPxPerSecond) }

/**
 * The editor timeline (design-system row 28): ruler with 1-2-5 ticks, marker lane, layer bars with
 * trim handles, keyframe diamonds, playhead, vertically virtualised rows, one-finger scrub on the
 * ruler, drag/trim of bars with snapping to markers/edges/playhead (haptic when a snap engages),
 * pinch zoom, pan on empty space. Moves/trims are previewed live and reported once on release,
 * so the app records exactly one undoable command per gesture.
 */
@Composable
fun SaltyTimeline(
    rows: List<SaltyTimelineRow>,
    markers: List<SaltyTimelineMarker>,
    playheadUs: Long,
    durationUs: Long,
    fps: Float,
    state: SaltyTimelineState,
    modifier: Modifier = Modifier,
    snapEnabled: Boolean = true,
    showKeyframes: Boolean = true,
    onSeek: (Long) -> Unit = {},
    onSelectRow: (id: Long, additive: Boolean) -> Unit = { _, _ -> },
    onRowMoved: (id: Long, newStartUs: Long) -> Unit = { _, _ -> },
    onRowTrimmed: (id: Long, edge: TimelineEdge, newTimeUs: Long) -> Unit = { _, _, _ -> },
    onMarkerMoved: (id: Long, newTimeUs: Long) -> Unit = { _, _ -> },
    onMarkerTapped: (id: Long) -> Unit = {},
    onKeyframeTapped: (rowId: Long, timeUs: Long) -> Unit = { _, _ -> },
    additiveSelect: Boolean = false,
) {
    val colors = SaltyTokens.colors
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current

    val rowsNow by rememberUpdatedState(rows)
    val markersNow by rememberUpdatedState(markers)
    val playheadNow by rememberUpdatedState(playheadUs)
    val fpsNow by rememberUpdatedState(fps)
    val snapNow by rememberUpdatedState(snapEnabled)
    val additiveNow by rememberUpdatedState(additiveSelect)
    val onSeekNow by rememberUpdatedState(onSeek)
    val onSelectNow by rememberUpdatedState(onSelectRow)
    val onMovedNow by rememberUpdatedState(onRowMoved)
    val onTrimmedNow by rememberUpdatedState(onRowTrimmed)
    val onMarkerMovedNow by rememberUpdatedState(onMarkerMoved)
    val onMarkerTappedNow by rememberUpdatedState(onMarkerTapped)
    val onKeyframeNow by rememberUpdatedState(onKeyframeTapped)
    val hapticsNow by rememberUpdatedState(hapticsMode)
    val showKfNow by rememberUpdatedState(showKeyframes)

    val labelPaint = remember {
        Paint().apply { isAntiAlias = true; typeface = Typeface.DEFAULT }
    }
    val tickLabels = remember { HashMap<Long, String>() }
    val tickStepHolder = remember { floatArrayOf(0f) }
    val trianglePath = remember { Path() }

    val rulerColor = colors.surface
    val tickColor = colors.textSecondary
    val labelColor = colors.textPrimary
    val gridColor = colors.outlineVariant
    val playheadColor = colors.primary
    val selectionColor = colors.selectionOutline
    val bgColor = colors.background

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            // A Canvas has no intrinsic height; never let the timeline collapse to zero.
            .defaultMinSize(minHeight = 120.dp)
            .testTag("salty_timeline")
            .semantics { contentDescription = "Timeline" }
            .pointerInput(Unit) {
                val rulerH = TimelineLayout.rulerHeight.toPx()
                val markerH = TimelineLayout.markerLaneHeight.toPx()
                val rowH = TimelineLayout.rowHeight.toPx()
                val gap = TimelineLayout.rowGap.toPx()
                val handle = TimelineLayout.trimHandle.toPx()
                val snapPx = TimelineLayout.snapDistance.toPx()
                val kfHit = TimelineLayout.keyframeHit.toPx()
                val slop = viewConfiguration.touchSlop

                fun fireSnap() {
                    if (hapticsNow != ScrollHapticsMode.OFF) SaltyHapticTable.fire(SaltyHapticEvent.TIMELINE_SNAP, view)
                }

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val p0 = down.position
                    val width = size.width.toFloat()
                    val rowsTop = rulerH + markerH
                    val rs = rowsNow
                    val ms = markersNow
                    val pxPerSec = state.viewport.pxPerSecond
                    val frameUs = (1_000_000.0 / fpsNow).toLong().coerceAtLeast(1L)
                    val thresholdUs = (snapPx / pxPerSec * 1_000_000f).toLong()

                    // ---- classify the press ----
                    var mode = 0 // 1 ruler, 2 bar, 3 marker, 4 empty, 5 keyframe
                    var rowIdx = -1
                    var hit = TimelineHit.NONE
                    var kfTime = 0L
                    if (p0.y < rulerH) {
                        mode = 1
                    } else if (p0.y < rowsTop) {
                        for (m in ms) {
                            if (abs(state.viewport.timeToX(m.timeUs) - p0.x) <= handle) { mode = 3; break }
                        }
                        if (mode == 0) mode = 1
                    } else {
                        val idx = ((p0.y - rowsTop + state.scrollYPx) / (rowH + gap)).toInt()
                        if (idx in rs.indices && ((p0.y - rowsTop + state.scrollYPx) - idx * (rowH + gap)) <= rowH) {
                            val r = rs[idx]
                            val sx = state.viewport.timeToX(r.startUs)
                            val ex = state.viewport.timeToX(r.endUs)
                            if (showKfNow && r.selected) {
                                for (k in r.keyframesUs) {
                                    if (abs(state.viewport.timeToX(k) - p0.x) <= kfHit && p0.x in sx..ex) {
                                        mode = 5; rowIdx = idx; kfTime = k; break
                                    }
                                }
                            }
                            if (mode == 0) {
                                hit = TimelineHitTest.hit(p0.x, sx, ex, handle)
                                if (hit != TimelineHit.NONE) { mode = 2; rowIdx = idx }
                            }
                        }
                        if (mode == 0) mode = 4
                    }

                    // snap candidates (never the bar being dragged)
                    val dragRow = if (mode == 2) rs[rowIdx] else null
                    val cand = LongArray(rs.size * 2 + ms.size + 2)
                    var cn = 0
                    if (snapNow) {
                        for (r in rs) {
                            if (r === dragRow) continue
                            cand[cn++] = r.startUs; cand[cn++] = r.endUs
                        }
                        val dm = if (mode == 3) ms.firstOrNull { abs(state.viewport.timeToX(it.timeUs) - p0.x) <= handle } else null
                        for (m in ms) if (m !== dm) cand[cn++] = m.timeUs
                        cand[cn++] = playheadNow
                        cand[cn++] = 0L
                    }

                    var lastSnap = TimelineViewport.NO_SNAP
                    fun snapTime(t: Long): Long {
                        val s = if (snapNow) TimelineViewport.snapTo(t, cand, cn, thresholdUs) else TimelineViewport.NO_SNAP
                        if (s != TimelineViewport.NO_SNAP) {
                            if (s != lastSnap) fireSnap()
                            lastSnap = s
                            state.snapLineUs = s
                            return s
                        }
                        lastSnap = TimelineViewport.NO_SNAP
                        state.snapLineUs = TimelineViewport.NO_SNAP
                        return TimelineViewport.snapToFrame(t, fpsNow)
                    }

                    val markerTarget = if (mode == 3) ms.first { abs(state.viewport.timeToX(it.timeUs) - p0.x) <= handle } else null

                    if (mode == 1) {
                        onSeekNow(snapTime(max(0L, state.viewport.xToTime(p0.x))))
                    }
                    down.consume()

                    var moved = false
                    var pinched = false
                    var lastSpread = 0f
                    var lastPos = p0
                    var newStart = 0L
                    var newEnd = 0L
                    var newMarker = 0L
                    while (true) {
                        val event = awaitPointerEvent()
                        var pressedCount = 0
                        var a: androidx.compose.ui.input.pointer.PointerInputChange? = null
                        var b: androidx.compose.ui.input.pointer.PointerInputChange? = null
                        for (c in event.changes) {
                            if (c.pressed) {
                                pressedCount++
                                if (a == null) a = c else if (b == null) b = c
                            }
                        }
                        if (pressedCount == 0) break
                        if (pressedCount >= 2 && a != null && b != null) {
                            val spread = max(1f, abs(a.position.x - b.position.x))
                            val cx = (a.position.x + b.position.x) / 2f
                            if (!pinched) {
                                pinched = true
                                lastSpread = spread
                                state.dragRowId = SALTY_TIMELINE_NO_ROW
                                state.dragMarkerId = SALTY_TIMELINE_NO_ROW
                                state.snapLineUs = TimelineViewport.NO_SNAP
                            } else {
                                state.zoomAround(cx, spread / lastSpread)
                                lastSpread = spread
                            }
                            for (c in event.changes) c.consume()
                            continue
                        }
                        if (pinched) { for (c in event.changes) c.consume(); continue }
                        val cur = (a ?: continue).position
                        val total = cur - p0
                        if (!moved && (abs(total.x) > slop || abs(total.y) > slop)) moved = true
                        if (moved) {
                            when (mode) {
                                1 -> onSeekNow(snapTime(max(0L, state.viewport.xToTime(cur.x))))
                                2 -> {
                                    val r = dragRow!!
                                    if (!r.locked) {
                                        val deltaUs = ((cur.x - p0.x) / pxPerSec * 1_000_000f).toLong()
                                        when (hit) {
                                            TimelineHit.BODY -> {
                                                val len = r.endUs - r.startUs
                                                var s = max(0L, r.startUs + deltaUs)
                                                val sSnap = if (snapNow) TimelineViewport.snapTo(s, cand, cn, thresholdUs) else TimelineViewport.NO_SNAP
                                                val eSnap = if (snapNow) TimelineViewport.snapTo(s + len, cand, cn, thresholdUs) else TimelineViewport.NO_SNAP
                                                val useStart = sSnap != TimelineViewport.NO_SNAP &&
                                                    (eSnap == TimelineViewport.NO_SNAP || abs(sSnap - s) <= abs(eSnap - (s + len)))
                                                if (useStart) {
                                                    s = sSnap
                                                    if (sSnap != lastSnap) fireSnap()
                                                    lastSnap = sSnap; state.snapLineUs = sSnap
                                                } else if (eSnap != TimelineViewport.NO_SNAP) {
                                                    s = eSnap - len
                                                    if (eSnap != lastSnap) fireSnap()
                                                    lastSnap = eSnap; state.snapLineUs = eSnap
                                                } else {
                                                    s = TimelineViewport.snapToFrame(s, fpsNow)
                                                    lastSnap = TimelineViewport.NO_SNAP
                                                    state.snapLineUs = TimelineViewport.NO_SNAP
                                                }
                                                newStart = max(0L, s); newEnd = newStart + len
                                            }
                                            TimelineHit.TRIM_START -> {
                                                var s = snapTime(r.startUs + deltaUs)
                                                s = min(max(s, r.trimMinUs), r.endUs - frameUs)
                                                newStart = s; newEnd = r.endUs
                                            }
                                            else -> {
                                                var e = snapTime(r.endUs + deltaUs)
                                                e = max(min(e, r.trimMaxUs), r.startUs + frameUs)
                                                newStart = r.startUs; newEnd = e
                                            }
                                        }
                                        state.dragRowId = r.id
                                        state.dragStartUs = newStart
                                        state.dragEndUs = newEnd
                                    }
                                }
                                3 -> {
                                    val mk = markerTarget!!
                                    val t = snapTime(max(0L, mk.timeUs + ((cur.x - p0.x) / pxPerSec * 1_000_000f).toLong()))
                                    newMarker = t
                                    state.dragMarkerId = mk.id
                                    state.dragMarkerUs = t
                                }
                                4 -> {
                                    val d = cur - lastPos
                                    state.panByPx(d.x)
                                    val content = rs.size * (rowH + gap) - (size.height - rowsTop)
                                    state.scrollYBy(d.y, content)
                                }
                            }
                            for (c in event.changes) c.consume()
                        }
                        lastPos = cur
                    }

                    // ---- gesture finished ----
                    if (!pinched) {
                        when (mode) {
                            2 -> {
                                val r = dragRow!!
                                if (moved && !r.locked && state.dragRowId == r.id) {
                                    when (hit) {
                                        TimelineHit.BODY -> if (newStart != r.startUs) onMovedNow(r.id, newStart)
                                        TimelineHit.TRIM_START -> if (newStart != r.startUs) onTrimmedNow(r.id, TimelineEdge.START, newStart)
                                        else -> if (newEnd != r.endUs) onTrimmedNow(r.id, TimelineEdge.END, newEnd)
                                    }
                                } else if (!moved) {
                                    onSelectNow(r.id, additiveNow)
                                }
                            }
                            3 -> {
                                val mk = markerTarget!!
                                if (moved && state.dragMarkerId == mk.id) {
                                    if (newMarker != mk.timeUs) onMarkerMovedNow(mk.id, newMarker)
                                } else if (!moved) onMarkerTappedNow(mk.id)
                            }
                            4 -> if (!moved) onSelectNow(SALTY_TIMELINE_NO_ROW, false)
                            5 -> if (!moved) {
                                onKeyframeNow(rs[rowIdx].id, kfTime)
                            }
                        }
                    }
                    state.dragRowId = SALTY_TIMELINE_NO_ROW
                    state.dragMarkerId = SALTY_TIMELINE_NO_ROW
                    state.snapLineUs = TimelineViewport.NO_SNAP
                }
            },
    ) {
        if (state.version < 0) return@Canvas // reading version subscribes this draw to scroll/zoom
        val w = size.width
        val h = size.height
        val rulerH = TimelineLayout.rulerHeight.toPx()
        val markerH = TimelineLayout.markerLaneHeight.toPx()
        val rowH = TimelineLayout.rowHeight.toPx()
        val gap = TimelineLayout.rowGap.toPx()
        val rowsTop = rulerH + markerH
        val vp = state.viewport
        drawRect(bgColor)

        // ---- rows (virtualised) ----
        val sy = state.scrollYPx
        val first = max(0, ((sy) / (rowH + gap)).toInt())
        val last = min(rows.size - 1, ((sy + h - rowsTop) / (rowH + gap)).toInt())
        clipRect(0f, rowsTop, w, h) {
            for (i in first..last) {
                val r = rows[i]
                val top = rowsTop + i * (rowH + gap) - sy
                val dragging = state.dragRowId == r.id
                val s = if (dragging) state.dragStartUs else r.startUs
                val e = if (dragging) state.dragEndUs else r.endUs
                val x0 = vp.timeToX(s)
                val x1 = vp.timeToX(e)
                if (x1 < 0f || x0 > w) continue
                drawBar(r, x0, x1, top, rowH, dragging, selectionColor, labelColor, labelPaint, showKeyframes, vp)
            }
        }

        // ---- ruler ----
        drawRect(rulerColor, Offset.Zero, Size(w, rulerH))
        val stepSec = TimelineViewport.tickStepSeconds(vp.pxPerSecond)
        if (tickStepHolder[0] != stepSec) { tickLabels.clear(); tickStepHolder[0] = stepSec }
        val stepUs = (stepSec * 1_000_000f).toLong().coerceAtLeast(1L)
        val firstTick = (vp.scrollUs / stepUs) * stepUs
        labelPaint.textSize = 10.dp.toPx()
        labelPaint.color = tickColor.toArgbCompat()
        var t = firstTick
        var guard = 0
        while (guard++ < 400) {
            val x = vp.timeToX(t)
            if (x > w) break
            if (x >= -1f) {
                drawLine(tickColor, Offset(x, rulerH * 0.55f), Offset(x, rulerH), 1.dp.toPx())
                drawLine(gridColor, Offset(x, rowsTop), Offset(x, h), 1f)
                val label = tickLabels.getOrPut(t) { TimelineViewport.formatTime(t) }
                drawIntoCanvas { it.nativeCanvas.drawText(label, x + 3.dp.toPx(), rulerH * 0.5f, labelPaint) }
            }
            t += stepUs
        }

        // ---- marker lane ----
        for (m in markers) {
            val mt = if (state.dragMarkerId == m.id) state.dragMarkerUs else m.timeUs
            val x = vp.timeToX(mt)
            if (x < -20f || x > w + 20f) continue
            drawMarkerFlag(x, rulerH, markerH, Color(m.colorArgb), h)
        }

        // ---- snap guide ----
        if (state.snapLineUs != TimelineViewport.NO_SNAP) {
            val x = vp.timeToX(state.snapLineUs)
            drawLine(colors.snapGuideGridHighlight, Offset(x, rulerH), Offset(x, h), 1.5.dp.toPx())
        }

        // ---- end of project ----
        val endX = vp.timeToX(durationUs)
        if (endX in 0f..w) drawLine(colors.outline, Offset(endX, rulerH), Offset(endX, h), 2.dp.toPx())

        // ---- playhead ----
        val px = vp.timeToX(playheadUs)
        if (px in -8f..w + 8f) {
            drawLine(playheadColor, Offset(px, 0f), Offset(px, h), 2.dp.toPx())
            trianglePath.reset()
            trianglePath.moveTo(px - 6.dp.toPx(), 0f)
            trianglePath.lineTo(px + 6.dp.toPx(), 0f)
            trianglePath.lineTo(px, 9.dp.toPx())
            trianglePath.close()
            drawPath(trianglePath, playheadColor)
        }
    }
}

internal object TimelineLayout {
    val rulerHeight = 28.dp
    val markerLaneHeight = 18.dp
    val rowHeight = 40.dp
    val rowGap = 4.dp
    val trimHandle = 14.dp
    val snapDistance = 10.dp
    val keyframeHit = 12.dp
}

private fun Color.toArgbCompat(): Int =
    ((alpha * 255f + 0.5f).toInt() shl 24) or ((red * 255f + 0.5f).toInt() shl 16) or
        ((green * 255f + 0.5f).toInt() shl 8) or (blue * 255f + 0.5f).toInt()

/** Marker flag glyph used by the timeline marker lane and by [SaltyMarkerFlag]. */
internal fun DrawScope.drawMarkerFlag(x: Float, top: Float, laneH: Float, color: Color, bottom: Float) {
    drawLine(color.copy(alpha = 0.55f), Offset(x, top), Offset(x, bottom), 1.dp.toPx())
    drawRect(color, Offset(x, top + 1.dp.toPx()), Size(12.dp.toPx(), laneH - 4.dp.toPx()))
    drawRect(color, Offset(x - 1.dp.toPx(), top), Size(2.dp.toPx(), laneH))
}

private fun DrawScope.drawBar(
    r: SaltyTimelineRow,
    x0: Float,
    x1: Float,
    top: Float,
    rowH: Float,
    dragging: Boolean,
    selection: Color,
    label: Color,
    paint: Paint,
    showKeyframes: Boolean,
    vp: TimelineViewport,
) {
    val base = Color(r.colorArgb)
    val alpha = if (r.hidden) 0.35f else 1f
    val left = max(x0, -2f)
    val width = max(2.dp.toPx(), x1 - x0)
    drawRect(base.copy(alpha = alpha * (if (dragging) 0.85f else 0.95f)), Offset(x0, top), Size(width, rowH))
    // trim handles
    val hw = min(6.dp.toPx(), width / 3f)
    drawRect(Color.Black.copy(alpha = 0.28f), Offset(x0, top), Size(hw, rowH))
    drawRect(Color.Black.copy(alpha = 0.28f), Offset(x0 + width - hw, top), Size(hw, rowH))
    if (r.selected || dragging) {
        drawRect(selection, Offset(x0, top), Size(width, rowH), style = Stroke(width = 2.dp.toPx()))
    }
    if (r.locked) {
        drawRect(Color.Black.copy(alpha = 0.2f), Offset(x0, top), Size(width, rowH))
    }
    // label, clipped to the bar
    paint.textSize = 12.dp.toPx()
    paint.color = label.toArgbCompat()
    clipRect(x0 + hw, top, x0 + width - hw, top + rowH) {
        drawIntoCanvas { it.nativeCanvas.drawText(r.label, max(left, 0f) + hw + 4.dp.toPx(), top + rowH * 0.42f, paint) }
    }
    // keyframes
    if (showKeyframes && r.keyframesUs.isNotEmpty()) {
        val cy = top + rowH * 0.78f
        val rad = 4.5.dp.toPx()
        for (k in r.keyframesUs) {
            val kx = vp.timeToX(k)
            if (kx < x0 || kx > x0 + width) continue
            drawKeyframeDiamond(kx, cy, rad, Color.White, Color.Black.copy(alpha = 0.55f))
        }
    }
}

private val diamondScratch = Path()

internal fun DrawScope.drawKeyframeDiamond(cx: Float, cy: Float, r: Float, fill: Color, edge: Color) {
    val p = diamondScratch
    p.reset()
    p.moveTo(cx, cy - r); p.lineTo(cx + r, cy); p.lineTo(cx, cy + r); p.lineTo(cx - r, cy); p.close()
    drawPath(p, fill)
    drawPath(p, edge, style = Stroke(width = 1.dp.toPx()))
}
