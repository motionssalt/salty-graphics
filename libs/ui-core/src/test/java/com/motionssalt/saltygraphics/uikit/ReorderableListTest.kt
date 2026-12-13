package com.motionssalt.saltygraphics.uikit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.structure.SaltyReorderMath
import com.motionssalt.saltygraphics.uikit.structure.SaltyReorderableList
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.tokens.SaltyGraphicsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/** Row drag enters through the compose test pointer pipeline, as a finger would. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class ReorderableListTest {
    @get:Rule val compose = createComposeRule()

    @Test fun targetIndexRoundsAndClamps() {
        assertEquals(1, SaltyReorderMath.targetIndex(0, 60f, 48f, 3))
        assertEquals(0, SaltyReorderMath.targetIndex(0, 20f, 48f, 3))
        assertEquals(2, SaltyReorderMath.targetIndex(0, 500f, 48f, 3))
        assertEquals(0, SaltyReorderMath.targetIndex(1, -500f, 48f, 3))
        assertEquals(1, SaltyReorderMath.targetIndex(1, 10f, 0f, 3))
    }

    @Test fun draggingTheHandleByPointerReordersTheRows() {
        var order by mutableStateOf(listOf("A", "B", "C"))
        val moves = mutableListOf<Pair<Int, Int>>()
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyReorderableList(
                    items = order, itemKey = { it },
                    onMove = { from, to ->
                        moves += from to to
                        order = order.toMutableList().also { it.add(to, it.removeAt(from)) }
                    },
                ) { item, handle ->
                    Box(Modifier.fillMaxWidth().height(48.dp)) {
                        Box(handle.height(48.dp).fillMaxWidth()) { SaltyText(item) }
                    }
                }
            }
        }
        compose.onNodeWithTag("reorder_handle_A").performTouchInput {
            down(center)
            moveBy(Offset(0f, 30f), 100)
            moveBy(Offset(0f, 30f), 100)
            up()
        }
        compose.waitForIdle()
        assertEquals(listOf("B", "A", "C"), order)
        assertEquals(listOf(0 to 1), moves)
    }

    @Test fun aShortDragBelowHalfARowDoesNotReorder() {
        var order by mutableStateOf(listOf("A", "B", "C"))
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyReorderableList(items = order, itemKey = { it }, onMove = { f, t ->
                    order = order.toMutableList().also { it.add(t, it.removeAt(f)) }
                }) { item, handle -> Box(handle.fillMaxWidth().height(48.dp)) { SaltyText(item) } }
            }
        }
        compose.onNodeWithTag("reorder_handle_B").performTouchInput {
            down(center); moveBy(Offset(0f, 12f), 100); up()
        }
        compose.waitForIdle()
        assertEquals(listOf("A", "B", "C"), order)
    }
}
