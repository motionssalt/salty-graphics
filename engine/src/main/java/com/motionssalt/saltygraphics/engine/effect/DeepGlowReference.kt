package com.motionssalt.saltygraphics.engine.effect

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

/** Premultiplied RGBA float image, row-major, 4 floats per pixel. */
class GlowImage(val width: Int, val height: Int, val data: FloatArray = FloatArray(width * height * 4)) {
    fun get(x: Int, y: Int, c: Int): Float = data[(y * width + x) * 4 + c]
    fun set(x: Int, y: Int, c: Int, v: Float) { data[(y * width + x) * 4 + c] = v }
    fun setPixel(x: Int, y: Int, r: Float, g: Float, b: Float, a: Float) {
        set(x, y, 0, r); set(x, y, 1, g); set(x, y, 2, b); set(x, y, 3, a)
    }
    fun copy() = GlowImage(width, height, data.copyOf())
}

data class DeepGlowParams(
    val threshold: Float = 0.10f,
    val intensity: Float = 3.5f,
    val radius: Float = 1.2f,
    val exposure: Float = 1.6f,
    val tintEnabled: Boolean = false,
    val tintColor: Long = 0xFF00F0FFL,
    val glowOnly: Boolean = false
)

/**
 * CPU reference for Deep Glow (E2). Source of truth for the GPU path (E3).
 * Method: luminance high-pass, 5-level Gaussian mip chain (radii 3,5,7,9,11),
 * lerpF composite, tint+exposure on the glow only, additive in premultiplied space.
 * Out-of-range reads are transparent (no edge smear).
 */
object DeepGlowReference {
    val KERNEL_RADII = intArrayOf(3, 5, 7, 9, 11)
    val LEVEL_FACTORS = floatArrayOf(1.0f, 0.8f, 0.6f, 0.4f, 0.2f)

    fun lerpF(f: Float, radius: Float): Float = f * (1f - radius) + (1.2f - f) * radius

