package com.motionssalt.saltygraphics.engine.effect

import com.motionssalt.saltygraphics.engine.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * V30: Fill, Border and Shadow as ordinary effects (data only, no UI of their own).
 * Stack semantics (decision): Layer.effects is in PROCESSING order, index 0 first; each effect receives
 * the output of the ones before it. Migration yields Fill, Border, Shadow, which reproduces the legacy look
 * (shadow behind fill+stroke). New effects are appended (they act on everything made so far).
 * Opacity, blend mode and mask are NOT effects and always apply last (V31).
 */
object CoreLayerEffects {
    const val FILL = "fill"; const val BORDER = "border"; const val SHADOW = "shadow"
    const val CATEGORY = "Style"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun f(id: String, label: String, def: Float, min: Float, max: Float, step: Float = 0.1f, unit: String = "") =
        ControlDefinition(id, label, ControlType.SLIDER, def, min, max, step, unit)

    val FILL_DEFINITION = EffectDefinition(FILL, "Fill", "Solid, gradient or media fill.", "",
        listOf(ControlDefinition("fill_type", "Type", ControlType.SEGMENTED_CHIPS, options = FillType.values().map { it.displayName })))
    val BORDER_DEFINITION = EffectDefinition(BORDER, "Border", "Stroke with alignment, dashes, caps and joins.", "", listOf(
        f("width", "Width", 4f, 0f, 200f, 0.5f, "px"), f("opacity", "Opacity", 1f, 0f, 1f, 0.01f),
        ControlDefinition("color", "Color", ControlType.COLOR_PICKER, defaultColor = 0xFFFFFFFFL),
        ControlDefinition("alignment", "Alignment", ControlType.SEGMENTED_CHIPS, options = StrokeAlignment.values().map { it.displayName }),
        ControlDefinition("cap", "Cap", ControlType.SEGMENTED_CHIPS, options = VectorCap.values().map { it.name }),
        ControlDefinition("join", "Join", ControlType.SEGMENTED_CHIPS, options = VectorJoin.values().map { it.name }),
        ControlDefinition("dashed", "Dashed", ControlType.TOGGLE),
        f("dash_length", "Dash", 12f, 0f, 200f, 0.5f, "px"), f("dash_gap", "Gap", 8f, 0f, 200f, 0.5f, "px")))
    val SHADOW_DEFINITION = EffectDefinition(SHADOW, "Shadow", "Drop shadow from the full silhouette.", "", listOf(
        ControlDefinition("color", "Color", ControlType.COLOR_PICKER, defaultColor = 0xFF000000L),
        f("opacity", "Opacity", 0.5f, 0f, 1f, 0.01f), f("angle", "Light angle", 45f, -360f, 360f, 1f, "deg"),
        f("distance", "Distance", 10f, 0f, 500f, 0.5f, "px"), f("blur", "Blur", 16f, 0f, 500f, 0.5f, "px"),
        f("spread", "Spread", 0f, -200f, 200f, 0.5f, "px"),
        ControlDefinition("blend", "Blend mode", ControlType.DROPDOWN, options = BlendMode.values().map { it.name })))

    fun registerAll() { listOf(FILL_DEFINITION, BORDER_DEFINITION, SHADOW_DEFINITION).forEach(EffectRegistry::registerEffect) }

    fun fillToEffect(d: FillData, enabled: Boolean = true) =
        EffectInstance(FILL, enabled, stringParams = mapOf("fill_json" to json.encodeToString(d)))
    fun effectToFill(e: EffectInstance): FillData =
        e.stringParams["fill_json"]?.let { runCatching { json.decodeFromString<FillData>(it) }.getOrNull() } ?: FillData()

