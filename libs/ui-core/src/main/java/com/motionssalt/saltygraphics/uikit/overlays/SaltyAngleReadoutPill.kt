package com.motionssalt.saltygraphics.uikit.overlays

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextWeight
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlin.math.roundToInt

/**
 * Live angle readout badge anchored near the active rotation handle on canvas.
 */
@Composable
fun SaltyAngleReadoutPill(
    label: String,
    screenPosition: Offset,
    modifier: Modifier = Modifier,
) {
    val colors = SaltyTokens.colors
    Surface(
        color = colors.primary,
        shape = SaltyTokens.shapes.lg,
        tonalElevation = SaltyTokens.elevation.md,
        modifier = modifier
            .offset {
                IntOffset((screenPosition.x - 30.dp.toPx()).roundToInt(), screenPosition.y.roundToInt())
            }
            .testTag("salty_angle_readout_pill"),
    ) {
        SaltyText(
            text = label,
            style = SaltyTextStyle.LABEL_SMALL,
            tone = SaltyTextTone.ON_PRIMARY,
            weight = SaltyTextWeight.BOLD,
            modifier = Modifier.padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.xs),
        )
    }
}
