package com.motionssalt.saltygraphics

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.motionssalt.saltygraphics.uikit.controls.*
import com.motionssalt.saltygraphics.uikit.structure.SaltyToastManager
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** W8: long-press a saved swatch to delete it inside the picker panel (no pop-up); a tap still applies the colour. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SwatchDeleteTest {
    @get:Rule val compose = createComposeRule()
    @After fun clear() { SaltyToastManager.clear(); SaltySwatchStore.persistence = null }

    private class FakePrefs(var stored: List<Long> = emptyList()) : SaltySwatchPersistence {
        override fun load() = stored
        override fun save(colors: List<Long>) { stored = colors }
    }

    @Test fun longPressDeletesOneSwatchTapStillAppliesAndNoPopupIsUsed() {
        var swatches by mutableStateOf(SaltySwatches(colors = listOf(0xFFFF0000L, 0xFF00FF00L, 0xFF0000FFL)))
        var applied = emptyList<Long>()
        compose.setContent {
            MaterialTheme {
                SaltyModernColorPicker(
                    colorArgb = 0xFF808080L, onColorChange = { applied = applied + it }, initialView = SaltyPickerView.SWATCHES,
                    swatches = swatches, onSwatchesChange = { swatches = it }
                )
            }
        }
        val cells = compose.onAllNodesWithTag("swatch_cell")
        cells.assertCountEquals(3)
        // Normal tap applies the colour and shows no delete affordance.
        cells[1].performClick()
        compose.waitForIdle()
        assertTrue("tap applies the swatch colour", applied.isNotEmpty() && (applied.last() and 0xFFFFFFFFL) == 0xFF00FF00L)
        compose.onAllNodesWithTag("swatch_delete").assertCountEquals(0)
        assertEquals(3, swatches.colors.size)
        // Long press shows the inline delete badge; nothing is deleted yet, and no dialog/popup appears.
        cells[0].performTouchInput { longClick() }
        compose.onAllNodesWithTag("swatch_delete").assertCountEquals(1)
        compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)
        assertEquals(3, swatches.colors.size)
        // Pressing the badge deletes exactly that preset and shows the corner toast.
        compose.onNodeWithTag("swatch_delete").performClick()
        compose.waitForIdle()
        assertEquals(listOf(0xFF00FF00L, 0xFF0000FFL), swatches.colors)
        compose.onAllNodesWithTag("swatch_delete").assertCountEquals(0)
        assertTrue("toast shown", SaltyToastManager.queue.value.any { it.text == "Preset deleted" })
    }

    @Test fun aTapElsewhereCancelsTheDeleteBadge() {
        var swatches by mutableStateOf(SaltySwatches(colors = listOf(0xFFFF0000L, 0xFF00FF00L)))
        compose.setContent {
            MaterialTheme { SaltyModernColorPicker(colorArgb = 0xFF808080L, onColorChange = {}, initialView = SaltyPickerView.SWATCHES,
                swatches = swatches, onSwatchesChange = { swatches = it }) }
        }
        compose.onAllNodesWithTag("swatch_cell")[0].performTouchInput { longClick() }
        compose.onAllNodesWithTag("swatch_delete").assertCountEquals(1)
        compose.onAllNodesWithTag("swatch_cell")[1].performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("swatch_delete").assertCountEquals(0)
        assertEquals(2, swatches.colors.size)
    }

    @Test fun deletionSurvivesARestart() {
        val disk = FakePrefs()
        SaltySwatchStore.persistence = disk                    // first launch: nothing stored
        SaltySwatchStore.swatches = SaltySwatchStore.swatches.add(0xFF111111L).add(0xFF222222L).add(0xFF333333L)
        assertEquals(3, disk.stored.size)
        SaltySwatchStore.swatches = SaltySwatchStore.swatches.remove(0xFF222222L)   // what the delete badge does
        assertEquals(listOf(0xFF333333L, 0xFF111111L), disk.stored)
        // "Restart": a fresh store instance reading the same disk (persistence re-installed).
        SaltySwatchStore.persistence = null
        SaltySwatchStore.swatches = SaltySwatches()
        SaltySwatchStore.persistence = FakePrefs(disk.stored)
        assertEquals(listOf(0xFF333333L, 0xFF111111L), SaltySwatchStore.swatches.colors)
        assertFalse(SaltySwatchStore.swatches.colors.contains(0xFF222222L))
    }
}