    fun strokeToEffect(s: StrokeData) = EffectInstance(BORDER, true,
        floatParams = mapOf("width" to s.width, "opacity" to s.opacity, "dash_length" to s.dashLength, "dash_gap" to s.dashGap),
        boolParams = mapOf("dashed" to s.isDashed, "data_enabled" to s.isEnabled), colorParams = mapOf("color" to s.color),
        stringParams = mapOf("alignment" to s.alignment.name, "cap" to s.cap.name, "join" to s.join.name))
    fun effectToStroke(e: EffectInstance) = StrokeData(
        isEnabled = e.getBool("data_enabled", e.isEnabled), color = e.getColor("color", 0xFFFFFFFFL), opacity = e.getFloat("opacity", 1f),
        width = e.getFloat("width", 4f),
        alignment = runCatching { StrokeAlignment.valueOf(e.getString("alignment", "CENTER")) }.getOrDefault(StrokeAlignment.CENTER),
        cap = runCatching { VectorCap.valueOf(e.getString("cap", "ROUND")) }.getOrDefault(VectorCap.ROUND),
        join = runCatching { VectorJoin.valueOf(e.getString("join", "ROUND")) }.getOrDefault(VectorJoin.ROUND),
        isDashed = e.getBool("dashed"), dashLength = e.getFloat("dash_length", 12f), dashGap = e.getFloat("dash_gap", 8f))

    fun shadowToEffect(s: ShadowData) = EffectInstance(SHADOW, true,
        floatParams = mapOf("opacity" to s.opacity, "angle" to s.lightAngleDegrees, "distance" to s.distance, "blur" to s.blurRadius, "spread" to s.spread),
        colorParams = mapOf("color" to s.color), boolParams = mapOf("data_enabled" to s.isEnabled), stringParams = mapOf("blend" to s.blendMode.name))
    fun effectToShadow(e: EffectInstance) = ShadowData(
        isEnabled = e.getBool("data_enabled", e.isEnabled), color = e.getColor("color", 0xFF000000L), opacity = e.getFloat("opacity", 0.5f),
        blendMode = runCatching { BlendMode.valueOf(e.getString("blend", "NORMAL")) }.getOrDefault(BlendMode.NORMAL),
        lightAngleDegrees = e.getFloat("angle", 45f), distance = e.getFloat("distance", 10f),
        blurRadius = e.getFloat("blur", 16f), spread = e.getFloat("spread", 0f))

    fun isCore(e: EffectInstance) = e.effectId == FILL || e.effectId == BORDER || e.effectId == SHADOW

    /** Idempotent: layers that already carry core effects are returned unchanged. */
    fun migrate(layer: Layer): Layer {
        if (layer.effects.any(::isCore)) return layer
        val core = ArrayList<EffectInstance>()
        core += fillToEffect(layer.effectiveFill, enabled = true)
        core += strokeToEffect(layer.effectiveStroke)
        core += shadowToEffect(layer.effectiveShadow)
        return layer.copy(effects = core + layer.effects)
    }

    /** What the renderer should use: the first stack effect of each kind, else the legacy value. */
    fun resolvedFill(l: Layer): FillData = l.effects.firstOrNull { it.effectId == FILL && it.isEnabled }?.let(::effectToFill) ?: l.effectiveFill
    fun resolvedStroke(l: Layer): StrokeData = l.effects.firstOrNull { it.effectId == BORDER }?.let(::effectToStroke) ?: l.effectiveStroke
    fun resolvedShadow(l: Layer): ShadowData = l.effects.firstOrNull { it.effectId == SHADOW }?.let(::effectToShadow) ?: l.effectiveShadow

    /** Renderer order for the three core stages (their relative position in the stack). */
    fun coreOrder(l: Layer): List<String> = l.effects.filter(::isCore).map { it.effectId }

    /** Moves one effect by [delta] places in processing order (clamped). Returns the list unchanged if not found. */
    fun move(effects: List<EffectInstance>, effectId: String, delta: Int): List<EffectInstance> {
        val from = effects.indexOfFirst { it.effectId == effectId }
        if (from < 0) return effects
        val to = (from + delta).coerceIn(0, effects.size - 1)
        if (to == from) return effects
        val out = effects.toMutableList()
        val item = out.removeAt(from)
        out.add(to, item)
        return out
    }
}
