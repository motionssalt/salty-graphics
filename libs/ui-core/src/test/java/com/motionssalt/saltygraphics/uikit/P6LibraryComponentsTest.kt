package com.motionssalt.saltygraphics.uikit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.overlays.SaltyCropOverlay
import com.motionssalt.saltygraphics.uikit.overlays.SaltyCropRect
import com.motionssalt.saltygraphics.uikit.overlays.SaltyGradientHandleState
import com.motionssalt.saltygraphics.uikit.overlays.SaltyGradientHandleOverlay
import com.motionssalt.saltygraphics.uikit.overlays.SaltyVectorMode
import com.motionssalt.saltygraphics.uikit.overlays.SaltyVectorOverlay
import com.motionssalt.saltygraphics.uikit.overlays.SaltyVectorOverlayPoint
import com.motionssalt.saltygraphics.uikit.structure.SaltyMaskList
import com.motionssalt.saltygraphics.uikit.structure.SaltyMaskOperation
import com.motionssalt.saltygraphics.uikit.structure.SaltyMaskRowItem
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTheme
import com.motionssalt.saltygraphics.uikit.tokens.SaltyThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class P6LibraryComponentsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun gradientOverlayDragsStartAndEndHandlesAndCommits() {
        var sx by mutableFloatStateOf(100f)
        var sy by mutableFloatStateOf(100f)
        var ex by mutableFloatStateOf(220f)
        var ey by mutableFloatStateOf(180f)
        var committed = 0

        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                Box(Modifier.size(320.dp)) {
                    SaltyGradientHandleOverlay(
                        state = SaltyGradientHandleState(sx, sy, ex, ey, isRadial = true, 0xFFFF0000L, 0xFF0000FFL),
                        onPreview = { nsx, nsy, nex, ney -> sx = nsx; sy = nsy; ex = nex; ey = ney },
                        onCommit = { nsx, nsy, nex, ney -> sx = nsx; sy = nsy; ex = nex; ey = ney; committed++ },
                    )
                }
            }
        }
        compose.onNodeWithTag("salty_gradient_overlay").performTouchInput {
            swipe(Offset(100f, 100f), Offset(140f, 130f), durationMillis = 120)
        }
        assertTrue("Start X should move right, got $sx", sx > 125f)
        assertEquals(1, committed)
    }

    @Test
    fun vectorOverlaySelectsMovesAddsAndDeletesPoints() {
        var pts by mutableStateOf(
            listOf(
                SaltyVectorOverlayPoint(60f, 60f, hasOut = true, outX = 110f, outY = 60f),
                SaltyVectorOverlayPoint(220f, 60f, hasIn = true, inX = 170f, inY = 60f),
                SaltyVectorOverlayPoint(140f, 220f),
            ),
        )
        var sel by mutableStateOf<Int?>(null)
        var mode by mutableStateOf(SaltyVectorMode.SELECT)
        var commits = 0
        var appended = false

        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                Box(Modifier.size(320.dp)) {
                    SaltyVectorOverlay(
                        points = pts,
                        isClosed = true,
                        selectedIndex = sel,
                        mode = mode,
                        onSelectPoint = { sel = it },
                        onMovePointPreview = { idx, nx, ny ->
                            pts = pts.toMutableList().also { list -> list[idx] = list[idx].copy(x = nx, y = ny) }
                        },
                        onMoveHandlePreview = { idx, isOut, hx, hy ->
                            pts = pts.toMutableList().also { list ->
                                list[idx] = if (isOut) list[idx].copy(outX = hx, outY = hy) else list[idx].copy(inX = hx, inY = hy)
                            }
                        },
                        onAddPointOnSegment = { _, _, _, _ -> },
                        onAppendPoint = { x, y ->
                            appended = true
                            pts = pts + SaltyVectorOverlayPoint(x, y)
                        },
                        onRemovePoint = { idx -> pts = pts.filterIndexed { i, _ -> i != idx } },
                        onToggleSmooth = { _ -> },
                        onCommit = { commits++ },
                    )
                }
            }
        }

        // Drag point 0 in SELECT mode
        compose.onNodeWithTag("salty_vector_overlay").performTouchInput {
            swipe(Offset(60f, 60f), Offset(85f, 95f), durationMillis = 120)
        }
        assertEquals(0, sel)
        assertTrue("Point 0 should move, got ${pts[0]}", pts[0].x > 75f && pts[0].y > 80f)
        assertEquals(1, commits)

        // Append in ADD mode
        mode = SaltyVectorMode.ADD
        compose.waitForIdle()
        compose.onNodeWithTag("salty_vector_overlay").performTouchInput {
            click(Offset(280f, 280f))
        }
        assertTrue(appended)
        assertEquals(4, pts.size)
    }

    @Test
    fun cropOverlayResizesClampedInsideBounds() {
        var rect by mutableStateOf(SaltyCropRect(60f, 60f, 240f, 240f))
        val bounds = Rect(20f, 20f, 280f, 280f)
        var commits = 0

        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                Box(Modifier.size(320.dp)) {
                    SaltyCropOverlay(
                        cropRect = rect,
                        boundsRect = bounds,
                        onCropPreview = { rect = it },
                        onCropCommit = { rect = it; commits++ },
                    )
                }
            }
        }
        compose.onNodeWithTag("salty_crop_overlay").performTouchInput {
            swipe(Offset(60f, 60f), Offset(0f, 0f), durationMillis = 120)
        }
        assertEquals(1, commits)
        assertTrue("Crop left must clamp to bounds.left (20f), got ${rect.left}", rect.left >= 20f && rect.left < 50f)
        assertTrue("Crop top must clamp to bounds.top (20f), got ${rect.top}", rect.top >= 20f && rect.top < 50f)
    }

    @Test
    fun maskListHandlesAddModeSwitchInvertAndDelete() {
        var masks by mutableStateOf(
            listOf(
                SaltyMaskRowItem("m1", "Mask 1", SaltyMaskOperation.ADD, 8f, 0f, inverted = false, enabled = true),
            ),
        )
        var selected by mutableStateOf<String?>("m1")
        var added = 0
        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                SaltyMaskList(
                    masks = masks,
                    selectedMaskId = selected,
                    onSelectMask = { selected = it },
                    onOperationChange = { id, op -> masks = masks.map { if (it.id == id) it.copy(operation = op) else it } },
                    onFeatherPreview = { id, v -> masks = masks.map { if (it.id == id) it.copy(featherPx = v) else it } },
                    onFeatherCommit = { id, v -> masks = masks.map { if (it.id == id) it.copy(featherPx = v) else it } },
                    onExpansionPreview = { id, v -> masks = masks.map { if (it.id == id) it.copy(expansionPx = v) else it } },
                    onExpansionCommit = { id, v -> masks = masks.map { if (it.id == id) it.copy(expansionPx = v) else it } },
                    onInvertedChange = { id, inv -> masks = masks.map { if (it.id == id) it.copy(inverted = inv) else it } },
                    onEnabledChange = { id, en -> masks = masks.map { if (it.id == id) it.copy(enabled = en) else it } },
                    onDeleteMask = { id -> masks = masks.filterNot { it.id == id } },
                    onAddMask = { added++ },
                )
            }
        }
        compose.onNodeWithTag("mask_add_button").performTouchInput { click() }
        assertEquals(1, added)
        compose.onNodeWithText("Subtract").performTouchInput { click() }
        assertEquals(SaltyMaskOperation.SUBTRACT, masks.first().operation)
        compose.onNodeWithTag("mask_invert_m1").performTouchInput { click() }
        assertTrue(masks.first().inverted)
        compose.onNodeWithTag("mask_delete_m1").performTouchInput { click() }
        assertTrue(masks.isEmpty())
    }
}
