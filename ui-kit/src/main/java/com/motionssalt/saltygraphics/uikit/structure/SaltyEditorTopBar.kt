package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.motionssalt.saltygraphics.engine.render.PreviewQuality
import androidx.compose.ui.platform.LocalView
import com.motionssalt.saltygraphics.uikit.controls.SaltyHaptics
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

@Composable
fun SaltyEditorTopBar(
    previewQuality: PreviewQuality,
    canUndo: Boolean,
    canRedo: Boolean,
    showGrid: Boolean,
    gridSize: Int,
    onNavigateBack: () -> Unit,
    onToggleLayers: () -> Unit,
    onPreviewQualityClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onOpenActionTree: () -> Unit,
    onExportClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onFitToScreen: () -> Unit,
    onReset100Percent: () -> Unit,
    onToggleGrid: () -> Unit,
    onGridSizeChange: (Int) -> Unit,
    onSaveSgClick: () -> Unit = {},
    isCanvasLocked: Boolean = false,
    onToggleCanvasLock: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val view = LocalView.current

    Surface(
        color = colors.surface,
        tonalElevation = SaltyTokens.spacing.toolbar6,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .displayCutoutPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SaltyTokens.spacing.toolbar4, vertical = SaltyTokens.spacing.toolbar4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Group: Back, Layers, View mode, Preview quality
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                SaltyTooltipIconButton(label = "Back", onClick = onNavigateBack, modifier = Modifier.size(SaltyTokens.spacing.toolbar38)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = colors.onSurface)
                }

                SaltyTooltipIconButton(label = "Layers", onClick = onToggleLayers, modifier = Modifier.size(SaltyTokens.spacing.toolbar38)) {
                    Icon(Icons.Default.Layers, contentDescription = "Layers", tint = colors.primary)
                }

                // View Mode Actions (Zoom, Fit, Grid toggle)
                SaltyTooltipIconButton(label = "Zoom In", onClick = { if (!isCanvasLocked) onZoomIn() }, enabled = !isCanvasLocked, modifier = Modifier.size(SaltyTokens.spacing.toolbar36)) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = if (isCanvasLocked) colors.onSurface.copy(alpha = 0.38f) else colors.onSurface)
                }
                SaltyTooltipIconButton(label = "Zoom Out", onClick = { if (!isCanvasLocked) onZoomOut() }, enabled = !isCanvasLocked, modifier = Modifier.size(SaltyTokens.spacing.toolbar36)) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = if (isCanvasLocked) colors.onSurface.copy(alpha = 0.38f) else colors.onSurface)
                }
                SaltyTooltipIconButton(label = "Fit to Screen", onClick = { if (!isCanvasLocked) onFitToScreen() }, enabled = !isCanvasLocked, modifier = Modifier.size(SaltyTokens.spacing.toolbar36)) {
                    Icon(Icons.Default.FitScreen, contentDescription = "Fit to Screen", tint = if (isCanvasLocked) colors.onSurface.copy(alpha = 0.38f) else colors.onSurface)
                }
                SaltyTooltipIconButton(label = "Toggle Grid", onClick = { onToggleGrid() }, modifier = Modifier.size(SaltyTokens.spacing.toolbar36)) {
                    Icon(Icons.Default.GridOn, contentDescription = "Toggle Grid", tint = if (showGrid) colors.primary else colors.onSurfaceVariant)
                }

                // V13: Canvas Lock Toggle
                SaltyTooltipIconButton(label = "Lock Canvas", 
                    onClick = { SaltyHaptics.onKeyToggle(view); onToggleCanvasLock() },
                    modifier = Modifier.size(SaltyTokens.spacing.toolbar38)
                ) {
                    Icon(
                        imageVector = if (isCanvasLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = if (isCanvasLocked) "Unlock Canvas" else "Lock Canvas",
                        tint = if (isCanvasLocked) colors.secondary else colors.onSurfaceVariant
                    )
                }

                // Preview Quality Button: shows only the selected value (e.g. "1/2") with no "Preview" word or extra icon
                Surface(
                    onClick = onPreviewQualityClick,
                    shape = RoundedCornerShape(SaltyTokens.spacing.toolbar6),
                    color = colors.surfaceVariant,
                    modifier = Modifier.padding(start = SaltyTokens.spacing.toolbar4)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.toolbar4)
                    ) {
                        Text(
                            text = previewQuality.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = SaltyTokens.typography.labelSmall.fontSize, fontWeight = FontWeight.Bold),
                            color = colors.primary
                        )
                    }
                }
            }

            // Divider spacer
            Box(
                modifier = Modifier
                    .width(SaltyTokens.spacing.toolbar1)
                    .height(SaltyTokens.spacing.toolbar20)
                    .background(colors.outline)
            )

            // Right Group: Direct Undo/Redo (S13), Action Tree, Export, Settings (T27: redundant 3-dot menu removed)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Always visible Undo button
                SaltyTooltipIconButton(label = "Undo", 
                    onClick = onUndoClick,
                    enabled = canUndo,
                    modifier = Modifier.size(SaltyTokens.spacing.toolbar38)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) colors.onSurface else colors.onSurface.copy(alpha = 0.35f)
                    )
                }

                // Always visible Redo button
                SaltyTooltipIconButton(label = "Redo", 
                    onClick = onRedoClick,
                    enabled = canRedo,
                    modifier = Modifier.size(SaltyTokens.spacing.toolbar38)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) colors.onSurface else colors.onSurface.copy(alpha = 0.35f)
                    )
                }

                // History / Action Tree button
                SaltyTooltipIconButton(label = "Action Tree History", 
                    onClick = onOpenActionTree,
                    modifier = Modifier.size(SaltyTokens.spacing.toolbar38)
                ) {
                    Icon(
                        Icons.Default.AccountTree,
                        contentDescription = "Action Tree History",
                        tint = colors.primary
                    )
                }

                SaltyTooltipIconButton(label = "Export", onClick = onExportClick, modifier = Modifier.size(SaltyTokens.spacing.toolbar38)) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Export", tint = colors.primary)
                }

                SaltyTooltipIconButton(label = "Settings", onClick = onSettingsClick, modifier = Modifier.size(SaltyTokens.spacing.toolbar38)) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = colors.onSurfaceVariant)
                }
            }
        }
    }
}
