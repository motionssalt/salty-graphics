package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * V35 control design language (library only, no feature layout).
 *
 * Pieces in this file: [SaltyAccordion] and [SaltyChoiceRow] (collapsible categories with a
 * right-aligned checkmark on the active entry), [SaltyIconRail] (compact vertical icon rail for
 * switching sub-categories) and [SaltyStrokeGlyph] (diagram icons for stroke caps and joins).
 * The scrub ruler look (label pill, fixed accent line, value box) lives in SaltyRulerSlider.
 */

/** Collapsible category: header with title, chevron and an optional checkmark when it holds the active entry. */
@Composable
fun SaltyAccordion(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containsActive: Boolean = false,
    tag: String = "accordion_$title",
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, shapes.md)
            .border(1.dp, colors.outlineVariant, shapes.md)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .semantics { contentDescription = if (expanded) "Collapse $title" else "Expand $title" }
                .padding(horizontal = SaltyTokens.spacing.md, vertical = SaltyTokens.spacing.sm)
                .testTag("${tag}_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
        ) {
            Text(
                text = title,
                style = SaltyTokens.typography.titleSmall,
                color = if (containsActive) colors.primary else colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = SaltyTokens.spacing.sm, end = SaltyTokens.spacing.sm, bottom = SaltyTokens.spacing.sm)
                    .testTag("${tag}_body"),
                verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xxs),
                content = content
            )
        }
    }
}

/** One selectable entry inside an accordion: optional leading visual, title, right-aligned checkmark when active. */
@Composable
fun SaltyChoiceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "choice_$title",
    leading: (@Composable () -> Unit)? = null
) {
    val colors = SaltyTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (selected) colors.primary.copy(alpha = 0.12f) else Color.Transparent, SaltyTokens.shapes.sm)
            .clickable(onClick = onClick)
            .padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.xs)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
    ) {
        if (leading != null) leading()
        Text(
            text = title,
            style = SaltyTokens.typography.bodyMedium,
            color = if (selected) colors.primary else colors.textPrimary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = colors.primary,
                modifier = Modifier.testTag("${tag}_check")
            )
        }
    }
}

data class SaltyRailItem(val id: String, val label: String, val icon: ImageVector)

/** Compact vertical icon rail for switching sub-categories (for example stroke width, cap and join, color). */
@Composable
fun SaltyIconRail(
    items: List<SaltyRailItem>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = SaltyTokens.colors
    Column(
        modifier = modifier
            .background(colors.surfaceVariant, SaltyTokens.shapes.pill)
            .padding(SaltyTokens.spacing.xxs)
            .testTag("icon_rail"),
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xxs),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items.forEach { item ->
            val active = item.id == selectedId
            Box(
                modifier = Modifier
                    .background(if (active) colors.primary else Color.Transparent, SaltyTokens.shapes.pill)
                    .clickable { onSelect(item.id) }
                    .padding(SaltyTokens.spacing.sm)
                    .semantics { contentDescription = item.label }
                    .testTag("rail_${item.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = if (active) colors.onPrimary else colors.textSecondary
                )
            }
        }
    }
}

/** Diagram glyphs for stroke caps and joins, drawn with the same stroke they describe. */
enum class SaltyStrokeGlyph { CAP_BUTT, CAP_ROUND, CAP_SQUARE, JOIN_MITER, JOIN_ROUND, JOIN_BEVEL }

@Composable
fun SaltyStrokeGlyphIcon(glyph: SaltyStrokeGlyph, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(SaltyTokens.spacing.glyph)) { drawStrokeGlyph(glyph, tint) }
}

internal fun DrawScope.drawStrokeGlyph(glyph: SaltyStrokeGlyph, tint: Color) {
    val w = size.width
    val h = size.height
    val sw = h * 0.22f
    when (glyph) {
        SaltyStrokeGlyph.CAP_BUTT, SaltyStrokeGlyph.CAP_ROUND, SaltyStrokeGlyph.CAP_SQUARE -> {
            val cap = when (glyph) {
                SaltyStrokeGlyph.CAP_ROUND -> StrokeCap.Round
                SaltyStrokeGlyph.CAP_SQUARE -> StrokeCap.Square
                else -> StrokeCap.Butt
            }
            drawLine(tint, Offset(w * 0.28f, h / 2f), Offset(w * 0.72f, h / 2f), strokeWidth = sw, cap = cap)
        }
        else -> {
            val join = when (glyph) {
                SaltyStrokeGlyph.JOIN_ROUND -> StrokeJoin.Round
                SaltyStrokeGlyph.JOIN_BEVEL -> StrokeJoin.Bevel
                else -> StrokeJoin.Miter
            }
            val path = Path().apply {
                moveTo(w * 0.22f, h * 0.78f)
                lineTo(w * 0.5f, h * 0.24f)
                lineTo(w * 0.78f, h * 0.78f)
            }
            drawPath(path, tint, style = Stroke(width = sw, cap = StrokeCap.Butt, join = join, miter = 10f))
        }
    }
}

/** Compact stacked `X:` / `Y:` readout for 2D position and offset controls. */
@Composable
fun SaltyXYReadout(x: String, y: String, modifier: Modifier = Modifier) {
    val colors = SaltyTokens.colors
    Column(
        modifier = modifier
            .background(colors.surfaceVariant, SaltyTokens.shapes.sm)
            .border(1.dp, colors.outlineVariant, SaltyTokens.shapes.sm)
            .padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.xs)
            .testTag("xy_readout")
    ) {
        Text("X: $x", style = SaltyTokens.typography.labelSmall, color = colors.primary, modifier = Modifier.testTag("xy_readout_x"))
        Text("Y: $y", style = SaltyTokens.typography.labelSmall, color = colors.primary, modifier = Modifier.testTag("xy_readout_y"))
    }
}
