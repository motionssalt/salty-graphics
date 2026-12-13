package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

enum class SaltyFillTab(val label: String, val tag: String) {
    NONE("None", "fill_tab_none"), SOLID("Solid color", "fill_tab_solid"),
    GRADIENT("Gradient", "fill_tab_gradient"), IMAGE("Image", "fill_tab_image")
}

enum class SaltyPickerView { WHEEL, BOX, SWATCHES }

/**
 * V33 modern colour picker, a bottom-panel component (never a dialog or full-screen overlay; there is
 * deliberately no expanded mode). Layout: fill-type tabs on top; three columns (HSV square with a
 * reticle, hue ring showing #HEX over (Alpha%), vertical alpha slider); right-side tool rail
 * (eyedropper, wheel/box view, saved swatches); swatch view with a "+" save button and a 7-column grid.
 */
@Composable
fun SaltyModernColorPicker(
    colorArgb: Long,
    onColorChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    fillTab: SaltyFillTab = SaltyFillTab.SOLID,
    onFillTabChange: (SaltyFillTab) -> Unit = {},
    showFillTabs: Boolean = true,
    swatches: SaltySwatches = SaltySwatches(),
    onSwatchesChange: (SaltySwatches) -> Unit = {},
    onEyedropper: () -> Unit = {},
    initialView: SaltyPickerView = SaltyPickerView.WHEEL,
    /** Called once when a gesture (tap, drag release, swatch tap) finishes: one history action per gesture. */
    onColorCommit: (Long) -> Unit = {},
    /** Called when a drag is cancelled so the host can revert the live preview. */
    onColorCancel: () -> Unit = {}
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes
    val spacing = SaltyTokens.spacing
    val latestChange by rememberUpdatedState(onColorChange)
    val latestCommit by rememberUpdatedState(onColorCommit)
    val latestCancel by rememberUpdatedState(onColorCancel)
    var view by remember { mutableStateOf(initialView) }
    // W8: the swatch whose delete badge is showing (set by a long press, cleared by any other action).
    var deleteTarget by remember { mutableStateOf<Long?>(null) }

    val hsv = remember(colorArgb) { SaltyColorMath.argbToHsv(colorArgb) }
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var sat by remember { mutableFloatStateOf(hsv[1]) }
    var value by remember { mutableFloatStateOf(hsv[2]) }
    var alpha by remember { mutableFloatStateOf(((colorArgb ushr 24) and 0xFF) / 255f) }
    var lastEmitted by remember { mutableLongStateOf(colorArgb) }
    // Follow external changes (eyedropper, swatch tap) but not our own emissions, so grey/black keep their hue.
    LaunchedEffect(colorArgb) {
        if (colorArgb != lastEmitted) {
            hue = hsv[0]; sat = hsv[1]; value = hsv[2]; alpha = ((colorArgb ushr 24) and 0xFF) / 255f
            lastEmitted = colorArgb
        }
    }
    fun emit() {
        val c = SaltyColorMath.hsvToArgb(hue, sat, value, alpha)
        lastEmitted = c
        latestChange(c)
    }
    val current = SaltyColorMath.hsvToArgb(hue, sat, value, alpha)
    fun commit() { latestCommit(lastEmitted) }
    var squareHeightPx by remember { mutableIntStateOf(0) }
    val density = androidx.compose.ui.platform.LocalDensity.current

    Column(modifier.fillMaxWidth().testTag("modern_color_picker"), verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        if (showFillTabs) {
            Row(Modifier.fillMaxWidth().testTag("fill_tabs"), horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                SaltyFillTab.entries.forEach { tab ->
                    val active = tab == fillTab
                    Box(
                        Modifier.weight(1f).height(SaltyTokens.spacing.controlHeight).clip(shapes.pill)
                            .background(if (active) colors.primary else colors.surfaceVariant)
                            .clickable { onFillTabChange(tab) }
                            .testTag(tab.tag)
                            .semantics { contentDescription = "Fill type ${tab.label}" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tab.label, color = if (active) colors.onPrimary else colors.onSurface)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                if (view == SaltyPickerView.SWATCHES) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(SaltyColorMath.swatchHeader(current), color = colors.onSurface, modifier = Modifier.testTag("swatch_header"))
                        Box(
                            Modifier.size(SaltyTokens.spacing.touchTargetMin).clip(shapes.pill)
                                .clickable { onSwatchesChange(swatches.add(current)) }
                                .testTag("swatch_add").semantics { contentDescription = "Save swatch" },
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.Add, null, tint = colors.onSurface) }
                    }
                    swatches.rows().forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            row.forEach { sw ->
                                Box(
                                    Modifier.weight(1f).aspectRatio(1f).clip(shapes.sm)
                                        .border(if (deleteTarget == sw) 2.dp else 1.dp, if (deleteTarget == sw) colors.error else colors.outline, shapes.sm)
                                        .pointerInput(sw) {
                                            detectTapGestures(
                                                onTap = {
                                                    deleteTarget = null
                                                    val h = SaltyColorMath.argbToHsv(sw)
                                                    hue = h[0]; sat = h[1]; value = h[2]; alpha = ((sw ushr 24) and 0xFF) / 255f
                                                    emit(); commit()
                                                },
                                                onLongPress = { deleteTarget = sw }
                                            )
                                        }.testTag("swatch_cell")
                                ) {
                                    SaltyCheckerboard(Modifier.fillMaxSize(), squareSizePx = 8f)
                                    Box(Modifier.fillMaxSize().background(Color(sw.toInt())))
                                    if (deleteTarget == sw) {
                                        // Inline delete badge inside the picker's own panel (no pop-up).
                                        Box(
                                            Modifier.align(Alignment.TopEnd).size(20.dp).clip(shapes.pill)
                                                .background(colors.error)
                                                .clickable {
                                                    onSwatchesChange(swatches.remove(sw))
                                                    deleteTarget = null
                                                    com.motionssalt.saltygraphics.uikit.structure.SaltyToastManager.show("Preset deleted")
                                                }
                                                .testTag("swatch_delete").semantics { contentDescription = "Delete preset" },
                                            contentAlignment = Alignment.Center
                                        ) { Icon(Icons.Default.Close, null, tint = colors.onPrimary, modifier = Modifier.size(14.dp)) }
                                    }
                                }
                            }
                            repeat(SaltySwatches.COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                } else {
                    // IntrinsicSize.Min: inside the vertically scrolling panel the rail must still get the row height.
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        // Column 1: saturation / brightness square with reticle
                        Box(
                            Modifier.weight(1f).aspectRatio(1f).onSizeChanged { squareHeightPx = it.height }.clip(shapes.sm).testTag("sv_square")
                                .pointerInput(Unit) {
                                    fun at(p: Offset) {
                                        sat = (p.x / size.width).coerceIn(0f, 1f)
                                        value = 1f - (p.y / size.height).coerceIn(0f, 1f)
                                        emit()
                                    }
                                    detectTapGestures { at(it); commit() }
                                }
                                .pointerInput(Unit) {
                                    fun at(p: Offset) {
                                        sat = (p.x / size.width).coerceIn(0f, 1f)
                                        value = 1f - (p.y / size.height).coerceIn(0f, 1f)
                                        emit()
                                    }
                                    detectDragGestures(onDragStart = { at(it) }, onDragEnd = { commit() }, onDragCancel = { latestCancel() }) { change, _ -> at(change.position) }
                                }
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                val pure = Color(SaltyColorMath.hsvToArgb(hue, 1f, 1f).toInt())
                                drawRect(Brush.horizontalGradient(listOf(Color.White, pure)))
                                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                                val c = Offset(sat * size.width, (1f - value) * size.height)
                                drawCircle(Color.White, 9.dp.toPx(), c, style = Stroke(2.dp.toPx()))
                                drawCircle(Color.Black, 11.dp.toPx(), c, style = Stroke(1.dp.toPx()))
                            }
                        }
                        // Column 2: hue ring with #HEX over (Alpha%)
                        Box(
                            Modifier.weight(1f).aspectRatio(1f).testTag("hue_ring")
                                .pointerInput(Unit) {
                                    fun at(p: Offset) {
                                        hue = SaltyColorMath.hueFromOffset(p.x - size.width / 2f, p.y - size.height / 2f)
                                        emit()
                                    }
                                    detectTapGestures { at(it); commit() }
                                }
                                .pointerInput(Unit) {
                                    fun at(p: Offset) {
                                        hue = SaltyColorMath.hueFromOffset(p.x - size.width / 2f, p.y - size.height / 2f)
                                        emit()
                                    }
                                    detectDragGestures(onDragStart = { at(it) }, onDragEnd = { commit() }, onDragCancel = { latestCancel() }) { change, _ -> at(change.position) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                val stroke = size.minDimension * 0.16f
                                val r = size.minDimension / 2f - stroke / 2f
                                val spectrum = (0..6).map { Color(SaltyColorMath.hsvToArgb(it * 60f, 1f, 1f).toInt()) }
                                drawCircle(Brush.sweepGradient(spectrum, center), r, center, style = Stroke(stroke))
                                val rad = Math.toRadians(hue.toDouble())
                                val knob = Offset(center.x + (r * Math.cos(rad)).toFloat(), center.y + (r * Math.sin(rad)).toFloat())
                                drawCircle(Color.White, stroke / 2f, knob, style = Stroke(2.dp.toPx()))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(SaltyColorMath.hexRgb(current), color = colors.onSurface, modifier = Modifier.testTag("ring_hex"))
                                Text(SaltyColorMath.alphaPercentLabel(current), color = colors.onSurface, modifier = Modifier.testTag("ring_alpha"))
                            }
                        }
                        // Column 3: vertical checkered alpha slider
                        Box(
                            Modifier.width(SaltyTokens.spacing.xl).height(with(density) { squareHeightPx.toDp() }).clip(shapes.sm).testTag("alpha_rail")
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        alpha = 1f - (it.y / size.height).coerceIn(0f, 1f); emit(); commit()
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures(onDragStart = { alpha = 1f - (it.y / size.height).coerceIn(0f, 1f); emit() }, onDragEnd = { commit() }, onDragCancel = { latestCancel() }) { change, _ ->
                                        alpha = 1f - (change.position.y / size.height).coerceIn(0f, 1f); emit()
                                    }
                                }
                        ) {
                            SaltyCheckerboard(Modifier.fillMaxSize(), squareSizePx = 8f)
                            Canvas(Modifier.fillMaxSize()) {
                                val opaque = Color(SaltyColorMath.hsvToArgb(hue, sat, value, 1f).toInt())
                                drawRect(Brush.verticalGradient(listOf(opaque, opaque.copy(alpha = 0f))))
                                val y = (1f - alpha) * size.height
                                drawLine(Color.White, Offset(0f, y), Offset(size.width, y), 3.dp.toPx())
                            }
                        }
                    }
                }
            }
            // Right-side tool rail
            Column(Modifier.testTag("color_tool_rail"), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                RailButton(Icons.Default.Colorize, "Canvas eyedropper", "rail_eyedropper", false) { onEyedropper() }
                RailButton(Icons.Default.Palette, "Wheel or box picker view", "rail_view", view == SaltyPickerView.BOX) {
                    view = if (view == SaltyPickerView.WHEEL) SaltyPickerView.BOX else SaltyPickerView.WHEEL
                }
                RailButton(Icons.Default.GridView, "Saved swatches", "rail_swatches", view == SaltyPickerView.SWATCHES) {
                    view = if (view == SaltyPickerView.SWATCHES) SaltyPickerView.WHEEL else SaltyPickerView.SWATCHES
                }
            }
        }
    }
}

@Composable
private fun RailButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, tag: String, active: Boolean, onClick: () -> Unit) {
    val colors = SaltyTokens.colors
    Box(
        Modifier.size(SaltyTokens.spacing.touchTargetMin).clip(SaltyTokens.shapes.pill)
            .background(if (active) colors.primary else colors.surfaceVariant)
            .clickable(onClick = onClick).testTag(tag).semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = if (active) colors.onPrimary else colors.onSurface) }
}
