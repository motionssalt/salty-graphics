package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Confirmation that lives inside the panel (no dialog, no popup). Replaces SaltyConfirmDialog
 * for delete, clear cache and similar actions. Nothing happens until [onConfirm] is tapped.
 */
@Composable
fun SaltyInlineConfirm(
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    cancelLabel: String = "Cancel",
    destructive: Boolean = false
) {
    SaltyCard(modifier = modifier) {
        SaltyText(
            text = message,
            style = SaltyTextStyle.BODY_MEDIUM,
            tone = if (destructive) SaltyTextTone.ERROR else SaltyTextTone.PRIMARY
        )
        SaltyRow(spacing = SaltySpace.SM, justify = SaltyJustify.END, modifier = Modifier.saltyFillMaxWidth()) {
            SaltyOutlinedButton(text = cancelLabel, onClick = onCancel)
            SaltyButton(text = confirmLabel, onClick = onConfirm)
        }
    }
}
