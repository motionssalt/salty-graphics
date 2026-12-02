package com.motionssalt.saltygraphics.uikit.sublibs.effects

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.motionssalt.saltygraphics.engine.action.ActionIdentity
import com.motionssalt.saltygraphics.engine.effect.*
import com.motionssalt.saltygraphics.engine.model.Layer
import com.motionssalt.saltygraphics.uikit.controls.SaltyColorPickerPage
import com.motionssalt.saltygraphics.uikit.controls.SaltyRecentColorsRegistry
import com.motionssalt.saltygraphics.uikit.controls.SaltySwitch
import com.motionssalt.saltygraphics.uikit.structure.toBitmap
import com.motionssalt.saltygraphics.uikit.structure.ThumbnailTileItem
import com.motionssalt.saltygraphics.uikit.structure.SaltyThumbnailGrid
import com.motionssalt.saltygraphics.uikit.structure.SaltyReorderableColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyExpandableCard
import com.motionssalt.saltygraphics.uikit.structure.SaltyButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyChip
import com.motionssalt.saltygraphics.uikit.structure.SaltyColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyIcon
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyJustify
import com.motionssalt.saltygraphics.uikit.structure.SaltyPanelPage
import com.motionssalt.saltygraphics.uikit.structure.SaltyRow
import com.motionssalt.saltygraphics.uikit.structure.SaltySectionCard
import com.motionssalt.saltygraphics.uikit.structure.SaltySpace
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextWeight
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxWidth

