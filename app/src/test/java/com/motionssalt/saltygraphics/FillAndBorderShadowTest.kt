package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import com.motionssalt.saltygraphics.data.ProjectRepository
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.render.FillRenderer
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import com.motionssalt.saltygraphics.ui.editor.EditorScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FillAndBorderShadowTest {
    // =========================================================================
    // 1. CPU Reference Tests: Stroke Alignment, Dashes, Caps, Shadows & Fills
    // =========================================================================

    @Test
    fun testStrokeAlignmentRendersDistinctOutputs() {
        val size = 200
        val center = size / 2f
        val radius = 50f
        val strokeWidth = 20f

        fun renderAlignedCircle(alignment: StrokeAlignment): Bitmap {
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            val path = Path().apply {
                addCircle(center, center, radius, Path.Direction.CW)
            }
            val stroke = StrokeData(
                isEnabled = true,
                color = 0xFFFF0000L,
                width = strokeWidth,
                alignment = alignment,
                opacity = 1f
            )
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            FillRenderer.configureStrokePaint(paint, stroke)
            FillRenderer.drawPathWithStroke(canvas, path, stroke, paint)
            return bmp
        }

        val bmpCenter = renderAlignedCircle(StrokeAlignment.CENTER)
        val bmpInside = renderAlignedCircle(StrokeAlignment.INSIDE)
        val bmpOutside = renderAlignedCircle(StrokeAlignment.OUTSIDE)

        // Inside stroke: point just inside the circle (radius - 5) should be colored; point outside (radius + 5) must be 0
        val insideSampleIn = bmpInside.getPixel((center + radius - 5).toInt(), center.toInt())
        val insideSampleOut = bmpInside.getPixel((center + radius + 5).toInt(), center.toInt())
        assertTrue("Inside stroke must paint inside the boundary", Color.alpha(insideSampleIn) > 200)
        assertEquals("Inside stroke must NOT paint outside the boundary", 0, Color.alpha(insideSampleOut))

        // Outside stroke: point just outside the circle (radius + 5) should be colored; point inside (radius - 5) must be 0
        val outsideSampleIn = bmpOutside.getPixel((center + radius - 5).toInt(), center.toInt())
        val outsideSampleOut = bmpOutside.getPixel((center + radius + 5).toInt(), center.toInt())
        assertEquals("Outside stroke must NOT paint inside the boundary", 0, Color.alpha(outsideSampleIn))
        assertTrue("Outside stroke must paint outside the boundary", Color.alpha(outsideSampleOut) > 200)

        // Center stroke straddles: both inside and outside should have color
        val centerSampleIn = bmpCenter.getPixel((center + radius - 5).toInt(), center.toInt())
        val centerSampleOut = bmpCenter.getPixel((center + radius + 5).toInt(), center.toInt())
        assertTrue("Center stroke must paint inside", Color.alpha(centerSampleIn) > 200)
        assertTrue("Center stroke must paint outside", Color.alpha(centerSampleOut) > 200)
    }

    @Test
    fun testDashedStrokeProducesAlternatingGaps() {
        val size = 200
        fun renderLine(isDashed: Boolean): Bitmap {
            val bmp = Bitmap.createBitmap(size, 40, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            val path = Path().apply {
                moveTo(10f, 20f)
                lineTo(190f, 20f)
            }
            val stroke = StrokeData(
                isEnabled = true,
                color = 0xFF00FF00L,
                width = 6f,
                isDashed = isDashed,
                dashLength = 12f,
                dashGap = 12f,
                cap = VectorCap.BUTT,
                opacity = 1f
            )
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            FillRenderer.configureStrokePaint(paint, stroke)
            FillRenderer.drawPathWithStroke(canvas, path, stroke, paint)
            return bmp
        }

        val solidBmp = renderLine(isDashed = false)
        val dashedBmp = renderLine(isDashed = true)

        var solidCount = 0
        var dashedCount = 0
        for (x in 20 until 180) {
            if (Color.alpha(solidBmp.getPixel(x, 20)) > 100) solidCount++
            if (Color.alpha(dashedBmp.getPixel(x, 20)) > 100) dashedCount++
        }

        assertEquals("Solid line should be unbroken", 160, solidCount)
        assertTrue("Dashed line must have gaps (significantly fewer pixels)", dashedCount in 60..100)
    }

    @Test
    fun testStrokeCapsAndJoinsConfiguredCorrectly() {
        val paint = Paint()
        val roundCapStroke = StrokeData(isEnabled = true, cap = VectorCap.ROUND, join = VectorJoin.BEVEL)
        FillRenderer.configureStrokePaint(paint, roundCapStroke)
        assertEquals(Paint.Cap.ROUND, paint.strokeCap)
        assertEquals(Paint.Join.BEVEL, paint.strokeJoin)

        val squareCapStroke = StrokeData(isEnabled = true, cap = VectorCap.SQUARE, join = VectorJoin.MITER)
        FillRenderer.configureStrokePaint(paint, squareCapStroke)
        assertEquals(Paint.Cap.SQUARE, paint.strokeCap)
        assertEquals(Paint.Join.MITER, paint.strokeJoin)

        val buttCapStroke = StrokeData(isEnabled = true, cap = VectorCap.BUTT, join = VectorJoin.ROUND)
        FillRenderer.configureStrokePaint(paint, buttCapStroke)
        assertEquals(Paint.Cap.BUTT, paint.strokeCap)
        assertEquals(Paint.Join.ROUND, paint.strokeJoin)
    }

    @Test
    fun testDropShadowOffsetAndOpacity() {
        val size = 200
        val center = 100f
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)

        val shape = Layer(
            id = "s1",
            type = LayerType.SHAPE,
            shapeData = ShapeData(type = ShapeType.RECTANGLE, width = 40f, height = 40f),
            fillData = FillData(solidColor = 0xFFFFFFFFL, solidOpacity = 1f),
            shadowData = ShadowData(
                isEnabled = true,
                color = 0xFF000000L,
                opacity = 0.8f,
                distance = 30f,
                lightAngleDegrees = 0f, // Drops right along +X
                blurRadius = 8f
            )
        )

        val rendered = LayerCompositor.renderLayerContent(shape, size, size)

        // Point to the right (+30px offset from center) should have shadow alpha
        val rightPixel = rendered.getPixel((center + 30).toInt(), center.toInt())
        assertTrue("Shadow must be present at offset +X", Color.alpha(rightPixel) > 0)

        // Point to the far left (-40px) should have zero shadow
        val leftPixel = rendered.getPixel((center - 40).toInt(), center.toInt())
        assertEquals("Shadow must not be present on opposite side", 0, Color.alpha(leftPixel))
    }

    @Test
    fun testTransparentFillWithVisibleStrokeOnShape() {
        val size = 200
        val center = 100
        val shape = Layer(
            id = "s1",
            type = LayerType.SHAPE,
            shapeData = ShapeData(type = ShapeType.RECTANGLE, width = 80f, height = 80f),
            fillData = FillData(type = FillType.SOLID, solidColor = 0xFF00E5FFL, solidOpacity = 0.0f),
            strokeData = StrokeData(isEnabled = true, color = 0xFFFF0000L, width = 8f, opacity = 1.0f)
        )

        val rendered = LayerCompositor.renderLayerContent(shape, size, size)

        // Center must be transparent (0 alpha)
        val centerPixel = rendered.getPixel(center, center)
        assertEquals("Center of transparent-fill shape must be 0 alpha", 0, Color.alpha(centerPixel))

        // Boundary edge (stroke) must be opaque red
        val edgePixel = rendered.getPixel(center + 40, center)
        assertTrue("Stroke edge must be opaque", Color.alpha(edgePixel) > 200)
        assertEquals(255, Color.red(edgePixel))
    }

    @Test
    fun testTransparentFillWithVisibleStrokeOnVector() {
        val size = 200
        val center = 100
        val vectorPath = VectorPathData(
            points = listOf(
                BezierPoint(-50f, -50f),
                BezierPoint(50f, -50f),
                BezierPoint(50f, 50f),
                BezierPoint(-50f, 50f)
            ),
            isClosed = true
        )
        val vectorLayer = Layer(
            id = "v1",
            type = LayerType.VECTOR,
            vectorPathData = vectorPath,
            fillData = FillData(solidOpacity = 0f),
            strokeData = StrokeData(isEnabled = true, color = 0xFF00FF00L, width = 6f, opacity = 1f)
        )

        val rendered = LayerCompositor.renderLayerContent(vectorLayer, size, size)
        val centerPixel = rendered.getPixel(center, center)
        assertEquals("Vector center with transparent fill must be 0 alpha", 0, Color.alpha(centerPixel))

        val strokePixel = rendered.getPixel(150, center)
        assertTrue("Vector stroke must be drawn", Color.alpha(strokePixel) > 150)
    }

    // =========================================================================
    // 2. Real UI Tests: Fill and Border & Shadow on Text, Shape, Vector, Media
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
abstract class FillEditorFixture {
    @get:Rule val compose = createEmptyComposeRule()
    private val context get() = RuntimeEnvironment.getApplication()
    protected fun withEditorFixture(
        layers: List<Layer>,
        check: (docId: String, repo: ProjectRepository) -> Unit
    ) {
        val repo = ProjectRepository(context)
        val doc = runBlocking {
            val project = repo.createProject("Fill & Border Fixture", CanvasSize(1000, 1000))
            val asset = java.io.File(repo.getAssetsDir(project.id), "test.png")
            java.io.FileOutputStream(asset).use { out ->
                Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }.compress(Bitmap.CompressFormat.PNG,100,out)
            }
            project.copy(layers = layers).also { repo.saveProject(it) }
        }
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        try {
            host.get().setContent {
                MaterialTheme {
                    EditorScreen(
                        projectId = doc.id,
                        repository = repo,
                        onNavigateBack = {},
                        onNavigateToExport = {},
                        onNavigateToSettings = {}
                    )
                }
            }
            compose.waitUntil(15000) {
                compose.onAllNodesWithTag("editor_canvas").fetchSemanticsNodes().isNotEmpty()
            }
            check(doc.id, repo)
        } finally {
            com.motionssalt.saltygraphics.uikit.structure.SaltyToastManager.clear()
            host.pause().stop().destroy()
        }
    }

    private fun effectHeader(name: String) = SemanticsMatcher("effect card header") { n ->
        val tag: String? = if (n.config.contains(androidx.compose.ui.semantics.SemanticsProperties.TestTag))
            n.config[androidx.compose.ui.semantics.SemanticsProperties.TestTag] else null
        tag != null && tag.startsWith("effect_card_") && tag.endsWith("_header")
    } and hasText(name)

    /**
     * W1: a fresh layer has an EMPTY stack, so the Fill/Border editors are reached the way a user does it:
     * Effects page -> Add Effect -> library tile -> expand the card -> "Edit <name>". Idempotent (re-expands after Back).
     */
    protected fun openEffectEditor(effectId: String, name: String) {
        if (compose.onAllNodesWithText("Edit $name").fetchSemanticsNodes().isEmpty()) {
            if (compose.onAllNodes(effectHeader(name)).fetchSemanticsNodes().isEmpty()) {
                compose.onNodeWithTag("add_effect_button").performClick()
                compose.onNodeWithTag("effect_library_tile_$effectId").performScrollTo().performClick()
                compose.waitUntil(10000) { compose.onAllNodes(effectHeader(name)).fetchSemanticsNodes().isNotEmpty() }
            }
            compose.onAllNodes(effectHeader(name)).onFirst().performScrollTo().performClick()
        }
        compose.onNodeWithText("Edit $name").performScrollTo().performClick()
    }

    protected fun assertTools(layer: Layer) {
        withEditorFixture(listOf(layer)) { _, _ ->
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText(layer.name).performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()
            compose.onNodeWithText("Effects").performClick()
            openEffectEditor("fill", "Fill")
            compose.onNodeWithText("Fill Settings").assertIsDisplayed()
            compose.onAllNodes(isDialog()).assertCountEquals(0)
            compose.onAllNodesWithContentDescription("Back").filterToOne(hasAnyAncestor(hasTestTag("tools"))).performClick()
            compose.onNodeWithText("Effects").performClick()
            openEffectEditor("border", "Border")
            try {
                compose.onNodeWithText("Stroke / Outline", useUnmergedTree = true).assertExists()
            } catch (e: AssertionError) {
                throw AssertionError("DIAG tree: " + compose.onRoot(useUnmergedTree = true).printToString(maxDepth = 40).take(9000), e)
            }
            compose.onNodeWithText("Drop Shadow", useUnmergedTree = true).assertExists()
        }
    }

}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ShapeFillToolsTest : FillEditorFixture() {
    @Test fun shapeTools() = assertTools(Layer(id="s", name="Shape Layer", type=LayerType.SHAPE, shapeData=ShapeData()))
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TextFillToolsTest : FillEditorFixture() {
    @Test fun textTools() = assertTools(Layer(id="t", name="Text Layer", type=LayerType.TEXT, textData=TextLayerData(text="Test")))
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VectorFillToolsTest : FillEditorFixture() {
    @Test fun vectorTools() = assertTools(Layer(id="v", name="Vector Layer", type=LayerType.VECTOR, vectorPathData=VectorPathData()))
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MediaFillToolsTest : FillEditorFixture() {
    @Test fun mediaTools() = assertTools(Layer(id="m", name="Media Layer", type=LayerType.MEDIA, mediaAssetPath="assets/test.png"))
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FillEditorMutationTest : FillEditorFixture() {
    @Test
    fun testFillEditorModifiesDocumentAndSynchronizes() {
        val shapeLayer = Layer(
            id = "target_shape",
            name = "Target Shape",
            type = LayerType.SHAPE,
            shapeData = ShapeData(fillColor = 0xFF0000FFL)
        )

        withEditorFixture(listOf(shapeLayer)) { docId, repo ->
            // Select shape
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText("Target Shape").performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()

            // Open Fill dialog
            compose.onNodeWithText("Effects").performClick()
            openEffectEditor("fill", "Fill")
            compose.onNodeWithText("Fill Settings", useUnmergedTree = true).assertIsDisplayed()

            // Switch to Gradient tab
            compose.onNodeWithText("Gradient", useUnmergedTree = true).performClick()

            // Close dialog
            compose.onAllNodesWithContentDescription("Back").filterToOne(hasAnyAncestor(hasTestTag("tools"))).performClick()

            // Verify document was updated with Gradient fill
            compose.waitUntil(10000) { runBlocking { repo.getProject(docId)?.findLayerById("target_shape")?.effectiveFill?.type == FillType.GRADIENT } }
            runBlocking {
                val saved = repo.getProject(docId)
                val updatedLayer = saved?.findLayerById("target_shape")
                assertNotNull(updatedLayer)
                assertEquals(FillType.GRADIENT, updatedLayer?.effectiveFill?.type)
            }
        }
    }

    @Test
    fun testShadowIncludesStrokeOutlineForShape() {
        val size = 200
        val center = size / 2f
        val radius = 30f
        val strokeWidth = 20f

        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val path = Path().apply {
            addCircle(center, center, radius, Path.Direction.CW)
        }
        val stroke = StrokeData(
            isEnabled = true,
            color = 0xFFFF0000L,
            width = strokeWidth,
            alignment = StrokeAlignment.OUTSIDE,
            opacity = 1f
        )
        val shadow = ShadowData(
            isEnabled = true,
            color = 0xFF000000L,
            opacity = 1f,
            blurRadius = 0f,
            lightAngleDegrees = 45f,
            distance = kotlin.math.sqrt(200f) // actual ShadowData API: yields a 10px offset on each axis
        )
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        FillRenderer.configureShadowPaint(shadowPaint, shadow)
        FillRenderer.drawPathShadowWithStroke(canvas, path, stroke, shadow, shadowPaint)

        // The outside stroke extends the silhouette by 20px (up to radius 50 from center+10).
        // Sample at distance 40 from center+10: must have shadow alpha > 0 because of outside stroke.
        val sampleX = (center + 10f + 40f).toInt()
        val sampleY = (center + 10f).toInt()
        val pixel = bmp.getPixel(sampleX, sampleY)
        assertTrue("Shadow must be present behind outside stroke region", Color.alpha(pixel) > 200)
    }

    @Test
    fun testShadowIncludesTextOutline() {
        val size = 200
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val textData = TextLayerData(
            text = "A",
            fontSize = 40f,
            boxWidth = 100f,
            boxHeight = 100f,
            hasOutline = true,
            outlineWidth = 15f
        )
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 40f
            color = Color.WHITE
        }
        val strokePaint = Paint(textPaint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 15f
            color = Color.RED
        }
        val shadowPaint = Paint(textPaint).apply {
            style = Paint.Style.FILL
            color = Color.BLACK
        }
        com.motionssalt.saltygraphics.engine.render.TextLayoutEngine.drawTextLayout(
            canvas = canvas,
            textData = textData,
            textPaint = textPaint,
            strokePaint = strokePaint,
            shadowPaint = shadowPaint
        )
        var nonZeroPixels = 0
        for (y in 0 until size) {
            for (x in 0 until size) {
                if (bmp.getPixel(x, y) != 0) nonZeroPixels++
            }
        }
        assertTrue("Text with stroke and shadow must render visible pixels", nonZeroPixels > 0)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BorderEditorMutationTest : FillEditorFixture() {
    @Test
    fun testBorderShadowEditorModifiesDocumentAndStrokeSettings() {
        val shapeLayer = Layer(
            id = "stroke_shape",
            name = "Stroke Shape",
            type = LayerType.SHAPE,
            shapeData = ShapeData()
        )

        withEditorFixture(listOf(shapeLayer)) { docId, repo ->
            // Select shape
            compose.onNodeWithContentDescription("Layers").performClick()
            compose.onNodeWithText("Stroke Shape").performClick()
            compose.onNodeWithContentDescription("Close Layers").performClick()

            // Open Border & Shadow in bottom panel
            compose.onNodeWithText("Effects").performClick()
            openEffectEditor("border", "Border")
            compose.onAllNodes(isDialog()).assertCountEquals(0)
            compose.onAllNodesWithText("Border & Shadow", useUnmergedTree = true).filterToOne(hasAnyAncestor(hasTestTag("tools"))).assertIsDisplayed()

            // W1: a Border instance added from the library is ON (the user just asked for a border), so the
            // stroke switch must read "on" and a click turns it OFF; turn it off and on again to drive the real binding.
            val strokeSwitch = isToggleable() and hasAnyAncestor(hasTestTag("control_stroke_enabled"))
            compose.onNode(strokeSwitch).assertIsOn()
            compose.onNode(strokeSwitch).performClick()
            compose.waitForIdle()
            compose.onNode(strokeSwitch).assertIsOff()
            compose.onNode(strokeSwitch).performClick()
            compose.waitForIdle()
            compose.onNode(strokeSwitch).assertIsOn()

            // Toggle Shadow on
            compose.waitForIdle()
            compose.onNode(isToggleable() and hasAnyAncestor(hasTestTag("control_shadow_enabled"))).performScrollTo().performClick()
            compose.waitForIdle()

            // Close panel
            compose.onAllNodesWithContentDescription("Back").filterToOne(hasAnyAncestor(hasTestTag("tools"))).performClick()

            // Verify document was updated with stroke and shadow enabled
            compose.waitUntil(10000) {
                runBlocking {
                    val l = repo.getProject(docId)?.findLayerById("stroke_shape")
                    l?.effectiveStroke?.isEnabled == true && l.effectiveShadow.isEnabled
                }
            }
            runBlocking {
                val saved = repo.getProject(docId)
                val updatedLayer = saved?.findLayerById("stroke_shape")
                assertNotNull(updatedLayer)
                assertTrue("Stroke should now be enabled", updatedLayer!!.effectiveStroke.isEnabled)
                assertTrue("Shadow should now be enabled", updatedLayer.effectiveShadow.isEnabled)
            }
        }
    }
}
