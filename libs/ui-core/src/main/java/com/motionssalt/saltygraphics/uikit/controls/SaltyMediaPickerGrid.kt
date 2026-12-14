package com.motionssalt.saltygraphics.uikit.controls

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.structure.SaltyBitmapImage
import com.motionssalt.saltygraphics.uikit.structure.SaltyButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyIcon
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconSize
import com.motionssalt.saltygraphics.uikit.structure.SaltyLoadingSkeleton
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/**
 * Project media picker grid embedded inside bottom-panel Fill/Add/Media pages (DS row 39).
 */
@Composable
fun SaltyMediaPickerGrid(
    media: List<Pair<String, Bitmap?>>,
    onSelectMedia: (String) -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    importLabel: String = "Import from device",
    emptyMessage: String = "No images in this project yet",
    itemSubtitles: Map<String, String> = emptyMap(),
    animatedSkeleton: Boolean = true,
    importIcon: ImageVector? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().testTag("media_picker_grid"),
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.md)
    ) {
        SaltyButton(text = importLabel, onClick = onImport, icon = importIcon)
        if (isLoading) {
            SaltyLoadingSkeleton(columns = 3, count = 6, animated = animatedSkeleton)
        } else if (media.isEmpty()) {
            SaltyText(emptyMessage, style = SaltyTextStyle.BODY_MEDIUM, tone = SaltyTextTone.SECONDARY)
        } else {
            media.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
                ) {
                    row.forEach { (path, bitmap) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(SaltyTokens.shapes.sm)
                                .background(SaltyTokens.colors.surfaceVariant)
                                .border(1.dp, SaltyTokens.colors.outlineVariant, SaltyTokens.shapes.sm)
                                .clickable { onSelectMedia(path) }
                                .padding(SaltyTokens.spacing.xs)
                                .testTag("fill_media_$path"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (bitmap != null) {
                                SaltyBitmapImage(bitmap, contentDescription = path, modifier = Modifier.size(72.dp))
                            } else {
                                Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                                    SaltyIcon(SaltyIcons.Image, tone = SaltyTextTone.SECONDARY, size = SaltyIconSize.LG)
                                }
                            }
                            SaltyText(
                                text = path.substringAfterLast('/'),
                                style = SaltyTextStyle.LABEL_SMALL,
                                maxLines = 1,
                                ellipsis = true
                            )
                            itemSubtitles[path]?.let { sub ->
                                SaltyText(
                                    text = sub,
                                    style = SaltyTextStyle.LABEL_SMALL,
                                    tone = SaltyTextTone.SECONDARY,
                                    maxLines = 1,
                                    ellipsis = true
                                )
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
