package com.motionssalt.saltygraphics.engine.effect

import kotlin.math.max
import kotlin.math.min

/** E1: resolution-independent units. Sizes are fractions of the shorter canvas side. */
object EffectUnits {
    fun toPixels(relative: Float, canvasW: Int, canvasH: Int, minPx: Float = 1f): Float =
        max(minPx, relative * min(canvasW, canvasH))
}

/** E1: per-effect expanded bounds, capped by canvas multiple and GPU texture limit. */
data class EffectPadding(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    companion object { val NONE = EffectPadding(0, 0, 0, 0)
        fun uniform(px: Int) = EffectPadding(px, px, px, px) }
    fun cappedFor(w: Int, h: Int, maxTexture: Int): EffectPadding {
        fun cap(p: Int, other: Int, size: Int) = p.coerceIn(0, max(0, maxTexture - size - other))
        val l = cap(left, right, w); val r = cap(right, l, w)
        val t = cap(top, bottom, h); val b = cap(bottom, t, h)
        return EffectPadding(l, t, r, b)
    }
}

/** Render-target format with capability fallback. */
enum class TargetFormat { RGBA16F, RGBA8 }
object TargetFormats {
    fun choose(supportsHalfFloatRender: Boolean): Pair<TargetFormat, String?> =
        if (supportsHalfFloatRender) TargetFormat.RGBA16F to null
        else TargetFormat.RGBA8 to "Half-float render targets unsupported; falling back to RGBA8"
}

/** One shader pass writing into a target of [scale] x working size (min 1 texel). */
data class PassSpec(
    val id: String,
    val scale: Float,
    val inputs: List<String>,
    /** Parameter ids whose change invalidates this pass. */
    val params: Set<String>
)

/** Pass graph: a change in a parameter re-runs only passes that depend on it, plus their consumers. */
class EffectPassGraph(val passes: List<PassSpec>) {
    init {
        val seen = HashSet<String>()
        for (p in passes) {
            require(p.inputs.all { it in seen || it == SOURCE }) { "pass ${p.id} uses unknown or later input" }
            require(seen.add(p.id)) { "duplicate pass ${p.id}" }
        }
    }
    fun passesToRun(changed: Set<String>, dirtyAll: Boolean = false): List<String> {
        val dirty = HashSet<String>()
        for (p in passes) {
            if (dirtyAll || p.params.any { it in changed } || p.inputs.any { it in dirty }) dirty.add(p.id)
        }
        return passes.filter { it.id in dirty }.map { it.id }
    }
    fun targetSize(p: PassSpec, w: Int, h: Int) = max(1, (w * p.scale).toInt()) to max(1, (h * p.scale).toInt())
    companion object { const val SOURCE = "source" }
}

/** Reusable render-target pool keyed by size+format. [alloc]/[free] are GL hooks (fakes in tests). */
class RenderTargetPool<T>(private val alloc: (Int, Int, TargetFormat) -> T, private val free: (T) -> Unit) {
    private data class Key(val w: Int, val h: Int, val f: TargetFormat)
    private val idle = HashMap<Key, ArrayDeque<T>>()
    var allocations = 0; private set
    fun acquire(w: Int, h: Int, f: TargetFormat): T {
        val q = idle[Key(w, h, f)]
        if (q != null && q.isNotEmpty()) return q.removeLast()
        allocations++
        return alloc(w, h, f)
    }
    fun release(w: Int, h: Int, f: TargetFormat, t: T) { idle.getOrPut(Key(w, h, f)) { ArrayDeque() }.addLast(t) }
    fun clear() { idle.values.forEach { q -> q.forEach(free) }; idle.clear() }
}
