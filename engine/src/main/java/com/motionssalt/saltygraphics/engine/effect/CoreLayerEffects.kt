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
    const val IMPLICIT_PREFIX = "implicit:"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun f(id: String, label: String, def: Float, min: Float, max: Float, step: Float = 0.1f, unit: String = "") =
        ControlDefinition(id, label, ControlType.SLIDER, def, min, max, step, unit)

    val FILL_DEFINITION = EffectDefinition(FILL, "Fill", "Solid, gradient or media fill.", "", listOf(
        ControlDefinition("fill_type", "Type", ControlType.SEGMENTED_CHIPS, options = FillType.values().map { it.displayName }),
        ControlDefinition("color", "Color", ControlType.COLOR_PICKER, defaultColor = 0xFFFFFFFFL),
        f("opacity", "Opacity", 1f, 0f, 1f, 0.01f)), editorPage = "fill")
    val BORDER_DEFINITION = EffectDefinition(BORDER, "Border", "Stroke with alignment, dashes, caps and joins.", "", listOf(
        f("width", "Width", 4f, 0f, 200f, 0.5f, "px"), f("opacity", "Opacity", 1f, 0f, 1f, 0.01f),
        ControlDefinition("color", "Color", ControlType.COLOR_PICKER, defaultColor = 0xFFFFFFFFL),
        ControlDefinition("alignment", "Alignment", ControlType.SEGMENTED_CHIPS, options = StrokeAlignment.values().map { it.displayName }),
        ControlDefinition("cap", "Cap", ControlType.SEGMENTED_CHIPS, options = VectorCap.values().map { it.name }),
        ControlDefinition("join", "Join", ControlType.SEGMENTED_CHIPS, options = VectorJoin.values().map { it.name }),
        ControlDefinition("dashed", "Dashed", ControlType.TOGGLE),
        f("dash_length", "Dash", 12f, 0f, 200f, 0.5f, "px"), f("dash_gap", "Gap", 8f, 0f, 200f, 0.5f, "px")), editorPage = "border_shadow")
    val SHADOW_DEFINITION = EffectDefinition(SHADOW, "Shadow", "Drop shadow from the full silhouette.", "", listOf(
        ControlDefinition("color", "Color", ControlType.COLOR_PICKER, defaultColor = 0xFF000000L),
        f("opacity", "Opacity", 0.5f, 0f, 1f, 0.01f), f("angle", "Light angle", 45f, -360f, 360f, 1f, "deg"),
        f("distance", "Distance", 10f, 0f, 500f, 0.5f, "px"), f("blur", "Blur", 16f, 0f, 500f, 0.5f, "px"),
        f("spread", "Spread", 0f, -200f, 200f, 0.5f, "px"),
        ControlDefinition("blend", "Blend mode", ControlType.DROPDOWN, options = BlendMode.values().map { it.name })), editorPage = "border_shadow")

    fun registerAll() { listOf(FILL_DEFINITION, BORDER_DEFINITION, SHADOW_DEFINITION).forEach(EffectRegistry::registerEffect) }

    /** Fill keeps its full data (gradient, media) in fill_json; type, colour and opacity are also plain params so the
     *  generated inline controls can edit them. Params win over fill_json when both exist (they are always written together). */
    fun fillToEffect(d: FillData, enabled: Boolean = true) =
        EffectInstance(FILL, enabled,
            floatParams = mapOf("opacity" to d.solidOpacity), colorParams = mapOf("color" to d.solidColor),
            stringParams = mapOf("fill_json" to json.encodeToString(d), "fill_type" to d.type.displayName))
    fun effectToFill(e: EffectInstance): FillData {
        var d = e.stringParams["fill_json"]?.let { runCatching { json.decodeFromString<FillData>(it) }.getOrNull() } ?: FillData()
        e.stringParams["fill_type"]?.let { n -> FillType.values().firstOrNull { it.displayName == n || it.name == n }?.let { d = d.copy(type = it) } }
        e.colorParams["color"]?.let { d = d.copy(solidColor = it) }
        e.floatParams["opacity"]?.let { d = d.copy(solidOpacity = it) }
        return d
    }

    fun strokeToEffect(s: StrokeData) = EffectInstance(BORDER, s.isEnabled,
        floatParams = mapOf("width" to s.width, "opacity" to s.opacity, "dash_length" to s.dashLength, "dash_gap" to s.dashGap),
        boolParams = mapOf("dashed" to s.isDashed, "data_enabled" to true), colorParams = mapOf("color" to s.color),
        stringParams = mapOf("alignment" to s.alignment.displayName, "cap" to s.cap.name, "join" to s.join.name))
    fun effectToStroke(e: EffectInstance) = StrokeData(
        isEnabled = e.isEnabled && e.getBool("data_enabled", true), color = e.getColor("color", 0xFFFFFFFFL), opacity = e.getFloat("opacity", 1f),
        width = e.getFloat("width", 4f),
        alignment = e.getString("alignment", "CENTER").let { v -> StrokeAlignment.values().firstOrNull { it.name == v || it.displayName == v } ?: StrokeAlignment.CENTER },
        cap = runCatching { VectorCap.valueOf(e.getString("cap", "ROUND")) }.getOrDefault(VectorCap.ROUND),
        join = runCatching { VectorJoin.valueOf(e.getString("join", "ROUND")) }.getOrDefault(VectorJoin.ROUND),
        isDashed = e.getBool("dashed"), dashLength = e.getFloat("dash_length", 12f), dashGap = e.getFloat("dash_gap", 8f))

    fun shadowToEffect(s: ShadowData) = EffectInstance(SHADOW, s.isEnabled,
        floatParams = mapOf("opacity" to s.opacity, "angle" to s.lightAngleDegrees, "distance" to s.distance, "blur" to s.blurRadius, "spread" to s.spread),
        colorParams = mapOf("color" to s.color), boolParams = mapOf("data_enabled" to true), stringParams = mapOf("blend" to s.blendMode.name))
    fun effectToShadow(e: EffectInstance) = ShadowData(
        isEnabled = e.isEnabled && e.getBool("data_enabled", true), color = e.getColor("color", 0xFF000000L), opacity = e.getFloat("opacity", 0.5f),
        blendMode = runCatching { BlendMode.valueOf(e.getString("blend", "NORMAL")) }.getOrDefault(BlendMode.NORMAL),
        lightAngleDegrees = e.getFloat("angle", 45f), distance = e.getFloat("distance", 10f),
        blurRadius = e.getFloat("blur", 16f), spread = e.getFloat("spread", 0f))

    fun isCore(e: EffectInstance) = e.effectId == FILL || e.effectId == BORDER || e.effectId == SHADOW

    /**
     * W1: NOTHING is injected into a layer's stack any more. The stack (Layer.effects) holds exactly the
     * instances the user added; removing one removes it from that list and it never comes back.
     * Fill, Border and Shadow without an instance are the layer's own base content (legacy fields), which the
     * renderer draws as implicit stages in front of the stack (see [implicitStages]).
     */
    fun implicitStages(l: Layer): List<EffectInstance> = buildList {
        if (l.effects.none { it.effectId == FILL }) add(EffectInstance(FILL, id = "${IMPLICIT_PREFIX}fill"))
        if (l.effects.none { it.effectId == BORDER }) add(EffectInstance(BORDER, id = "${IMPLICIT_PREFIX}border"))
        if (l.effects.none { it.effectId == SHADOW }) add(EffectInstance(SHADOW, id = "${IMPLICIT_PREFIX}shadow"))
    }

    /** What the renderer processes, in order: implicit base stages first, then the user's enabled stack. */
    fun renderStack(l: Layer): List<EffectInstance> = (implicitStages(l) + l.effects).filter { it.isEnabled }

    /**
     * W2: adds a new instance (own unique id) of [effectId]. Duplicates of every type are allowed.
     * Core effects are seeded from the layer's current look; when the legacy base stroke/shadow was visible it is
     * moved into the new instance (and switched off in the legacy field) so removing the instance removes the look.
     */
    fun addEffect(l: Layer, effectId: String): Layer {
        val seeded: EffectInstance
        var base = l
        when (effectId) {
            FILL -> seeded = fillToEffect(l.effectiveFill)
            BORDER -> {
                val cur = l.effectiveStroke
                seeded = strokeToEffect(cur.copy(isEnabled = true))
                if (l.effects.none { it.effectId == BORDER } && cur.isEnabled) base = legacyStrokeOff(base)
            }
            SHADOW -> {
                val cur = l.effectiveShadow
                seeded = shadowToEffect(cur.copy(isEnabled = true))
                if (l.effects.none { it.effectId == SHADOW } && cur.isEnabled) base = base.copy(shadowData = cur.copy(isEnabled = false))
            }
            else -> seeded = EffectInstance(effectId)
        }
        return base.copy(effects = base.effects + seeded.withId())
    }

    /** Border & Shadow tool: makes sure the layer has real Border and Shadow instances (off unless already visible). */
    fun ensureStyleInstances(l: Layer): Layer {
        var out = l
        if (out.effects.none { it.effectId == BORDER }) {
            val cur = out.effectiveStroke
            out = if (cur.isEnabled) addEffect(out, BORDER) else out.copy(effects = out.effects + strokeToEffect(cur.copy(isEnabled = false)).withId())
        }
        if (out.effects.none { it.effectId == SHADOW }) {
            val cur = out.effectiveShadow
            out = if (cur.isEnabled) addEffect(out, SHADOW) else out.copy(effects = out.effects + shadowToEffect(cur.copy(isEnabled = false)).withId())
        }
        return out
    }

    private fun legacyStrokeOff(l: Layer): Layer = writeLegacyStroke(l, l.legacyStroke.copy(isEnabled = false))

    /** Writes stroke data: into the layer's Border instance when it has one, else into the legacy field plus its mirrors. */
    fun writeStroke(l: Layer, s: StrokeData): Layer {
        val idx = l.effects.indexOfFirst { it.effectId == BORDER }
        if (idx < 0) return writeLegacyStroke(l, s)
        val old = l.effects[idx]
        val out = l.effects.toMutableList()
        out[idx] = strokeToEffect(s).copy(id = old.id)
        return l.copy(effects = out)
    }

    fun writeLegacyStroke(l: Layer, stroke: StrokeData): Layer {
        val base = l.copy(strokeData = stroke)
        return when (l.type) {
            LayerType.SHAPE -> base.copy(shapeData = (l.shapeData ?: ShapeData()).copy(
                hasStroke = stroke.isEnabled, strokeColor = stroke.color, strokeWidth = stroke.width))
            LayerType.TEXT -> base.copy(textData = (l.textData ?: TextLayerData()).copy(
                hasOutline = stroke.isEnabled, outlineColor = stroke.color, outlineWidth = stroke.width))
            LayerType.VECTOR -> base.copy(vectorPathData = l.vectorPathData?.copy(
                hasStroke = stroke.isEnabled, strokeColor = stroke.color, strokeWidth = stroke.width,
                strokeCap = stroke.cap, strokeJoin = stroke.join,
                dashLength = if (stroke.isDashed) stroke.dashLength else 0f,
                dashGap = if (stroke.isDashed) stroke.dashGap else 0f))
            else -> base
        }
    }

    fun writeShadow(l: Layer, s: ShadowData): Layer {
        val idx = l.effects.indexOfFirst { it.effectId == SHADOW }
        if (idx < 0) return l.copy(shadowData = s)
        val old = l.effects[idx]
        val out = l.effects.toMutableList()
        out[idx] = shadowToEffect(s).copy(id = old.id)
        return l.copy(effects = out)
    }

    /**
     * Load-time normalisation (runs once when a project is opened, never on a UI read):
     *  - every instance gets a unique id (old projects stored none);
     *  - the phantom Fill/Border/Shadow trio that earlier builds auto-injected is dropped, so users can finally
     *    remove it: a Border or Shadow whose data is switched off, and a Fill identical to the layer's own base fill.
     */
    fun normalizeLoaded(l: Layer): Layer {
        var effects = l.effects
        val first = effects.take(3).map { it.effectId }
        if (first == listOf(FILL, BORDER, SHADOW)) {
            val fill = effects[0]; val border = effects[1]; val shadow = effects[2]
            val phantomFill = effectToFill(fill) == l.legacyFill
            val phantomBorder = !border.getBool("data_enabled", true)
            val phantomShadow = !shadow.getBool("data_enabled", true)
            if (phantomFill && phantomBorder && phantomShadow) effects = effects.drop(3)
        }
        val seen = HashSet<String>()
        effects = effects.map { e ->
            var n = e.withId()
            if (!seen.add(n.id)) n = n.copy(id = java.util.UUID.randomUUID().toString()).also { seen.add(it.id) }
            n
        }
        val kids = if (l.children.isEmpty()) l.children else l.children.map(::normalizeLoaded)
        return if (effects == l.effects && kids === l.children) l else l.copy(effects = effects, children = kids)
    }

    fun normalizeDocument(d: ProjectDocument): ProjectDocument {
        val layers = d.layers.map(::normalizeLoaded)
        return if (layers == d.layers) d else d.copy(layers = layers)
    }

    fun resolvedFill(l: Layer): FillData = l.effectiveFill
    fun resolvedStroke(l: Layer): StrokeData = l.effectiveStroke
    fun resolvedShadow(l: Layer): ShadowData = l.effectiveShadow

    /** Renderer order for the three core stages (their relative position in the stack). */
    fun coreOrder(l: Layer): List<String> = l.effects.filter(::isCore).map { it.effectId }

    /** Moves one effect by [delta] places in processing order (clamped). Returns the list unchanged if not found. */
    fun move(effects: List<EffectInstance>, key: String, delta: Int): List<EffectInstance> {
        val from = effects.indexOfFirst { it.key == key }
        if (from < 0) return effects
        val to = (from + delta).coerceIn(0, effects.size - 1)
        if (to == from) return effects
        val out = effects.toMutableList()
        val item = out.removeAt(from)
        out.add(to, item)
        return out
    }
}
