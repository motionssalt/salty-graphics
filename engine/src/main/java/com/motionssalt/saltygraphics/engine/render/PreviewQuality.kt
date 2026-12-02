package com.motionssalt.saltygraphics.engine.render

import kotlinx.serialization.Serializable

@Serializable
enum class PreviewQuality(val displayName: String, val scaleFactor: Float) {
    QUARTER("1/4", 0.25f),
    HALF("1/2", 0.50f),
    TWO_THIRDS("2/3", 0.667f),
    FULL("Full", 1.0f),
    // Legacy entries for backwards compatibility with saved archives
    THREE_QUARTERS("3/4", 0.75f),
    LOW("1/4", 0.25f),
    MEDIUM("1/2", 0.50f),
    HIGH("Full", 1.0f);

    fun next(): PreviewQuality = when (this) {
        QUARTER, LOW -> HALF
        HALF, MEDIUM -> TWO_THIRDS
        TWO_THIRDS, THREE_QUARTERS -> FULL
        FULL, HIGH -> QUARTER
    }

    /** The one place the preview render-target size is computed (canvas drawing and the settings diagnostic share it). */
    fun proxySize(canvasW: Int, canvasH: Int): Pair<Int, Int> =
        maxOf(1, Math.round(canvasW * scaleFactor)) to maxOf(1, Math.round(canvasH * scaleFactor))
}
