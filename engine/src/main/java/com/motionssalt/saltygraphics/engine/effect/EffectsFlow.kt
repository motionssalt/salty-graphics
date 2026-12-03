package com.motionssalt.saltygraphics.engine.effect

/** One library section: a category and the effects that can still be added to the layer. */
data class EffectLibraryGroup(val category: String, val effects: List<EffectDefinition>)

/**
 * V53: pure logic behind the Effects flow (stack page -> Add Effect -> library page -> back to the stack),
 * kept free of UI so it is unit-tested on the JVM. The UI only renders what this returns.
 *
 * Decisions (also in docs/DECISIONS.md): several stack rows may be expanded at once; an effect can be
 * added any number of times (W2: each instance has its own id and parameters); the library shows every effect.
 */
object EffectsFlow {
    const val LAYER_STYLE = "Layer Style"
    const val OTHER = "Other"

    /** Section order in the library. Unknown categories come after these, then [OTHER]. */
    val CATEGORY_ORDER: List<String> = listOf(
        LAYER_STYLE, "Light & Glow", "Color Adjustment", "Blur and Sharpen", "Geometric Distortion",
        "Noise and Texture", "Pattern and Repetition", "Channel and Glitch", "Particle and Simulation"
    )

    private val categories: Map<String, String> = mapOf(
        CoreLayerEffects.FILL to LAYER_STYLE,
        CoreLayerEffects.BORDER to LAYER_STYLE,
        CoreLayerEffects.SHADOW to LAYER_STYLE,
        DeepGlowEffect.ID to DeepGlowEffect.CATEGORY
    )

    fun categoryOf(effectId: String): String = categories[effectId] ?: OTHER

    /** Thumbnail reference for an effect (null = category default, then generic). Data only. */
    fun thumbnailRefOf(effectId: String): ThumbnailRef? = if (effectId == DeepGlowEffect.ID) DeepGlowEffect.THUMBNAIL else null

    /**
     * Effects grouped by category for the library page. W2: every effect stays selectable however many instances
     * the layer already has, so [applied] is accepted only for source compatibility and never filters anything.
     */
    @Suppress("UNUSED_PARAMETER")
    fun libraryGroups(available: List<EffectDefinition>, applied: List<EffectInstance> = emptyList()): List<EffectLibraryGroup> {
        val byCategory = available.groupBy { categoryOf(it.id) }
        val rank = { c: String -> CATEGORY_ORDER.indexOf(c).let { i -> if (i >= 0) i else if (c == OTHER) Int.MAX_VALUE else CATEGORY_ORDER.size } }
        return byCategory.entries
            .sortedWith(compareBy({ rank(it.key) }, { it.key }))
            .map { (c, defs) -> EffectLibraryGroup(c, defs.sortedBy { it.name.lowercase() }) }
    }

    /** Tap-to-expand/collapse; any number of rows may be open at once. */
    fun toggleExpanded(expanded: Set<String>, effectId: String): Set<String> =
        if (effectId in expanded) expanded - effectId else expanded + effectId

    /** Moves [effectId] to [toIndex] (clamped). Returns the same list when nothing changes. */
    fun moveTo(effects: List<EffectInstance>, key: String, toIndex: Int): List<EffectInstance> {
        val from = effects.indexOfFirst { it.key == key }
        if (from < 0) return effects
        val to = toIndex.coerceIn(0, effects.size - 1)
        if (to == from) return effects
        val out = effects.toMutableList()
        out.add(to, out.removeAt(from))
        return out
    }

    /**
     * Where a dragged row lands. [heights] are the measured row heights in stack order (collapsed and
     * expanded rows differ), [from] is the dragged row's index and [dragY] the finger's total vertical
     * travel (positive = down). Dragging down, the row's bottom edge must pass a neighbour's centre to
     * swap with it; dragging up, its top edge must pass it. Neighbour centres are in the original layout.
     */
    fun dropIndex(heights: List<Float>, from: Int, dragY: Float): Int {
        if (heights.isEmpty() || from !in heights.indices || dragY == 0f) return from.coerceAtLeast(0)
        val tops = FloatArray(heights.size)
        var y = 0f
        for (i in heights.indices) { tops[i] = y; y += heights[i] }
        fun centre(i: Int) = tops[i] + heights[i] / 2f
        return if (dragY > 0f) {
            val edge = tops[from] + heights[from] + dragY
            from + ((from + 1) until heights.size).count { centre(it) < edge }
        } else {
            val edge = tops[from] + dragY
            from - (0 until from).count { centre(it) > edge }
        }
    }
}
