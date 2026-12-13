package com.motionssalt.saltygraphics.uikit

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.motionssalt.saltygraphics.uikit.structure.SaltyInlineConfirm
import com.motionssalt.saltygraphics.uikit.structure.SaltyInlineMenu
import com.motionssalt.saltygraphics.uikit.structure.SaltyMenuItem
import com.motionssalt.saltygraphics.uikit.tokens.SaltyGraphicsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/** Real pointer input through the compose test input pipeline (performClick injects touch events). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class InlineWidgetsGestureTest {
    @get:Rule val compose = createComposeRule()

    @Test fun inlineConfirmDoesNothingUntilConfirmIsTapped() {
        var confirmed = 0
        var cancelled = 0
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyInlineConfirm(
                    message = "Delete project?", confirmLabel = "Delete",
                    onConfirm = { confirmed++ }, onCancel = { cancelled++ }, destructive = true
                )
            }
        }
        compose.onNodeWithText("Delete project?").assertExists()
        assertEquals(0, confirmed)
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(1, cancelled)
        assertEquals(0, confirmed)
        compose.onNodeWithText("Delete").performClick()
        assertEquals(1, confirmed)
    }

    @Test fun inlineMenuSelectsTappedItemAndIgnoresDisabledOne() {
        val picked = mutableListOf<String>()
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyInlineMenu(
                    items = listOf(
                        SaltyMenuItem("red", "Red"),
                        SaltyMenuItem("blue", "Blue", enabled = false)
                    ),
                    onSelect = { picked += it }
                )
            }
        }
        compose.onNodeWithText("Blue").performClick()
        assertTrue(picked.isEmpty())
        compose.onNodeWithText("Red").performClick()
        assertEquals(listOf("red"), picked)
        assertFalse(picked.contains("blue"))
    }
}
