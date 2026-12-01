package com.motionssalt.saltygraphics

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.motionssalt.saltygraphics.uikit.controls.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V33: colour maths, swatch rules and the modern picker layout (tabs, ring label, rail, swatch view). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ModernColorPickerTest {
    @get:Rule val compose = createComposeRule()

    @Test fun hsvRoundTripsPrimaryAndSecondaryColours() {
        for (c in listOf(0xFFFF0000L, 0xFF00FF00L, 0xFF0000FFL, 0xFFFFFF00L, 0xFF00F0FFL, 0xFF808080L, 0xFF000000L, 0xFFFFFFFFL)) {
            val h = SaltyColorMath.argbToHsv(c)
            assertEquals("round trip $c", c, SaltyColorMath.hsvToArgb(h[0], h[1], h[2], 1f))
        }
    }

    @Test fun alphaIsKeptInTheHexAndPercentLabels() {
        val c = SaltyColorMath.hsvToArgb(120f, 1f, 1f, 0.5f)
        assertEquals("#00FF00", SaltyColorMath.hexRgb(c))
        assertEquals("(50%)", SaltyColorMath.alphaPercentLabel(c))
        assertEquals("#00FF00 (50%)", SaltyColorMath.swatchHeader(c))
    }

    @Test fun hueRingAnglesAreClockwiseFromRight() {
        assertEquals(0f, SaltyColorMath.hueFromOffset(1f, 0f), 0.01f)
        assertEquals(90f, SaltyColorMath.hueFromOffset(0f, 1f), 0.01f)
        assertEquals(180f, SaltyColorMath.hueFromOffset(-1f, 0f), 0.01f)
        assertEquals(270f, SaltyColorMath.hueFromOffset(0f, -1f), 0.01f)
    }

    @Test fun swatchesAreNewestFirstDeduplicatedBoundedAndSevenColumns() {
        var s = SaltySwatches(max = 10)
        for (i in 1..12) s = s.add(0xFF000000L + i)
        assertEquals(10, s.colors.size)
        assertEquals(0xFF00000CL, s.colors.first())
        s = s.add(0xFF000005L)
        assertEquals(0xFF000005L, s.colors.first())
        assertEquals(1, s.colors.count { it == 0xFF000005L })
        assertEquals(listOf(7, 3), s.rows().map { it.size })
        assertFalse(s.remove(0xFF000005L).colors.contains(0xFF000005L))
    }

    @Test fun pickerShowsTabsRingLabelRailAndSwitchesToSwatchesWithSave() {
        var tab by mutableStateOf(SaltyFillTab.SOLID)
        var swatches by mutableStateOf(SaltySwatches())
        compose.setContent {
            MaterialTheme {
                SaltyModernColorPicker(
                    colorArgb = 0x8000F0FFL, onColorChange = {}, fillTab = tab, onFillTabChange = { tab = it },
                    swatches = swatches, onSwatchesChange = { swatches = it }
                )
            }
        }
        listOf("fill_tab_none", "fill_tab_solid", "fill_tab_gradient", "fill_tab_image").forEach { compose.onNodeWithTag(it).assertExists() }
        compose.onNodeWithTag("fill_tab_gradient").performClick()
        assertEquals(SaltyFillTab.GRADIENT, tab)
        compose.onNodeWithTag("ring_hex").assertExists()
        compose.onNodeWithTag("ring_alpha").assertExists()
        compose.onNodeWithTag("sv_square").assertExists()
        compose.onNodeWithTag("alpha_rail").assertExists()
        compose.onNodeWithContentDescription("Canvas eyedropper").assertExists()
        compose.onNodeWithContentDescription("Wheel or box picker view").assertExists()
        compose.onNodeWithContentDescription("Saved swatches").performClick()
        compose.onNodeWithTag("swatch_header").assertExists()
        compose.onNodeWithTag("swatch_add").performClick()
        assertEquals(1, swatches.colors.size)
        compose.onAllNodesWithTag("swatch_cell").assertCountEquals(1)
        compose.onAllNodes(isDialog()).assertCountEquals(0)
    }

    @Test fun eyedropperButtonInvokesTheCallback() {
        var hits = 0
        compose.setContent { MaterialTheme { SaltyModernColorPicker(colorArgb = 0xFF112233L, onColorChange = {}, onEyedropper = { hits++ }) } }
        compose.onNodeWithTag("rail_eyedropper").performClick()
        assertEquals(1, hits)
    }
}
