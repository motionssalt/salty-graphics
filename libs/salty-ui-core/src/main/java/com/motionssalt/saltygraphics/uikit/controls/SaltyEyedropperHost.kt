package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * V28/V33/W9: connects the colour page's eyedropper button to the canvas.
 *
 * Flow (W9, release-to-sample with Apply/Cancel, decision logged in docs/DECISIONS.md):
 *  1. The page calls [start]; the picker page minimises to a slim Cancel/Apply bar so the whole canvas is visible.
 *  2. While a finger is down on the canvas the editor publishes a [Loupe] (magnified crop, offset above the finger).
 *  3. Releasing the finger samples the exact pixel under the crosshair: [pending] is set and [Request.onSample]
 *     (final = false) previews it on the target. The user may re-pick as often as they like.
 *  4. [apply] commits [pending] (one history action, final = true) and restores the full picker; [cancel] reverts.
 */
object SaltyEyedropperHost {
    class Request(val onSample: (argb: Long, final: Boolean) -> Unit, val onCancel: () -> Unit = {})

    /** What the loupe overlay draws: finger position in canvas-view pixels, the sampled colour and an n x n ARGB crop. */
    class Loupe(val fingerX: Float, val fingerY: Float, val color: Long, val crop: IntArray, val cropSize: Int)

    var request by mutableStateOf<Request?>(null)
        private set
    var loupe by mutableStateOf<Loupe?>(null)
    /** Colour sampled on the last release, waiting for Apply. */
    var pending by mutableStateOf<Long?>(null)

    fun start(onSample: (Long, Boolean) -> Unit, onCancel: () -> Unit = {}) {
        loupe = null; pending = null
        request = Request(onSample, onCancel)
    }

    fun start(onSample: (Long, Boolean) -> Unit) = start(onSample, {})

    /** Confirms the sampled colour: one commit, then the full picker returns. */
    fun apply() {
        val r = request ?: return
        val c = pending
        finish()
        if (c != null) r.onSample(c, true)
    }

    /** Ends sampling and lets the target revert its live preview. A no-op when nothing is active. */
    fun cancel() {
        val r = request ?: return
        val hadPreview = pending != null
        finish()
        if (hadPreview) r.onCancel()
    }

    fun finish() { request = null; loupe = null; pending = null }
}
