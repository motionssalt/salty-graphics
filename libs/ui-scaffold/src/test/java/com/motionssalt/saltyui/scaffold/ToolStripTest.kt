package com.motionssalt.saltyui.scaffold

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.motionssalt.saltygraphics.uikit.tokens.SaltyGraphicsTheme
import org.junit.Assert.assertEquals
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
class ToolStripTest {
    @get:Rule val compose = createComposeRule()

    private fun strip(catalog: FeatureCatalog<TestDoc>, selected: Set<String>, actions: Set<String>, clicks: MutableList<String>) =
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyToolStrip(catalog, TestDoc(), selected, actions, { clicks += it })
            }
        }

    @Test fun showsOnlyToolsThatApplyToTheSelectionAndClicksByPointer() {
        val catalog = testCatalog().apply {
            register(testFeature(id = "look", placement = ToolPlacement.LAYER_SELECTED))
            register(testFeature(id = "add", placement = ToolPlacement.NO_SELECTION))
            register(testFeature(id = "always", placement = ToolPlacement.ALWAYS))
        }
        val clicks = mutableListOf<String>()
        strip(catalog, setOf("a"), setOf("look", "add", "always"), clicks)
        compose.onNodeWithTag("toolstrip_look").assertExists()
        compose.onNodeWithTag("toolstrip_always").assertExists()
        compose.onNodeWithTag("toolstrip_add").assertDoesNotExist()
        compose.onNodeWithTag("toolstrip_look").performClick()
        assertEquals(listOf("look"), clicks)
    }

    @Test fun toolsOutsideAvailableActionsAreAbsentNotDisabled() {
        val catalog = testCatalog().apply { register(testFeature(id = "look")); register(testFeature(id = "more")) }
        strip(catalog, setOf("a"), setOf("look"), mutableListOf())
        compose.onAllNodes(hasTestTag("toolstrip_look")).assertCountEquals(1)
        compose.onNodeWithTag("toolstrip_more").assertDoesNotExist()
    }

    @Test fun disabledToolCannotBeClicked() {
        val f = testFeature(id = "look").copy(enabledCondition = { _, _ -> false })
        val catalog = testCatalog().apply { register(f) }
        val clicks = mutableListOf<String>()
        strip(catalog, setOf("a"), setOf("look"), clicks)
        compose.onNodeWithTag("toolstrip_look").assertIsNotEnabled()
        compose.onNodeWithTag("toolstrip_look").performClick()
        assertEquals(emptyList<String>(), clicks)
    }

    @Test fun aFeatureRegisteredLaterAppearsWithoutChangingTheHost() {
        val catalog = testCatalog()
        var tick by mutableStateOf(0)
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                tick.let { SaltyToolStrip(catalog, TestDoc(), emptySet(), setOf("late"), {}) }
            }
        }
        compose.onNodeWithTag("toolstrip_late").assertDoesNotExist()
        catalog.register(testFeature(id = "late", placement = ToolPlacement.ALWAYS))
        compose.waitForIdle()
        compose.onNodeWithTag("toolstrip_late").assertExists()
    }

    @Test fun activeToolHighlightsWithoutBreakingClicks() {
        val catalog = testCatalog().apply {
            register(testFeature(id = "a", placement = ToolPlacement.ALWAYS))
            register(testFeature(id = "b", placement = ToolPlacement.ALWAYS))
        }
        val clicks = mutableListOf<String>()
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyToolStrip(catalog, TestDoc(), emptySet(), setOf("a", "b"), { clicks += it }, activeToolId = "a")
            }
        }
        compose.onNodeWithTag("toolstrip_a").performClick()
        compose.onNodeWithTag("toolstrip_b").performClick()
        assertEquals(listOf("a", "b"), clicks)
    }
}
