package com.motionssalt.saltygraphics.uikit

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.motionssalt.saltygraphics.uikit.controls.SaltyAspectRatioTile
import com.motionssalt.saltygraphics.uikit.controls.SaltyMediaPickerGrid
import com.motionssalt.saltygraphics.uikit.structure.SaltyLoadingSkeleton
import com.motionssalt.saltygraphics.uikit.structure.SaltyProjectCard
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTheme
import com.motionssalt.saltygraphics.uikit.tokens.SaltyThemeMode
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
class MediaPickerAndSkeletonTest {
    @get:Rule val compose = createComposeRule()

    @Test fun loadingSkeletonRendersExpectedSlots() {
        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                SaltyLoadingSkeleton(columns = 2, count = 4, animated = false)
            }
        }
        compose.onNodeWithTag("salty_loading_skeleton").assertExists()
        compose.onNodeWithTag("salty_skeleton_item_0").assertExists()
        compose.onNodeWithTag("salty_skeleton_item_3").assertExists()
    }

    @Test fun mediaPickerGridShowsLoadingEmptyAndSelectsByPointer() {
        var loading by mutableStateOf(true)
        var items by mutableStateOf<List<Pair<String, Bitmap?>>>(emptyList())
        var selected by mutableStateOf<String?>(null)
        var imported by mutableStateOf(false)

        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                SaltyMediaPickerGrid(
                    media = items,
                    onSelectMedia = { selected = it },
                    onImport = { imported = true },
                    isLoading = loading,
                    animatedSkeleton = false
                )
            }
        }

        compose.onNodeWithTag("salty_loading_skeleton").assertExists()
        loading = false
        compose.waitForIdle()
        compose.onNodeWithText("No images in this project yet").assertExists()
        compose.onNodeWithText("Import from device").performTouchInput { click() }
        assertTrue(imported)

        items = listOf("clips/intro.mp4" to null)
        compose.waitForIdle()
        compose.onNodeWithTag("fill_media_clips/intro.mp4").performTouchInput { click() }
        assertEquals("clips/intro.mp4", selected)
    }

    @Test fun projectCardAndAspectTileRespondToTapAndLongPress() {
        var clicked = 0
        var longClicked = 0
        var aspectPicked = false
        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                SaltyProjectCard(
                    name = "AMV Cut",
                    width = 1080,
                    height = 1920,
                    layerCount = 0,
                    subtitle = "23.976 fps",
                    thumbnailBitmap = null,
                    isSelected = false,
                    isSelectionMode = false,
                    onClick = { clicked++ },
                    onLongClick = { longClicked++ }
                )
                SaltyAspectRatioTile(
                    ratioWidth = 16f,
                    ratioHeight = 9f,
                    displayRatio = "16:9",
                    shortName = "Wide",
                    isSelected = false,
                    onClick = { aspectPicked = true }
                )
            }
        }
        compose.onNodeWithText("AMV Cut").performTouchInput { longClick() }
        compose.onNodeWithText("AMV Cut").performTouchInput { click() }
        compose.onNodeWithText("16:9").performTouchInput { click() }
        assertEquals(1, longClicked)
        assertEquals(1, clicked)
        assertTrue(aspectPicked)
    }
}
