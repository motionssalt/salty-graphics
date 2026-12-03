package com.motionssalt.saltygraphics.engine.effect

import kotlin.math.sqrt

/** E5: procedural thumbnail library. Templates draw a source scene; presets are real-parameter demo states. */
data class ThumbnailRef(val template: String? = null, val preset: Map<String, Any> = emptyMap(), val custom: String? = null)

object ThumbnailTemplates {
    const val GENERIC = "generic"
    const val LIGHTING = "lighting-preview"
    /** Reserved category templates; those not yet implemented fall back to GENERIC. */
    val CATEGORY_DEFAULTS = mapOf(
        "Light & Glow" to LIGHTING, "Geometric Distortion" to "distortion-shape", "Color Adjustment" to "color-comparison",
        "Blur and Sharpen" to "focus-comparison", "Noise and Texture" to "texture-preview", "Pattern and Repetition" to "pattern-preview",
        "Channel and Glitch" to "channel-separation", "Particle and Simulation" to "particle-preview")
    private val implemented = mutableMapOf<String, (Int) -> GlowImage>(
        GENERIC to ::generic, LIGHTING to ::lighting)

    fun isImplemented(name: String) = name in implemented
    fun register(name: String, draw: (Int) -> GlowImage) { implemented[name] = draw }

    /** Fallback chain: named template -> category default -> generic. */
    fun resolve(ref: ThumbnailRef?, category: String?): String {
        ref?.template?.takeIf { isImplemented(it) }?.let { return it }
        category?.let { CATEGORY_DEFAULTS[it] }?.takeIf { isImplemented(it) }?.let { return it }
        return GENERIC
    }
    fun draw(name: String, size: Int): GlowImage = (implemented[name] ?: implemented.getValue(GENERIC))(size)

    private fun fill(img: GlowImage, r: Float, g: Float, b: Float) {
        for (y in 0 until img.height) for (x in 0 until img.width) img.setPixel(x, y, r, g, b, 1f)
    }
    private fun disc(img: GlowImage, cx: Float, cy: Float, rad: Float, v: Float) {
        for (y in 0 until img.height) for (x in 0 until img.width) {
            val dx = x + 0.5f - cx; val dy = y + 0.5f - cy
            if (sqrt(dx * dx + dy * dy) <= rad) img.setPixel(x, y, v, v, v, 1f)
        }
    }
    /** Dark scene, a few bright shapes with a hot core. */
    fun lighting(size: Int): GlowImage {
        val img = GlowImage(size, size); fill(img, 0.02f, 0.02f, 0.04f)
        val s = size.toFloat()
        disc(img, s * 0.50f, s * 0.50f, s * 0.14f, 0.85f); disc(img, s * 0.50f, s * 0.50f, s * 0.06f, 1f)
        disc(img, s * 0.22f, s * 0.70f, s * 0.07f, 0.8f); disc(img, s * 0.78f, s * 0.28f, s * 0.05f, 0.9f)
        return img
    }
    /** Neutral gradient with a shape, for effects without a dedicated template. */
    fun generic(size: Int): GlowImage {
        val img = GlowImage(size, size)
        for (y in 0 until size) for (x in 0 until size) { val v = 0.15f + 0.3f * x / size; img.setPixel(x, y, v, v * 0.9f, v * 1.1f, 1f) }
        disc(img, size * 0.5f, size * 0.5f, size * 0.25f, 0.9f)
        return img
    }
}

/** Renders thumbnails with the real effect path on a template; cached; never touches project state. */
class EffectThumbnailRenderer(private val size: Int = 64) {
    private val cache = HashMap<String, GlowImage>()
    var renders = 0; private set

    fun thumbnail(def: EffectDefinition, category: String?, ref: ThumbnailRef?): GlowImage {
        val tpl = ThumbnailTemplates.resolve(ref, category)
        val key = def.id + "|" + tpl + "|" + (ref?.preset?.toSortedMap()?.toString() ?: "")
        return cache.getOrPut(key) {
            renders++
            val src = ThumbnailTemplates.draw(tpl, size)
            if (def.id == DeepGlowEffect.ID) {
                var inst = EffectInstance(def.id)
                ref?.preset?.get("look")?.let { inst = DeepGlowEffect.applyLook(inst, it as String) }
                ref?.preset?.forEach { (k, v) -> when (v) {
                    is Float -> inst = inst.copy(floatParams = inst.floatParams + (k to v))
                    is Boolean -> inst = inst.copy(boolParams = inst.boolParams + (k to v))
                    is Long -> inst = inst.copy(colorParams = inst.colorParams + (k to v)) } }
                DeepGlowReference.render(src, DeepGlowEffect.toParams(inst))
            } else CoreEffectPreview.render(def.id, EffectInstance(def.id), size) ?: run {
                // W6: an effect with no CPU preview must be visible as a problem, never silently show the plain template.
                missingPreview.add(def.id); src
            }
        }
    }

    /** Effect ids whose thumbnail fell back to the plain template because no preview renderer exists for them. */
    val missingPreview = LinkedHashSet<String>()

    /** True when [def] has a real preview renderer (tests assert this for every production effect). */
    fun hasRealPreview(def: EffectDefinition) = def.id == DeepGlowEffect.ID || def.id in setOf(CoreLayerEffects.FILL, CoreLayerEffects.BORDER, CoreLayerEffects.SHADOW)
}
