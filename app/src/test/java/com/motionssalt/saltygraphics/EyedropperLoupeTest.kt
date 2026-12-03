package com.motionssalt.saltygraphics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.controls.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** W9: slim bar while sampling, loupe above the finger, release-to-sample, Apply commits once, Cancel reverts. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EyedropperLoupeTest {
    @get:Rule val compose = createComposeRule()
    @After fun reset() { SaltyEyedropperHost.finish() }

    private val previews = mutableListOf<Long>()
    private val commits = mutableListOf<Long>()
    private var cancels = 0

    private fun showPage() = compose.setContent {
        MaterialTheme {
            Box(Modifier.height(800.dp)) {
                SaltyColorPickerPage(title = "Color", colorArgb = 0xFF112233L, onPreview = { previews += it },
                    onCommit = { commits += it }, onBack = {}, onCancel = { cancels++ })
            }
        }
    }

    @Test fun pageMinimisesToSlimBarApplyCommitsOnceAndRestoresThePicker() {
        showPage()
        compose.onNodeWithTag("modern_color_picker").assertExists()
        compose.onNodeWithTag("rail_eyedropper").performClick()
        compose.onNodeWithTag("eyedropper_bar").assertExists()
        compose.onAllNodesWithTag("modern_color_picker").assertCountEquals(0)
        compose.onNodeWithTag("eyedropper_apply").assertIsNotEnabled()
        // Release on the canvas sampled this pixel.
        compose.runOnIdle { SaltyEyedropperHost.pending = 0xFF2979FFL; SaltyEyedropperHost.request!!.onSample(0xFF2979FFL, false) }
        compose.onNodeWithTag("eyedropper_apply").assertIsEnabled()
        assertEquals(0xFF2979FFL, previews.last()); assertTrue(commits.isEmpty())
        compose.onNodeWithTag("eyedropper_apply").performClick()
        compose.runOnIdle { assertEquals(listOf(0xFF2979FFL), commits) }
        compose.onNodeWithTag("modern_color_picker").assertExists()
        compose.onAllNodesWithTag("eyedropper_bar").assertCountEquals(0)
        assertNull(SaltyEyedropperHost.request)
    }

    @Test fun cancelRevertsAndCommitsNothing() {
        showPage()
        compose.onNodeWithTag("rail_eyedropper").performClick()
        compose.runOnIdle { SaltyEyedropperHost.pending = 0xFF00FF00L; SaltyEyedropperHost.request!!.onSample(0xFF00FF00L, false) }
        compose.onNodeWithTag("eyedropper_cancel").performClick()
        compose.runOnIdle { assertTrue(commits.isEmpty()); assertEquals(1, cancels) }
        compose.onNodeWithTag("modern_color_picker").assertExists()
    }

    @Test fun loupeSitsAboveTheFingerAndShowsTheSampledPixel() {
        val crop = IntArray(121) { 0xFF000000.toInt() or 0x00FF00 }
        compose.setContent { MaterialTheme { Box(Modifier.fillMaxSize()) { SaltyEyedropperLoupe() } } }
        compose.onAllNodesWithTag("eyedropper_loupe").assertCountEquals(0)
        compose.runOnIdle { SaltyEyedropperHost.loupe = SaltyEyedropperHost.Loupe(200f, 600f, 0xFF00FF00L, crop, 11) }
        compose.waitForIdle()
        val b = compose.onNodeWithTag("eyedropper_loupe").fetchSemanticsNode().boundsInRoot
        assertTrue("loupe bottom (${b.bottom}) is above the finger (600)", b.bottom < 600f)
        assertTrue("loupe horizontally centred on the finger", kotlin.math.abs((b.left + b.right) / 2f - 200f) < 2f)
        assertTrue("loupe is a real magnifier size", b.width > 80f)
        compose.runOnIdle { SaltyEyedropperHost.loupe = null }
        compose.onAllNodesWithTag("eyedropper_loupe").assertCountEquals(0)
    }

    @Test fun loupeStaysInsideTheViewNearTheEdges() {
        val tl = SaltyLoupeGeometry.topLeft(2f, 20f, 1f, 400f, 800f)
        assertTrue(tl.x >= 0f && tl.y >= 0f)
        val tr = SaltyLoupeGeometry.topLeft(399f, 500f, 1f, 400f, 800f)
        assertTrue(tr.x + SaltyLoupeGeometry.DIAMETER_DP <= 400f + 0.01f)
    }
}
