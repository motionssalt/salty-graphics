package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.motionssalt.saltygraphics.uikit.structure.SaltyChip
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * Playback transport strip for the video editor preview (play/pause, frame step,
 * timecode readout, loop toggle, and preview quality selector).
 */
@Composable
fun SaltyTransportBar(
    isPlaying: Boolean,
    timeLabel: String,
    durationLabel: String,
    isLooping: Boolean,
    qualityLabel: String,
    onTogglePlay: () -> Unit,
    onStepBackward: () -> Unit,
    onStepForward: () -> Unit,
    onToggleLoop: () -> Unit,
    onCycleQuality: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = SaltyTokens.colors
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current
    fun fireToggleHaptic() {
        if (hapticsMode != ScrollHapticsMode.OFF) {
            SaltyHapticTable.fire(SaltyHapticEvent.KEY_TOGGLE, view)
        }
    }

    Surface(
        color = colors.surface,
        modifier = modifier
            .fillMaxWidth()
            .testTag("salty_transport_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xxs),
        ) {
            SaltyIconButton(
                icon = SaltyIcons.SkipPrevious,
                contentDescription = "Previous frame",
                onClick = {
                    fireToggleHaptic()
                    onStepBackward()
                },
                enabled = enabled,
                compact = true,
                modifier = Modifier.testTag("transport_step_prev"),
            )
            SaltyIconButton(
                icon = if (isPlaying) SaltyIcons.Pause else SaltyIcons.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                onClick = {
                    fireToggleHaptic()
                    onTogglePlay()
                },
                enabled = enabled,
                tone = if (isPlaying) SaltyTextTone.ACCENT else SaltyTextTone.PRIMARY,
                compact = true,
                modifier = Modifier.testTag("transport_play_pause"),
            )
            SaltyIconButton(
                icon = SaltyIcons.SkipNext,
                contentDescription = "Next frame",
                onClick = {
                    fireToggleHaptic()
                    onStepForward()
                },
                enabled = enabled,
                compact = true,
                modifier = Modifier.testTag("transport_step_next"),
            )
            SaltyText(
                text = "$timeLabel / $durationLabel",
                style = SaltyTextStyle.MONO,
                tone = SaltyTextTone.PRIMARY,
                maxLines = 1,
                modifier = Modifier
                    .padding(horizontal = SaltyTokens.spacing.xs)
                    .testTag("transport_time"),
            )
            Spacer(modifier = Modifier.weight(1f))
            if (trailingContent != null) {
                trailingContent()
            }
            SaltyIconButton(
                icon = SaltyIcons.Repeat,
                contentDescription = if (isLooping) "Loop on" else "Loop off",
                onClick = {
                    fireToggleHaptic()
                    onToggleLoop()
                },
                enabled = enabled,
                tone = if (isLooping) SaltyTextTone.ACCENT else SaltyTextTone.SECONDARY,
                compact = true,
                modifier = Modifier.testTag("transport_loop"),
            )
            SaltyChip(
                label = qualityLabel,
                selected = true,
                onClick = {
                    if (enabled) {
                        fireToggleHaptic()
                        onCycleQuality()
                    }
                },
                modifier = Modifier
                    .semantics { contentDescription = "Preview quality $qualityLabel" }
                    .testTag("transport_quality"),
            )
        }
    }
}
