package com.motionssalt.saltygraphics.uikit.structure

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.engine.effect.GlowImage
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/** Converts an engine float image (RGBA, 0..1) to an Android bitmap for display. */
fun GlowImage.toBitmap(): Bitmap {
    val pixels = IntArray(width * height)
    for (y in 0 until height) for (x in 0 until width) {
        fun ch(c: Int) = (get(x, y, c).coerceIn(0f, 1f) * 255f + 0.5f).toInt()
        pixels[y * width + x] = (ch(3) shl 24) or (ch(0) shl 16) or (ch(1) shl 8) or ch(2)
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

/**
 * Library tile with a square thumbnail above a one-line name. A fallback icon shows while the thumbnail
 * is missing or still being produced. Used by the Effects Library and reusable for any picker grid.
 */
@Composable
fun SaltyThumbnailTile(
    title: String,
    thumbnail: Bitmap?,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    fallbackIcon: ImageVector = Icons.Default.AutoAwesome
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes
    Column(
        modifier = modifier
            .clip(shapes.tile)
            .background(colors.surfaceVariant)
            .border(1.dp, colors.outlineVariant, shapes.tile)
            .clickable(onClick = onClick)
            .padding(SaltyTokens.spacing.xs)
            .testTag(tag)
            .semantics(mergeDescendants = true) { contentDescription = "Add $title" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xxs)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shapes.xs)
                .background(colors.surface)
                .testTag("${tag}_thumbnail"),
            contentAlignment = Alignment.Center
        ) {
            if (thumbnail != null) {
                SaltyBitmapImage(bitmap = thumbnail, contentDescription = null, modifier = Modifier.fillMaxWidth(), fitCenter = false)
            } else {
                Icon(fallbackIcon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(24.dp))
            }
        }
        SaltyText(
            text = title,
            style = SaltyTextStyle.LABEL_SMALL,
            tone = SaltyTextTone.SECONDARY,
            maxLines = 1,
            ellipsis = true
        )
    }
}

data class ThumbnailTileItem(val id: String, val title: String, val thumbnail: Bitmap?)

/**
 * Non-lazy grid of [SaltyThumbnailTile]s with equal-width columns, safe inside a scrolling panel page.
 * Tiles are tagged "${tagPrefix}_<id>".
 */
@Composable
fun SaltyThumbnailGrid(
    items: List<ThumbnailTileItem>,
    onItemClick: (String) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier,
    columns: Int = 3
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
    ) {
        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
            ) {
                rowItems.forEach { item ->
                    SaltyThumbnailTile(
                        title = item.title,
                        thumbnail = item.thumbnail,
                        onClick = { onItemClick(item.id) },
                        tag = "${tagPrefix}_${item.id}",
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
