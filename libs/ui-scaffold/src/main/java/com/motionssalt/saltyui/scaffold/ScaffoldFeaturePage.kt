package com.motionssalt.saltyui.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import com.motionssalt.saltygraphics.uikit.controls.SaltyColorPicker
import com.motionssalt.saltygraphics.uikit.controls.SaltyInlineDropdown
import com.motionssalt.saltygraphics.uikit.controls.SaltyProgressSlider
import com.motionssalt.saltygraphics.uikit.controls.SaltyRulerSlider
import com.motionssalt.saltygraphics.uikit.controls.SaltySegmentedChips
import com.motionssalt.saltygraphics.uikit.controls.SaltySwitch
import com.motionssalt.saltygraphics.uikit.controls.SaltyTextField
import com.motionssalt.saltygraphics.uikit.controls.SaltyValueEntryStrip
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconRail
import com.motionssalt.saltygraphics.uikit.structure.SaltyPanelPage
import com.motionssalt.saltygraphics.uikit.structure.SaltyRailItem
import com.motionssalt.saltygraphics.uikit.structure.SaltyRow
import com.motionssalt.saltygraphics.uikit.structure.SaltySection
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * Renders one page of a feature from its declared data. The page never receives or returns a whole
 * document: it reads through lenses and reports [FeatureChange]s. Drags report [onPreview] and a
 * release reports [onCommit]; a cancelled drag reports a null preview so the host can roll back.
 */
