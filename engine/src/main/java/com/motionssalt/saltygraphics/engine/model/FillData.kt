package com.motionssalt.saltygraphics.engine.model

import com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects

import kotlinx.serialization.Serializable

@Serializable
enum class FillType(val displayName: String) {
    SOLID("Solid Color"),
    GRADIENT("Gradient"),
    MEDIA("Media Fill")
}

@Serializable
enum class MediaScaleMode(val displayName: String) {
    FILL("Fill"),       // Cover layer area, crop overflow
    FIT("Fit"),         // Fit completely inside bounds, letterbox/transparent empty space
    STRETCH("Stretch")  // Distort independently in X and Y to exact layer bounds
}

@Serializable
data class FillData(
    val type: FillType = FillType.SOLID,
    val solidColor: Long = 0xFF00E5FFL, // ARGB
    val solidOpacity: Float = 1.0f,
    val gradient: GradientData = GradientData(),
    val mediaAssetPath: String? = null,
    val mediaScaleMode: MediaScaleMode = MediaScaleMode.FILL,
    val mediaOffsetX: Float = 0f, // Offset within fill bounds (-1..1)
    val mediaOffsetY: Float = 0f,
    val mediaScale: Float = 1.0f, // Scale factor (0.1..10)
    val mediaRotation: Float = 0f // Rotation degrees (-360..360)
) {
    val effectiveSolidArgb: Long
        get() {
            val a = ((solidColor shr 24 and 0xFF) / 255f * solidOpacity.coerceIn(0f, 1f) * 255f).toInt().coerceIn(0, 255)
            return ((a.toLong() and 0xFF) shl 24) or (solidColor and 0x00FFFFFFL)
        }
}

/** Synchronise legacy editors without allowing fill to change stroke or shadow. */
fun Layer.withUniversalFill(fill: FillData): Layer {
    val fillIdx = effects.indexOfFirst { it.effectId == CoreLayerEffects.FILL }
    val withInstance = if (fillIdx < 0) this else copy(effects = effects.toMutableList().also { l ->
        l[fillIdx] = CoreLayerEffects.fillToEffect(fill, l[fillIdx].isEnabled).copy(id = l[fillIdx].id)
    })
    val base = withInstance.copy(fillData = fill)
    return when (type) {
        LayerType.SHAPE -> base.copy(shapeData = (shapeData ?: ShapeData()).copy(
            fillColor = fill.effectiveSolidArgb, hasFill = fill.type != FillType.SOLID || fill.effectiveSolidArgb ushr 24 != 0L))
        LayerType.TEXT -> base.copy(textData = (textData ?: TextLayerData()).copy(color = fill.effectiveSolidArgb))
        LayerType.VECTOR -> base.withVectorPaths(editablePaths.map { it.copy(
            fillColor = fill.effectiveSolidArgb, hasFill = fill.type != FillType.SOLID || fill.effectiveSolidArgb ushr 24 != 0L) })
        LayerType.MEDIA -> if (fill.type == FillType.MEDIA) base.copy(mediaAssetPath = fill.mediaAssetPath) else base
        else -> base
    }
}
