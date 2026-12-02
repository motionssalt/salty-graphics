package com.motionssalt.saltygraphics.uikit.sublibs.export

import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.structure.SaltyBitmapImage
import com.motionssalt.saltygraphics.uikit.structure.SaltyBox
import com.motionssalt.saltygraphics.uikit.structure.SaltyButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyOutlinedButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyScreenScaffold
import com.motionssalt.saltygraphics.uikit.structure.SaltySpace
import com.motionssalt.saltygraphics.uikit.structure.SaltySpinner
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.structure.SaltyTopBarAction
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxSize
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxWidth
import com.motionssalt.saltygraphics.uikit.structure.saltyNavigationBarsPadding
import com.motionssalt.saltygraphics.uikit.structure.saltyPadding

/** The three visible states of the Save button on the post-export screen. */
enum class SaltyExportSaveButtonState { SAVE, SAVING, SAVED }

/**
 * V45: the final screen after an export finishes. Preview of the exported image, a prominent
 * Save to Device button that becomes a "Saved" state, size info, a single Share icon and an Exit action.
 * Built only from library components; the app passes data and callbacks.
 */
@Composable
fun SaltyExportResultScreen(
    preview: Bitmap,
    outputWidth: Int,
    outputHeight: Int,
    fileSizeLabel: String,
    formatLabel: String,
    saveState: SaltyExportSaveButtonState,
    errorMessage: String?,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onExit: () -> Unit
) {
    SaltyScreenScaffold(
        title = "Export complete",
        onBack = onExit,
        actions = listOf(
            SaltyTopBarAction(Icons.Default.Share, "Share image", SaltyTextTone.PRIMARY, onShare),
            SaltyTopBarAction(Icons.Default.Close, "Exit to project", SaltyTextTone.PRIMARY, onExit)
        )
    ) { innerPadding ->
        SaltyColumn(
            modifier = Modifier
                .saltyFillMaxSize()
                .saltyPadding(innerPadding)
                .saltyPadding(all = SaltySpace.LG),
            spacing = SaltySpace.LG
        ) {
            SaltyBox(
                modifier = Modifier.weight(1f).saltyFillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                SaltyBitmapImage(
                    bitmap = preview,
                    contentDescription = "Exported image preview",
                    modifier = Modifier.saltyFillMaxSize().testTag("export_result_preview")
                )
            }
            SaltyText(
                text = "$outputWidth x $outputHeight px  ·  $formatLabel  ·  $fileSizeLabel",
                style = SaltyTextStyle.BODY_SMALL,
                tone = SaltyTextTone.SECONDARY,
                modifier = Modifier.testTag("export_result_info")
            )
            if (errorMessage != null) {
                SaltyText(
                    text = errorMessage,
                    style = SaltyTextStyle.BODY_MEDIUM,
                    tone = SaltyTextTone.ERROR,
                    modifier = Modifier.testTag("export_result_error")
                )
            }
            SaltyColumn(
                modifier = Modifier.saltyFillMaxWidth().saltyNavigationBarsPadding(),
                spacing = SaltySpace.SM
            ) {
                when (saveState) {
                    SaltyExportSaveButtonState.SAVED -> SaltyButton(
                        text = "Saved",
                        icon = Icons.Default.Check,
                        fillWidth = true,
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.testTag("export_saved_button")
                    )
                    SaltyExportSaveButtonState.SAVING -> SaltyBox(
                        modifier = Modifier.saltyFillMaxWidth().testTag("export_saving_indicator"),
                        contentAlignment = Alignment.Center
                    ) { SaltySpinner() }
                    SaltyExportSaveButtonState.SAVE -> SaltyButton(
                        text = if (errorMessage != null) "Retry save" else "Save to Device",
                        icon = Icons.Default.FileDownload,
                        fillWidth = true,
                        onClick = onSave,
                        modifier = Modifier.testTag("export_save_button")
                    )
                }
                SaltyOutlinedButton(
                    text = "Back to project",
                    fillWidth = true,
                    onClick = onExit,
                    modifier = Modifier.testTag("export_exit_button")
                )
            }
        }
    }
}
