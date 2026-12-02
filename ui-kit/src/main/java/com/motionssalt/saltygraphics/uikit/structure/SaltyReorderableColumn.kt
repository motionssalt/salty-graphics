package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.motionssalt.saltygraphics.engine.effect.EffectsFlow
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * Library drag handle (same glyph and long-press behaviour as the layers panel handle).
 * Press, hold, then drag; [onDrag] receives the vertical delta of each move.
 */
@Composable
fun SaltyDragHandle(
    tag: String,
    contentDescription: String,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val start by rememberUpdatedState(onDragStart)
    val drag by rememberUpdatedState(onDrag)
    val end by rememberUpdatedState(onDragEnd)
    val cancel by rememberUpdatedState(onDragCancel)
    Icon(
        imageVector = Icons.Default.DragHandle,
        contentDescription = contentDescription,
        tint = SaltyTokens.colors.textSecondary,
        modifier = modifier
            .size(32.dp)
            .padding(SaltyTokens.spacing.xs)
            .testTag(tag)
            .pointerInput(Unit) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { start() },
                    onDrag = { change, amount ->
                        change.consume()
                        drag(amount.y)
                    },
                    onDragEnd = { end() },
                    onDragCancel = { cancel() }
                )
            }
    )
}

/**
 * Library column of variable-height rows that can be reordered by dragging each row's handle.
 * Row heights are measured, so collapsed and expanded rows mix correctly. A drag is committed once,
 * on release, through [onReorder] (row key, destination index), so callers record one history action.
 */
@Composable
fun <T> SaltyReorderableColumn(
    items: List<T>,
    key: (T) -> String,
    onReorder: (key: String, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "reorder",
    row: @Composable (item: T, isDragging: Boolean, handle: @Composable () -> Unit) -> Unit
) {
    val colors = SaltyTokens.colors
    val heights = remember { mutableStateMapOf<String, Float>() }
    var draggedKey by remember { mutableStateOf<String?>(null) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val currentItems by rememberUpdatedState(items)
    val currentKey by rememberUpdatedState(key)
    val currentReorder by rememberUpdatedState(onReorder)
    val gapPx = with(LocalDensity.current) { SaltyTokens.spacing.sm.toPx() }

    fun target(): Int {
        val k = draggedKey ?: return -1
        val list = currentItems
        val from = list.indexOfFirst { currentKey(it) == k }
        if (from < 0) return -1
        val rowHeights = list.map { (heights[currentKey(it)] ?: 0f) + gapPx }
        return EffectsFlow.dropIndex(rowHeights, from, dragY)
    }

    fun finish(commit: Boolean) {
        val k = draggedKey
        val to = target()
        val from = currentItems.indexOfFirst { currentKey(it) == k }
        draggedKey = null
        dragY = 0f
        if (commit && k != null && from >= 0 && to >= 0 && to != from) currentReorder(k, to)
    }

    val dropTarget = target()
    val fromIndex = items.indexOfFirst { key(it) == draggedKey }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${tagPrefix}_list")
            .semantics { stateDescription = if (draggedKey != null) "Reordering" else "Order" },
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
    ) {
        items.forEachIndexed { index, item ->
            val k = key(item)
            val dragging = draggedKey == k
            Box(
                Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_row_$k")
                    .onGloballyPositioned { heights[k] = it.size.height.toFloat() }
                    .zIndex(if (dragging) 1f else 0f)
                    .graphicsLayer { translationY = if (dragging) dragY else 0f }
                    .alpha(if (dragging) 0.75f else 1f)
            ) {
                row(item, dragging) {
                    SaltyDragHandle(
                        tag = "${tagPrefix}_handle_$k",
                        contentDescription = "Hold to reorder",
                        onDragStart = { draggedKey = k; dragY = 0f },
                        onDrag = { dy -> if (draggedKey == k) dragY += dy },
                        onDragEnd = { finish(true) },
                        onDragCancel = { finish(false) }
                    )
                }
                if (draggedKey != null && !dragging && dropTarget == index && dropTarget != fromIndex) {
                    Box(
                        Modifier
                            .align(if (dropTarget > fromIndex) Alignment.BottomCenter else Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(colors.primary)
                            .testTag("${tagPrefix}_drop_indicator")
                    )
                }
            }
        }
    }
}

/**
 * Library card with a tappable header (leading slot, chevron, title, trailing slot) that expands to [content].
 * Used for the applied-effects stack; any other expandable list can reuse it.
 */
@Composable
fun SaltyExpandableCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    leading: @Composable () -> Unit = {},
    trailing: @Composable () -> Unit = {},
    content: @Composable SaltyColumnScope.() -> Unit
) {
    SaltyCard(modifier = modifier.testTag(tag), padding = SaltySpace.SM, spacing = SaltySpace.SM) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs)
        ) {
            leading()
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onToggle)
                    .testTag("${tag}_header")
                    .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
                    .padding(vertical = SaltyTokens.spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs)
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = SaltyTokens.colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                SaltyText(
                    text = title,
                    style = SaltyTextStyle.TITLE_MEDIUM,
                    tone = if (dimmed) SaltyTextTone.SECONDARY else SaltyTextTone.ACCENT,
                    maxLines = 1,
                    ellipsis = true
                )
            }
            trailing()
        }
        if (expanded) {
            Column(
                modifier = Modifier.fillMaxWidth().testTag("${tag}_body"),
                verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
            ) {
                SaltyColumnScope(this).content()
            }
        }
    }
}
