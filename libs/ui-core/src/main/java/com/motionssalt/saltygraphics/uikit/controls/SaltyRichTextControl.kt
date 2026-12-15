package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.TextFieldValue
import com.motionssalt.saltygraphics.uikit.structure.SaltyBadge
import com.motionssalt.saltygraphics.uikit.structure.SaltyChip
import com.motionssalt.saltygraphics.uikit.structure.SaltyColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyJustify
import com.motionssalt.saltygraphics.uikit.structure.SaltyRow
import com.motionssalt.saltygraphics.uikit.structure.SaltySpace
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxWidth

enum class SaltyTextAlignOption(val label: String) {
    START("Start"),
    CENTER("Center"),
    END("End"),
}

/**
 * Selection-aware rich text input control with inline formatting toggles (P5 library addition).
 * Stays inside the fixed bottom editing panel and never opens covering dialogs.
 */
@Composable
fun SaltyRichTextControl(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    isBold: Boolean,
    isItalic: Boolean,
    alignment: SaltyTextAlignOption,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onSelectAlignment: (SaltyTextAlignOption) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Text",
    placeholder: String = "Enter text...",
    scopeLabel: String = if (value.selection.collapsed) "Whole layer" else "Selection",
) {
    SaltyColumn(modifier = modifier.saltyFillMaxWidth(), spacing = SaltySpace.XS) {
        SaltyRow(
            modifier = Modifier.saltyFillMaxWidth(),
            justify = SaltyJustify.SPACE_BETWEEN,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SaltyRow(spacing = SaltySpace.XS, verticalAlignment = Alignment.CenterVertically) {
                SaltyChip(
                    label = "Bold",
                    selected = isBold,
                    onClick = onToggleBold,
                    modifier = Modifier.testTag("rich_text_bold"),
                )
                SaltyChip(
                    label = "Italic",
                    selected = isItalic,
                    onClick = onToggleItalic,
                    modifier = Modifier.testTag("rich_text_italic"),
                )
            }
            SaltyBadge(
                text = scopeLabel,
                tone = if (value.selection.collapsed) SaltyTextTone.SECONDARY else SaltyTextTone.ACCENT,
                modifier = Modifier.testTag("rich_text_scope"),
            )
        }
        SaltyTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            placeholder = placeholder,
            singleLine = false,
            minLines = 2,
            maxLines = 5,
            modifier = Modifier.testTag("rich_text_field"),
        )
        SaltySegmentedChips(
            selected = alignment,
            options = SaltyTextAlignOption.entries.map { SegmentChipItem(value = it, label = it.label) },
            onSelect = onSelectAlignment,
            label = "Alignment",
            modifier = Modifier.testTag("rich_text_align"),
        )
    }
}
