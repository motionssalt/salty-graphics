package com.motionssalt.saltygraphics

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects
import com.motionssalt.saltygraphics.engine.effect.DeepGlowEffect
import com.motionssalt.saltygraphics.engine.model.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * V53: the real Effects flow in the real editor: stack page -> Add Effect -> library -> back to the stack,
 * then toggle, expand/collapse, long-press drag reorder and delete, with no dialog or popup anywhere.
 * Render-path proof that order and enabled state change pixels lives in EffectStackRenderTest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EffectStackFlowTest : FillEditorFixture() {
    private val glow = DeepGlowEffect.ID

    @Test fun addToggleExpandReorderAndDeleteThroughTheRealFlow() {
        val layer = Layer(id = "fx", name = "Effect target", type = LayerType.SHAPE, shapeData = ShapeData(width = 80f, height = 80f))
        withEditorFixture(listOf(layer)) { id, repo ->
            fun saved() = runBlocking { repo.getProject(id)!!.findLayerById("fx")!!.effects }
            fun noWindows() = compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)

            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText(layer.name).performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()
            compose.onNodeWithText("Effects").performClick()
            noWindows()

            // 1. Add Effect opens the library page inside the panel, grouped by category with thumbnail tiles.
            compose.onNodeWithTag("add_effect_button").performClick()
            noWindows()
            compose.onNodeWithTag("effect_library_category_Light & Glow").assertExists()
            compose.onNodeWithTag("effect_library_tile_$glow").assertExists()
            compose.onNodeWithTag("effect_library_tile_${glow}_thumbnail", useUnmergedTree = true).assertExists()
            compose.onNodeWithTag("preview").fetchSemanticsNode().boundsInRoot.let {
                assertTrue("Canvas preview stays visible", it.width > 0f && it.height > 0f)
            }

            // 2. Choosing it adds it and returns to the stack page, collapsed. W1: the stack started empty.
            compose.onNodeWithTag("effect_library_tile_$glow").performClick()
            compose.waitUntil(10000) { saved().any { it.effectId == glow } }
            assertEquals(listOf(glow), saved().map { it.effectId })
            val key = saved().single().key
            compose.waitUntil(10000) { compose.onAllNodesWithTag("effect_card_$key").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("add_effect_button").assertExists()
            compose.onNodeWithTag("effect_card_${key}_body").assertDoesNotExist()

            // 3. Tap to expand shows the generated controls, tap again collapses.
            compose.onNodeWithTag("effect_card_${key}_header").performScrollTo().performClick()
            compose.onNodeWithTag("effect_card_${key}_body").assertExists()
            compose.onNodeWithTag("effect_card_${key}_header").performClick()
            compose.onNodeWithTag("effect_card_${key}_body").assertDoesNotExist()

            // 4. The enable switch changes saved state, twice.
            compose.onNodeWithTag("effect_switch_$key").performScrollTo().performClick()
            compose.waitUntil(10000) { saved().first { it.key == key }.isEnabled.not() }
            compose.onNodeWithTag("effect_switch_$key").performClick()
            compose.waitUntil(10000) { saved().first { it.key == key }.isEnabled }

            // 4b. A plain tap on the handle must not reorder (folded in here: as a separate test it hit an
            // order-dependent AppNotIdleException in the shared Robolectric JVM, see docs/FINDINGS.md).
            val before = saved().map { it.key }
            compose.onNodeWithTag("effect_handle_$key", useUnmergedTree = true).performScrollTo().performTouchInput { click() }
            compose.waitForIdle()
            assertEquals(before, saved().map { it.key })

            // 5. Add a second effect (a Fill instance), then long-press and drag ITS handle to the top:
            // one reorder commit, stack order follows.
            compose.onNodeWithTag("add_effect_button").performScrollTo().performClick()
            compose.onNodeWithTag("effect_library_tile_${CoreLayerEffects.FILL}").performScrollTo().performClick()
            compose.waitUntil(10000) { saved().size == 2 }
            val fillKey = saved().last().key
            assertEquals(listOf(glow, CoreLayerEffects.FILL), saved().map { it.effectId })
            val handle = compose.onNodeWithTag("effect_handle_$fillKey", useUnmergedTree = true)
            handle.performScrollTo()
            handle.performTouchInput { down(center) }
            compose.mainClock.advanceTimeBy(750)
            handle.performTouchInput { moveBy(Offset(0f, -2000f)) }
            compose.waitUntil(5000) { compose.onAllNodesWithTag("effect_drop_indicator").fetchSemanticsNodes().isNotEmpty() }
            handle.performTouchInput { up() }
            compose.waitUntil(10000) { saved().first().key == fillKey }
            assertEquals(listOf(CoreLayerEffects.FILL, glow), saved().map { it.effectId })
            noWindows()

            // 6. Delete removes it from the layer, and the other instance stays.
            compose.onNodeWithContentDescription("Remove Deep Glow").performScrollTo().performClick()
            compose.waitUntil(10000) { saved().none { it.effectId == glow } }
            assertEquals(listOf(CoreLayerEffects.FILL), saved().map { it.effectId })
            noWindows()
        }
    }
}
