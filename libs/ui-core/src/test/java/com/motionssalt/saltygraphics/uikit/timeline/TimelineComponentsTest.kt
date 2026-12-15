package com.motionssalt.saltygraphics.uikit.timeline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.controls.LocalScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticEvent
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.controls.SaltyHaptics
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTheme
import com.motionssalt.saltygraphics.uikit.tokens.SaltyThemeMode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class TimelineComponentsTest {
    @get:Rule val compose = createComposeRule()

    private val haptics = mutableListOf<Int>()
    private var prevPerformer: ((android.view.View, Int) -> Unit)? = null

    @Before fun hookHaptics() {
        prevPerformer = SaltyHaptics.performer
        SaltyHaptics.performer = { _, c -> haptics += c }
    }

    @After fun unhookHaptics() {
        SaltyHaptics.performer = prevPerformer!!
    }

    private val snapConstant get() = SaltyHapticTable.constantFor(SaltyHapticEvent.TIMELINE_SNAP, 34)

    // ---------------------------------------------------------------- keyframe button

    @Test fun keyframeButtonTogglesAndNavigatesThroughRealTaps() {
        var state by mutableStateOf(SaltyKeyframeState.NONE)
        var toggles = 0
        var prev = 0
        var next = 0
        compose.setContent {
            CompositionLocalProvider(LocalScrollHapticsMode provides ScrollHapticsMode.NORMAL) {
                SaltyTheme(mode = SaltyThemeMode.DARK) {
                    SaltyKeyframeButton(
                        state = state,
                        onToggle = { toggles++; state = SaltyKeyframeState.ON_KEYFRAME },
                        onPrevious = { prev++ },
                        onNext = { next++ },
                    )
                }
            }
        }
        // no keyframes: arrows are disabled, so taps do nothing
        compose.onNodeWithTag("keyframe_prev").performTouchInput { click() }
        compose.onNodeWithTag("keyframe_next").performTouchInput { click() }
        assertEquals(0, prev + next)
        compose.onNodeWithTag("keyframe_toggle").performTouchInput { click() }
        assertEquals(1, toggles)
        assertEquals(SaltyKeyframeState.ON_KEYFRAME, state)
        assertTrue("add haptic", haptics.contains(SaltyHapticTable.constantFor(SaltyHapticEvent.KEYFRAME_ADD, 34)))
        compose.onNodeWithTag("keyframe_prev").performTouchInput { click() }
        compose.onNodeWithTag("keyframe_next").performTouchInput { click() }
        assertEquals(1, prev)
        assertEquals(1, next)
    }

    // ---------------------------------------------------------------- curve editor

    private fun curveY(y: Float, h: SaltyBezierHandles): Float {
        val s = FloatArray(65); val r = FloatArray(2); val vr = FloatArray(2)
        CurveEditorMath.sample(h, s, r)
        CurveEditorMath.visibleYRange(h, r[0], r[1], vr)
        return CurveEditorMath.yToPx(y, vr[0], vr[1], 200f)
    }

    @Test fun curveEditorDragsHandleBeyondOneWithoutClampAndCommitsOnce() {
        val start = SaltyBezierHandles.EaseInOut
        var handles by mutableStateOf(start)
        var commits = 0
        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                Box(Modifier.width(300.dp)) {
                    SaltyCurveEditor(handles, { handles = it }, onHandlesCommit = { commits++ })
                }
            }
        }
        val from = Offset(start.x1 * 300f, curveY(start.y1, start))
        val to = Offset(0.5f * 300f, curveY(1.06f, start))
        compose.onNodeWithTag("salty_curve_editor").performTouchInput {
            down(from); moveTo(to); up()
        }
        compose.waitForIdle()
        assertEquals(0.5f, handles.x1, 0.005f)
        assertEquals("overshoot must reach the value untouched", 1.06f, handles.y1, 0.02f)
        assertTrue(handles.y1 > 1f)
        assertEquals(start.x2, handles.x2, 0f)
        assertEquals(start.y2, handles.y2, 0f)
        assertEquals(1, commits)
        // the curve itself now overshoots
        val out = FloatArray(65); val r = FloatArray(2)
        CurveEditorMath.sample(handles, out, r)
        assertTrue(r[1] > 1f)
    }

    @Test fun curveEditorGoesBelowZeroForAnticipation() {
        val start = SaltyBezierHandles(0.4f, 0.1f, 0.6f, 0.9f)
        var handles by mutableStateOf(start)
        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                Box(Modifier.width(300.dp)) { SaltyCurveEditor(handles, { handles = it }) }
            }
        }
        val from = Offset(start.x1 * 300f, curveY(start.y1, start))
        val to = Offset(0.4f * 300f, curveY(-0.05f, start))
        compose.onNodeWithTag("salty_curve_editor").performTouchInput { down(from); moveTo(to); up() }
        compose.waitForIdle()
        assertTrue("y1=${handles.y1}", handles.y1 < 0f)
    }

    @Test fun curveEditorSnapsAndFiresHaptic() {
        val start = SaltyBezierHandles.EaseInOut
        var handles by mutableStateOf(start)
        compose.setContent {
            CompositionLocalProvider(LocalScrollHapticsMode provides ScrollHapticsMode.NORMAL) {
                SaltyTheme(mode = SaltyThemeMode.DARK) {
                    Box(Modifier.width(300.dp)) { SaltyCurveEditor(handles, { handles = it }, snapStep = 0.25f) }
                }
            }
        }
        val from = Offset(start.x1 * 300f, curveY(start.y1, start))
        val to = Offset(0.51f * 300f, curveY(0.99f, start))
        compose.onNodeWithTag("salty_curve_editor").performTouchInput { down(from); moveTo(to); up() }
        compose.waitForIdle()
        assertEquals(0.5f, handles.x1, 1e-4f)
        assertEquals(1.0f, handles.y1, 1e-4f)
        assertTrue(haptics.contains(SaltyHapticTable.constantFor(SaltyHapticEvent.HANDLE_SNAP, 34)))
    }

    // ---------------------------------------------------------------- timeline

    private fun row(id: Long, s: Long, e: Long, locked: Boolean = false, selected: Boolean = false, kf: LongArray = LongArray(0)) =
        SaltyTimelineRow(id, "Layer $id", s, e, 0xFF3366CC.toInt(), locked = locked, selected = selected, keyframesUs = kf)

    private class Log {
        val seeks = mutableListOf<Long>()
        val selects = mutableListOf<Pair<Long, Boolean>>()
        val moves = mutableListOf<Pair<Long, Long>>()
        val trims = mutableListOf<Triple<Long, TimelineEdge, Long>>()
        val markerMoves = mutableListOf<Pair<Long, Long>>()
        val markerTaps = mutableListOf<Long>()
        val kfTaps = mutableListOf<Pair<Long, Long>>()
    }

    private fun setTimeline(
        rows: List<SaltyTimelineRow>,
        markers: List<SaltyTimelineMarker> = emptyList(),
        playhead: Long = 0L,
        state: SaltyTimelineState,
        log: Log,
        snap: Boolean = true,
    ) {
        compose.setContent {
            CompositionLocalProvider(LocalScrollHapticsMode provides ScrollHapticsMode.NORMAL) {
                SaltyTheme(mode = SaltyThemeMode.DARK) {
                    Box(Modifier.size(400.dp, 240.dp)) {
                        SaltyTimeline(
                            modifier = Modifier.height(240.dp),
                            rows = rows, markers = markers, playheadUs = playhead, durationUs = 10_000_000L, fps = 30f,
                            state = state, snapEnabled = snap,
                            onSeek = { log.seeks += it },
                            onSelectRow = { id, add -> log.selects += id to add },
                            onRowMoved = { id, t -> log.moves += id to t },
                            onRowTrimmed = { id, e, t -> log.trims += Triple(id, e, t) },
                            onMarkerMoved = { id, t -> log.markerMoves += id to t },
                            onMarkerTapped = { log.markerTaps += it },
                            onKeyframeTapped = { id, t -> log.kfTaps += id to t },
                        )
                    }
                }
            }
        }
    }

    // pixel geometry at 100 px/s, mdpi: ruler 0..28, marker lane 28..46, row 0 at y 46..86, row 1 at 90..130
    private val rowMidY = 66f

    @Test fun rulerScrubSeeksToExactFrame() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(150f, 10f)); moveTo(Offset(220f, 10f)); up() }
        compose.waitForIdle()
        assertEquals(1_500_000L, log.seeks.first())
        assertEquals(2_200_000L, log.seeks.last())
    }

    @Test fun tapSelectsRowAndTapOnEmptyClears() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(7, 1_000_000, 3_000_000)), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { click(Offset(200f, rowMidY)) }
        compose.waitForIdle()
        assertEquals(listOf(7L to false), log.selects)
        compose.onNodeWithTag("salty_timeline").performTouchInput { click(Offset(350f, 200f)) }
        compose.waitForIdle()
        assertEquals(SALTY_TIMELINE_NO_ROW, log.selects.last().first)
    }

    @Test fun dragClipMovesByExactFramesAndReportsOnce() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000), row(2, 5_000_000, 7_000_000)), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput {
            down(Offset(200f, rowMidY)); moveTo(Offset(220f, rowMidY)); moveTo(Offset(250f, rowMidY)); up()
        }
        compose.waitForIdle()
        assertEquals(listOf(1L to 1_500_000L), log.moves)
        assertTrue(log.trims.isEmpty())
        assertTrue(log.selects.isEmpty())
    }

    @Test fun dragSnapsToMarkerWithHapticAndExactTime() {
        val state = SaltyTimelineState(100f); val log = Log()
        val marker = SaltyTimelineMarker(9, 1_530_000L, 0xFFFF2222.toInt())
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), listOf(marker), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(200f, rowMidY)); moveTo(Offset(250f, rowMidY)); up() }
        compose.waitForIdle()
        assertEquals(listOf(1L to 1_530_000L), log.moves)
        assertTrue("snap haptic", haptics.contains(snapConstant))
    }

    @Test fun snapOffMovesWithoutSnapping() {
        val state = SaltyTimelineState(100f); val log = Log()
        val marker = SaltyTimelineMarker(9, 1_530_000L, 0xFFFF2222.toInt())
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), listOf(marker), state = state, log = log, snap = false)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(200f, rowMidY)); moveTo(Offset(250f, rowMidY)); up() }
        compose.waitForIdle()
        assertEquals(listOf(1L to 1_500_000L), log.moves)
        assertTrue(haptics.none { it == snapConstant })
    }

    @Test fun trimEndAndTrimStartReportExactEdges() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(295f, rowMidY)); moveTo(Offset(345f, rowMidY)); up() }
        compose.waitForIdle()
        assertEquals(listOf(Triple(1L, TimelineEdge.END, 3_500_000L)), log.trims)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(105f, rowMidY)); moveTo(Offset(135f, rowMidY)); up() }
        compose.waitForIdle()
        assertEquals(Triple(1L, TimelineEdge.START, 1_300_000L), log.trims.last())
        assertTrue(log.moves.isEmpty())
    }

    @Test fun trimCannotInvertTheClip() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), state = state, log = log, snap = false)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(295f, rowMidY)); moveTo(Offset(50f, rowMidY)); up() }
        compose.waitForIdle()
        val t = log.trims.single()
        assertTrue("end must stay after start: ${t.third}", t.third > 1_000_000L)
    }

    @Test fun lockedRowCannotBeMoved() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000, locked = true)), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(200f, rowMidY)); moveTo(Offset(260f, rowMidY)); up() }
        compose.waitForIdle()
        assertTrue(log.moves.isEmpty() && log.trims.isEmpty())
    }

    @Test fun pinchZoomsRulerAroundTheFingers() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput {
            pinch(Offset(150f, 200f), Offset(100f, 200f), Offset(250f, 200f), Offset(300f, 200f))
        }
        compose.waitForIdle()
        assertEquals("pxPerSecond=${state.pxPerSecond}", 200f, state.pxPerSecond, 12f)
        assertTrue(log.moves.isEmpty() && log.trims.isEmpty())
    }

    @Test fun dragOnEmptySpacePans() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(350f, 200f)); moveBy(Offset(-100f, 0f)); up() }
        compose.waitForIdle()
        assertEquals(1_000_000L, state.scrollUs)
    }

    @Test fun markerCanBeDraggedAndTapped() {
        val state = SaltyTimelineState(100f); val log = Log()
        val marker = SaltyTimelineMarker(4, 2_500_000L, 0xFF00E5FF.toInt())
        setTimeline(listOf(row(1, 1_000_000, 3_000_000)), listOf(marker), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(250f, 37f)); moveBy(Offset(20f, 0f)); up() }
        compose.waitForIdle()
        assertEquals(listOf(4L to 2_700_000L), log.markerMoves)
        compose.onNodeWithTag("salty_timeline").performTouchInput { click(Offset(250f, 37f)) }
        compose.waitForIdle()
        assertEquals(listOf(4L), log.markerTaps)
    }

    @Test fun keyframeDiamondTapOnSelectedRowReportsItsTime() {
        val state = SaltyTimelineState(100f); val log = Log()
        setTimeline(listOf(row(1, 1_000_000, 3_000_000, selected = true, kf = longArrayOf(1_500_000L, 2_500_000L))), state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { click(Offset(250f, rowMidY)) }
        compose.waitForIdle()
        assertEquals(listOf(1L to 2_500_000L), log.kfTaps)
        assertTrue(log.selects.isEmpty())
    }

    @Test fun manyRowsStillDrawAndScroll() {
        val state = SaltyTimelineState(100f); val log = Log()
        val rows = (0 until 2000).map { row(it.toLong(), 0, 2_000_000) }
        setTimeline(rows, state = state, log = log)
        compose.onNodeWithTag("salty_timeline").performTouchInput { down(Offset(380f, 200f)); moveBy(Offset(0f, -120f)); up() }
        compose.waitForIdle()
        compose.onNodeWithTag("salty_timeline").assertExists()
    }
}
