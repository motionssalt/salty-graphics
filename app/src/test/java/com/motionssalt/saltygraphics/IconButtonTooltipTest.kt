package com.motionssalt.saltygraphics

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconButton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V50 + V51: the shared icon button is icon-only (accessible label, no visible text), a tap runs the action, a long press shows the label. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconButtonTooltipTest {
    @get:Rule val compose = createComposeRule()

    @Test fun iconOnlyWithAccessibleLabelAndTapStillWorks() {
        var taps = 0
        compose.setContent { MaterialTheme { SaltyIconButton(Icons.Default.PhotoFilter, "Rasterize / Merge", { taps++ }) } }
        compose.onNodeWithContentDescription("Rasterize / Merge").assertExists()
        compose.onAllNodes(hasText("Rasterize / Merge")).assertCountEquals(0)
        compose.onNodeWithContentDescription("Rasterize / Merge").performClick()
        compose.runOnIdle { assertEquals(1, taps) }
    }

    @Test fun longPressShowsTheIconName() {
        var taps = 0
        compose.setContent { MaterialTheme { SaltyIconButton(Icons.Default.PhotoFilter, "Rasterize / Merge", { taps++ }) } }
        compose.onNodeWithContentDescription("Rasterize / Merge").performTouchInput { longClick() }
        compose.waitUntil(5000) { compose.onAllNodes(hasText("Rasterize / Merge")).fetchSemanticsNodes().isNotEmpty() }
    }
}
