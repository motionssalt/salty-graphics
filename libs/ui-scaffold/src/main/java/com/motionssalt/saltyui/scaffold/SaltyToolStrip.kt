package com.motionssalt.saltyui.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.structure.SaltyButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyRow
import com.motionssalt.saltygraphics.uikit.structure.SaltySpace
import com.motionssalt.saltygraphics.uikit.structure.SaltyTonalButton
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxWidth

/**
 * Single-row, horizontally scrolling strip of the tools that apply to the current selection
 * (DS row 15). Eligibility and order come only from [catalog] registrations, so a feature that
 * registers itself appears here without any change to the host. Tools not in [availableActions]
 * are absent, not disabled. A tool whose enabledCondition is false is shown disabled.
 */
@Composable
fun <D> SaltyToolStrip(
    catalog: FeatureCatalog<D>,
    document: D,
    selectedIds: Set<String>,
    availableActions: Set<String>,
    onToolClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    activeToolId: String? = null
) {
    val tools = catalog.queryTools(document, selectedIds).filter { it.id in availableActions }
    SaltyRow(
        modifier = modifier.saltyFillMaxWidth().testTag("scaffold_tool_strip"),
        spacing = SaltySpace.SM,
        padding = SaltySpace.SM,
        scrollable = true
    ) {
        tools.forEach { tool ->
            val enabled = tool.enabledCondition(document, selectedIds)
            val tag = Modifier.testTag("toolstrip_${tool.id}")
            if (tool.id == activeToolId) {
                SaltyButton(
                    text = tool.title,
                    onClick = { onToolClick(tool.id) },
                    modifier = tag,
                    enabled = enabled,
                    icon = tool.icon
                )
            } else {
                SaltyTonalButton(
                    text = tool.title,
                    onClick = { onToolClick(tool.id) },
                    modifier = tag,
                    enabled = enabled,
                    icon = tool.icon
                )
            }
        }
    }
}
