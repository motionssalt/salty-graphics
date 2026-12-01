package com.motionssalt.saltygraphics

import android.graphics.Color
import androidx.compose.ui.test.*
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34],qualifiers="w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FillPanelAlphaRegressionTest : FillEditorFixture() {
    @Test fun realFillColorPagePreservesHalfAlphaAndVisibleStrokeWithoutWindows() {
        val layer=Layer(id="alpha",name="Alpha target",type=LayerType.SHAPE,
            shapeData=ShapeData(width=80f,height=80f),
            strokeData=StrokeData(isEnabled=true,width=8f,color=0xFFFF0000L))
        withEditorFixture(listOf(layer)) { id,repo ->
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText(layer.name).performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()
            compose.onNodeWithText("Effects").performClick()
            compose.onNodeWithText("Edit Fill").performClick()
            compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)
            compose.onNodeWithText("Color and alpha").performClick()
            compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)
            compose.onNodeWithTag("preview").fetchSemanticsNode().boundsInRoot.let { assertTrue("Canvas preview stays visible", it.width > 0f && it.height > 0f) }
            compose.onNodeWithTag("color_hex").performScrollTo().performTextReplacement("8000FF00")
            compose.onNodeWithText("Set hex").performScrollTo().performClick()
            compose.waitUntil(10000) { runBlocking {repo.getProject(id)?.findLayerById(layer.id)?.effectiveFill?.effectiveSolidArgb==0x8000FF00L} }
            val saved=runBlocking {repo.getProject(id)!!}.findLayerById(layer.id)!!
            val bitmap=LayerCompositor.renderLayerContent(saved,200,200)
            assertEquals("Alpha must not be multiplied twice",128,Color.alpha(bitmap.getPixel(100,100)))
            assertTrue(Color.red(bitmap.getPixel(140,100))>200)
            compose.onNodeWithText("Transparent").performScrollTo().performClick()
            compose.waitUntil(10000) {runBlocking {repo.getProject(id)?.findLayerById(layer.id)?.effectiveFill?.effectiveSolidArgb?.ushr(24)==0L}}
            compose.onAllNodes(isDialog()).assertCountEquals(0)
            compose.onNodeWithTag("preview").fetchSemanticsNode().boundsInRoot.let { assertTrue("Canvas preview stays visible", it.width > 0f && it.height > 0f) }
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34],qualifiers="w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FillPanelMediaRegressionTest : FillEditorFixture() {
    @Test fun projectImagePickerReplacesFillNotLayerAndRemainsInsideTools() {
        val layer=Layer(id="mediafill",name="Media fill target",type=LayerType.SHAPE,shapeData=ShapeData())
        withEditorFixture(listOf(layer)) { id,repo ->
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText(layer.name).performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()
            compose.onNodeWithText("Effects").performClick()
            compose.onNodeWithText("Edit Fill").performClick()
            compose.onNodeWithText("Media Fill").performScrollTo().performClick()
            compose.onNodeWithText("Choose Media Image").performScrollTo().performClick()
            compose.onNodeWithTag("registered_component_media_picker_grid").assertIsDisplayed()
            compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)
            compose.onNodeWithTag("preview").fetchSemanticsNode().boundsInRoot.let { assertTrue("Canvas preview stays visible", it.width > 0f && it.height > 0f) }
            compose.onNodeWithText("Import from device").assertExists()
            compose.onNodeWithTag("fill_media_assets/test.png").performScrollTo().performClick()
            compose.waitUntil(10000) {runBlocking {repo.getProject(id)?.findLayerById(layer.id)?.effectiveFill?.mediaAssetPath=="assets/test.png"}}
            val saved=runBlocking {repo.getProject(id)!!}
            assertEquals(listOf(layer.id),saved.layers.map{it.id})
            val selected = saved.findLayerById(layer.id)!!
            val source = requireNotNull(android.graphics.BitmapFactory.decodeFile(
                java.io.File(repo.getAssetsDir(id), selected.effectiveFill.mediaAssetPath!!.removePrefix("assets/")).absolutePath
            )) { "The selected project asset must exist" }
            val rendered = LayerCompositor.renderLayerContent(selected, 600, 600, mediaResolver = { path ->
                assertEquals("assets/test.png", path)
                source
            })
            assertEquals("Registered selection must reach the real media renderer", Color.BLUE, rendered.getPixel(300, 300))
            rendered.recycle(); source.recycle()
            compose.onNodeWithContentDescription("Undo").performClick()
            compose.waitUntil(10000) { runBlocking { repo.getProject(id)?.findLayerById(layer.id)?.effectiveFill?.mediaAssetPath == null } }
            compose.onNodeWithContentDescription("Redo").performClick()
            compose.waitUntil(10000) { runBlocking { repo.getProject(id)?.findLayerById(layer.id)?.effectiveFill?.mediaAssetPath == "assets/test.png" } }
            compose.onAllNodes(isDialog()).assertCountEquals(0)
            compose.onNodeWithTag("preview").fetchSemanticsNode().boundsInRoot.let { assertTrue("Canvas preview stays visible", it.width > 0f && it.height > 0f) }
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class LegacyFillSynchronizationRegressionTest {
    @Test fun legacyTextAndShapeAndVectorSettingsKeepSharedFillSynchronized() {
        val textLayer = Layer(id = "text_sync", type = LayerType.TEXT, textData = TextLayerData(color = 0xFFFF0000L))
        assertEquals(0xFFFF0000L, textLayer.effectiveFill.effectiveSolidArgb)
        assertEquals(FillType.SOLID, textLayer.effectiveFill.type)

        val updatedText = textLayer.copy(textData = textLayer.textData!!.copy(color = 0xFF00FF00L),
            fillData = FillData(type = FillType.SOLID, solidColor = 0xFF00FF00L, solidOpacity = 1f))
        assertEquals(0xFF00FF00L, updatedText.effectiveFill.effectiveSolidArgb)

        val shapeLayer = Layer(id = "shape_sync", type = LayerType.SHAPE, shapeData = ShapeData(fillColor = 0xFF123456L, hasFill = true))
        assertEquals(0xFF123456L, shapeLayer.effectiveFill.effectiveSolidArgb)

        val updatedShape = shapeLayer.copy(shapeData = shapeLayer.shapeData!!.copy(fillColor = 0xFF654321L),
            fillData = FillData(type = FillType.SOLID, solidColor = 0xFF654321L, solidOpacity = 1f))
        assertEquals(0xFF654321L, updatedShape.effectiveFill.effectiveSolidArgb)

        val vectorLayer = Layer(id = "vector_sync", type = LayerType.VECTOR).withVectorPaths(listOf(
            VectorPathData(fillColor = 0xFFAABBCCL, hasFill = true)
        ))
        assertEquals(0xFFAABBCCL, vectorLayer.effectiveFill.effectiveSolidArgb)
        assertEquals(1f, vectorLayer.effectiveFill.solidOpacity, 0.001f)

        val transparentVector = vectorLayer.withVectorPaths(listOf(
            VectorPathData(fillColor = 0xFFAABBCCL, hasFill = false)
        ))
        assertEquals(0f, transparentVector.effectiveFill.solidOpacity, 0.001f)
    }
}
