package com.motionssalt.saltygraphics.engine.action

import com.motionssalt.saltygraphics.engine.model.Layer
import com.motionssalt.saltygraphics.engine.model.withUniversalFill
import com.motionssalt.saltygraphics.engine.model.ProjectDocument
import kotlinx.serialization.Serializable

@Serializable
enum class PasteMode(val displayName: String) {
    TRANSFORM_ONLY("Transform only"),
    EFFECTS_ONLY("Effects only"),
    BOTH("Both (Transform & Effects)"),
    SELECTIVE("Selective Properties")
}

data class SelectivePasteProperties(
    val transform: Boolean = true,
    val effects: Boolean = true,
    val fill: Boolean = true,
    val stroke: Boolean = true,
    val shadow: Boolean = true,
    val blendMode: Boolean = true,
    val opacity: Boolean = true,
    val mask: Boolean = true
)

/**
 * Global clipboard: holds copied layer properties and survives jumps across history branches.
 */
object GlobalClipboard {
    var copiedLayer: Layer? = null
        private set

    var copiedLayers: List<Layer> = emptyList()
        private set

    fun copy(layer: Layer) {
        copiedLayer = layer
        copiedLayers = listOf(layer)
    }

    fun copyMultiple(layers: List<Layer>) {
        copiedLayers = layers
        copiedLayer = if (layers.size == 1) layers.first() else null
    }

    fun hasContent(): Boolean = copiedLayer != null || copiedLayers.isNotEmpty()
    fun isMultiple(): Boolean = copiedLayers.size > 1

    fun clear() {
        copiedLayer = null
        copiedLayers = emptyList()
    }

    /**
     * Applies copied properties to a target layer according to PasteMode or SelectivePasteProperties.
     * Pasting REPLACES target's existing values as per section 3.9 and T24.
     */
    fun applyTo(target: Layer, mode: PasteMode): Layer {
        val source = copiedLayer ?: return target
        return when (mode) {
            PasteMode.TRANSFORM_ONLY -> target.copy(transform = source.transform)
            PasteMode.EFFECTS_ONLY -> target.copy(effects = freshEffectIds(source.effects))
            PasteMode.BOTH -> target.copy(transform = source.transform, effects = freshEffectIds(source.effects))
            PasteMode.SELECTIVE -> applySelective(target, source, SelectivePasteProperties())
        }
    }

    /** W2: pasted instances get their own ids so ids stay unique per layer and across copies. */
    private fun freshEffectIds(list: List<com.motionssalt.saltygraphics.engine.effect.EffectInstance>) =
        list.map { it.copy(id = java.util.UUID.randomUUID().toString()) }

    fun applySelective(target: Layer, source: Layer, props: SelectivePasteProperties): Layer {
        var result = target
        if (props.transform) result = result.copy(transform = source.transform)
        if (props.effects) result = result.copy(effects = freshEffectIds(source.effects))
        if (props.fill) result = result.withUniversalFill(source.effectiveFill)
        if (props.stroke) result = com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects.writeStroke(result, source.effectiveStroke)
        if (props.shadow) result = com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects.writeShadow(result, source.effectiveShadow)
        if (props.blendMode) result = result.copy(blendMode = source.blendMode)
        if (props.opacity) result = result.copy(opacity = source.opacity)
        if (props.mask) result = result.copy(
            maskType = source.effectiveMaskType,
            maskSourceLayerId = source.effectiveMaskSourceLayerId,
            isMaskInverted = source.effectiveMaskInverted
        )
        return result
    }
}

typealias ActionNode = com.motionssalt.saltyui.history.ActionNode<ProjectDocument>
typealias ActionTreeSnapshot = com.motionssalt.saltyui.history.ActionTreeSnapshot<ProjectDocument>

/** Keep Graphics selection and timestamp policy out of the shared history implementation. */
class ActionTree(initialDocument: ProjectDocument) : com.motionssalt.saltyui.history.ActionTree<ProjectDocument>(
    initialDocument,
    normalize = { it.copy(selectedLayerIds = emptySet()) },
    equivalent = { a, b -> a.copy(updatedAt = b.updatedAt) == b },
) {
    companion object {
        fun fromSnapshot(snapshot: ActionTreeSnapshot, fallbackDocument: ProjectDocument): ActionTree =
            ActionTree(fallbackDocument).also { it.restore(snapshot, fallbackDocument) }
    }
}
