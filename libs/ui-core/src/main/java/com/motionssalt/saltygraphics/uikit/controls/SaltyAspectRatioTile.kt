package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextWeight
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * Aspect ratio preset visual tile using proportional indicator boxes.
 */
@Composable
fun SaltyAspectRatioTile(
    ratioWidth: Float,
    ratioHeight: Float,
    displayRatio: String,
    shortName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compactWidth: Boolean = false
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes
    val maxBox = 34f
    val rw = ratioWidth.coerceAtLeast(0.1f)
    val rh = ratioHeight.coerceAtLeast(0.1f)
    val (boxW, boxH) = if (rw >= rh) {
        maxBox to (maxBox * (rh / rw)).coerceIn(8f, maxBox)
    } else {
        (maxBox * (rw / rh)).coerceIn(8f, maxBox) to maxBox
    }

    Box(
        modifier = modifier
            .then(if (compactWidth) Modifier.width(82.dp) else Modifier)
            .clip(shapes.lg)
            .background(if (isSelected) colors.primary.copy(alpha = 0.15f) else colors.surface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) colors.primary else colors.outline.copy(alpha = 0.5f),
                shape = shapes.lg
            )
            .clickable(onClick = onClick)
            .padding(vertical = SaltyTokens.spacing.md, horizontal = SaltyTokens.spacing.xs),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(42.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = boxW.dp, height = boxH.dp)
                        .clip(shapes.xs)
                        .background(if (isSelected) colors.primary else colors.textPrimary.copy(alpha = 0.35f))
                )
            }
            Spacer(Modifier.height(SaltyTokens.spacing.xs))
            SaltyText(
                text = displayRatio,
                style = SaltyTextStyle.LABEL_MEDIUM,
                tone = if (isSelected) SaltyTextTone.ACCENT else SaltyTextTone.PRIMARY,
                weight = if (isSelected) SaltyTextWeight.BOLD else SaltyTextWeight.MEDIUM,
                maxLines = 1
            )
            SaltyText(
                text = shortName,
                style = SaltyTextStyle.LABEL_SMALL,
                tone = if (isSelected) SaltyTextTone.ACCENT else SaltyTextTone.SECONDARY,
                maxLines = 1
            )
        }
    }
}