    private fun smoothstep(e0: Float, e1: Float, x: Float): Float {
        val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun highPass(src: GlowImage, threshold: Float): GlowImage {
        val out = GlowImage(src.width, src.height)
        for (y in 0 until src.height) for (x in 0 until src.width) {
            val luma = 0.299f * src.get(x, y, 0) + 0.587f * src.get(x, y, 1) + 0.114f * src.get(x, y, 2)
            val a = smoothstep(threshold, threshold + 0.01f, luma)
            for (c in 0..3) out.set(x, y, c, src.get(x, y, c) * a)
        }
        return out
    }

    /** 2x2 box downsample to (w+1)/2 x (h+1)/2, out-of-range counts as transparent. */
    fun downsample(src: GlowImage): GlowImage {
        val w = max(1, (src.width + 1) / 2); val h = max(1, (src.height + 1) / 2)
        val out = GlowImage(w, h)
        for (y in 0 until h) for (x in 0 until w) for (c in 0..3) {
            var s = 0f
            for (dy in 0..1) for (dx in 0..1) {
                val sx = x * 2 + dx; val sy = y * 2 + dy
                if (sx < src.width && sy < src.height) s += src.get(sx, sy, c)
            }
            out.set(x, y, c, s / 4f)
        }
        return out
    }

    fun gaussianWeights(radius: Int): FloatArray {
        val sigma = radius.toFloat()
        val w = FloatArray(radius + 1) { i -> 0.39894f * exp(-0.5f * i * i / (sigma * sigma)) / sigma }
        var sum = w[0]; for (i in 1..radius) sum += 2f * w[i]
        for (i in w.indices) w[i] /= sum
        return w
    }

    fun blur(src: GlowImage, radius: Int): GlowImage {
        val w = gaussianWeights(radius)
        val tmp = GlowImage(src.width, src.height)
        for (y in 0 until src.height) for (x in 0 until src.width) for (c in 0..3) {
            var s = src.get(x, y, c) * w[0]
            for (i in 1..radius) {
                if (x - i >= 0) s += src.get(x - i, y, c) * w[i]
                if (x + i < src.width) s += src.get(x + i, y, c) * w[i]
            }
            tmp.set(x, y, c, s)
        }
        val out = GlowImage(src.width, src.height)
        for (y in 0 until src.height) for (x in 0 until src.width) for (c in 0..3) {
            var s = tmp.get(x, y, c) * w[0]
            for (i in 1..radius) {
                if (y - i >= 0) s += tmp.get(x, y - i, c) * w[i]
                if (y + i < src.height) s += tmp.get(x, y + i, c) * w[i]
            }
            out.set(x, y, c, s)
        }
        return out
    }

    /** Bilinear sample at normalized coords; outside [0,1] returns transparent. */
    fun sampleBilinear(img: GlowImage, u: Float, v: Float, c: Int): Float {
        if (u < 0f || u > 1f || v < 0f || v > 1f) return 0f
        val fx = u * img.width - 0.5f; val fy = v * img.height - 0.5f
        val x0 = Math.floor(fx.toDouble()).toInt(); val y0 = Math.floor(fy.toDouble()).toInt()
        val tx = fx - x0; val ty = fy - y0
        fun px(x: Int, y: Int) = if (x < 0 || y < 0 || x >= img.width || y >= img.height) 0f else img.get(x, y, c)
        val top = px(x0, y0) * (1 - tx) + px(x0 + 1, y0) * tx
        val bot = px(x0, y0 + 1) * (1 - tx) + px(x0 + 1, y0 + 1) * tx
        return top * (1 - ty) + bot * ty
    }

    /** Pad (in px) the effect needs around the layer. Relative to the shorter canvas side. */
    fun expandedPadding(radius: Float, canvasW: Int, canvasH: Int, maxTexture: Int = 4096): Int {
        val shortSide = min(canvasW, canvasH)
        val pad = ceil(shortSide * (0.05f + 0.15f * radius.coerceAtLeast(0f))).toInt()
        return pad.coerceIn(0, max(0, (maxTexture - max(canvasW, canvasH)) / 2))
    }

    fun glowImage(src: GlowImage, p: DeepGlowParams): GlowImage {
        var level = highPass(src, p.threshold)
        val blurred = ArrayList<GlowImage>()
        for (k in 0 until 5) {
            if (k > 0) level = downsample(level)
            else level = downsample(level) // level 1 is 1/2 resolution
            level = blur(level, KERNEL_RADII[k])
            blurred.add(level)
        }
        val out = GlowImage(src.width, src.height)
        for (y in 0 until src.height) for (x in 0 until src.width) {
            val u = (x + 0.5f) / src.width; val v = (y + 0.5f) / src.height
            for (c in 0..3) {
                var s = 0f
                for (k in 0 until 5) s += lerpF(LEVEL_FACTORS[k], p.radius) * sampleBilinear(blurred[k], u, v, c)
                out.set(x, y, c, max(0f, p.intensity * s)) // lerpF can go negative for radius>1; clamp
            }
        }
        return out
    }

    fun render(src: GlowImage, p: DeepGlowParams, pad: Int = 0): GlowImage {
        val base = if (pad > 0) {
            val b = GlowImage(src.width + 2 * pad, src.height + 2 * pad)
            for (y in 0 until src.height) for (x in 0 until src.width) for (c in 0..3) b.set(x + pad, y + pad, c, src.get(x, y, c))
            b
        } else src
        val glow = glowImage(base, p)
        val out = GlowImage(base.width, base.height)
        val tr = ((p.tintColor shr 16) and 0xFF) / 255f
        val tg = ((p.tintColor shr 8) and 0xFF) / 255f
        val tb = (p.tintColor and 0xFF) / 255f
        val tint = if (p.tintEnabled) floatArrayOf(tr, tg, tb) else floatArrayOf(1f, 1f, 1f)
        for (y in 0 until base.height) for (x in 0 until base.width) {
            val ma = 1f - exp(-glow.get(x, y, 3) * p.exposure)
            val mapped = FloatArray(3) { c -> 1f - exp(-(glow.get(x, y, c) * tint[c]) * p.exposure) }
            if (p.glowOnly) {
                out.setPixel(x, y, mapped[0], mapped[1], mapped[2], ma)
            } else {
                out.setPixel(
                    x, y,
                    min(1f, base.get(x, y, 0) + mapped[0]),
                    min(1f, base.get(x, y, 1) + mapped[1]),
                    min(1f, base.get(x, y, 2) + mapped[2]),
                    min(1f, base.get(x, y, 3) + ma)
                )
            }
        }
        return out
    }

    fun totalEnergy(img: GlowImage): Float { var s = 0f; for (i in img.data.indices) s += abs(img.data[i]); return s }
}
