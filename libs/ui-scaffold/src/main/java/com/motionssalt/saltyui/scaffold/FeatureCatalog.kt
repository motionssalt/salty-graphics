package com.motionssalt.saltyui.scaffold

import androidx.compose.runtime.mutableStateListOf

/**
 * Registry of features for a document type [D]. Features register data; the scaffold renders it.
 * [kindOf] maps a selected item id to its opaque kind (null when the item no longer exists).
 */
open class FeatureCatalog<D>(
    private val kindOf: (D, String) -> String?,
    private val components: LibraryComponentRegistry = LibraryComponentRegistry.Default
) {
    // Snapshot-backed and ordered so runtime registration shows up at once and keeps its order.
    private val features = mutableStateListOf<FeatureDefinition<D>>()

    fun register(feature: FeatureDefinition<D>) {
        require(feature.id.isNotBlank()) { "Feature id is required" }
        require(feature.title.isNotBlank()) { "Feature title is required: ${feature.id}" }
        require(feature.pages.map { it.id }.distinct().size == feature.pages.size) { "Duplicate page id: ${feature.id}" }
        require(feature.defaultPageId == null || feature.pages.any { it.id == feature.defaultPageId }) {
            "Default page does not exist: ${feature.id}"
        }
        for (page in feature.pages) {
            require(page.id.isNotBlank() && page.title.isNotBlank()) { "Page metadata is required: ${feature.id}" }
            require(page.sections.map { it.id }.distinct().size == page.sections.size) { "Duplicate section id: ${page.id}" }
            require(page.readouts.all { it.id.isNotBlank() } && page.readouts.map { it.id }.distinct().size == page.readouts.size) {
                "Invalid readout id: ${page.id}"
            }
            val controls = page.sections.flatMap { it.controls }
            require(controls.map { it.id }.distinct().size == controls.size) { "Duplicate control id: ${page.id}" }
            require(page.sections.all { it.id.isNotBlank() }) { "Section id is required" }
            for (c in controls) validate(c)
        }
        val at = features.indexOfFirst { it.id == feature.id }
        if (at < 0) features.add(feature) else features[at] = feature
    }

    private fun validate(c: FeatureControlDef<D, *>) {
        require(c.id.isNotBlank() && c.label.isNotBlank()) { "Control metadata is required" }
        require(c.defaultValue != null) { "Default value is required: ${c.id}" }
        c.range?.let { r ->
            require(r.start.isFinite() && r.endInclusive.isFinite() && r.start <= r.endInclusive) { "Invalid range: ${c.id}" }
        }
        c.step?.let { require(it.isFinite() && it > 0f) { "Invalid step: ${c.id}" } }
        val dv = c.defaultValue
        val ok = when (c.type) {
            BoundControlType.SWITCH -> dv is Boolean
            BoundControlType.RULER_SLIDER, BoundControlType.PROGRESS_SLIDER -> dv is Float
            BoundControlType.COLOR_PICKER -> dv is Long
            BoundControlType.TEXT_FIELD -> dv is String
            BoundControlType.INLINE_DROPDOWN -> !c.options.isNullOrEmpty()
            BoundControlType.SEGMENTED_CHIPS -> !c.segmentOptions.isNullOrEmpty()
            BoundControlType.LIBRARY_COMPONENT -> !c.componentId.isNullOrBlank() && components.contains(c.componentId)
        }
        require(ok) { "Default or options do not match control type: ${c.id}" }
        if (dv is Float) require(dv.isFinite() && (c.range == null || dv in c.range)) { "Default outside range: ${c.id}" }
        if (c.type == BoundControlType.INLINE_DROPDOWN) require(c.options.orEmpty().any { it.value == dv }) { "Default is not an option: ${c.id}" }
        if (c.type == BoundControlType.SEGMENTED_CHIPS) require(c.segmentOptions.orEmpty().any { it.value == dv }) { "Default is not an option: ${c.id}" }
    }

    fun unregister(featureId: String) { features.removeAll { it.id == featureId } }

    fun getAllFeatures(): List<FeatureDefinition<D>> = features.toList()

    fun getFeature(id: String): FeatureDefinition<D>? = features.firstOrNull { it.id == id }

    /** Tools that apply to the current selection, in registration order. */
    fun queryTools(document: D, selectedIds: Set<String>): List<FeatureDefinition<D>> {
        val kinds = selectedIds.mapNotNull { id -> kindOf(document, id)?.let { id to it } }
        val hasSelection = kinds.isNotEmpty()
        val validIds = kinds.map { it.first }.toSet()
        return features.filter { f ->
            val placementOk = when (f.placement) {
                ToolPlacement.ALWAYS -> true
                ToolPlacement.NO_SELECTION -> !hasSelection
                ToolPlacement.LAYER_SELECTED -> hasSelection
            }
            val kindOk = f.supportedKinds.isEmpty() || (hasSelection && kinds.all { it.second in f.supportedKinds })
            placementOk && kindOk && f.visibleCondition(document, validIds)
        }
    }
}
