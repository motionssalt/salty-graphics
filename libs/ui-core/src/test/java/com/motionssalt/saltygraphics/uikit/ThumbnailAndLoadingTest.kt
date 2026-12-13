package com.motionssalt.saltygraphics.uikit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import com.motionssalt.saltygraphics.uikit.structure.LoadingSurfaceState
import com.motionssalt.saltygraphics.uikit.structure.SaltyLoadingSurface
import com.motionssalt.saltygraphics.uikit.structure.SaltyThumbnailGrid
import com.motionssalt.saltygraphics.uikit.structure.ThumbnailTileItem
import com.motionssalt.saltygraphics.uikit.tokens.SaltyGraphicsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/** Real pointer input through the compose test pipeline (touch events, not semantics actions). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class ThumbnailAndLoadingTest {
    @get:Rule val compose = createComposeRule()

    @Test fun thumbnailGridReportsTheTappedIdAndTagsEveryTile() {
        val picked = mutableListOf<String>()
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyThumbnailGrid(
                    items = listOf(
                        ThumbnailTileItem("a", "Alpha", null),
                        ThumbnailTileItem("b", "Beta", null),
                        ThumbnailTileItem("c", "Gamma", null),
                        ThumbnailTileItem("d", "Delta", null)
                    ),
                    onItemClick = { picked += it },
                    tagPrefix = "tile",
                    columns = 3
                )
            }
        }
        // Four items on three columns: the second row is padded, all four tiles are reachable.
        for (id in listOf("a", "b", "c", "d")) compose.onNodeWithTag("tile_$id").assertIsDisplayed()
        compose.onNodeWithTag("tile_b").performTouchInput { click() }
        compose.onNodeWithTag("tile_d").performTouchInput { click() }
        assertEquals(listOf("b", "d"), picked)
        // Missing thumbnails show the actual fallback icon, not a crash.
        compose.onNodeWithTag("tile_a_fallback", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test fun loadingSurfaceShowsProgressThenOffersRecoveryOnFailure() {
        var retries = 0
        var alternatives = 0
        var backs = 0
        var state: LoadingSurfaceState by mutableStateOf<LoadingSurfaceState>(LoadingSurfaceState.Loading("Reading", 2, 5))
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyLoadingSurface(
                    state = state,
                    onBack = { backs++ },
                    onRetry = { retries++ },
                    onAlternative = { alternatives++ }
                )
            }
        }
        compose.onNodeWithText("Loading: Reading").assertIsDisplayed()
        compose.onNodeWithText("Step 2 of 5").assertIsDisplayed()
        compose.onNodeWithTag("loading_surface_back").performTouchInput { click() }
        assertEquals(1, backs)
        assertEquals(0, retries) // no retry button while loading

        state = LoadingSurfaceState.Failed("file is damaged")
        compose.waitForIdle()
        compose.onNodeWithText("file is damaged").assertIsDisplayed()
        compose.onNodeWithTag("loading_surface_retry").performTouchInput { click() }
        compose.onNodeWithTag("loading_surface_alt").performTouchInput { click() }
        assertEquals(1, retries)
        assertEquals(1, alternatives)

        state = LoadingSurfaceState.Ready
        compose.waitForIdle()
        compose.onNodeWithText("Ready").assertIsDisplayed()
        assertTrue(backs == 1)
    }

    @Test fun failureWithoutRecoveryCallbacksShowsOnlyBack() {
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyLoadingSurface(state = LoadingSurfaceState.Failed("x"), onBack = {})
            }
        }
        compose.onNodeWithTag("loading_surface_back").assertIsDisplayed()
        compose.onAllNodesWithTagCount("loading_surface_retry", 0)
    }

    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onAllNodesWithTagCount(tag: String, expected: Int) {
        assertEquals(expected, onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes().size)
    }
}