@Composable
fun SaltyEffectStackPage(
    targetLayer: Layer,
    allLayers: List<Layer>,
    includeDebugEffects: Boolean = false,
    onAddEffect: (EffectInstance) -> Unit,
    onRemoveEffect: (String) -> Unit,
    onUpdateEffect: (ActionIdentity, EffectInstance) -> Unit,
    onClose: () -> Unit,
    wrapInPanelPage: Boolean = false,
    onMoveEffect: ((effectId: String, delta: Int) -> Unit)? = null,
    onToggleEffect: ((effectId: String, enabled: Boolean) -> Unit)? = null,
    onOpenCoreEffect: ((effectId: String) -> Unit)? = null
) {
    val availableEffects = remember(includeDebugEffects) {
        EffectRegistry.getAvailableEffects(includeDebug = includeDebugEffects)
    }
    var activeColorEdit by remember { mutableStateOf<Triple<ControlDefinition, EffectInstance, String>?>(null) }
    // V53 flow state: stack page <-> library page; several rows may be expanded at once (see DECISIONS).
    var showLibrary by remember { mutableStateOf(false) }
    var expanded by remember {
        mutableStateOf(targetLayer.effects.filter { CoreLayerEffects.isCore(it) }.map { it.effectId }.toSet())
    }
    val thumbnails by produceState<Map<String, Bitmap>>(emptyMap(), availableEffects) {
        value = withContext(Dispatchers.Default) {
            val renderer = EffectThumbnailRenderer()
            availableEffects.associate { def ->
                def.id to renderer.thumbnail(def, EffectsFlow.categoryOf(def.id), EffectsFlow.thumbnailRefOf(def.id)).toBitmap()
            }
        }
    }

    val colorEdit = activeColorEdit
    if (colorEdit != null) {
        val (control, instance, effectName) = colorEdit
        val currentColor = instance.getColor(control.id, control.defaultColor)
        SaltyColorPickerPage(
            title = control.label,
            colorArgb = currentColor,
            onPreview = { c ->
                val identity = ActionIdentity("Change", effectName, "${control.label} color")
                val updated = instance.copy(colorParams = instance.colorParams + (control.id to c))
                activeColorEdit = Triple(control, updated, effectName)
                onUpdateEffect(identity, updated)
            },
            onCommit = { c ->
                SaltyRecentColorsRegistry.recordColor(c)
                val identity = ActionIdentity("Change", effectName, "${control.label} color")
                val updated = instance.copy(colorParams = instance.colorParams + (control.id to c))
                onUpdateEffect(identity, updated)
                activeColorEdit = null
            },
            onBack = { activeColorEdit = null },
            presets = SaltyRecentColorsRegistry.recentColors
        )
        return
    }

    if (showLibrary) {
        SaltyPanelPage("Add Effect", onBack = { showLibrary = false }) {
            val groups = EffectsFlow.libraryGroups(availableEffects, targetLayer.effects)
            if (groups.isEmpty()) {
                SaltyText(
                    text = "Every available effect is already on this layer.",
                    style = SaltyTextStyle.BODY_MEDIUM,
                    tone = SaltyTextTone.SECONDARY,
                    modifier = Modifier.testTag("effect_library_empty")
                )
            }
            groups.forEach { group ->
                SaltyText(
                    text = group.category,
                    style = SaltyTextStyle.LABEL_LARGE,
                    tone = SaltyTextTone.SECONDARY,
                    weight = SaltyTextWeight.SEMI_BOLD,
                    modifier = Modifier.testTag("effect_library_category_${group.category}")
                )
                SaltyThumbnailGrid(
                    items = group.effects.map { ThumbnailTileItem(it.id, it.name, thumbnails[it.id]) },
                    tagPrefix = "effect_library_tile",
                    onItemClick = { effectId ->
                        onAddEffect(EffectInstance(effectId = effectId))
                        showLibrary = false
                    }
                )
            }
        }
        return
    }

    val body: @Composable () -> Unit = {
        SaltyColumn(modifier = Modifier.saltyFillMaxWidth(), spacing = SaltySpace.MD) {
            if (!wrapInPanelPage) {
                SaltyRow(
                    modifier = Modifier.saltyFillMaxWidth(),
                    justify = SaltyJustify.SPACE_BETWEEN,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SaltyRow(spacing = SaltySpace.SM, verticalAlignment = Alignment.CenterVertically) {
                        SaltyIcon(Icons.Default.AutoAwesome, tone = SaltyTextTone.ACCENT)
                        SaltyText(
                            text = "Effects (${targetLayer.effects.size})",
                            style = SaltyTextStyle.TITLE_MEDIUM,
                            tone = SaltyTextTone.ACCENT,
                            weight = SaltyTextWeight.BOLD
                        )
                    }
                    SaltyIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = "Close",
                        tone = SaltyTextTone.SECONDARY,
                        onClick = onClose
                    )
                }
            }

            SaltyButton(
                text = "Add Effect",
                icon = Icons.Default.Add,
                onClick = { showLibrary = true },
                fillWidth = true,
                modifier = Modifier.testTag("add_effect_button")
            )

            val stack = targetLayer.effects.filter { EffectRegistry.getEffectDefinition(it.effectId) != null }
            if (stack.isEmpty()) {
                SaltyText(
                    text = "No effects yet. Tap Add Effect to browse the library.",
                    style = SaltyTextStyle.BODY_MEDIUM,
                    tone = SaltyTextTone.SECONDARY,
                    modifier = Modifier.testTag("effect_stack_empty")
                )
            } else {
                SaltyReorderableColumn(
                    items = stack,
                    key = { it.effectId },
                    tagPrefix = "effect",
                    onReorder = { effectId, toIndex ->
                        val full = targetLayer.effects
                        val from = full.indexOfFirst { it.effectId == effectId }
                        val to = full.indexOfFirst { it.effectId == stack[toIndex].effectId }
                        if (from >= 0 && to >= 0 && from != to) onMoveEffect?.invoke(effectId, to - from)
                    }
                ) { effectInstance, _, handle ->
                    val definition = requireNotNull(EffectRegistry.getEffectDefinition(effectInstance.effectId))
                    val isCore = CoreLayerEffects.isCore(effectInstance)
                    SaltyExpandableCard(
                        title = definition.name,
                        expanded = effectInstance.effectId in expanded,
                        onToggle = { expanded = EffectsFlow.toggleExpanded(expanded, effectInstance.effectId) },
                        tag = "effect_card_${effectInstance.effectId}",
                        dimmed = !effectInstance.isEnabled,
                        leading = { if (onMoveEffect != null) handle() },
                        trailing = {
                            SaltyRow(spacing = SaltySpace.XS, verticalAlignment = Alignment.CenterVertically) {
                                if (onToggleEffect != null) {
                                    SaltySwitch(
                                        checked = effectInstance.isEnabled,
                                        onCheckedChange = { onToggleEffect(effectInstance.effectId, it) },
                                        modifier = Modifier.testTag("effect_switch_${effectInstance.effectId}")
                                    )
                                }
                                SaltyIconButton(
                                    icon = Icons.Default.Close,
                                    contentDescription = "Remove ${definition.name}",
                                    tone = SaltyTextTone.ERROR,
                                    onClick = { onRemoveEffect(effectInstance.effectId) }
                                )
                            }
                        }
                    ) {
                        if (isCore && onOpenCoreEffect != null) {
                            SaltyChip(
                                label = "Edit ${definition.name}",
                                selected = false,
                                onClick = { onOpenCoreEffect(effectInstance.effectId) }
                            )
                        }
                        if (!isCore) definition.controls.forEach { control ->
                            SaltyEffectControlRow(
                                control = control,
                                instance = effectInstance,
                                effectName = definition.name,
                                allLayers = allLayers,
                                onValueChange = onUpdateEffect,
                                onOpenColorPicker = {
                                    activeColorEdit = Triple(control, effectInstance, definition.name)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (wrapInPanelPage) {
        SaltyPanelPage("Effects", onBack = onClose) {
            body()
        }
    } else {
        SaltySectionCard { body() }
    }
}

