package com.motionssalt.saltygraphics

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.motionssalt.saltygraphics.engine.export.ExportSaveSession
import com.motionssalt.saltygraphics.engine.export.ExportSaveState
import com.motionssalt.saltygraphics.engine.export.GalleryImageSink
import com.motionssalt.saltygraphics.uikit.sublibs.export.SaltyExportResultScreen
import com.motionssalt.saltygraphics.uikit.sublibs.export.SaltyExportSaveButtonState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * V45 + V46: the post-export screen driven by the same ExportSaveSession the app uses, with a fake gallery sink.
 * Save to Device becomes Saved, a second tap cannot create a duplicate, a failure shows Retry, exit returns to the project,
 * and nothing opens a dialog or popup (no file picker is involved at all).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExportResultScreenTest {
    @get:Rule val compose = createComposeRule()

    private class FakeSink(var failNext: Boolean = false) : GalleryImageSink {
        val names = mutableSetOf<String>()
        val writes = mutableListOf<String>()
        override fun existingNames() = names.toSet()
        override fun write(fileName: String, mimeType: String, bytes: ByteArray): Result<String> {
            if (failNext) { failNext = false; return Result.failure(IllegalStateException("disk full")) }
            names += fileName; writes += fileName
            return Result.success("content://fake/$fileName")
        }
    }

    private fun setScreen(sink: FakeSink, onExit: () -> Unit) {
        val bmp = Bitmap.createBitmap(64, 48, Bitmap.Config.ARGB_8888)
        val session = ExportSaveSession(sink, "Poster", "png", "image/png") { byteArrayOf(1, 2, 3) }
        compose.setContent {
            MaterialTheme {
                var state by remember { mutableStateOf<ExportSaveState>(ExportSaveState.NotSaved) }
                SaltyExportResultScreen(
                    preview = bmp,
                    outputWidth = 64,
                    outputHeight = 48,
                    fileSizeLabel = "3 B",
                    formatLabel = "PNG",
                    saveState = when (state) {
                        is ExportSaveState.Saved -> SaltyExportSaveButtonState.SAVED
                        is ExportSaveState.Saving -> SaltyExportSaveButtonState.SAVING
                        else -> SaltyExportSaveButtonState.SAVE
                    },
                    errorMessage = (state as? ExportSaveState.Failed)?.message,
                    onSave = { state = session.save() },
                    onShare = {},
                    onExit = onExit
                )
            }
        }
    }

    @Test fun showsPreviewAndSizesThenSavesOnceAndShowsSaved() {
        val sink = FakeSink()
        setScreen(sink) {}
        compose.onNodeWithTag("export_result_preview").assertExists()
        compose.onNodeWithTag("export_result_info").assertTextContains("64 x 48 px", substring = true)
        compose.onNodeWithTag("export_result_info").assertTextContains("3 B", substring = true)
        compose.onNodeWithText("Save to Device").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithTag("export_saved_button").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Saved").assertExists()
        compose.onAllNodesWithTag("export_save_button").assertCountEquals(0)
        assertEquals(listOf("Poster.png"), sink.writes)
        compose.onAllNodes(isDialog() or isPopup()).assertCountEquals(0)
    }

    @Test fun failureOffersRetryAndRetrySucceedsWithoutDuplicates() {
        val sink = FakeSink(failNext = true)
        setScreen(sink) {}
        compose.onNodeWithText("Save to Device").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithTag("export_result_error").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Retry save").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithTag("export_saved_button").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(1, sink.writes.size)
    }

    @Test fun exitReturnsToTheProject() {
        var exits = 0
        setScreen(FakeSink()) { exits++ }
        compose.onNodeWithTag("export_exit_button").performClick()
        compose.onNodeWithContentDescription("Exit to project").performClick()
        compose.runOnIdle { assertEquals(2, exits) }
    }
}
