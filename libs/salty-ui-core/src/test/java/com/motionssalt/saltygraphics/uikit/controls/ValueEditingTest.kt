package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.swipe
import androidx.compose.ui.geometry.Offset
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Value editing through real Compose input: ruler drag and tap-to-type with refusal. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ValueEditingTest {
    @get:Rule val compose = createComposeRule()

    private val originalPerformer = SaltyHaptics.performer

    @After fun restoreHaptics() {
        SaltyHaptics.performer = originalPerformer
        SaltyHaptics.systemHapticsEnabledOverride = null
    }

    @Test fun draggingTheRulerLeftIncreasesTheValueTicksAndCommits() {
        var ticks = 0
        SaltyHaptics.systemHapticsEnabledOverride = true
        SaltyHaptics.performer = { _, _ -> ticks++ }
        var value by mutableFloatStateOf(0f)
        var commits = 0
        compose.setContent {
            SaltyRulerSlider(
                value = value,
                onValueChange = { value = it },
                onValueCommit = { value = it; commits++ },
                range = -100f..100f,
            )
        }
        compose.onNodeWithTag("ruler_track").performTouchInput {
            swipe(Offset(width * 0.8f, centerY), Offset(width * 0.2f, centerY), durationMillis = 800)
        }
        compose.waitForIdle()
        assertTrue("value should have increased, was $value", value > 1f)
        assertTrue("value must stay in range, was $value", value <= 100f)
        assertTrue("no haptic tick during the drag", ticks > 0)
        assertEquals(1, commits)
    }

    @Test fun draggingPastTheEndStopsAtTheLimit() {
        var value by mutableFloatStateOf(8f)
        compose.setContent {
            SaltyRulerSlider(value = value, onValueChange = { value = it }, range = 0f..10f)
        }
        compose.onNodeWithTag("ruler_track").performTouchInput {
            swipe(Offset(width * 0.95f, centerY), Offset(width * 0.05f, centerY), durationMillis = 800)
        }
        compose.waitForIdle()
        assertEquals(10f, value, 0.001f)
    }

    @Test fun outOfRangeTextCannotBeConfirmed() {
        val confirmed = mutableListOf<Float>()
        compose.setContent {
            SaltyValueEntryStrip("Opacity", 20f, 0f..100f, onConfirm = { confirmed += it }, onDismiss = {})
        }
        val field = compose.onNode(hasSetTextAction())
        for (bad in listOf("150", "-1", "abc", "", "NaN", "Infinity")) {
            field.performTextReplacement(bad)
            compose.onNodeWithText("OK").assertIsNotEnabled()
            compose.onNodeWithText("OK").performClick()
        }
        compose.waitForIdle()
        assertTrue("refused input was confirmed: $confirmed", confirmed.isEmpty())

        field.performTextReplacement("50")
        compose.onNodeWithText("OK").assertIsEnabled()
        compose.onNodeWithText("OK").performClick()
        compose.waitForIdle()
        assertEquals(listOf(50f), confirmed)
    }

    @Test fun validationBoundsAreInclusive() {
        assertTrue(ValueValidation.isValidNumericInput("0", 0f..100f))
        assertTrue(ValueValidation.isValidNumericInput(" 100 ", 0f..100f))
        assertFalse(ValueValidation.isValidNumericInput("100.001", 0f..100f))
    }
}
