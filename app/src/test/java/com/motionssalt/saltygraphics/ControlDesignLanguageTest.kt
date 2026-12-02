package com.motionssalt.saltygraphics

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.engine.model.BlendMode
import com.motionssalt.saltygraphics.engine.model.MaskType
import com.motionssalt.saltygraphics.uikit.controls.SaltyBlendAndMaskPanel
import com.motionssalt.saltygraphics.uikit.controls.SaltyRulerSlider
import com.motionssalt.saltygraphics.uikit.controls.SaltySegmentedChips
import com.motionssalt.saltygraphics.uikit.controls.SegmentChipItem
import com.motionssalt.saltygraphics.uikit.structure.SaltyAccordion
import com.motionssalt.saltygraphics.uikit.structure.SaltyChoiceRow
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconRail
import com.motionssalt.saltygraphics.uikit.structure.SaltyRailItem
import com.motionssalt.saltygraphics.uikit.structure.SaltyXYReadout
import com.motionssalt.saltygraphics.uikit.structure.SaltyStrokeGlyph
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V35: the control design language lives in the library; screens get it by registration only. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
class ControlDesignLanguageTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun rulerHasLabelPillAccentTrackAndTappableValueBox() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        var taps = 0
        host.get().setContent { MaterialTheme { Box(Modifier.requiredSize(400.dp, 80.dp)) {
            SaltyRulerSlider(value = 12f, onValueChange = {}, label = "Size", unit = "px", onValueClick = { taps++ })
        } } }
        try {
            compose.onNodeWithTag("ruler_label_pill").assertIsDisplayed()
            compose.onNodeWithText("Size").assertIsDisplayed()
            compose.onNodeWithTag("ruler_track").assertIsDisplayed()
            compose.onNodeWithTag("ruler_value_box").assertIsDisplayed()
            compose.onNodeWithText("12 px").assertIsDisplayed()
            val pill = compose.onNodeWithTag("ruler_label_pill").fetchSemanticsNode().boundsInRoot
            val track = compose.onNodeWithTag("ruler_track").fetchSemanticsNode().boundsInRoot
            val box = compose.onNodeWithTag("ruler_value_box").fetchSemanticsNode().boundsInRoot
            assertTrue("label pill is left of the ruler", pill.right <= track.left + 1f)
            assertTrue("value box is right of the ruler", box.left >= track.right - 1f)
            compose.onNodeWithTag("ruler_value_box").performClick()
            compose.runOnIdle { assertEquals(1, taps) }
        } finally { host.pause().stop().destroy() }
    }

    @Test fun accordionTogglesAndChoiceRowShowsRightCheckOnlyWhenActive() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        var expanded by mutableStateOf(false)
        var chosen by mutableStateOf("a")
        host.get().setContent { MaterialTheme { Column(Modifier.requiredSize(400.dp, 300.dp)) {
            SaltyAccordion("Darken", expanded, { expanded = !expanded }, containsActive = chosen == "a", tag = "acc") {
                SaltyChoiceRow("Alpha", chosen == "a", { chosen = "a" }, tag = "row_a")
                SaltyChoiceRow("Beta", chosen == "b", { chosen = "b" }, tag = "row_b")
            }
        } } }
        try {
            compose.onNodeWithTag("acc_body").assertDoesNotExist()
            compose.onNodeWithTag("acc_header").performClick()
            compose.onNodeWithTag("acc_body").assertIsDisplayed()
            compose.onNodeWithTag("row_a_check", useUnmergedTree = true).assertIsDisplayed()
            compose.onNodeWithTag("row_b_check", useUnmergedTree = true).assertDoesNotExist()
            compose.onNodeWithTag("row_b").performClick()
            compose.runOnIdle { assertEquals("b", chosen) }
            compose.onNodeWithTag("row_b_check", useUnmergedTree = true).assertIsDisplayed()
            compose.onNodeWithTag("row_a_check", useUnmergedTree = true).assertDoesNotExist()
            compose.onNodeWithTag("acc_header").performClick()
            compose.onNodeWithTag("acc_body").assertDoesNotExist()
        } finally { host.pause().stop().destroy() }
    }

    @Test fun iconRailSelectsSubCategories() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        var selected by mutableStateOf<String?>("width")
        host.get().setContent { MaterialTheme { Box(Modifier.requiredSize(120.dp, 300.dp)) {
            SaltyIconRail(
                items = listOf(
                    SaltyRailItem("width", "Stroke width", Icons.Default.Star),
                    SaltyRailItem("color", "Color", Icons.Default.Check)
                ),
                selectedId = selected, onSelect = { selected = it }
            )
        } } }
        try {
            compose.onNodeWithTag("icon_rail").assertIsDisplayed()
            compose.onNodeWithTag("rail_color").performClick()
            compose.runOnIdle { assertEquals("color", selected) }
            compose.onNodeWithContentDescription("Stroke width").assertExists()
        } finally { host.pause().stop().destroy() }
    }

    @Test fun capAndJoinChipsUseDiagramGlyphsButStayAccessibleAndSelectable() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        var cap by mutableStateOf("ROUND")
        host.get().setContent { MaterialTheme { Box(Modifier.requiredSize(400.dp, 120.dp)) {
            SaltySegmentedChips(
                selected = cap,
                options = listOf(
                    SegmentChipItem("BUTT", "BUTT", glyph = SaltyStrokeGlyph.CAP_BUTT),
                    SegmentChipItem("ROUND", "ROUND", glyph = SaltyStrokeGlyph.CAP_ROUND),
                    SegmentChipItem("SQUARE", "SQUARE", glyph = SaltyStrokeGlyph.CAP_SQUARE)
                ),
                onSelect = { cap = it }
            )
        } } }
        try {
            compose.onNodeWithContentDescription("BUTT").assertIsDisplayed()
            compose.onNodeWithText("BUTT").assertDoesNotExist() // glyph, not a text label
            compose.onNodeWithContentDescription("SQUARE").performClick()
            compose.runOnIdle { assertEquals("SQUARE", cap) }
        } finally { host.pause().stop().destroy() }
    }

    @Test fun blendModesLiveInCategoryAccordionsIncludingCutoutWithThumbnailsAndCheck() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        var mode by mutableStateOf(BlendMode.NORMAL)
        host.get().setContent { MaterialTheme { Box(Modifier.requiredSize(400.dp, 800.dp)) {
            SaltyBlendAndMaskPanel(
                currentBlendMode = mode, currentOpacity = 1f, currentMaskType = MaskType.NONE,
                currentMaskSourceLayerId = null, isMaskInverted = false, allAvailableLayers = emptyList(),
                maskPreviewBitmap = null, onBlendChange = { m, _ -> mode = m }, onMaskChange = { _, _, _, _ -> }, onBack = {}
            )
        } } }
        try {
            compose.onNodeWithTag("blend_category_NORMAL").assertExists()
            compose.onNodeWithTag("blend_category_CUTOUT").assertExists()
            compose.onNodeWithTag("blend_mode_ALPHA_CUTOUT_INWARD").assertDoesNotExist()
            compose.onNodeWithTag("blend_category_CUTOUT_header").performScrollTo().performClick()
            compose.onNodeWithTag("blend_mode_ALPHA_CUTOUT_INWARD").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("blend_mode_ALPHA_CUTOUT_OUTWARD").assertExists()
            compose.onNodeWithTag("blend_mode_ALPHA_CUTOUT_INWARD").performClick()
            compose.runOnIdle { assertEquals(BlendMode.ALPHA_CUTOUT_INWARD, mode) }
            compose.onNodeWithTag("blend_mode_ALPHA_CUTOUT_INWARD_check", useUnmergedTree = true).assertExists()
        } finally { host.pause().stop().destroy() }
    }

    @Test fun xyReadoutStacksXAboveY() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        host.get().setContent { MaterialTheme { Box(Modifier.requiredSize(200.dp, 100.dp)) { SaltyXYReadout("12", "-4") } } }
        try {
            compose.onNodeWithText("X: 12").assertIsDisplayed()
            compose.onNodeWithText("Y: -4").assertIsDisplayed()
            val x = compose.onNodeWithTag("xy_readout_x").fetchSemanticsNode().boundsInRoot
            val y = compose.onNodeWithTag("xy_readout_y").fetchSemanticsNode().boundsInRoot
            assertTrue(y.top >= x.bottom - 1f)
        } finally { host.pause().stop().destroy() }
    }
}
