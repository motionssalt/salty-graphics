package com.motionssalt.saltyui.scaffold

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.structure.SaltyPanelPage
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/** Panel-native chooser: shared header plus a fixed three-column tool grid driven by registrations. */
@Composable
fun <D> ScaffoldToolPicker(
    title: String,
    catalog: FeatureCatalog<D>,
    document: D,
    availableActions: Set<String>,
    onChoose: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    selectedIds: Set<String> = emptySet()
) {
    SaltyPanelPage(title, onBack, modifier.testTag("scaffold_tool_picker"), scrollable = false) {
        ScaffoldToolPanel(catalog, document, selectedIds, availableActions, onChoose)
    }
}

/** Fixed three-column tool surface. Eligibility and order come from registrations only. */
@Composable
fun <D> ScaffoldToolPanel(
    catalog: FeatureCatalog<D>,
    document: D,
    selectedIds: Set<String>,
    availableActions: Set<String>,
    onToolClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tiles = catalog.queryTools(document, selectedIds).filter { it.id in availableActions }
    Column(
        modifier.testTag("scaffold_tool_panel").fillMaxSize()
            .padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs)
    ) {
        tiles.chunked(3).forEach { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs)) {
                row.forEach { tool ->
                    FilledTonalButton(
                        onClick = { onToolClick(tool.id) },
                        enabled = tool.enabledCondition(document, selectedIds),
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("tool_${tool.id}"),
                        contentPadding = PaddingValues(SaltyTokens.spacing.xxs)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(tool.icon, null)
                            Text(tool.title, style = SaltyTokens.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