@Composable
fun <D> ScaffoldFeaturePage(
    feature: FeatureDefinition<D>,
    pageId: String,
    document: D,
    layerId: String?,
    onCommit: (FeatureChange<D, *>) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onPreview: (FeatureChange<D, *>?) -> Unit = {},
    components: LibraryComponentRegistry = LibraryComponentRegistry.Default
) {
    val page = feature.pages.firstOrNull { it.id == pageId } ?: return
    var colorControlId by remember(feature.id, pageId, layerId) { mutableStateOf<String?>(null) }
    var numericControlId by remember(feature.id, pageId, layerId) { mutableStateOf<String?>(null) }
    var preview by remember(feature.id, pageId, layerId) { mutableStateOf<FeatureChange<D, *>?>(null) }
    val previewCallback by rememberUpdatedState(onPreview)
    val commitCallback by rememberUpdatedState(onCommit)
    fun cancel() { if (preview != null) { preview = null; previewCallback(null) } }
    fun commit(change: FeatureChange<D, *>) { preview = null; commitCallback(change) }
    fun update(change: FeatureChange<D, *>) { preview = change; previewCallback(change) }
    DisposableEffect(feature.id, pageId, layerId) { onDispose { cancel() } }

    val controls = page.sections.flatMap { it.controls }
    val color = controls.firstOrNull { it.id == colorControlId && it.type == BoundControlType.COLOR_PICKER }
    if (color != null) {
        @Suppress("UNCHECKED_CAST") val bound = color as FeatureControlDef<D, Long>
        SaltyPanelPage(bound.label, { cancel(); colorControlId = null }, modifier.testTag("scaffold_color_page")) {
            SaltyColorPicker(
                colorArgb = bound.lens.read(document, layerId),
                onColorChange = { update(bound.change(layerId, it)) },
                onColorCommit = { commit(bound.change(layerId, it)) },
                onColorCancel = { cancel() }
            )
        }
        return
    }
    val numeric = controls.firstOrNull { it.id == numericControlId }
    SaltyPanelPage(page.title, { cancel(); onBack() }, modifier.testTag("scaffold_feature_page"), footer = {
        if (numeric != null) {
            @Suppress("UNCHECKED_CAST") val bound = numeric as FeatureControlDef<D, Float>
            SaltyValueEntryStrip(
                label = bound.label,
                currentValue = bound.lens.read(document, layerId),
                range = bound.range ?: (0f..100f),
                unit = bound.unit.orEmpty(),
                onConfirm = { numericControlId = null; commit(bound.change(layerId, it)) },
                onDismiss = { numericControlId = null }
            )
        }
    }) {
        val railSections = page.sections.filter { it.railIcon != null }
        val useRail = railSections.size >= 2
        var railSelected by remember(feature.id, pageId, layerId) { mutableStateOf(railSections.firstOrNull()?.id) }
        val visible = if (useRail) page.sections.filter { it.railIcon == null || it.id == railSelected } else page.sections
        @Composable fun SectionsBody() {
            visible.forEach { section ->
                SaltySection(title = section.title) {
                    section.controls.forEach { control ->
                        if (control.isVisible?.invoke(document, layerId) != false) {
                            key(feature.id, pageId, layerId, control.id) {
                                val enabled = feature.enabledCondition(document, setOfNotNull(layerId)) &&
                                    control.isEnabled(document, layerId) && control.lens.exists(document, layerId)
                                // A disabled control swallows pointer input and exposes disabled semantics.
                                val stateModifier = if (enabled) Modifier else Modifier.alpha(.38f)
                                    .semantics { disabled() }
                                    .pointerInput(Unit) {
                                        awaitPointerEventScope {
                                            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                                        }
                                    }
                                Box(Modifier.testTag("control_${control.id}").then(stateModifier)) {
                                    @Suppress("UNCHECKED_CAST")
                                    RenderBoundControl(
                                        control = control as FeatureControlDef<D, Any?>,
                                        document = document,
                                        layerId = layerId,
                                        components = components,
                                        onCommit = { if (enabled) commit(it) },
                                        onPreview = { if (enabled) update(it) },
                                        onCancel = { cancel() },
                                        onOpenColor = { if (enabled) colorControlId = control.id },
                                        onOpenValue = { if (enabled) { cancel(); numericControlId = control.id } }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (useRail) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) { SectionsBody() }
                SaltyIconRail(
                    items = railSections.map { SaltyRailItem(it.id, it.title ?: it.id, it.railIcon!!) },
                    selectedId = railSelected,
                    onSelect = { railSelected = it },
                    modifier = Modifier.testTag("scaffold_icon_rail")
                )
            }
        } else {
            SectionsBody()
        }
        page.readouts.forEach { readout ->
            Text(
                readout.text(document, layerId), style = SaltyTokens.typography.bodySmall,
                color = SaltyTokens.colors.textSecondary, modifier = Modifier.testTag("readout_${readout.id}")
            )
        }
    }
}

@Composable
internal fun <D> RenderBoundControl(
    control: FeatureControlDef<D, Any?>,
    document: D,
    layerId: String?,
    components: LibraryComponentRegistry,
    onCommit: (FeatureChange<D, *>) -> Unit,
    onPreview: (FeatureChange<D, *>) -> Unit,
    onCancel: () -> Unit,
    onOpenColor: () -> Unit,
    onOpenValue: () -> Unit
) {
    val current = control.lens.read(document, layerId)
    fun commit(value: Any?) = onCommit(control.change(layerId, value))
    fun preview(value: Any?) = onPreview(control.change(layerId, value))
    when (control.type) {
        BoundControlType.SWITCH -> SaltyRow(label = control.label) { SaltySwitch(current as Boolean, { commit(it) }) }
        BoundControlType.RULER_SLIDER -> SaltyRulerSlider(
            value = current as Float, label = control.label, range = control.range ?: (0f..100f),
            step = control.step ?: 1f, unit = control.unit.orEmpty(), defaultValue = control.defaultValue as Float,
            onValueChange = { preview(it) }, onValueCommit = { commit(it) }, onValueCancel = onCancel,
            onValueClick = onOpenValue
        )
        BoundControlType.PROGRESS_SLIDER -> SaltyProgressSlider(
            value = current as Float, label = control.label, range = control.range ?: (0f..100f),
            step = control.step ?: 1f, unit = control.unit.orEmpty(), defaultValue = control.defaultValue as Float,
            onValueChange = { preview(it) }, onValueCommit = { commit(it) }, onValueCancel = onCancel,
            onValueClick = onOpenValue
        )
        BoundControlType.INLINE_DROPDOWN -> SaltyInlineDropdown(current, control.options.orEmpty(), { commit(it) }, label = control.label)
        BoundControlType.SEGMENTED_CHIPS -> SaltySegmentedChips(current, control.segmentOptions.orEmpty(), { commit(it) }, label = control.label)
        BoundControlType.COLOR_PICKER -> SaltyRow(label = control.label) {
            TextButton(onClick = onOpenColor) {
                Text("#%08X".format(current as Long), color = SaltyTokens.colors.primary)
            }
        }
        BoundControlType.TEXT_FIELD -> SaltyTextField(current as String, { commit(it) }, label = control.label)
        BoundControlType.LIBRARY_COMPONENT -> {
            val id = requireNotNull(control.componentId) { "Library component id required: ${control.id}" }
            val renderer = components.get(id)
            if (renderer != null) renderer.Render(control.label, current, { preview(it) }, { commit(it) })
        }
    }
}
