package com.motionssalt.saltygraphics.uikit.structure

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * Project gallery card used on Home screens.
 * Uses tap/long-press selection indicator badge without any Checkbox.
 */
@Composable
fun SaltyProjectCard(
    name: String,
    width: Int,
    height: Int,
    layerCount: Int,
    thumbnailBitmap: Bitmap?,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    placeholderIcon: ImageVector = SaltyIcons.Image,
    selectedIcon: ImageVector = SaltyIcons.Check
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes
    SaltyCard(
        modifier = modifier,
        isSelected = isSelected,
        padding = SaltySpace.MD,
        spacing = SaltySpace.SM,
        onClick = onClick,
        onLongClick = onLongClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 5f)
                .clip(shapes.md)
                .background(colors.background),
            contentAlignment = Alignment.Center
        ) {
            if (thumbnailBitmap != null) {
                SaltyBitmapImage(
                    bitmap = thumbnailBitmap,
                    contentDescription = "Project Thumbnail",
                    modifier = Modifier.fillMaxSize(),
                    fitCenter = true
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SaltyIcon(
                        icon = placeholderIcon,
                        tone = if (isSelected) SaltyTextTone.ACCENT else SaltyTextTone.SECONDARY,
                        size = SaltyIconSize.XL
                    )
                    Spacer(Modifier.height(SaltyTokens.spacing.xs))
                    SaltyText(
                        text = "$width x $height",
                        style = SaltyTextStyle.LABEL_SMALL,
                        tone = SaltyTextTone.SECONDARY
                    )
                }
            }

            if (isSelectionMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(SaltyTokens.spacing.sm)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) colors.primary else colors.surface.copy(alpha = 0.85f))
                        .border(1.5.dp, if (isSelected) colors.primary else colors.outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = selectedIcon,
                            contentDescription = "Selected",
                            tint = colors.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        SaltyText(
            text = name,
            style = SaltyTextStyle.TITLE_MEDIUM,
            weight = SaltyTextWeight.MEDIUM,
            maxLines = 1,
            ellipsis = true
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val detail = subtitle ?: when (layerCount) {
                0 -> "No layers"
                1 -> "1 layer"
                else -> "$layerCount layers"
            }
            SaltyText(detail, style = SaltyTextStyle.BODY_SMALL, tone = SaltyTextTone.SECONDARY)
            SaltyText("${width}x${height}", style = SaltyTextStyle.LABEL_SMALL, tone = SaltyTextTone.SECONDARY)
        }
    }
}
