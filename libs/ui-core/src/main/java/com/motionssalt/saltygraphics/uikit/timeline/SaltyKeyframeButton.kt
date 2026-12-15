package com.motionssalt.saltygraphics.uikit.timeline

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.controls.LocalScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticEvent
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconButton
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/** The three states of the diamond that sits beside every animatable control. */
enum class SaltyKeyframeState { NONE, HAS_KEYFRAMES, ON_KEYFRAME }

/**
 * Keyframe diamond with previous/next keyframe arrows (design-system row 27). Empty diamond: the
 * property has no keyframes; outlined with a dot: it has keyframes but none at the playhead; filled:
 * there is a keyframe at the playhead. Tapping adds (or removes, when filled) the keyframe here.
 */
@Composable
fun SaltyKeyframeButton(
    state: SaltyKeyframeState,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val colors = SaltyTokens.colors
    val view = LocalView.current
    val hapticsMode = LocalScrollHapticsMode.current
    val accent = colors.primary
    val idle = if (enabled) colors.textSecondary else colors.textDisabled
    val a11y = when (state) {
        SaltyKeyframeState.ON_KEYFRAME -> "Remove keyframe"
        else -> "Add keyframe"
    }
    Row(
        modifier = modifier.testTag("salty_keyframe_button"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.none),
    ) {
        if (onPrevious != null) {
            SaltyIconButton(
                icon = SaltyIcons.ChevronLeft,
                contentDescription = "Previous keyframe",
                onClick = onPrevious,
                enabled = enabled && state != SaltyKeyframeState.NONE,
                compact = true,
                modifier = Modifier.testTag("keyframe_prev"),
            )
        }
        Box(
            modifier = Modifier
                .size(SaltyTokens.spacing.touchTargetMin)
                .testTag("keyframe_toggle")
                .semantics {
                    role = Role.Button
                    contentDescription = a11y
                    stateDescription = when (state) {
                        SaltyKeyframeState.NONE -> "No keyframes"
                        SaltyKeyframeState.HAS_KEYFRAMES -> "Animated"
                        SaltyKeyframeState.ON_KEYFRAME -> "Keyframe at playhead"
                    }
                }
                .clickable(enabled = enabled) {
                    if (hapticsMode != ScrollHapticsMode.OFF) {
                        SaltyHapticTable.fire(
                            if (state == SaltyKeyframeState.ON_KEYFRAME) SaltyHapticEvent.KEY_TOGGLE else SaltyHapticEvent.KEYFRAME_ADD,
                            view,
                        )
                    }
                    onToggle()
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(20.dp)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension / 2f
                val p = Path().apply {
                    moveTo(c.x, c.y - r)
                    lineTo(c.x + r, c.y)
                    lineTo(c.x, c.y + r)
                    lineTo(c.x - r, c.y)
                    close()
                }
                when (state) {
                    SaltyKeyframeState.ON_KEYFRAME -> drawPath(p, accent)
                    SaltyKeyframeState.HAS_KEYFRAMES -> {
                        drawPath(p, accent, style = Stroke(width = 2.dp.toPx()))
                        drawCircle(accent, radius = 2.5.dp.toPx(), center = c)
                    }
                    SaltyKeyframeState.NONE -> drawPath(p, idle, style = Stroke(width = 2.dp.toPx()))
                }
            }
        }
        if (onNext != null) {
            SaltyIconButton(
                icon = SaltyIcons.ChevronRight,
                contentDescription = "Next keyframe",
                onClick = onNext,
                enabled = enabled && state != SaltyKeyframeState.NONE,
                compact = true,
                modifier = Modifier.testTag("keyframe_next"),
            )
        }
    }
}
