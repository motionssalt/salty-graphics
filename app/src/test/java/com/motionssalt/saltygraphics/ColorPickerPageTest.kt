package com.motionssalt.saltygraphics

import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.motionssalt.saltygraphics.uikit.controls.SaltyColorPickerPage
import com.motionssalt.saltygraphics.uikit.controls.SaltyEyedropperHost
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V33: the shared colour page now hosts the modern picker. Previews are live, commits are one per gesture. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ColorPickerPageTest {
    @get:Rule val compose = createComposeRule()

    private val previews = mutableListOf<Long>()
    private val commits = mutableListOf<Long>()
    private var eyedropper = 0

    private fun show(color: Long = 0xFFFF7A00L, transparent: Boolean = true) {
        compose.setContent {
            MaterialTheme {
                // The real panel scrolls vertically: the picker must keep real sizes inside unbounded height.
                androidx.compose.foundation.layout.Box(Modifier.height(800.dp)) {
                    SaltyColorPickerPage(
                        title = "Color", colorArgb = color,
                        onPreview = { previews += it }, onCommit = { commits += it }, onBack = {},
                        supportsTransparent = transparent, onEyedropper = { eyedropper++ }
                    )
                }
            }
        }
    }

    @Test fun usesTheModernPickerWithRealSizesInsideAScrollingPanel() {
        show()
        compose.onNodeWithTag("modern_color_picker").assertExists()
        compose.onAllNodesWithTag("fill_tabs").assertCountEquals(0) // a plain colour page has no fill-type tabs
        listOf("sv_square", "hue_ring", "alpha_rail", "color_tool_rail").forEach {
            val b = compose.onNodeWithTag(it).fetchSemanticsNode().boundsInRoot
            assertTrue("$it has real size (${b.width} x ${b.height})", b.width > 0f && b.height > 0f)
        }
        compose.onNodeWithTag("ring_hex").assertTextContains("#FF7A00")
        compose.onNodeWithTag("ring_alpha").assertTextContains("(100%)")
        compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)
    }

    @Test fun oneTapOnTheSquareIsOnePreviewAndOneCommit() {
        show()
        compose.onNodeWithTag("sv_square").performTouchInput { click(center) }
        compose.runOnIdle {
            assertEquals(1, commits.size)
            assertTrue(previews.isNotEmpty())
            assertEquals(previews.last(), commits.last())
        }
    }

    @Test fun dragOnTheAlphaRailCommitsOnceOnRelease() {
        show(0xFF00FF00L)
        compose.onNodeWithTag("alpha_rail").performTouchInput {
            down(topCenter); moveTo(center); moveTo(bottomCenter - androidx.compose.ui.geometry.Offset(0f, 4f))
            compose.runOnIdle { assertEquals(0, commits.size) }
            up()
        }
        compose.runOnIdle {
            assertEquals(1, commits.size)
            assertTrue(previews.size >= 2)
            assertTrue("alpha dropped from the top to the bottom", ((commits.last() ushr 24) and 0xFF) < 40L)
        }
    }

    @Test fun hexEntryAndTransparentAreExact() {
        show(0xFF112233L)
        compose.onNodeWithTag("color_hex").performTextReplacement("8000FF00")
        compose.onNodeWithText("Set hex").performClick()
        compose.runOnIdle { assertEquals(0x8000FF00L, commits.last()) }
        compose.onNodeWithTag("transparent_color").performClick()
        compose.runOnIdle { assertEquals(0x00112233L, commits.last()) }
    }

    @Test fun transparentShortcutCanBeDisabledAndEyedropperCallbackFires() {
        show(transparent = false)
        compose.onAllNodesWithTag("transparent_color").assertCountEquals(0)
        compose.onNodeWithTag("rail_eyedropper").performClick()
        compose.runOnIdle { assertEquals(1, eyedropper) }
    }

    @Test fun railEyedropperStartsTheCanvasHostAndSamplesPreviewThenCommitOnce() {
        compose.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Box(Modifier.height(800.dp)) {
                    SaltyColorPickerPage(title = "Color", colorArgb = 0xFF000000L,
                        onPreview = { previews += it }, onCommit = { commits += it }, onBack = {})
                }
            }
        }
        assertNull(SaltyEyedropperHost.request)
        compose.onNodeWithTag("rail_eyedropper").performClick()
        val req = SaltyEyedropperHost.request
        assertNotNull(req)
        compose.runOnIdle {
            req!!.onSample(0xFF2979FFL, false)
            assertTrue(commits.isEmpty())
            req.onSample(0xFF2979FFL, true)
            assertEquals(listOf(0xFF2979FFL), commits)
            assertEquals(0xFF2979FFL, previews.last())
        }
    }

    @Test fun samplerClampsToTheCanvasEdges() {
        val bmp = android.graphics.Bitmap.createBitmap(4, 4, android.graphics.Bitmap.Config.ARGB_8888)
        bmp.setPixel(3, 3, 0xFF112233.toInt())
        assertEquals(0xFF112233L, com.motionssalt.saltygraphics.ui.editor.EyedropperSampler.pixel(bmp, 99, 99))
        assertEquals(0L, com.motionssalt.saltygraphics.ui.editor.EyedropperSampler.pixel(bmp, -5, -5))
    }
}
