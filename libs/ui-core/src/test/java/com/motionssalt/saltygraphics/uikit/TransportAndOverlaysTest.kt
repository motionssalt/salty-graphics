package com.motionssalt.saltygraphics.uikit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.controls.LocalScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.controls.SaltyHaptics
import com.motionssalt.saltygraphics.uikit.controls.SaltyTransportBar
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.overlays.SaltyCanvasGuidesOverlay
import com.motionssalt.saltygraphics.uikit.overlays.SaltySelectionBox
import com.motionssalt.saltygraphics.uikit.overlays.SaltyTransformSelectionOverlay
import com.motionssalt.saltygraphics.uikit.overlays.SnapGuideLine
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTheme
import com.motionssalt.saltygraphics.uikit.tokens.SaltyThemeMode
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
class TransportAndOverlaysTest {
    @get:Rule val compose = createComposeRule()

    @Test fun transportBarDispatchesControlsByPointer() {
        var playing by mutableStateOf(false)
        var looping by mutableStateOf(false)
        var stepCount by mutableIntStateOf(0)
        var qualityCycles by mutableIntStateOf(0)
        val hapticsFired = mutableListOf<Int>()
        val prevPerformer = SaltyHaptics.performer
        SaltyHaptics.performer = { _, c -> hapticsFired += c; true }
        try {
            compose.setContent {
                CompositionLocalProvider(LocalScrollHapticsMode provides ScrollHapticsMode.NORMAL) {
                    SaltyTheme(mode = SaltyThemeMode.DARK) {
                        SaltyTransportBar(
                            isPlaying = playing,
                            timeLabel = "00:01.00",
                            durationLabel = "00:10.00",
                            isLooping = looping,
                            qualityLabel = "Auto",
                            onTogglePlay = { playing = !playing },
                            onStepBackward = { stepCount-- },
                            onStepForward = { stepCount++ },
                            onToggleLoop = { looping = !looping },
                            onCycleQuality = { qualityCycles++ },
                        )
                    }
                }
            }
            compose.onNodeWithTag("transport_play_pause").performTouchInput { click() }
            assertTrue(playing)
            compose.onNodeWithContentDescription("Pause").assertExists()

            compose.onNodeWithTag("transport_step_next").performTouchInput { click() }
            compose.onNodeWithTag("transport_step_next").performTouchInput { click() }
            compose.onNodeWithTag("transport_step_prev").performTouchInput { click() }
            assertEquals(1, stepCount)

            compose.onNodeWithTag("transport_loop").performTouchInput { click() }
            assertTrue(looping)

            compose.onNodeWithTag("transport_quality").performTouchInput { click() }
            assertEquals(1, qualityCycles)
            assertTrue(hapticsFired.isNotEmpty())
        } finally {
            SaltyHaptics.performer = prevPerformer
        }
    }

    @Test fun canvasGuidesOverlayRendersGridSafeAreasAndSnapLines() {
        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                Box(Modifier.size(300.dp)) {
                    SaltyCanvasGuidesOverlay(
                        canvasRect = Rect(20f, 20f, 280f, 280f),
                        showGrid = true,
                        gridDivisions = 4,
                        showPixelGrid = true,
                        canvasPixelWidth = 32,
                        canvasPixelHeight = 32,
                        showSafeAreas = true,
                        snapGuides = listOf(SnapGuideLine(150f, 0f, 150f, 300f, isGridLine = false)),
                    )
                }
            }
        }
        compose.onNodeWithTag("salty_canvas_guides_overlay").assertExists()
    }

    @Test fun transformSelectionOverlayHandlesMoveScaleRotateAndPivot() {
        var cx by mutableFloatStateOf(180f)
        var cy by mutableFloatStateOf(180f)
        var hw by mutableFloatStateOf(60f)
        var hh by mutableFloatStateOf(60f)
        var rot by mutableFloatStateOf(0f)
        var px by mutableFloatStateOf(0f)
        var py by mutableFloatStateOf(0f)
        var pivotMode by mutableStateOf(false)
        var locked by mutableStateOf(false)
        val commits = mutableListOf<String>()
        var stemOffsetPx = 0f

        compose.setContent {
            stemOffsetPx = with(LocalDensity.current) { SaltyTokens.sizes.rotateStemLength.toPx() }
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                Box(Modifier.size(360.dp)) {
                    SaltyTransformSelectionOverlay(
                        box = SaltySelectionBox(
                            centerX = cx,
                            centerY = cy,
                            halfWidth = hw,
                            halfHeight = hh,
                            rotationDeg = rot,
                            pivotLocalX = px,
                            pivotLocalY = py,
                            isLocked = locked,
                        ),
                        pivotEditMode = pivotMode,
                        onTranslate = { dx, dy -> cx += dx; cy += dy },
                        onScale = { sx, sy -> hw *= sx; hh *= sy },
                        onRotate = { rot = it },
                        onMovePivot = { dx, dy -> px += dx; py += dy },
                        onCommit = { commits += it },
                    )
                }
            }
        }

        // 1. Move body
        compose.onNodeWithTag("salty_transform_selection_canvas").performTouchInput {
            swipe(Offset(180f, 180f), Offset(210f, 195f), durationMillis = 120)
        }
        assertTrue("Expected translate cx > 195, got $cx", cx > 195f)
        assertTrue("Expected translate cy > 188, got $cy", cy > 188f)
        assertEquals("Move layer", commits.last())

        // Reset center for corner/stem tests
        cx = 180f; cy = 180f
        compose.waitForIdle()

        // 2. Scale bottom-right corner outward
        compose.onNodeWithTag("salty_transform_selection_canvas").performTouchInput {
            swipe(Offset(240f, 240f), Offset(270f, 270f), durationMillis = 120)
        }
        assertTrue("Expected scaled halfWidth > 65, got $hw", hw > 65f)
        assertEquals("Scale layer", commits.last())

        hw = 60f; hh = 60f
        compose.waitForIdle()

        // 3. Rotate using top stem knob
        val knob = Offset(180f, 180f - 60f - stemOffsetPx)
        compose.onNodeWithTag("salty_transform_selection_canvas").performTouchInput {
            swipe(knob, Offset(250f, 150f), durationMillis = 120)
        }
        assertTrue("Expected rotation > 5 deg, got $rot", rot > 5f)
        assertEquals("Rotate layer", commits.last())

        // 4. Pivot drag when pivotEditMode = true
        rot = 0f; pivotMode = true
        compose.waitForIdle()
        compose.onNodeWithTag("salty_transform_selection_canvas").performTouchInput {
            swipe(Offset(180f, 180f), Offset(205f, 195f), durationMillis = 120)
        }
        assertTrue("Expected pivot moved, px=$px py=$py", px > 10f && py > 5f)
        assertEquals("Move pivot", commits.last())

        // 5. Locked layer ignores gestures
        val commitsBeforeLock = commits.size
        locked = true
        compose.waitForIdle()
        compose.onNodeWithTag("salty_transform_selection_canvas").performTouchInput {
            swipe(Offset(180f, 180f), Offset(230f, 230f), durationMillis = 100)
        }
        assertEquals(commitsBeforeLock, commits.size)
    }
}
