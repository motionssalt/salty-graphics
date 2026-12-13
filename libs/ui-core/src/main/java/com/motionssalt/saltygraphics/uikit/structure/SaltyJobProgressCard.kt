package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Pure formatting for long jobs (export, pre-render, project load). */
object SaltyJobFormat {
    fun percent(progress: Float?): String =
        if (progress == null) "" else "${(progress.coerceIn(0f, 1f) * 100f).toInt()}%"

    fun eta(seconds: Long?): String {
        if (seconds == null || seconds < 0) return ""
        return when {
            seconds < 60 -> "${seconds}s left"
            seconds < 3600 -> "${seconds / 60}m ${(seconds % 60).toString().padStart(2, '0')}s left"
            else -> "${seconds / 3600}h ${((seconds % 3600) / 60).toString().padStart(2, '0')}m left"
        }
    }
}

/** Progress, estimated time left and a cancel action for any background job. [progress] null means unknown. */
@Composable
fun SaltyJobProgressCard(
    title: String,
    progress: Float?,
    modifier: Modifier = Modifier,
    etaSeconds: Long? = null,
    detail: String = "",
    onCancel: (() -> Unit)? = null
) {
    SaltyCard(modifier = modifier) {
        SaltyRow(justify = SaltyJustify.SPACE_BETWEEN, modifier = Modifier.saltyFillMaxWidth()) {
            SaltyText(title, style = SaltyTextStyle.TITLE_SMALL)
            SaltyText(SaltyJobFormat.percent(progress), style = SaltyTextStyle.LABEL_LARGE, tone = SaltyTextTone.ACCENT)
        }
        SaltyProgressBar(progress = progress)
        SaltyRow(justify = SaltyJustify.SPACE_BETWEEN, modifier = Modifier.saltyFillMaxWidth()) {
            SaltyText(
                text = listOf(detail, SaltyJobFormat.eta(etaSeconds)).filter { it.isNotEmpty() }.joinToString(" - "),
                style = SaltyTextStyle.BODY_SMALL,
                tone = SaltyTextTone.SECONDARY
            )
            if (onCancel != null) SaltyTextButton(text = "Cancel", onClick = onCancel)
        }
    }
}
