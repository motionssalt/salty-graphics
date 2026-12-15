package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.controls.SaltyRulerSlider
import com.motionssalt.saltygraphics.uikit.controls.SaltySegmentedChips
import com.motionssalt.saltygraphics.uikit.controls.SaltySwitch
import com.motionssalt.saltygraphics.uikit.controls.SegmentChipItem
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTextTone

enum class SaltyMaskOperation(val label: String) {
    ADD("Add"),
    SUBTRACT("Subtract"),
    INTERSECT("Intersect"),
}

data class SaltyMaskRowItem(
    val id: String,
    val label: String,
    val operation: SaltyMaskOperation,
    val featherPx: Float,
    val expansionPx: Float,
    val inverted: Boolean,
    val enabled: Boolean,
)

/**
 * Domain-free mask stack list (DS row 33) with operation chips, feather/expansion ruler sliders,
 * invert toggle, visibility toggle, and delete action.
 */
@Composable
fun SaltyMaskList(
    masks: List<SaltyMaskRowItem>,
    selectedMaskId: String?,
    onSelectMask: (String) -> Unit,
    onOperationChange: (String, SaltyMaskOperation) -> Unit,
    onFeatherPreview: (String, Float) -> Unit,
    onFeatherCommit: (String, Float) -> Unit,
    onExpansionPreview: (String, Float) -> Unit,
    onExpansionCommit: (String, Float) -> Unit,
    onInvertedChange: (String, Boolean) -> Unit,
    onEnabledChange: (String, Boolean) -> Unit,
    onDeleteMask: (String) -> Unit,
    onAddMask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SaltyColumn(
        modifier = modifier.saltyFillMaxWidth().testTag("salty_mask_list"),
        spacing = SaltySpace.SM,
    ) {
        SaltyRow(
            modifier = Modifier.saltyFillMaxWidth(),
            justify = SaltyJustify.SPACE_BETWEEN,
        ) {
            SaltyText("Masks", style = SaltyTextStyle.TITLE_SMALL)
            SaltyOutlinedButton(
                text = "Add Mask",
                icon = SaltyIcons.Add,
                onClick = onAddMask,
                modifier = Modifier.testTag("mask_add_button"),
            )
        }
        if (masks.isEmpty()) {
            SaltyEmptyState(
                message = "No masks on this layer. Tap Add Mask to create one.",
                icon = SaltyIcons.Layers,
                modifier = Modifier.testTag("mask_empty_state"),
            )
        } else {
            masks.forEach { mask ->
                val isSelected = mask.id == selectedMaskId
                SaltyCard(
                    isSelected = isSelected,
                    onClick = { onSelectMask(mask.id) },
                    modifier = Modifier.saltyFillMaxWidth().testTag("mask_row_${mask.id}"),
                ) {
                    SaltyRow(
                        modifier = Modifier.saltyFillMaxWidth(),
                        justify = SaltyJustify.SPACE_BETWEEN,
                    ) {
                        SaltyText(
                            text = mask.label,
                            style = SaltyTextStyle.BODY_MEDIUM,
                            tone = if (mask.enabled) SaltyTextTone.PRIMARY else SaltyTextTone.SECONDARY,
                        )
                        SaltyRow(spacing = SaltySpace.XXS) {
                            SaltyIconButton(
                                icon = if (mask.enabled) SaltyIcons.Visibility else SaltyIcons.VisibilityOff,
                                contentDescription = if (mask.enabled) "Disable mask" else "Enable mask",
                                onClick = { onEnabledChange(mask.id, !mask.enabled) },
                                compact = true,
                                modifier = Modifier.testTag("mask_toggle_${mask.id}"),
                            )
                            SaltyIconButton(
                                icon = SaltyIcons.DeleteForever,
                                contentDescription = "Delete mask",
                                tone = SaltyTextTone.ERROR,
                                onClick = { onDeleteMask(mask.id) },
                                compact = true,
                                modifier = Modifier.testTag("mask_delete_${mask.id}"),
                            )
                        }
                    }
                    SaltySegmentedChips(
                        selected = mask.operation,
                        options = SaltyMaskOperation.entries.map { SegmentChipItem(value = it, label = it.label) },
                        onSelect = { onOperationChange(mask.id, it) },
                        label = "Mode",
                        modifier = Modifier.testTag("mask_mode_${mask.id}"),
                    )
                    SaltyRulerSlider(
                        value = mask.featherPx,
                        onValueChange = { onFeatherPreview(mask.id, it) },
                        onValueCommit = { onFeatherCommit(mask.id, it) },
                        range = 0f..200f,
                        step = 1f,
                        unit = "px",
                        label = "Feather",
                        defaultValue = 0f,
                        modifier = Modifier.testTag("mask_feather_${mask.id}"),
                    )
                    SaltyRulerSlider(
                        value = mask.expansionPx,
                        onValueChange = { onExpansionPreview(mask.id, it) },
                        onValueCommit = { onExpansionCommit(mask.id, it) },
                        range = -200f..200f,
                        step = 1f,
                        unit = "px",
                        label = "Expansion",
                        defaultValue = 0f,
                        modifier = Modifier.testTag("mask_expansion_${mask.id}"),
                    )
                    SaltyRow(
                        modifier = Modifier.saltyFillMaxWidth(),
                        justify = SaltyJustify.SPACE_BETWEEN,
                    ) {
                        SaltyText("Invert mask", style = SaltyTextStyle.BODY_SMALL)
                        SaltySwitch(
                            checked = mask.inverted,
                            onCheckedChange = { onInvertedChange(mask.id, it) },
                            modifier = Modifier.testTag("mask_invert_${mask.id}"),
                        )
                    }
                }
            }
        }
    }
}
