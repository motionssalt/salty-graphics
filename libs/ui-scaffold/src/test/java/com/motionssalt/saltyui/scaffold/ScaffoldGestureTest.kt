package com.motionssalt.saltyui.scaffold

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.controls.SaltyHaptics
import com.motionssalt.saltygraphics.uikit.tokens.SaltyGraphicsTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/** Every interaction enters through the compose test pointer pipeline, as a finger would. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class ScaffoldGestureTest {
    @get:Rule val compose = createComposeRule()

    private val haptics = mutableListOf<Int>()
    private val oldPerformer = SaltyHaptics.performer

    @Before fun hook() {
        SaltyHaptics.systemHapticsEnabledOverride = true
        SaltyHaptics.performer = { _: View, c: Int -> haptics += c }
    }

    @After fun unhook() {
        SaltyHaptics.performer = oldPerformer
        SaltyHaptics.systemHapticsEnabledOverride = null
    }

    private class Host(controls: List<FeatureControlDef<TestDoc, *>> = listOf(opacityControl(), flipControl())) {
        var doc by mutableStateOf(TestDoc())
        val previews = mutableListOf<Float?>()
        val commits = mutableListOf<String>()
        val feature = testFeature(controls = controls)
    }

    private fun show(host: Host) = compose.setContent {
        SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
            ScaffoldFeaturePage(
                feature = host.feature, pageId = "main", document = host.doc, layerId = "a",
                onCommit = { host.commits += it.label(host.doc); host.doc = it.apply(host.doc) },
                onBack = {},
                onPreview = { host.previews += (it?.value as? Float) }
            )
        }
    }

    @Test fun draggingTheRulerPreviewsThenCommitsOnceAndFiresHaptics() {
        val host = Host(); show(host)
        val track = compose.onNode(hasTestTag("ruler_track") and hasAnyAncestor(hasTestTag("control_opacity")))
        track.performTouchInput { down(center); moveBy(Offset(-80f, 0f), 300); moveBy(Offset(-64f, 0f), 300); up() }
        compose.mainClock.advanceTimeBy(5000)
        compose.waitForIdle()
        assertTrue("preview events while dragging", host.previews.filterNotNull().isNotEmpty())
        assertEquals("exactly one commit for the gesture", 1, host.commits.size)
        assertNotEquals(100f, host.doc.opacity)
        assertTrue(host.doc.opacity in 0f..100f)
        assertTrue("haptic ticks fired through the real slider", haptics.isNotEmpty())
    }

    @Test fun cancelledDragRollsBackAndNeverCommits() {
        val host = Host(); show(host)
        val track = compose.onNode(hasTestTag("ruler_track") and hasAnyAncestor(hasTestTag("control_opacity")))
        track.performTouchInput { down(center); moveBy(Offset(-90f, 0f), 300); cancel() }
        compose.mainClock.advanceTimeBy(5000)
        compose.waitForIdle()
        assertEquals(0, host.commits.size)
        assertEquals(100f, host.doc.opacity, 0f)
        assertEquals("a cancelled drag ends with a null preview so the host rolls back", null, host.previews.lastOrNull())
    }

    @Test fun typedValueOutOfRangeIsRefusedAndInRangeIsCommitted() {
        val host = Host(); show(host)
        compose.onNode(hasTestTag("ruler_value_box") and hasAnyAncestor(hasTestTag("control_opacity"))).performClick()
        compose.onNodeWithText("Range: 0.0..100.0 %").assertExists()
        val field = compose.onNode(androidx.compose.ui.test.hasSetTextAction())
        field.performTextReplacement("150")
        compose.onNodeWithText("OK").assertIsNotEnabled()
        compose.onNodeWithText("OK").performClick()
        assertEquals("out of range: nothing committed, value unchanged", 0, host.commits.size)
        assertEquals(100f, host.doc.opacity, 0f)
        field.performTextReplacement("50")
        compose.onNodeWithText("OK").performClick()
        compose.waitForIdle()
        assertEquals(1, host.commits.size)
        assertEquals(50f, host.doc.opacity, 0f)
        compose.onAllNodes(isDialog()).assertCountEquals(0)
    }

    @Test fun switchTapCommitsAndDisabledControlIgnoresInput() {
        val host = Host(listOf(opacityControl(enabled = { _, _ -> false }), flipControl())); show(host)
        compose.onNode(hasClickAction() and hasAnyAncestor(hasTestTag("control_flip"))).performClick()
        compose.waitForIdle()
        assertEquals(true, host.doc.flip)
        val track = compose.onNode(hasTestTag("ruler_track") and hasAnyAncestor(hasTestTag("control_opacity")))
        track.performTouchInput { down(center); moveBy(Offset(-80f, 0f), 300); up() }
        compose.mainClock.advanceTimeBy(5000)
        compose.waitForIdle()
        assertEquals(100f, host.doc.opacity, 0f)
        assertEquals(1, host.commits.size)
    }

    @Test fun toolGridShowsOnlyEligibleToolsAndReportsTheTappedOne() {
        val cat = testCatalog()
        cat.register(testFeature("look")); cat.register(testFeature("textOnly", kinds = setOf("text")))
        val tapped = mutableListOf<String>()
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                ScaffoldToolPanel(cat, TestDoc(), setOf("a"), setOf("look", "textOnly"), { tapped += it })
            }
        }
        compose.onNodeWithTag("tool_textOnly").assertDoesNotExist()
        compose.onNodeWithTag("tool_look").performClick()
        assertEquals(listOf("look"), tapped)
    }

    @Test fun editorShellPanelKeepsItsHeightWhateverItHolds() {
        var tall by mutableStateOf(false)
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyEditorShell(
                    sizing = PanelSizing(panelHeight = 240.dp, timelineHeight = 96.dp),
                    topBar = {}, preview = { Box(Modifier.fillMaxSize()) },
                    timeline = { Box(Modifier.fillMaxSize()) },
                    panel = { if (tall) androidx.compose.material3.Text("tall\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n") else androidx.compose.material3.Text("short") }
                )
            }
        }
        compose.onNodeWithTag("editor_panel").assertHeightIsEqualTo(240.dp)
        tall = true; compose.waitForIdle()
        compose.onNodeWithTag("editor_panel").assertHeightIsEqualTo(240.dp)
        compose.onNodeWithTag("editor_timeline").assertHeightIsEqualTo(96.dp)
        compose.onAllNodes(isDialog()).assertCountEquals(0)
    }
}

