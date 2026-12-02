package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * V28/V33: connects the colour page's eyedropper button to the canvas. The page calls [start]; the editor canvas
 * observes [request], samples the composite under the finger while dragging ([Request.onSample] with final=false,
 * a live preview) and on release ([Request.onSample] with final=true, one commit), then calls [finish].
 */
object SaltyEyedropperHost {
    class Request(val onSample: (argb: Long, final: Boolean) -> Unit)

    var request by mutableStateOf<Request?>(null)
        private set

    fun start(onSample: (Long, Boolean) -> Unit) { request = Request(onSample) }
    fun cancel() { request = null }
    fun finish() { request = null }
}
