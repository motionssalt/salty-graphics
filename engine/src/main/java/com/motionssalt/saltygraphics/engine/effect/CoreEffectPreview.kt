package com.motionssalt.saltygraphics.engine.effect

import com.motionssalt.saltygraphics.engine.render.AlphaOutline
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * W6: CPU previews of the core style effects (Fill, Border, Shadow) on a small subject-on-transparent sample, using
 * the SAME alpha-silhouette maths as the renderer (AlphaOutline). Pure Kotlin so it runs on the JVM and off the main thread.
 */
object CoreEffectPreview {
    const val SUBJECT = "style-subject"

    /** Soft-edged grey subject (a disc and a smaller blob) on a fully transparent background. */
    fun subject(size: Int): GlowImage {
        val img = GlowImage(size, size)
        val s = size.toFloat()
        fun blob(cx: Float, cy: Float, r: Float) {
            for (y in 0 until size) for (x in 0 until size) {
                val d = sqrt((x + .5f - cx) * (x + .5f - cx) + (y + .5f - cy) * (y + .5f - cy))
                val a = (r - d + .5f).coerceIn(0f, 1f)
                if (a > img.get(x, y, 3)) img.setPixel(x, y, 0.72f, 0.72f, 0.78f, a)
            }
        }
        blob(s * .46f, s * .46f, s * .24f); blob(s * .70f, s * .68f, s * .12f)
        return img
    }

    private fun backdrop(size: Int): GlowImage {
        val img = GlowImage(size, size)
        for (y in 0 until size) for (x in 0 until size) {
            val checker = if (((x / max(1, size / 8)) + (y / max(1, size / 8))) % 2 == 0) 0.40f else 0.46f
            img.setPixel(x, y, checker, checker, checker + .02f, 1f)
        }
        return img
    }

    /** Alpha-over of [top] onto [bottom], returns a new opaque-or-not image. */
    private fun over(top: GlowImage, bottom: GlowImage): GlowImage {
        val out = bottom.copy()
        for (y in 0 until top.height) for (x in 0 until top.width) {
            val ta = top.get(x, y, 3); if (ta <= 0f) continue
            val ba = out.get(x, y, 3); val oa = ta + ba * (1f - ta)
            for (c in 0..2) out.set(x, y, c, (top.get(x, y, c) * ta + out.get(x, y, c) * ba * (1f - ta)) / max(oa, 1e-6f))
            out.set(x, y, 3, oa)
        }
        return out
    }

    private fun alphaOf(img: GlowImage) = FloatArray(img.width * img.height) { img.get(it % img.width, it / img.width, 3) }

    private fun boxBlur(a: FloatArray, w: Int, h: Int, r: Int): FloatArray {
        if (r <= 0) return a
        var src = a
        repeat(2) {
            val tmp = FloatArray(w * h); val dst = FloatArray(w * h); val n = (2 * r + 1).toFloat()
            for (y in 0 until h) for (x in 0 until w) { var s = 0f; for (k in -r..r) s += src[y * w + (x + k).coerceIn(0, w - 1)]; tmp[y * w + x] = s / n }
            for (y in 0 until h) for (x in 0 until w) { var s = 0f; for (k in -r..r) s += tmp[(y + k).coerceIn(0, h - 1) * w + x]; dst[y * w + x] = s / n }
            src = dst
        }
        return src
    }

    private fun argb(color: Long, opacity: Float): FloatArray = floatArrayOf(
        ((color shr 16) and 0xFF) / 255f, ((color shr 8) and 0xFF) / 255f, (color and 0xFF) / 255f,
        (((color shr 24) and 0xFF) / 255f) * opacity.coerceIn(0f, 1f))

    /** Previews [instance] (its own parameters) of a core effect; null if [effectId] is not a core effect. */
    fun render(effectId: String, instance: EffectInstance, size: Int): GlowImage? {
        val k = size / 96f
        val subj = subject(size)
        val styled: GlowImage = when (effectId) {
            CoreLayerEffects.FILL -> {
                val fill = CoreLayerEffects.effectToFill(instance)
                val c = argb(fill.solidColor, fill.solidOpacity)
                val out = subj.copy()
                for (y in 0 until size) for (x in 0 until size) {
                    val a = out.get(x, y, 3); if (a <= 0f) continue
                    // A real fill replaces the subject colour; ensure a visible change even for a grey/white pick.
                    for (ch in 0..2) out.set(x, y, ch, out.get(x, y, ch) * (1f - c[3]) + c[ch] * c[3])
                }
                out
            }
            CoreLayerEffects.BORDER -> {
                val st = CoreLayerEffects.effectToStroke(instance.copy(isEnabled = true))
                val a = alphaOf(subj)
                val ring = AlphaOutline.ringCoverage(a, size, size, max(1.5f, st.width * k), st.alignment)
                val c = argb(st.color, st.opacity)
                val layer = GlowImage(size, size)
                for (i in 0 until size * size) { val ca = ring[i] * c[3]; if (ca > 0f) layer.setPixel(i % size, i / size, c[0], c[1], c[2], ca) }
                over(layer, subj)
            }
            CoreLayerEffects.SHADOW -> {
                val sh = CoreLayerEffects.effectToShadow(instance.copy(isEnabled = true))
                val rad = Math.toRadians(sh.lightAngleDegrees.toDouble())
                val dx = (sh.distance * k * cos(rad)).toFloat(); val dy = (sh.distance * k * sin(rad)).toFloat()
                val a = alphaOf(subj)
                val moved = FloatArray(size * size)
                val ox = Math.round(dx); val oy = Math.round(dy)
                for (y in 0 until size) for (x in 0 until size) {
                    val sx = x - ox; val sy = y - oy
                    if (sx in 0 until size && sy in 0 until size) moved[y * size + x] = a[sy * size + sx]
                }
                val blurred = boxBlur(moved, size, size, max(0, (sh.blurRadius * k / 4f).toInt()))
                val c = argb(sh.color, sh.opacity)
                val shadow = GlowImage(size, size)
                for (i in 0 until size * size) { val ca = blurred[i] * c[3]; if (ca > 0f) shadow.setPixel(i % size, i / size, c[0], c[1], c[2], ca) }
                over(subj, shadow)
            }
            else -> return null
        }
        return over(styled, backdrop(size))
    }
}
