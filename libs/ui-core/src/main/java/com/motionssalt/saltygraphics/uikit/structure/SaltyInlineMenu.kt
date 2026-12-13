package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

data class SaltyMenuItem<T>(
    val id: T,
    val label: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true
)

/**
 * A list of choices that expands inside the panel. Replaces DropdownMenu and long-press popups.
 */
@Composable
fun <T> SaltyInlineMenu(
    items: List<SaltyMenuItem<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    SaltyColumn(modifier = modifier.saltyFillMaxWidth()) {
        items.forEachIndexed { index, item ->
            SaltyRow(
                spacing = SaltySpace.MD,
                modifier = Modifier
                    .saltyFillMaxWidth()
                    .saltyClickable(enabled = item.enabled) { onSelect(item.id) }
                    .saltyPadding(horizontal = SaltySpace.XS, vertical = SaltySpace.SM)
            ) {
                if (item.icon != null) {
                    SaltyIcon(
                        icon = item.icon,
                        tone = if (item.enabled) SaltyTextTone.SECONDARY else SaltyTextTone.DISABLED,
                        size = SaltyIconSize.MD
                    )
                }
                SaltyText(
                    text = item.label,
                    style = SaltyTextStyle.BODY_MEDIUM,
                    tone = if (item.enabled) SaltyTextTone.PRIMARY else SaltyTextTone.DISABLED
                )
            }
            if (index < items.lastIndex) SaltyDivider()
        }
    }
}
