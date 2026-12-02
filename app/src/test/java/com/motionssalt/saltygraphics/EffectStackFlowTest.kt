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

            // 2. Choosing it adds it and returns to the stack page, collapsed.
            compose.onNodeWithTag("effect_library_tile_$glow").performClick()
            compose.waitUntil(10000) { saved().any { it.effectId == glow } }
            compose.waitUntil(10000) { compose.onAllNodesWithTag("effect_card_$glow").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("add_effect_button").assertExists()
            compose.onNodeWithTag("effect_card_${glow}_body").assertDoesNotExist()
            assertEquals(listOf(CoreLayerEffects.FILL, CoreLayerEffects.BORDER, CoreLayerEffects.SHADOW, glow), saved().map { it.effectId })

            // 3. Tap to expand shows the generated controls, tap again collapses.
            compose.onNodeWithTag("effect_card_${glow}_header").performScrollTo().performClick()
            compose.onNodeWithTag("effect_card_${glow}_body").assertExists()
            compose.onNodeWithTag("effect_card_${glow}_header").performClick()
            compose.onNodeWithTag("effect_card_${glow}_body").assertDoesNotExist()

            // 4. The enable switch changes saved state, twice.
            compose.onNodeWithTag("effect_switch_$glow").performScrollTo().performClick()
            compose.waitUntil(10000) { saved().first { it.effectId == glow }.isEnabled.not() }
            compose.onNodeWithTag("effect_switch_$glow").performClick()
            compose.waitUntil(10000) { saved().first { it.effectId == glow }.isEnabled }

            // 5. Long-press and drag the handle to the top: one reorder commit, stack order follows.
            val handle = compose.onNodeWithTag("effect_handle_$glow", useUnmergedTree = true)
            handle.performScrollTo()
            handle.performTouchInput { down(center) }
            compose.mainClock.advanceTimeBy(750)
            handle.performTouchInput { moveBy(Offset(0f, -2000f)) }
            compose.waitUntil(5000) { compose.onAllNodesWithTag("effect_drop_indicator").fetchSemanticsNodes().isNotEmpty() }
            handle.performTouchInput { up() }
            compose.waitUntil(10000) { saved().first().effectId == glow }
            assertEquals(listOf(glow, CoreLayerEffects.FILL, CoreLayerEffects.BORDER, CoreLayerEffects.SHADOW), saved().map { it.effectId })
            noWindows()

            // 6. Delete removes it from the layer.
            compose.onNodeWithContentDescription("Remove Deep Glow").performScrollTo().performClick()
            compose.waitUntil(10000) { saved().none { it.effectId == glow } }
            noWindows()
        }
    }

    @Test fun plainTapOnTheHandleDoesNotReorder() {
        val layer = Layer(id = "fx", name = "Tap target", type = LayerType.SHAPE, shapeData = ShapeData(width = 80f, height = 80f))
        withEditorFixture(listOf(layer)) { id, repo ->
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText(layer.name).performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()
            compose.onNodeWithText("Effects").performClick()
            compose.onNodeWithTag("add_effect_button").performClick()
            compose.onNodeWithTag("effect_library_tile_$glow").performClick()
            compose.waitUntil(10000) { runBlocking { repo.getProject(id)!!.findLayerById("fx")!!.effects.any { it.effectId == glow } } }
            val before = runBlocking { repo.getProject(id)!!.findLayerById("fx")!!.effects.map { it.effectId } }
            compose.onNodeWithTag("effect_handle_$glow", useUnmergedTree = true).performScrollTo().performTouchInput { click() }
            compose.waitForIdle()
            assertEquals(before, runBlocking { repo.getProject(id)!!.findLayerById("fx")!!.effects.map { it.effectId } })
        }
    }
}
