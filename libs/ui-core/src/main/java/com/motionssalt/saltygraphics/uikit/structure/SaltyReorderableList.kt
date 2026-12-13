package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex

/** Pure drag arithmetic, separate so it can be unit tested without a UI. */
object SaltyReorderMath {
    /** Index the dragged row should occupy after moving [offsetPx] from [index]; clamped to the list. */
    fun targetIndex(index: Int, offsetPx: Float, rowHeightPx: Float, count: Int): Int {
        if (rowHeightPx <= 0f || count <= 0) return index
        val steps = Math.round(offsetPx / rowHeightPx)
        return (index + steps).coerceIn(0, count - 1)
    }
}

/**
 * Column whose rows are reordered by dragging the [handle] modifier that each row receives.
 * The list owns no data: [onMove] reports (from, to) and the caller reorders its own state.
 * Rows may differ in content but the drag uses the dragged row's own height as the step.
 * Domain free: usable for layers, effects, masks.
 */
@Composable
fun <T> SaltyReorderableList(
    items: List<T>,
    itemKey: (T) -> Any,
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    row: @Composable (item: T, handle: Modifier) -> Unit,
) {
    val currentItems by rememberUpdatedState(items)
    val currentKey by rememberUpdatedState(itemKey)
    val currentMove by rememberUpdatedState(onMove)
    var dragging by remember { mutableStateOf<Any?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    val heights = remember { mutableStateMapOf<Any, Float>() }
    Column(modifier.testTag("reorder_list")) {
        items.forEach { item ->
            val k = itemKey(item)
            key(k) {
                val isDragging = dragging == k
                Box(
                    Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { heights[k] = it.size.height.toFloat() }
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer { translationY = if (isDragging) offset else 0f }
                        .testTag("reorder_row_$k")
                ) {
                    val handle = Modifier
                        .testTag("reorder_handle_$k")
                        .pointerInput(k) {
                            detectDragGestures(
                                onDragStart = { dragging = k; offset = 0f },
                                onDragEnd = { dragging = null; offset = 0f },
                                onDragCancel = { dragging = null; offset = 0f },
                            ) { change, drag ->
                                change.consume()
                                offset += drag.y
                                val list = currentItems
                                val index = list.indexOfFirst { currentKey(it) == k }
                                val h = heights[k] ?: return@detectDragGestures
                                if (index < 0) return@detectDragGestures
                                val target = SaltyReorderMath.targetIndex(index, offset, h, list.size)
                                if (target != index) {
                                    currentMove(index, target)
                                    offset -= (target - index) * h
                                }
                            }
                        }
                    row(item, handle)
                }
            }
        }
    }
}
