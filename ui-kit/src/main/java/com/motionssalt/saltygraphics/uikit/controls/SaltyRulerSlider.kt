package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.Job
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Universal scroll-wheel (ruler) slider.
 * Renders continuous tick marks with a center needle indicator.
 * Per V5 requirements: moderated major-tick/snap-point haptics while dragging (never during fling).
 */
@Composable
fun SaltyRulerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueCommit: (Float) -> Unit = onValueChange,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = -1000f..1000f,
    step: Float = 1f,
    unit: String = "",
    label: String = "",
    defaultValue: Float = 0f,
    onValueClick: (() -> Unit)? = null,
    onValueCancel: () -> Unit = {}
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes
    val coroutineScope = rememberCoroutineScope()

    var internalValue by remember { mutableFloatStateOf(value) }
    var dragging by remember { mutableStateOf(false) }
    val liveValue by rememberUpdatedState(value)
    val changeCallback by rememberUpdatedState(onValueChange)
    val commitCallback by rememberUpdatedState(onValueCommit)
    val cancelCallback by rememberUpdatedState(onValueCancel)
    val liveRange by rememberUpdatedState(range)
    val liveStep by rememberUpdatedState(step)
    val liveDefault by rememberUpdatedState(defaultValue)
    val hapticsMode by rememberUpdatedState(LocalScrollHapticsMode.current)
    val view = LocalView.current
    val hapticThrottle = remember { RulerHapticThrottle() }
    var fling by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(value) { if (!dragging) internalValue = value }
    DisposableEffect(Unit) { onDispose { fling?.cancel() } }
    val decayAnim = remember { Animatable(0f) }

    val tickSpacingPx = 16f
    val stepsPerTick = step.coerceAtLeast(0.01f)
    val pxPerUnit = tickSpacingPx / stepsPerTick


    // V35 control design language: [label pill] [scrub ruler with fixed accent line] [value box].
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (label.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .background(colors.surfaceVariant, shape = shapes.pill)
                    .padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.xs)
                    .testTag("ruler_label_pill"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = SaltyTokens.typography.labelMedium,
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
        }

        // The ruler track
        Box(
            modifier = Modifier
                .weight(1f)
                .height(SaltyTokens.spacing.rulerHeight)
                .background(colors.surfaceVariant.copy(alpha = 0.5f), shape = shapes.sm)
                .testTag("ruler_track")
                .pointerInput(Unit) {
                    val velocity = VelocityTracker()
                    detectDragGestures(
                        onDragStart = { fling?.cancel(); velocity.resetTracking(); hapticThrottle.reset(); internalValue = liveValue; dragging = true },
                        onDragEnd = {
                            val unitsPerSecond = -velocity.calculateVelocity().x * liveStep.coerceAtLeast(.01f) / tickSpacingPx
                            fling = coroutineScope.launch {
                                try {
                                    decayAnim.updateBounds(liveRange.start, liveRange.endInclusive)
                                    decayAnim.snapTo(internalValue)
                                    decayAnim.animateDecay(unitsPerSecond, exponentialDecay()) {
                                        internalValue = this.value.coerceIn(liveRange.start, liveRange.endInclusive)
                                        changeCallback(internalValue)
                                    }
                                    dragging = false
                                    commitCallback(internalValue)
                                } catch (_: CancellationException) { /* next gesture owns the preview */ }
                            }
                        },
                        onDragCancel = { dragging = false; internalValue = liveValue; cancelCallback() }
                    ) { change, amount ->
                        velocity.addPosition(change.uptimeMillis, change.position)
                        change.consume()
                        val prev = internalValue
                        internalValue = (internalValue - amount.x * liveStep.coerceAtLeast(.01f) / tickSpacingPx)
                            .coerceIn(liveRange.start, liveRange.endInclusive)
                        hapticThrottle.onDragValueChanged(
                            mode = hapticsMode,
                            prevValue = prev,
                            newValue = internalValue,
                            step = liveStep,
                            defaultValue = liveDefault,
                            isFling = false,
                            systemEnabled = SaltyHaptics.isSystemTouchFeedbackEnabled(view.context)
                        ) {
                            SaltyHaptics.onScrollTick(view)
                        }
                        changeCallback(internalValue)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val centerX = width / 2f

                val visibleUnitsLeft = centerX / pxPerUnit
                val minVisible = internalValue - visibleUnitsLeft
                val maxVisible = internalValue + visibleUnitsLeft

                val firstTickIndex = (minVisible / stepsPerTick).toInt() - 1
                val lastTickIndex = (maxVisible / stepsPerTick).toInt() + 1

                for (i in firstTickIndex..lastTickIndex) {
                    val tickVal = i * stepsPerTick
                    if (tickVal !in range.start..range.endInclusive) continue

                    val x = centerX + (tickVal - internalValue) * pxPerUnit
                    if (x < 0f || x > width) continue

                    val isMajor = (i % 5 == 0)
                    val tickHeight = if (isMajor) height * 0.55f else height * 0.35f
                    val yStart = height - tickHeight
                    val yEnd = height - 4f

                    drawLine(
                        color = if (isMajor) colors.outline else colors.outlineVariant,
                        start = Offset(x, yStart),
                        end = Offset(x, yEnd),
                        strokeWidth = if (isMajor) 2f else 1.2f,
                        cap = StrokeCap.Round
                    )
                }

                // Center needle indicator
                drawLine(
                    color = colors.primary,
                    start = Offset(centerX, 2f),
                    end = Offset(centerX, height - 2f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Rounded value box on the right; tapping it opens exact value entry.
        Box(
            modifier = Modifier
                .background(colors.surfaceVariant, shape = shapes.sm)
                .border(1.dp, colors.outlineVariant, shapes.sm)
                .clickable { onValueClick?.invoke() }
                .padding(horizontal = SaltyTokens.spacing.sm, vertical = SaltyTokens.spacing.xs)
                .testTag("ruler_value_box"),
            contentAlignment = Alignment.Center
        ) {
            val formatted = if (step >= 1f) internalValue.roundToInt().toString() else String.format("%.1f", internalValue)
            Text(
                text = if (unit.isNotEmpty()) "$formatted $unit" else formatted,
                style = SaltyTokens.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
                maxLines = 1
            )
        }
    }
}


/**
 * Shared scroll-wheel ruler slider paired with inline panel-native exact value entry.
 */
@Composable
fun SaltyNumberControl(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    onPreview: (Float) -> Unit,
    onCommit: (Float) -> Unit,
    modifier: Modifier = Modifier,
    step: Float = 1f,
    unit: String = "",
    defaultValue: Float = 0f.coerceIn(min, max),
    onExactCommit: (Float) -> Unit = onCommit
) {
    var editing by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var pending by remember { mutableFloatStateOf(value) }
    LaunchedEffect(value) { pending = value }
    val colors = SaltyTokens.colors

    Column(modifier = modifier.fillMaxWidth()) {
        SaltyRulerSlider(
            value = value,
            onValueChange = {
                pending = it
                onPreview(it)
            },
            onValueCommit = { onCommit(pending) },
            range = min..max,
            step = step,
            unit = unit,
            label = label,
            defaultValue = defaultValue,
            onValueClick = {
                input = value.toString()
                editing = true
            }
        )
        if (editing) {
            val parsed = input.trim().toFloatOrNull()?.takeIf { it.isFinite() && it in min..max }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = SaltyTokens.spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs)
            ) {
                SaltyTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = label,
                    isError = parsed == null,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("entry_$label")
                )
                androidx.compose.material3.TextButton(onClick = { editing = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
                androidx.compose.material3.TextButton(
                    enabled = parsed != null,
                    onClick = {
                        parsed?.let { onExactCommit(it) }
                        editing = false
                    }
                ) {
                    Text("Done", color = if (parsed != null) colors.primary else colors.textDisabled)
                }
            }
        }
    }
}
