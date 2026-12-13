package com.motionssalt.saltyui.scaffold

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.motionssalt.saltygraphics.uikit.controls.DropdownOption
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons

/** A tiny document used to prove the scaffold works for any document type. */
data class TestDoc(
    val opacity: Float = 100f,
    val flip: Boolean = false,
    val mode: String = "normal",
    val layers: Map<String, String> = mapOf("a" to "video", "b" to "text")
)

object TestLenses {
    val opacity = PropertyLens<TestDoc, Float>("layer.opacity", { d, _ -> d.opacity }, { d, _, v -> d.copy(opacity = v) })
    val flip = PropertyLens<TestDoc, Boolean>("layer.flip", { d, _ -> d.flip }, { d, _, v -> d.copy(flip = v) })
    val mode = PropertyLens<TestDoc, String>("layer.mode", { d, _ -> d.mode }, { d, _, v -> d.copy(mode = v) })
}

fun opacityControl(enabled: (TestDoc, String?) -> Boolean = { _, _ -> true }) = FeatureControlDef(
    id = "opacity", label = "Opacity", type = BoundControlType.RULER_SLIDER, lens = TestLenses.opacity,
    defaultValue = 100f, range = 0f..100f, step = 1f, unit = "%", isEnabled = enabled
)

fun flipControl() = FeatureControlDef(
    id = "flip", label = "Flip", type = BoundControlType.SWITCH, lens = TestLenses.flip, defaultValue = false
)

fun modeControl() = FeatureControlDef(
    id = "mode", label = "Mode", type = BoundControlType.INLINE_DROPDOWN, lens = TestLenses.mode, defaultValue = "normal",
    options = listOf(DropdownOption("normal", "Normal"), DropdownOption("add", "Add"))
)

fun testFeature(
    id: String = "look", icon: ImageVector = SaltyIcons.Tune, placement: ToolPlacement = ToolPlacement.LAYER_SELECTED,
    kinds: Set<String> = emptySet(), controls: List<FeatureControlDef<TestDoc, *>> = listOf(opacityControl(), flipControl())
) = FeatureDefinition<TestDoc>(
    id = id, title = id.replaceFirstChar { it.uppercase() }, icon = icon, placement = placement, supportedKinds = kinds,
    pages = listOf(FeaturePageDef("main", "Look", listOf(FeatureSectionDef("s", "Basics", controls)))),
    defaultPageId = "main"
)

fun testCatalog() = FeatureCatalog<TestDoc>(kindOf = { d, id -> d.layers[id] }, components = LibraryComponentRegistry())

@Suppress("unused") @Composable fun Marker(text: String) = Text(text)
