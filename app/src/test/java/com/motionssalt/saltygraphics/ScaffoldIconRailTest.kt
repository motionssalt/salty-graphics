package com.motionssalt.saltygraphics

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import com.motionssalt.saltygraphics.engine.model.ProjectDocument
import com.motionssalt.saltygraphics.theme.SaltyGraphicsTheme
import com.motionssalt.saltygraphics.uikit.registry.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V35: a page whose sections declare a rail icon gets the vertical icon rail from the scaffold, by registration only. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
class ScaffoldIconRailTest {
    @get:Rule val compose = createEmptyComposeRule()

    private fun feature(withIcons: Boolean): FeatureDefinition {
        val gridPath = DocumentPropertyPath<Boolean>(
            key = "rail.grid", target = "Grid", property = "Visibility",
            read = { d, _ -> d.editorSettings.showGrid },
            write = { d, _, v -> d.updateEditorSettings { it.copy(showGrid = v) } }
        )
        val squarePath = DocumentPropertyPath<Boolean>(
            key = "rail.square", target = "Grid", property = "Square",
            read = { d, _ -> d.editorSettings.isSquareGrid },
            write = { d, _, v -> d.updateEditorSettings { it.copy(isSquareGrid = v) } }
        )
        return FeatureDefinition(
            id = "rail_feature", title = "Rail", icon = Icons.Default.Star,
            placement = ToolPlacement.ALWAYS, defaultPageId = "main",
            pages = listOf(FeaturePageDef(id = "main", title = "Rail page", sections = listOf(
                FeatureSectionDef("a", "Alpha", listOf(
                    FeatureControlDef("sw_a", "Alpha switch", BoundControlType.SWITCH, PropertyBinding(gridPath), defaultValue = false)
                ), railIcon = if (withIcons) Icons.Default.Star else null),
                FeatureSectionDef("b", "Beta", listOf(
                    FeatureControlDef("sw_b", "Beta switch", BoundControlType.SWITCH, PropertyBinding(squarePath), defaultValue = false)
                ), railIcon = if (withIcons) Icons.Default.Check else null)
            )))
        )
    }

    private fun show(def: FeatureDefinition, host: org.robolectric.android.controller.ActivityController<ComponentActivity>) {
        val doc = ProjectDocument(id = "d", name = "n")
        host.get().setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                ScaffoldFeaturePage(def, "main", doc, null, onCommit = {}, onBack = {})
            }
        }
    }

    @Test fun railShowsOneSectionAtATimeAndSwitchesOnTap() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        show(feature(true), host)
        try {
            compose.onNodeWithTag("scaffold_icon_rail").assertIsDisplayed()
            compose.onNodeWithTag("control_sw_a").assertExists()
            compose.onNodeWithTag("control_sw_b").assertDoesNotExist()
            compose.onNodeWithTag("rail_b").performClick()
            compose.onNodeWithTag("control_sw_b").assertExists()
            compose.onNodeWithTag("control_sw_a").assertDoesNotExist()
        } finally { host.pause().stop().destroy() }
    }

    @Test fun pagesWithoutRailIconsKeepEverySectionAndNoRail() {
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        show(feature(false), host)
        try {
            compose.onNodeWithTag("scaffold_icon_rail").assertDoesNotExist()
            compose.onNodeWithTag("control_sw_a").assertExists()
            compose.onNodeWithTag("control_sw_b").assertExists()
        } finally { host.pause().stop().destroy() }
    }
}
