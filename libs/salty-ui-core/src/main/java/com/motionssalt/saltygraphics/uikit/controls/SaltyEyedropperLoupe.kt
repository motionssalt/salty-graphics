package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlin.math.roundToInt

/** W9: how far above the finger the loupe centre sits (dp) and its diameter (dp). Tests read these. */
object SaltyLoupeGeometry {
    const val DIAMETER_DP = 112f
    const val GAP_DP = 28f
    /** Top-left of the loupe in px for a finger at ([fx],[fy]), clamped into a [w] x [h] view; always ABOVE the finger when it fits. */
    fun topLeft(fx: Float, fy: Float, density: Float, w: Float, h: Float): Offset {
        val d = DIAMETER_DP * density; val gap = GAP_DP * density
        val x = (fx - d / 2f).coerceIn(0f, (w - d).coerceAtLeast(0f))
        val y = (fy - gap - d).coerceAtLeast(0f)
        return Offset(x, y)
    }
}

/**
 * W9 universal on-canvas component: a circular magnifier (about 8x) with a one-pixel centre reticle and a thick ring
 * tinted with the live sampled colour, placed above the finger. Reads [SaltyEyedropperHost.loupe]; draws nothing otherwise.
 * Mounted inside the canvas surface so it never covers the bottom panel.
 */
@Composable
fun SaltyEyedropperLoupe(modifier: Modifier = Modifier) {
    val loupe = SaltyEyedropperHost.loupe ?: return
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = androidx.compose.ui.platform.LocalDensity.current.density
        val w = constraints.maxWidth.toFloat(); val h = constraints.maxHeight.toFloat()
        val tl = SaltyLoupeGeometry.topLeft(loupe.fingerX, loupe.fingerY, density, w, h)
        val dPx = SaltyLoupeGeometry.DIAMETER_DP * density
        Canvas(
            Modifier.offset { androidx.compose.ui.unit.IntOffset(tl.x.roundToInt(), tl.y.roundToInt()) }
                .size(SaltyLoupeGeometry.DIAMETER_DP.dp)
                .testTag("eyedropper_loupe")
        ) {
            val n = loupe.cropSize
            val cell = size.width / n
            val ring = 6.dp.toPx()
            val circle = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset.Zero, size)) }
            clipPath(circle) {
                drawRect(Color(0xFF202020))
                for (y in 0 until n) for (x in 0 until n) {
                    drawRect(Color(loupe.crop[y * n + x]), Offset(x * cell, y * cell), Size(cell + 0.5f, cell + 0.5f))
                }
                // One-pixel reticle: the magnified pixel under the finger (the exact sampled one).
                val c = n / 2
                drawRect(Color.Black, Offset(c * cell, c * cell), Size(cell, cell), style = Stroke(2f))
                drawRect(Color.White, Offset(c * cell + 2f, c * cell + 2f), Size(cell - 4f, cell - 4f), style = Stroke(1.5f))
            }
            drawCircle(Color(loupe.color.toInt()).copy(alpha = 1f), radius = size.width / 2f - ring / 2f, style = Stroke(ring))
            drawCircle(Color.Black.copy(alpha = .55f), radius = size.width / 2f, style = Stroke(1.5f))
        }
    }
}

/** W9: the slim bar the colour page collapses to while sampling: live colour, hint, Cancel and Apply. */
@Composable
fun SaltyEyedropperBar(modifier: Modifier = Modifier) {
    val colors = SaltyTokens.colors
    val shown = SaltyEyedropperHost.loupe?.color ?: SaltyEyedropperHost.pending
    Row(
        modifier.fillMaxWidth().testTag("eyedropper_bar"),
        horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(32.dp).background(if (shown != null) Color(shown.toInt()) else Color.Transparent)
                .testTag("eyedropper_bar_swatch")
        )
        Text(
            if (shown != null) String.format(java.util.Locale.US, "#%08X", shown) else "Touch and drag on the canvas",
            color = colors.onSurface, modifier = Modifier.weight(1f).testTag("eyedropper_bar_label")
        )
        OutlinedButton(onClick = { SaltyEyedropperHost.cancel() }, modifier = Modifier.testTag("eyedropper_cancel")) { Text("Cancel") }
        Button(
            onClick = { SaltyEyedropperHost.apply() },
            enabled = SaltyEyedropperHost.pending != null,
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
            modifier = Modifier.testTag("eyedropper_apply")
        ) { Text("Apply") }
    }
}
