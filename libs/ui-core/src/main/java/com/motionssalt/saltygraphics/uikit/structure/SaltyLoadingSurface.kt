package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/** Domain-free state of a long-running load (a project, a media file, a cache). */
sealed interface LoadingSurfaceState {
    /** [phase] is the human readable step name; [step] counts from 1 to [total]. */
    data class Loading(val phase: String, val step: Int, val total: Int) : LoadingSurfaceState
    data class Failed(val message: String) : LoadingSurfaceState
    data object Ready : LoadingSurfaceState
}

/** All visible words are parameters so the surface carries no product text (DS row 20). */
data class LoadingSurfaceLabels(
    val loadingTitle: (phase: String) -> String = { "Loading: $it" },
    val stepText: (step: Int, total: Int) -> String = { s, t -> "Step $s of $t" },
    val failedTitle: String = "Could not load",
    val readyTitle: String = "Ready",
    val retry: String = "Retry",
    val alternative: String = "Try another way",
    val back: String = "Back"
)

/**
 * Full-panel progress and error recovery surface. [onAlternative] is shown only on failure and only when
 * set (for example "open in safe mode"). Tags: loading_surface, loading_surface_retry, loading_surface_alt,
 * loading_surface_back.
 */
@Composable
fun SaltyLoadingSurface(
    state: LoadingSurfaceState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    onAlternative: (() -> Unit)? = null,
    labels: LoadingSurfaceLabels = LoadingSurfaceLabels()
) {
    Box(
        modifier = modifier.fillMaxSize().testTag("loading_surface"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp).padding(SaltyTokens.spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.lg)
        ) {
            when (state) {
                is LoadingSurfaceState.Failed -> {
                    SaltyText(labels.failedTitle, style = SaltyTextStyle.TITLE_MEDIUM, weight = SaltyTextWeight.BOLD)
                    SaltyText(state.message, style = SaltyTextStyle.BODY_MEDIUM, tone = SaltyTextTone.SECONDARY)
                    if (onRetry != null) SaltyButton(text = labels.retry, onClick = onRetry, modifier = Modifier.testTag("loading_surface_retry"))
                    if (onAlternative != null) SaltyOutlinedButton(text = labels.alternative, onClick = onAlternative, modifier = Modifier.testTag("loading_surface_alt"))
                    SaltyTextButton(text = labels.back, onClick = onBack, tone = SaltyTextTone.SECONDARY, modifier = Modifier.testTag("loading_surface_back"))
                }
                is LoadingSurfaceState.Loading -> {
                    SaltyProgressBar(progress = state.step.toFloat() / state.total.coerceAtLeast(1))
                    SaltyText(labels.loadingTitle(state.phase), style = SaltyTextStyle.BODY_MEDIUM)
                    SaltyText(labels.stepText(state.step, state.total), style = SaltyTextStyle.LABEL_MEDIUM, tone = SaltyTextTone.SECONDARY)
                    SaltyTextButton(text = labels.back, onClick = onBack, tone = SaltyTextTone.SECONDARY, modifier = Modifier.testTag("loading_surface_back"))
                }
                LoadingSurfaceState.Ready -> SaltyText(labels.readyTitle, style = SaltyTextStyle.BODY_MEDIUM)
            }
        }
    }
}
