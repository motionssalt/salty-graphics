package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.tokens.SaltyMotion
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens

/** Tonal placeholder box used to hold grid/list geometry before thumbnails or cards finish loading (DS row 45). */
@Composable
fun SaltySkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = SaltyTokens.shapes.md,
    animated: Boolean = true
) {
    val alpha = if (animated) {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val value by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = SaltyMotion.slowMs * 2),
                repeatMode = RepeatMode.Reverse
            ),
            label = "skeletonAlpha"
        )
        value
    } else {
        0.65f
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(SaltyTokens.colors.surfaceVariant.copy(alpha = alpha))
    )
}

/**
 * Grid or column of placeholder skeleton cards so loading states keep stable geometry without layout jumps.
 */
@Composable
fun SaltyLoadingSkeleton(
    modifier: Modifier = Modifier,
    columns: Int = 3,
    count: Int = 6,
    itemAspectRatio: Float = 1f,
    animated: Boolean = true
) {
    val cols = columns.coerceAtLeast(1)
    val total = count.coerceAtLeast(1)
    Column(
        modifier = modifier.fillMaxWidth().testTag("salty_loading_skeleton"),
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
    ) {
        (0 until total).toList().chunked(cols).forEach { rowIndices ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
            ) {
                rowIndices.forEach { index ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(SaltyTokens.shapes.card)
                            .background(SaltyTokens.colors.surface)
                            .padding(SaltyTokens.spacing.sm)
                            .testTag("salty_skeleton_item_$index"),
                        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs)
                    ) {
                        SaltySkeletonBox(
                            modifier = Modifier.fillMaxWidth().aspectRatio(itemAspectRatio),
                            shape = SaltyTokens.shapes.sm,
                            animated = animated
                        )
                        SaltySkeletonBox(
                            modifier = Modifier.fillMaxWidth(0.75f).height(SaltyTokens.spacing.md),
                            shape = SaltyTokens.shapes.xs,
                            animated = animated
                        )
                    }
                }
                repeat(cols - rowIndices.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
