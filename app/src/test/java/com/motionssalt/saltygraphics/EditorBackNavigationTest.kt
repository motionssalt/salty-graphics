package com.motionssalt.saltygraphics

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.motionssalt.saltygraphics.engine.render.PreviewQuality
import com.motionssalt.saltygraphics.theme.SaltyGraphicsTheme
import com.motionssalt.saltygraphics.ui.editor.EditorBackAction
import com.motionssalt.saltygraphics.ui.editor.EditorBackPolicy
import com.motionssalt.saltygraphics.uikit.structure.SaltyEditorTopBar
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V44: top-left Back and system back share ONE decision; the real icon calls the handler. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EditorBackNavigationTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private fun resolve(
        error: Boolean = false, panel: Boolean = false, group: String? = null, exiting: Boolean = false
    ) = EditorBackPolicy.resolve(error, panel, group, exiting)

    @Test
    fun policyOrderIsErrorThenPanelsThenGroupThenExit() {
        assertEquals(EditorBackAction.DISMISS_SAVE_ERROR, resolve(error = true, panel = true, group = "g"))
        assertEquals(EditorBackAction.CLOSE_OPEN_PANELS, resolve(panel = true, group = "g"))
        assertEquals(EditorBackAction.LEAVE_GROUP, resolve(group = "g"))
        assertEquals(EditorBackAction.EXIT_EDITOR, resolve())
    }

    @Test
    fun repeatedTapsWhileExitingAreIgnored() {
        assertEquals(EditorBackAction.IGNORE_ALREADY_EXITING, resolve(exiting = true, panel = true, group = "g"))
    }

    @Test
    fun leavingANestedGroupGoesToTheParentNotTheRoot() {
        val crumbs = listOf("g1" to "Outer", "g2" to "Inner")
        assertEquals("g1", EditorBackPolicy.parentGroupId(crumbs))
        assertEquals(null, EditorBackPolicy.parentGroupId(listOf("g1" to "Outer")))
        assertEquals(null, EditorBackPolicy.parentGroupId(emptyList()))
    }

    @Test
    fun topLeftBackIconInvokesTheNavigateBackCallbackOncePerTap() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        try {
            var taps = 0
            host.get().setContent {
                SaltyGraphicsTheme(darkTheme = false, dynamicColor = false) {
                    SaltyEditorTopBar(
                        previewQuality = PreviewQuality.FULL,
                        canUndo = false, canRedo = false, showGrid = false, gridSize = 50,
                        onNavigateBack = { taps++ },
                        onToggleLayers = {}, onPreviewQualityClick = {}, onUndoClick = {}, onRedoClick = {},
                        onOpenActionTree = {}, onExportClick = {}, onSettingsClick = {}, onZoomIn = {},
                        onZoomOut = {}, onFitToScreen = {}, onReset100Percent = {}, onToggleGrid = {},
                        onGridSizeChange = {}
                    )
                }
            }
            compose.waitForIdle()
            compose.onNodeWithContentDescription("Back").assertIsDisplayed().performClick()
            compose.waitForIdle()
            assertEquals(1, taps)
        } finally {
            host.pause().stop().destroy()
        }
    }
}
