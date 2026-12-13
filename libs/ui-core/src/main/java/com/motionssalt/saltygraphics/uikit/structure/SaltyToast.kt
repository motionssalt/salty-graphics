package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicLong

/**
 * Contextual non-blocking toast (V19, V34, V48). Capsule look; the text morphs inside the
 * same capsule when it changes (for example "Optimizing media" to "Import complete") and the
 * capsule fades and slides in and out. All durations come from [SaltyTokens.motion].
 */
@Composable
fun SaltyToast(
    message: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    loading: Boolean = false
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes
    val motion = SaltyTokens.motion

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(motion.mediumMs)) + slideInVertically(tween(motion.mediumMs)) { it / 2 },
        exit = fadeOut(tween(motion.fastMs)) + slideOutVertically(tween(motion.fastMs)) { it / 2 },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .animateContentSize(tween(motion.mediumMs))
                .clip(shapes.pill)
                .background(colors.surfaceVariant.copy(alpha = 0.95f))
                .border(1.dp, colors.outline, shapes.pill)
                .padding(horizontal = SaltyTokens.spacing.lg, vertical = SaltyTokens.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp).testTag("salty_toast_progress"),
                    strokeWidth = 2.dp,
                    color = colors.primary
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            AnimatedContent(
                targetState = message,
                transitionSpec = {
                    fadeIn(tween(motion.mediumMs)) togetherWith fadeOut(tween(motion.fastMs))
                },
                label = "salty_toast_text"
            ) { text ->
                Text(
                    text = text,
                    style = SaltyTokens.typography.bodyMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

data class SaltyToastMessage(
    val id: Long,
    val text: String,
    val durationMs: Long = 2200L,
    val icon: ImageVector? = null,
    /** True while work is running: shows a progress spinner and never auto-dismisses (V47). */
    val loading: Boolean = false,
    /** Bumped on every in-place [SaltyToastManager.update] so the auto-dismiss timer restarts. */
    val revision: Int = 0
)

/**
 * In-app toast queue manager (V34, V47, V48): max 2 visible at once, auto-dismissing,
 * never covering bottom-panel controls and never blocking canvas touches.
 * [update] changes the text of a live toast in place so it morphs instead of popping.
 */
object SaltyToastManager {
    private val nextId = AtomicLong(1L)
    private val _queue = MutableStateFlow<List<SaltyToastMessage>>(emptyList())
    val queue: StateFlow<List<SaltyToastMessage>> = _queue.asStateFlow()

    /**
     * Shows a toast and returns its id (0 when [message] is blank).
     * Use [immediate] for a rejected action so its explanation is not delayed behind routine feedback.
     */
    fun show(
        message: String,
        durationMs: Long = 2200L,
        icon: ImageVector? = null,
        loading: Boolean = false,
        immediate: Boolean = false
    ): Long {
        if (message.isBlank()) return 0L
        val item = SaltyToastMessage(
            id = nextId.getAndIncrement(),
            text = message,
            durationMs = durationMs.coerceAtLeast(300L),
            icon = icon,
            loading = loading
        )
        val queued = _queue.value
        _queue.value = if (immediate) listOf(item) + queued else queued + item
        return item.id
    }

    /**
     * Morphs the toast [id] to [message] in place. If it has already gone (dismissed or never
     * shown) a fresh toast is shown instead so the user never misses the outcome.
     */
    fun update(
        id: Long,
        message: String,
        durationMs: Long = 2200L,
        icon: ImageVector? = null,
        loading: Boolean = false
    ): Long {
        if (message.isBlank()) { dismiss(id); return 0L }
        var found = false
        _queue.value = _queue.value.map { m ->
            if (m.id == id) {
                found = true
                m.copy(
                    text = message,
                    durationMs = durationMs.coerceAtLeast(300L),
                    icon = icon,
                    loading = loading,
                    revision = m.revision + 1
                )
            } else m
        }
        return if (found) id else show(message, durationMs, icon, loading)
    }

    /**
     * Runs [block] while a loading toast ([loadingText]) is visible, then morphs the same toast
     * to [completeText] (or removes it when that is null). [block] must do its heavy work off the
     * main thread; this helper never blocks the caller's thread itself.
     */
    suspend fun <T> withLoading(
        loadingText: String,
        completeText: (T) -> String?,
        block: suspend () -> T
    ): T {
        val id = show(loadingText, loading = true)
        val result = try {
            block()
        } catch (t: Throwable) {
            dismiss(id)
            throw t
        }
        val done = completeText(result)
        if (done == null) dismiss(id) else update(id, done)
        return result
    }

    fun dismiss(id: Long) {
        _queue.value = _queue.value.filterNot { it.id == id }
    }

    fun clear() {
        _queue.value = emptyList()
    }
}

@Composable
fun SaltyToastHost(
    modifier: Modifier = Modifier,
    manager: SaltyToastManager = SaltyToastManager
) {
    val queue by manager.queue.collectAsState()
    val visible = queue.take(2)
    Column(
        modifier = modifier.testTag("salty_toast_host"),
        verticalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.xs),
        horizontalAlignment = Alignment.Start
    ) {
        visible.forEach { msg ->
            key(msg.id) {
                if (!msg.loading) {
                    LaunchedEffect(msg.id, msg.revision, msg.loading) {
                        delay(msg.durationMs)
                        manager.dismiss(msg.id)
                    }
                }
                SaltyToast(
                    message = msg.text,
                    visible = true,
                    icon = msg.icon,
                    loading = msg.loading,
                    modifier = Modifier.testTag("salty_toast_item")
                )
            }
        }
    }
}

/**
 * Standard confirmation dialog for destructive or irreversible actions.
 * Allowed exception under the standing UI rule (rasterize, delete project).
 */
@Composable
fun SaltyConfirmDialog(
    title: String,
    message: String = "",
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    secondaryConfirmText: String? = null,
    onSecondaryConfirm: (() -> Unit)? = null,
    bodyContent: (@Composable () -> Unit)? = null
) {
    val colors = SaltyTokens.colors
    val shapes = SaltyTokens.shapes

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shapes.dialog,
        containerColor = colors.surface,
        title = {
            Text(
                text = title,
                style = SaltyTokens.typography.titleMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (bodyContent != null) {
                bodyContent()
            } else {
                Text(
                    text = message,
                    style = SaltyTokens.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = confirmEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(SaltyTokens.spacing.sm)) {
                TextButton(onClick = onDismiss) {
                    Text(dismissText, color = colors.textSecondary)
                }
                if (secondaryConfirmText != null && onSecondaryConfirm != null) {
                    Button(
                        onClick = onSecondaryConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.secondary,
                            contentColor = colors.onSecondary
                        )
                    ) {
                        Text(secondaryConfirmText)
                    }
                }
            }
        }
    )
}
