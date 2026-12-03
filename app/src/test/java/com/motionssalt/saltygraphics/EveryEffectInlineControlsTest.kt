package com.motionssalt.saltygraphics

import androidx.compose.ui.test.*
import com.motionssalt.saltygraphics.engine.effect.EffectRegistry
import com.motionssalt.saltygraphics.engine.model.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** W5: every registered effect expands into its generated controls INLINE; no navigation, no dialog, canvas visible. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EveryEffectInlineControlsTest : FillEditorFixture() {
    @Test fun everyRegisteredEffectShowsItsControlsInlineInTheExpandedCard() {
        val layer = Layer(id = "fx", name = "Effect target", type = LayerType.SHAPE, shapeData = ShapeData(width = 80f, height = 80f))
        val defs = EffectRegistry.getAvailableEffects(includeDebug = false)
        assertTrue(defs.size >= 4)
        withEditorFixture(listOf(layer)) { id, repo ->
            fun saved() = runBlocking { repo.getProject(id)!!.findLayerById("fx")!!.effects }
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText(layer.name).performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()
            compose.onNodeWithText("Effects").performClick()
            for (def in defs) {
                val before = saved().size
                compose.onNodeWithTag("add_effect_button").performScrollTo().performClick()
                compose.onNodeWithTag("effect_library_tile_${def.id}").performScrollTo().performClick()
                compose.waitUntil(10000) { saved().size == before + 1 }
                val inst = saved().last()
                assertEquals(def.id, inst.effectId)
                val header = compose.onNodeWithTag("effect_card_${inst.key}_header")
                header.performScrollTo()
                if (compose.onAllNodesWithTag("effect_card_${inst.key}_body").fetchSemanticsNodes().isEmpty()) header.performClick()
                compose.onNodeWithTag("effect_card_${inst.key}_body").assertExists()
                // Inline: the card body holds every control of the definition (by label), still on the stack page.
                for (c in def.controls) {
                    val inBody = compose.onAllNodes(hasText(c.label, substring = true, ignoreCase = true) and
                        hasAnyAncestor(hasTestTag("effect_card_${inst.key}_body")), useUnmergedTree = true).fetchSemanticsNodes()
                    assertTrue("${def.id}: control '${c.label}' must render inline in the expanded card", inBody.isNotEmpty())
                }
                // No navigation happened: still the stack page, canvas visible, no dialog/popup and no separate feature/colour page.
                compose.onNodeWithTag("add_effect_button").assertExists()
                compose.onAllNodesWithTag("scaffold_feature_page").assertCountEquals(0)
                compose.onAllNodesWithTag("scaffold_color_page").assertCountEquals(0)
                compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)
                compose.onNodeWithTag("preview").fetchSemanticsNode().boundsInRoot.let { assertTrue(it.width > 0f && it.height > 0f) }
                // Collapse again so the next iteration stays short.
                compose.onNodeWithTag("effect_card_${inst.key}_header").performScrollTo().performClick()
            }
        }
    }
}
