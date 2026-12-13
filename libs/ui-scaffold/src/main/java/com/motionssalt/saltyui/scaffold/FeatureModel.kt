package com.motionssalt.saltyui.scaffold

import androidx.compose.ui.graphics.vector.ImageVector
import com.motionssalt.saltygraphics.uikit.controls.DropdownOption
import com.motionssalt.saltygraphics.uikit.controls.SegmentChipItem

/** Where a tool shows up relative to the current selection. */
enum class ToolPlacement { NO_SELECTION, LAYER_SELECTED, ALWAYS }

/**
 * The only control kinds a feature may declare. There is deliberately no CUSTOM kind: a feature
 * declares data, and anything unusual becomes a registered library component (LIBRARY_COMPONENT).
 */
enum class BoundControlType {
    SWITCH, RULER_SLIDER, PROGRESS_SLIDER, INLINE_DROPDOWN, COLOR_PICKER, SEGMENTED_CHIPS, TEXT_FIELD, LIBRARY_COMPONENT
}

/**
 * A typed lens onto one property of a document of type [D]. [write] must copy only this property
 * of the live document it is given (never replace the whole document from a captured snapshot).
 */
class PropertyLens<D, T>(
    val key: String,
    val read: (D, String?) -> T,
    val write: (D, String?, T) -> D,
    val exists: (D, String?) -> Boolean = { _, _ -> true },
    val verb: String? = null
) {
    init { require(key.matches(KEY_PATTERN)) { "Invalid property key: $key" } }

    /** Human readable history label, for example "Increase opacity". */
    fun label(document: D, layerId: String?, value: T): String {
        val old = read(document, layerId)
        val v = verb ?: when {
            value is Boolean -> if (value) "Enable" else "Disable"
            value is Float && old is Float -> if (value >= old) "Increase" else "Decrease"
            else -> "Change"
        }
        return "$v ${key.substringAfterLast('.')}"
    }

    private companion object { val KEY_PATTERN = Regex("[A-Za-z][A-Za-z0-9_.]*") }
}

data class FeatureControlDef<D, T>(
    val id: String,
    val label: String,
    val type: BoundControlType,
    val lens: PropertyLens<D, T>,
    val defaultValue: T,
    val range: ClosedFloatingPointRange<Float>? = null,
    val step: Float? = null,
    val unit: String? = null,
    val options: List<DropdownOption<T>>? = null,
    val segmentOptions: List<SegmentChipItem<T>>? = null,
    val componentId: String? = null,
    val isVisible: ((D, String?) -> Boolean)? = null,
    val isEnabled: (D, String?) -> Boolean = { _, _ -> true }
)

data class FeatureSectionDef<D>(
    val id: String,
    val title: String? = null,
    val controls: List<FeatureControlDef<D, *>>,
    /** When two or more sections of a page declare an icon, the page shows a vertical icon rail. */
    val railIcon: ImageVector? = null
)

data class FeatureReadoutDef<D>(val id: String, val text: (D, String?) -> String)

data class FeaturePageDef<D>(
    val id: String,
    val title: String,
    val sections: List<FeatureSectionDef<D>>,
    val readouts: List<FeatureReadoutDef<D>> = emptyList()
)

data class FeatureDefinition<D>(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val placement: ToolPlacement,
    /** Empty means any kind of selected item. Kinds are opaque strings the host maps from its layer types. */
    val supportedKinds: Set<String> = emptySet(),
    val visibleCondition: (D, Set<String>) -> Boolean = { _, _ -> true },
    val enabledCondition: (D, Set<String>) -> Boolean = { _, _ -> true },
    val defaultPageId: String? = null,
    val pages: List<FeaturePageDef<D>> = emptyList()
)

/**
 * One validated control edit. It carries a lens and a value only; the host applies it to the live
 * document at dispatch time, so a stale recomposition can never overwrite newer edits.
 */
class FeatureChange<D, T> internal constructor(
    private val layerId: String?,
    private val lens: PropertyLens<D, T>,
    val value: T
) {
    val propertyKey: String get() = lens.key
    fun appliesTo(document: D): Boolean = lens.exists(document, layerId)
    fun apply(document: D): D = if (appliesTo(document)) lens.write(document, layerId, value) else document
    fun label(document: D): String = lens.label(document, layerId, value)
}

/** Builds a validated change for [value]; throws for a wrong type, a non-finite or out-of-range number, or an unknown option. */
fun <D, T> FeatureControlDef<D, T>.change(layerId: String?, value: T): FeatureChange<D, T> {
    require(defaultValue!!::class == value!!::class) { "Value type does not match: $id" }
    if (value is Float) require(value.isFinite() && (range == null || value in range)) { "Value outside range: $id" }
    if (type == BoundControlType.INLINE_DROPDOWN) require(options.orEmpty().any { it.value == value }) { "Unknown option: $id" }
    if (type == BoundControlType.SEGMENTED_CHIPS) require(segmentOptions.orEmpty().any { it.value == value }) { "Unknown option: $id" }
    return FeatureChange(layerId, lens, value)
}
