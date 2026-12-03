package com.motionssalt.saltygraphics

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.file.ProjectLoadState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.min

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34],qualifiers="w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GradientPanelGestureTest : FillEditorFixture() {
    @Test fun centerHandleChangesRealFillInOneHistoryActionWithThePanelOpen() {
        val layer=Layer(id="gradient",name="Gradient target",type=LayerType.SHAPE,
            shapeData=ShapeData(width=400f,height=400f),fillData=FillData(type=FillType.GRADIENT))
        withEditorFixture(listOf(layer)) { id,repo ->
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText(layer.name).performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()
            compose.onNodeWithText("Effects").performClick()
            openEffectEditor("fill", "Fill")
            // Adding the Fill effect is its own history action; the gesture must add exactly one more.
            val base = (runBlocking { repo.openProject(id) } as ProjectLoadState.Loaded).result.historySnapshot!!.nodes.size - 1
            compose.onNodeWithText("Gradient Settings").assertIsDisplayed()
            compose.onAllNodes(isDialog()).assertCountEquals(0)
            compose.onNodeWithTag("registered_overlay_gradient_handles").assertIsDisplayed()
            val node=compose.onNodeWithTag("gradient_handles")
            val rect=node.getUnclippedBoundsInRoot()
            val fit=min((rect.right-rect.left).value/1000f,(rect.bottom-rect.top).value/1000f)*.94f
            node.performTouchInput {
                down(center)
                moveTo(center+Offset(40f*fit,20f*fit),100)
                up()
            }
            compose.waitUntil(10000) {runBlocking {repo.getProject(id)?.findLayerById(layer.id)?.effectiveFill?.gradient?.centerX?.let{it>.55f}==true}}
            val loaded=runBlocking {repo.openProject(id)} as ProjectLoadState.Loaded
            val changed=loaded.result.document.findLayerById(layer.id)!!
            assertEquals(.6f,changed.effectiveFill.gradient.centerX,.015f)
            assertEquals(.55f,changed.effectiveFill.gradient.centerY,.015f)
            assertEquals("A gesture commits one action",base + 2,loaded.result.historySnapshot!!.nodes.size)
            assertEquals("Move gradient", loaded.result.historySnapshot!!.nodes.getValue(
                loaded.result.historySnapshot!!.currentNodeId).description)
            assertEquals(layer.transform,changed.transform)
            // A cancelled registered-overlay drag cannot persist a draft or add a node.
            val committedFill = changed.effectiveFill
            node.performTouchInput {
                val movedCenter = center + Offset(40f * fit, 20f * fit)
                down(movedCenter); moveTo(movedCenter + Offset(20f * fit, 10f * fit), 100); cancel()
            }
            compose.waitForIdle()
            assertEquals(committedFill, runBlocking { repo.getProject(id)!! }.findLayerById(layer.id)!!.effectiveFill)
            val afterCancel = runBlocking { repo.openProject(id) } as ProjectLoadState.Loaded
            assertEquals(base + 2, afterCancel.result.historySnapshot!!.nodes.size)
            compose.onNodeWithContentDescription("Undo").performClick()
            compose.waitUntil(10000) { runBlocking { repo.getProject(id)!! }.findLayerById(layer.id)!!.effectiveFill == layer.effectiveFill }
            compose.onNodeWithContentDescription("Redo").performClick()
            compose.waitUntil(10000) { runBlocking { repo.getProject(id)!! }.findLayerById(layer.id)!!.effectiveFill == committedFill }
            compose.onNodeWithTag("tools").assertIsDisplayed()
            compose.onNodeWithTag("preview").assertIsDisplayed()
            compose.onAllNodes(isDialog()).assertCountEquals(0)
        }
    }
}
