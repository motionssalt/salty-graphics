package com.motionssalt.saltyui.scaffold

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/** Heights of the two fixed regions. They are parameters, never derived from content. */
data class PanelSizing(val panelHeight: Dp = 280.dp, val timelineHeight: Dp = 0.dp) {
    init { require(panelHeight > 0.dp && timelineHeight >= 0.dp) { "Invalid sizing" } }
}

/**
 * The editor frame: top bar, preview, transport, timeline strip, tool strip and a fixed-height
 * bottom panel. Editing UI lives only in [panel]; nothing is ever drawn over [preview], so there
 * is no dialog or popup slot. The panel keeps its height while its content changes.
 */
@Composable
fun SaltyEditorShell(
    sizing: PanelSizing,
    topBar: @Composable () -> Unit,
    preview: @Composable BoxScope.() -> Unit,
    panel: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    transport: (@Composable () -> Unit)? = null,
    timeline: (@Composable () -> Unit)? = null,
    toolStrip: (@Composable () -> Unit)? = null
) {
    Column(modifier.fillMaxSize().background(SaltyTokens.colors.background).testTag("editor_shell")) {
        topBar()
        Box(Modifier.weight(1f).fillMaxWidth().testTag("editor_preview"), content = preview)
        transport?.invoke()
        if (timeline != null && sizing.timelineHeight > 0.dp) {
            Box(Modifier.fillMaxWidth().height(sizing.timelineHeight).testTag("editor_timeline")) { timeline() }
        }
        toolStrip?.invoke()
        Box(Modifier.fillMaxWidth().height(sizing.panelHeight).testTag("editor_panel")) { panel() }
    }
}
