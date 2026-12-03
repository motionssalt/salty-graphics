package com.motionssalt.saltygraphics.engine.render

import android.graphics.Canvas
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.os.Build
import com.motionssalt.saltygraphics.engine.model.BlendMode as EngineBlendMode
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.effect.CoreLayerEffects
import com.motionssalt.saltygraphics.engine.effect.DeepGlowEffect
import com.motionssalt.saltygraphics.engine.effect.DeepGlowReference
import com.motionssalt.saltygraphics.engine.effect.EffectInstance
import com.motionssalt.saltygraphics.engine.effect.GlowImage
import kotlin.math.*

/**
 * Unified Layer Compositing Pipeline.
 *
 * Implements W3C/Porter-Duff multi-layer compositing, all 23 blend modes,
 * non-destructive masks (Alpha, Luminance, Vector), recursive group compositing,
 * and invisible adjustment layer processing.
 */
object LayerCompositor {

    /**
     * Maps engine BlendMode to Android Graphics BlendMode (API 29+).
     */
    fun toAndroidBlendMode(mode: EngineBlendMode): android.graphics.BlendMode {
        return when (mode) {
            EngineBlendMode.NORMAL -> android.graphics.BlendMode.SRC_OVER
            EngineBlendMode.DARKEN -> android.graphics.BlendMode.DARKEN
            EngineBlendMode.MULTIPLY -> android.graphics.BlendMode.MULTIPLY
            EngineBlendMode.COLOR_BURN -> android.graphics.BlendMode.COLOR_BURN
            EngineBlendMode.LINEAR_BURN -> android.graphics.BlendMode.DARKEN
            EngineBlendMode.LIGHTEN -> android.graphics.BlendMode.LIGHTEN
            EngineBlendMode.SCREEN -> android.graphics.BlendMode.SCREEN
            EngineBlendMode.COLOR_DODGE -> android.graphics.BlendMode.COLOR_DODGE
            EngineBlendMode.LINEAR_DODGE -> android.graphics.BlendMode.PLUS
            EngineBlendMode.OVERLAY -> android.graphics.BlendMode.OVERLAY
            EngineBlendMode.SOFT_LIGHT -> android.graphics.BlendMode.SOFT_LIGHT
            EngineBlendMode.HARD_LIGHT -> android.graphics.BlendMode.HARD_LIGHT
            EngineBlendMode.VIVID_LIGHT -> android.graphics.BlendMode.HARD_LIGHT
            EngineBlendMode.LINEAR_LIGHT -> android.graphics.BlendMode.HARD_LIGHT
            EngineBlendMode.PIN_LIGHT -> android.graphics.BlendMode.DARKEN
            EngineBlendMode.DIFFERENCE -> android.graphics.BlendMode.DIFFERENCE
            EngineBlendMode.EXCLUSION -> android.graphics.BlendMode.EXCLUSION
            EngineBlendMode.SUBTRACT -> android.graphics.BlendMode.DIFFERENCE
            EngineBlendMode.DIVIDE -> android.graphics.BlendMode.SCREEN
            EngineBlendMode.HUE -> android.graphics.BlendMode.HUE
            EngineBlendMode.SATURATION -> android.graphics.BlendMode.SATURATION
            EngineBlendMode.COLOR -> android.graphics.BlendMode.COLOR
            EngineBlendMode.LUMINOSITY -> android.graphics.BlendMode.LUMINOSITY
            EngineBlendMode.ALPHA_CUTOUT_INWARD -> android.graphics.BlendMode.DST_OUT
            EngineBlendMode.ALPHA_CUTOUT_OUTWARD -> android.graphics.BlendMode.DST_IN
        }
    }

    /**
     * Maps engine BlendMode to PorterDuff Mode for Android API 26-28.
     */
    fun toPorterDuffMode(mode: EngineBlendMode): PorterDuff.Mode {
        return when (mode) {
            EngineBlendMode.NORMAL -> PorterDuff.Mode.SRC_OVER
            EngineBlendMode.DARKEN -> PorterDuff.Mode.DARKEN
            EngineBlendMode.MULTIPLY -> PorterDuff.Mode.MULTIPLY
            EngineBlendMode.LIGHTEN -> PorterDuff.Mode.LIGHTEN
            EngineBlendMode.SCREEN -> PorterDuff.Mode.SCREEN
            EngineBlendMode.OVERLAY -> PorterDuff.Mode.OVERLAY
            EngineBlendMode.LINEAR_DODGE -> PorterDuff.Mode.ADD
            EngineBlendMode.ALPHA_CUTOUT_INWARD -> PorterDuff.Mode.DST_OUT
            EngineBlendMode.ALPHA_CUTOUT_OUTWARD -> PorterDuff.Mode.DST_IN
            else -> PorterDuff.Mode.SRC_OVER
        }
    }

    /**
     * Applies layer blend mode to an Android Paint.
     */
    fun applyLayerBlendMode(paint: Paint, mode: EngineBlendMode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            paint.blendMode = toAndroidBlendMode(mode)
        } else {
            paint.xfermode = PorterDuffXfermode(toPorterDuffMode(mode))
        }
    }

    /**
     * Applies a non-destructive mask onto a layer's ARGB pixel buffer.
     * Preserves partial float alpha values for soft/feathered edges.
     */
    fun applyMask(
        layerPixels: IntArray,
        maskPixels: IntArray,
        maskType: MaskType,
        isInverted: Boolean,
        width: Int,
        height: Int
    ) {
        if (maskType == MaskType.NONE) return
        val count = minOf(layerPixels.size, maskPixels.size, width * height)

        for (i in 0 until count) {
            val maskPx = maskPixels[i]
            val maskAlpha = ((maskPx ushr 24) and 0xFF) / 255f

            val factor: Float = when (maskType) {
                MaskType.ALPHA -> maskAlpha
                MaskType.LUMINANCE -> {
                    val r = ((maskPx ushr 16) and 0xFF) / 255f
                    val g = ((maskPx ushr 8) and 0xFF) / 255f
                    val b = (maskPx and 0xFF) / 255f
                    // Standard ITU-R BT.601 luminance weighted by mask opacity
                    (0.299f * r + 0.587f * g + 0.114f * b) * maskAlpha
                }
                MaskType.VECTOR -> maskAlpha
                MaskType.NONE -> 1f
            }

            val finalFactor = if (isInverted) (1f - factor).coerceIn(0f, 1f) else factor.coerceIn(0f, 1f)

            val layerPx = layerPixels[i]
            val origAlpha = ((layerPx ushr 24) and 0xFF) / 255f
            val newAlpha = (origAlpha * finalFactor).coerceIn(0f, 1f)
            val newAInt = (newAlpha * 255f).roundToInt().coerceIn(0, 255)

            layerPixels[i] = (newAInt shl 24) or (layerPx and 0x00FFFFFF)
        }
    }

    /**
     * Blends a source pixel buffer over a backdrop pixel buffer using BlendMath.
     */
    fun blendBuffers(
        backdrop: IntArray,
        source: IntArray,
        output: IntArray,
        mode: EngineBlendMode,
        opacity: Float,
        width: Int,
        height: Int
    ) {
        val count = minOf(backdrop.size, source.size, output.size, width * height)
        for (i in 0 until count) {
            val bArgb = backdrop[i].toLong() and 0xFFFFFFFFL
            val sArgb = source[i].toLong() and 0xFFFFFFFFL
            val out = BlendMath.blendColor(mode, bArgb, sArgb, opacity)
            output[i] = out.toInt()
        }
    }

    /**
     * Renders a single layer's content (isolated from backdrop) into a target bitmap.
     */
    fun renderLayerContent(
        layer: Layer,
        width: Int,
        height: Int,
        document: ProjectDocument? = null,
        mediaResolver: ((String) -> Bitmap?)? = null,
        forceVisible: Boolean = false,
        /** W3: preview scale. width/height stay DOCUMENT pixels (layer transforms are in document pixels); only the bitmap shrinks. */
        scale: Float = 1f
    ): Bitmap {
        val sc = if (scale > 0f) scale else 1f
        val bitmap = Bitmap.createBitmap(maxOf(1, (width * sc).roundToInt()), maxOf(1, (height * sc).roundToInt()), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (sc != 1f) canvas.scale(sc, sc)

        if (!layer.isVisible && !forceVisible) return bitmap

        // Group layers composite their children recursively: index 0 is topmost, so draw bottom-to-top
        if (layer.type == LayerType.GROUP) {
            val canvasCenterX = width / 2f
            val canvasCenterY = height / 2f
            val childPixels = compositeLayerListToPixels(
                layersTopFirst = layer.children,
                document = document,
                width = width,
                height = height,
                mediaResolver = mediaResolver,
                forceVisible = forceVisible
            )
            val childCompositeBmp = Bitmap.createBitmap(maxOf(1, width), maxOf(1, height), Bitmap.Config.ARGB_8888)
            childCompositeBmp.setPixels(childPixels, 0, maxOf(1, width), 0, 0, maxOf(1, width), maxOf(1, height))
            canvas.save()
            canvas.translate(layer.transform.translationX, layer.transform.translationY)
            canvas.rotate(layer.transform.rotationDegrees, canvasCenterX, canvasCenterY)
            canvas.scale(layer.transform.scaleX, layer.transform.scaleY, canvasCenterX, canvasCenterY)
            canvas.drawBitmap(childCompositeBmp, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
            childCompositeBmp.recycle()
            // W3: effects on a group act on its composited children (Fill/Border need a path, so they do not apply).
            for (e in layer.effects) {
                if (!e.isEnabled) continue
                when (e.effectId) {
                    CoreLayerEffects.SHADOW -> applySilhouetteShadow(bitmap, CoreLayerEffects.effectToShadow(e), sc)
                    DeepGlowEffect.ID -> applyDeepGlow(bitmap, e)
                    else -> Unit
                }
            }
            return bitmap
        }

        // Adjustment layer has no intrinsic shape content
        if (layer.type == LayerType.ADJUSTMENT) {
            return bitmap
        }

        val canvasCenterX = width / 2f
        val canvasCenterY = height / 2f
        val lx = canvasCenterX + layer.transform.translationX
        val ly = canvasCenterY + layer.transform.translationY

        // W1/W2/W3: stages come from CoreLayerEffects.renderStack = implicit base stages (for kinds the user has no
        // instance of) followed by the user's enabled stack, in stack order. Each instance draws with ITS OWN data.
        val stack = CoreLayerEffects.renderStack(layer)
        val fillIdx = stack.indexOfFirst { it.effectId == CoreLayerEffects.FILL }
        val borderIdx = stack.indexOfFirst { it.effectId == CoreLayerEffects.BORDER }
        val shadowIdx = stack.indexOfFirst { it.effectId == CoreLayerEffects.SHADOW }
        val glowSeenBeforeShadow = shadowIdx >= 0 && stack.take(shadowIdx).any { !CoreLayerEffects.isCore(it) }
        // W4: raster layers take their shadow from the finished layer's ALPHA (silhouette of the pixels), never from the
        // layer rectangle, so a transparent PNG casts a shadow shaped like its subject.
        val shadowEarly = shadowIdx >= 0 && !glowSeenBeforeShadow && layer.type != LayerType.MEDIA
        fun implicit(e: EffectInstance) = e.id.startsWith(CoreLayerEffects.IMPLICIT_PREFIX)
        fun fillOf(e: EffectInstance) = if (implicit(e)) layer.legacyFill else CoreLayerEffects.effectToFill(e)
        fun strokeOf(e: EffectInstance) = if (implicit(e)) layer.legacyStroke else CoreLayerEffects.effectToStroke(e)
        fun shadowOf(e: EffectInstance) = if (implicit(e)) layer.legacyShadow else CoreLayerEffects.effectToShadow(e)
        val fill = if (fillIdx >= 0) fillOf(stack[fillIdx]) else layer.legacyFill
        val strokeAll = if (borderIdx >= 0) strokeOf(stack[borderIdx]) else layer.legacyStroke
        val shadow = if (shadowIdx >= 0) shadowOf(stack[shadowIdx]) else layer.legacyShadow

        fun transformed(block: () -> Unit) {
            canvas.save()
            canvas.translate(lx, ly)
            canvas.rotate(layer.transform.rotationDegrees)
            canvas.scale(layer.transform.scaleX, layer.transform.scaleY)
            block()
            canvas.restore()
        }

        if (layer.type == LayerType.TEXT) {
            transformed { drawTextStages(canvas, layer, fill, strokeAll, shadow, fillIdx >= 0, borderIdx >= 0, shadowEarly, document, mediaResolver) }
        } else if (shadowEarly) {
            val silhouetteStroke = if (borderIdx in 0 until shadowIdx) strokeAll else strokeAll.copy(isEnabled = false)
            val silhouetteHasFill = fillIdx in 0 until shadowIdx
            transformed { drawShadowStage(canvas, layer, shadow, silhouetteStroke, silhouetteHasFill || borderIdx in 0 until shadowIdx) }
        }

        for ((i, e) in stack.withIndex()) {
            when (e.effectId) {
                CoreLayerEffects.FILL -> if (layer.type != LayerType.TEXT) {
                    val f = fillOf(e)
                    transformed { drawFillStage(canvas, layer, f, mediaResolver, implicit(e)) }
                }
                CoreLayerEffects.BORDER -> if (layer.type == LayerType.MEDIA) {
                    // W4: outline follows the alpha silhouette of everything drawn so far (not the image rectangle).
                    applyAlphaBorder(bitmap, strokeOf(e), layer, sc)
                } else if (layer.type != LayerType.TEXT) {
                    val st = strokeOf(e)
                    transformed { drawBorderStage(canvas, layer, st, implicit(e)) }
                }
                CoreLayerEffects.SHADOW -> if (!(shadowEarly && i == shadowIdx)) {
                    applySilhouetteShadow(bitmap, shadowOf(e), sc)
                }
                DeepGlowEffect.ID -> applyDeepGlow(bitmap, e)
                else -> Unit
            }
        }
        return bitmap
    }

    private fun shapePathFor(shape: ShapeData, rect: RectF): Path = when (shape.type) {
        ShapeType.RECTANGLE -> Path().apply { addRect(rect, Path.Direction.CW) }
        ShapeType.ROUNDED_RECTANGLE -> Path().apply { addRoundRect(rect, shape.cornerRadius, shape.cornerRadius, Path.Direction.CW) }
        ShapeType.CIRCLE -> Path().apply { addOval(rect, Path.Direction.CW) }
        else -> buildVectorPath(shape.toVectorPath())
    }

    private fun shapeRect(shape: ShapeData) = RectF(-shape.width / 2f, -shape.height / 2f, shape.width / 2f, shape.height / 2f)
    private fun mediaRect(layer: Layer): RectF {
        val hw = (layer.mediaWidth ?: 300f) / 2f; val hh = (layer.mediaHeight ?: 300f) / 2f
        return RectF(-hw, -hh, hw, hh)
    }

    /** Shadow drawn behind earlier stages; silhouette follows the stages that precede it in the stack. */
    private fun drawShadowStage(canvas: Canvas, layer: Layer, shadow: ShadowData, stroke: StrokeData, hasSilhouette: Boolean) {
        if (!shadow.isEnabled || !hasSilhouette) return
        val paint = Paint()
        if (!FillRenderer.configureShadowPaint(paint, shadow)) return
        when (layer.type) {
            LayerType.SHAPE -> {
                val shape = layer.shapeData ?: ShapeData()
                FillRenderer.drawPathShadowWithStroke(canvas, shapePathFor(shape, shapeRect(shape)), stroke, shadow, paint)
            }
            LayerType.MEDIA -> {
                canvas.save(); canvas.translate(shadow.offsetX, shadow.offsetY)
                canvas.drawRect(mediaRect(layer), paint); canvas.restore()
            }
            LayerType.VECTOR -> layer.editablePaths.forEach { data ->
                FillRenderer.drawPathShadowWithStroke(canvas, buildVectorPath(data), stroke, shadow, paint)
            }
            else -> Unit
        }
    }

    private fun drawFillStage(canvas: Canvas, layer: Layer, fill: FillData, mediaResolver: ((String) -> Bitmap?)?, allowLegacy: Boolean = true) {
        when (layer.type) {
            LayerType.SHAPE -> {
                val shape = layer.shapeData ?: ShapeData()
                val rect = shapeRect(shape)
                val shapePath = shapePathFor(shape, rect)
                if (fill.type == FillType.MEDIA && fill.mediaAssetPath != null) {
                    val bmp = mediaResolver?.invoke(fill.mediaAssetPath)
                    if (bmp != null) {
                        canvas.save()
                        canvas.clipPath(shapePath)
                        FillRenderer.drawMediaFill(canvas, bmp, fill, rect, shapePath)
                        canvas.restore()
                    }
                } else {
                    val fillPaint = Paint()
                    if (FillRenderer.configureFillPaint(fillPaint, fill, rect)) canvas.drawPath(shapePath, fillPaint)
                }
            }
            LayerType.MEDIA -> {
                val dst = mediaRect(layer)
                val bmp = if (fill.type == FillType.MEDIA) (fill.mediaAssetPath ?: layer.mediaAssetPath)?.let { mediaResolver?.invoke(it) } else null
                if (bmp != null) {
                    FillRenderer.drawMediaFill(canvas, bmp, fill, dst)
                } else {
                    val fillPaint = Paint()
                    if (FillRenderer.configureFillPaint(fillPaint, fill, dst)) {
                        canvas.drawRect(dst, fillPaint)
                    } else if (layer.fillData == null && layer.mediaAssetPath == null) {
                        canvas.drawRect(dst, Paint().apply { color = 0xFF888888.toInt() })
                    }
                }
            }
            LayerType.VECTOR -> layer.editablePaths.forEach { data ->
                val path = buildVectorPath(data)
                val bounds = RectF(); path.computeBounds(bounds, true)
                val fillPaint = Paint()
                if (FillRenderer.configureFillPaint(fillPaint, fill, bounds, mediaResolver)) {
                    canvas.drawPath(path, fillPaint)
                } else if (allowLegacy && layer.fillData == null && data.hasFill) {
                    fillPaint.color = data.fillColor.toInt()
                    fillPaint.style = Paint.Style.FILL
                    canvas.drawPath(path, fillPaint)
                }
            }
            else -> Unit
        }
    }

    private fun drawBorderStage(canvas: Canvas, layer: Layer, stroke: StrokeData, allowLegacy: Boolean = true) {
        when (layer.type) {
            LayerType.SHAPE -> {
                val shape = layer.shapeData ?: ShapeData()
                val strokePaint = Paint()
                if (FillRenderer.configureStrokePaint(strokePaint, stroke)) {
                    FillRenderer.drawPathWithStroke(canvas, shapePathFor(shape, shapeRect(shape)), stroke, strokePaint)
                }
            }
            LayerType.MEDIA -> {
                val strokePaint = Paint()
                if (FillRenderer.configureStrokePaint(strokePaint, stroke)) {
                    val mediaPath = Path().apply { addRect(mediaRect(layer), Path.Direction.CW) }
                    FillRenderer.drawPathWithStroke(canvas, mediaPath, stroke, strokePaint)
                }
            }
            LayerType.VECTOR -> layer.editablePaths.forEach { data ->
                val path = buildVectorPath(data)
                val strokePaint = Paint()
                if (FillRenderer.configureStrokePaint(strokePaint, stroke)) {
                    FillRenderer.drawPathWithStroke(canvas, path, stroke, strokePaint)
                } else if (allowLegacy && layer.strokeData == null && data.hasStroke && data.strokeWidth > 0) {
                    val legacy = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = data.strokeColor.toInt()
                        strokeWidth = data.strokeWidth
                        style = Paint.Style.STROKE
                        strokeCap = when (data.strokeCap) {
                            VectorCap.ROUND -> Paint.Cap.ROUND
                            VectorCap.SQUARE -> Paint.Cap.SQUARE
                            else -> Paint.Cap.BUTT
                        }
                        strokeJoin = when (data.strokeJoin) {
                            VectorJoin.ROUND -> Paint.Join.ROUND
                            VectorJoin.BEVEL -> Paint.Join.BEVEL
                            else -> Paint.Join.MITER
                        }
                    }
                    canvas.drawPath(path, legacy)
                }
            }
            else -> Unit
        }
    }

    /** Text lays out all lines in one pass, so its core stages keep the fixed internal order shadow, fill, outline. */
    private fun drawTextStages(
        canvas: Canvas, layer: Layer, fill: FillData, stroke: StrokeData, shadow: ShadowData,
        fillOn: Boolean, borderOn: Boolean, shadowOn: Boolean, document: ProjectDocument?, mediaResolver: ((String) -> Bitmap?)?
    ) {
        val textData = layer.textData ?: TextLayerData()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = textData.fontSize
            isFakeBoldText = textData.isBold
            if (textData.isItalic) textSkewX = -0.25f
            if (textData.letterSpacing != 0f) letterSpacing = textData.letterSpacing / 1000f
        }
        val bounds = RectF(-textData.boxWidth / 2f, -textData.boxHeight / 2f, textData.boxWidth / 2f, textData.boxHeight / 2f)
        var shadowPaint: Paint? = null
        if (shadowOn && shadow.isEnabled) {
            val p = Paint(textPaint)
            if (FillRenderer.configureShadowPaint(p, shadow)) shadowPaint = p
        }
        FillRenderer.configureFillPaint(textPaint, fill, bounds, mediaResolver)
        var strokePaint: Paint? = null
        if (borderOn && stroke.isEnabled) {
            val p = Paint(textPaint)
            if (FillRenderer.configureStrokePaint(p, stroke)) strokePaint = p
        }
        if (!fillOn) textPaint.alpha = 0
        val followPath = if (textData.followPathLayerId != null && document != null) {
            document.findLayerById(textData.followPathLayerId)?.let { pathLayer -> pathLayer.vectorPathData?.let { buildVectorPath(it) } }
        } else null
        TextLayoutEngine.drawTextLayout(canvas, textData, textPaint, strokePaint, shadowPaint, followPath)
    }

    /** W4: border from the alpha silhouette. Width is in layer units, scaled by the layer transform and the preview scale. */
    internal fun applyAlphaBorder(bitmap: Bitmap, stroke: StrokeData, layer: Layer, scale: Float) {
        if (!stroke.isEnabled || stroke.width <= 0f || stroke.opacity <= 0f) return
        val widthPx = stroke.width * ((abs(layer.transform.scaleX) + abs(layer.transform.scaleY)) / 2f) * scale
        if (widthPx <= 0f) return
        val w = bitmap.width; val h = bitmap.height
        val px = IntArray(w * h)
        bitmap.getPixels(px, 0, w, 0, 0, w, h)
        if (AlphaOutline.applyBorder(px, w, h, widthPx, stroke.alignment, stroke.effectiveArgb.toInt())) {
            bitmap.setPixels(px, 0, w, 0, 0, w, h)
        }
    }

    /** Drop shadow from the alpha silhouette of everything drawn so far (used when an effect precedes the Shadow). */
    internal fun applySilhouetteShadow(bitmap: Bitmap, shadow: ShadowData, scale: Float = 1f) {
        if (!shadow.isEnabled || shadow.opacity <= 0f) return
        val w = bitmap.width; val h = bitmap.height
        val blurPaint = Paint()
        if (shadow.blurRadius * scale > 0f) blurPaint.maskFilter = android.graphics.BlurMaskFilter(shadow.blurRadius * scale, android.graphics.BlurMaskFilter.Blur.NORMAL)
        val off = IntArray(2)
        val alpha = bitmap.extractAlpha(blurPaint, off)
        val behind = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(behind)
        val sp = Paint().apply { color = shadow.effectiveArgb.toInt() }
        c.drawBitmap(alpha, off[0] + shadow.offsetX * scale, off[1] + shadow.offsetY * scale, sp)
        c.drawBitmap(bitmap, 0f, 0f, null)
        val px = IntArray(w * h)
        behind.getPixels(px, 0, w, 0, 0, w, h)
        bitmap.setPixels(px, 0, w, 0, 0, w, h)
        alpha.recycle(); behind.recycle()
    }

    /** Deep Glow on the finished bitmap: runs the CPU reference at a canvas-relative working size, then adds the glow. */
    private fun applyDeepGlow(bitmap: Bitmap, e: EffectInstance) {
        val params = DeepGlowEffect.toParams(e)
        if (params.intensity <= 0f) return
        val w = bitmap.width; val h = bitmap.height
        val scale = WORKING_LONG_SIDE.toFloat() / maxOf(w, h)
        val sw = maxOf(1, (w * scale).roundToInt()); val sh = maxOf(1, (h * scale).roundToInt())
        val small = Bitmap.createScaledBitmap(bitmap, sw, sh, true)
        val spx = IntArray(sw * sh)
        small.getPixels(spx, 0, sw, 0, 0, sw, sh)
        if (small !== bitmap) small.recycle()
        val img = GlowImage(sw, sh)
        for (i in spx.indices) {
            val px = spx[i]
            val a = ((px ushr 24) and 0xFF) / 255f
            img.setPixel(i % sw, i / sw,
                ((px ushr 16) and 0xFF) / 255f * a, ((px ushr 8) and 0xFF) / 255f * a, (px and 0xFF) / 255f * a, a)
        }
        val glow = DeepGlowReference.render(img, params.copy(glowOnly = true))
        val gpx = IntArray(sw * sh)
        for (i in gpx.indices) {
            val x = i % sw; val y = i / sw
            val ga = glow.get(x, y, 3).coerceIn(0f, 1f)
            // premultiplied glow -> straight ARGB for scaling
            val inv = if (ga > 0f) 1f / ga else 0f
            val r = (glow.get(x, y, 0) * inv).coerceIn(0f, 1f); val g = (glow.get(x, y, 1) * inv).coerceIn(0f, 1f); val b = (glow.get(x, y, 2) * inv).coerceIn(0f, 1f)
            gpx[i] = ((ga * 255f).roundToInt() shl 24) or ((r * 255f).roundToInt() shl 16) or ((g * 255f).roundToInt() shl 8) or (b * 255f).roundToInt()
        }
        val gSmall = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
        gSmall.setPixels(gpx, 0, sw, 0, 0, sw, sh)
        val gFull = Bitmap.createScaledBitmap(gSmall, w, h, true)
        if (gFull !== gSmall) gSmall.recycle()
        val fpx = IntArray(w * h); gFull.getPixels(fpx, 0, w, 0, 0, w, h)
        if (params.glowOnly) {
            bitmap.setPixels(fpx, 0, w, 0, 0, w, h)
        } else {
            val bpx = IntArray(w * h); bitmap.getPixels(bpx, 0, w, 0, 0, w, h)
            for (i in bpx.indices) {
                val b = bpx[i]; val g = fpx[i]
                val ba = ((b ushr 24) and 0xFF) / 255f; val ga = ((g ushr 24) and 0xFF) / 255f
                if (ga <= 0f) continue
                val r = minOf(1f, ((b ushr 16) and 0xFF) / 255f * ba + ((g ushr 16) and 0xFF) / 255f * ga)
                val gg = minOf(1f, ((b ushr 8) and 0xFF) / 255f * ba + ((g ushr 8) and 0xFF) / 255f * ga)
                val bb = minOf(1f, (b and 0xFF) / 255f * ba + (g and 0xFF) / 255f * ga)
                val a = minOf(1f, ba + ga)
                val inv = if (a > 0f) 1f / a else 0f
                bpx[i] = ((a * 255f).roundToInt() shl 24) or
                    ((r * inv).coerceIn(0f, 1f) * 255f).roundToInt().shl(16) or
                    ((gg * inv).coerceIn(0f, 1f) * 255f).roundToInt().shl(8) or
                    ((bb * inv).coerceIn(0f, 1f) * 255f).roundToInt()
            }
            bitmap.setPixels(bpx, 0, w, 0, 0, w, h)
        }
        gFull.recycle()
    }

    private const val WORKING_LONG_SIDE = 640

    /**
     * Composites an entire document into a single Bitmap, executing the complete
     * render path (backdrop -> layer render -> mask -> blendMode -> adjustment).
     */
    fun compositeLayerListToPixels(
        layersTopFirst: List<Layer>,
        document: ProjectDocument? = null,
        width: Int,
        height: Int,
        mediaResolver: ((String) -> Bitmap?)? = null,
        forceVisible: Boolean = false
    ): IntArray {
        val w = maxOf(1, width)
        val h = maxOf(1, height)
        val backdropPixels = IntArray(w * h)
        val layerPixels = IntArray(w * h)
        val tempOutputPixels = IntArray(w * h)

        for (layer in layersTopFirst.asReversed()) {
            if (!layer.isVisible && !forceVisible) continue

            if (layer.type == LayerType.ADJUSTMENT) {
                if (layer.effects.isEmpty() && layer.blendMode == EngineBlendMode.NORMAL && layer.opacity >= 0.999f && layer.effectiveMaskType == MaskType.NONE) {
                    continue
                }
                if (layer.blendMode != EngineBlendMode.NORMAL || layer.opacity < 1f || layer.effects.isNotEmpty()) {
                    val adjustedBackdrop = IntArray(backdropPixels.size) { backdropPixels[it] }
                    for (effect in layer.effects) {
                        val amount = effect.getFloat("amount", 0.5f)
                        for (p in adjustedBackdrop.indices) {
                            val px = adjustedBackdrop[p]
                            val a = (px ushr 24) and 0xFF
                            val r = (px ushr 16) and 0xFF
                            val g = (px ushr 8) and 0xFF
                            val b = px and 0xFF
                            val newR = (r * (1f + amount * 0.2f)).toInt().coerceIn(0, 255)
                            val newG = (g * (1f + amount * 0.2f)).toInt().coerceIn(0, 255)
                            val newB = (b * (1f + amount * 0.2f)).toInt().coerceIn(0, 255)
                            adjustedBackdrop[p] = (a shl 24) or (newR shl 16) or (newG shl 8) or newB
                        }
                    }
                    if (layer.effectiveMaskType != MaskType.NONE) {
                        val maskSourceId = layer.effectiveMaskSourceLayerId
                        val maskLayer = if (maskSourceId != null) document?.findLayerById(maskSourceId) else null
                        if (maskLayer != null) {
                            val maskBmp = renderLayerContent(maskLayer, w, h, document, mediaResolver, forceVisible = true)
                            val maskPx = IntArray(w * h)
                            maskBmp.getPixels(maskPx, 0, w, 0, 0, w, h)
                            applyMask(adjustedBackdrop, maskPx, layer.effectiveMaskType, layer.effectiveMaskInverted, w, h)
                            maskBmp.recycle()
                        }
                    }
                    blendBuffers(backdropPixels, adjustedBackdrop, backdropPixels, layer.blendMode, layer.opacity, w, h)
                }
                continue
            }

            val layerBmp = renderLayerContent(layer, w, h, document, mediaResolver, forceVisible)
            layerBmp.getPixels(layerPixels, 0, w, 0, 0, w, h)
            layerBmp.recycle()

            if (layer.effectiveMaskType != MaskType.NONE) {
                val maskSourceId = layer.effectiveMaskSourceLayerId
                val maskLayer = if (maskSourceId != null) document?.findLayerById(maskSourceId) else null
                if (maskLayer != null) {
                    val maskBmp = renderLayerContent(maskLayer, w, h, document, mediaResolver, forceVisible = true)
                    val maskPx = IntArray(w * h)
                    maskBmp.getPixels(maskPx, 0, w, 0, 0, w, h)
                    applyMask(layerPixels, maskPx, layer.effectiveMaskType, layer.effectiveMaskInverted, w, h)
                    maskBmp.recycle()
                }
            }

            val isCutoutInward = layer.blendMode == EngineBlendMode.ALPHA_CUTOUT_INWARD || layer.maskMode == MaskMode.IN_MASK
            val isCutoutOutward = layer.blendMode == EngineBlendMode.ALPHA_CUTOUT_OUTWARD || layer.maskMode == MaskMode.OUT_MASK
            if (isCutoutInward) {
                for (i in backdropPixels.indices) {
                    val maskA = ((layerPixels[i] ushr 24) and 0xFF) / 255f
                    val bPx = backdropPixels[i]
                    val bA = ((bPx ushr 24) and 0xFF) / 255f
                    val newA = (bA * (1f - maskA)).coerceIn(0f, 1f)
                    val newAInt = (newA * 255f).roundToInt().coerceIn(0, 255)
                    backdropPixels[i] = (newAInt shl 24) or (bPx and 0x00FFFFFF)
                }
                continue
            } else if (isCutoutOutward) {
                for (i in backdropPixels.indices) {
                    val maskA = ((layerPixels[i] ushr 24) and 0xFF) / 255f
                    val bPx = backdropPixels[i]
                    val bA = ((bPx ushr 24) and 0xFF) / 255f
                    val newA = (bA * maskA).coerceIn(0f, 1f)
                    val newAInt = (newA * 255f).roundToInt().coerceIn(0, 255)
                    backdropPixels[i] = (newAInt shl 24) or (bPx and 0x00FFFFFF)
                }
                continue
            }

            blendBuffers(backdropPixels, layerPixels, tempOutputPixels, layer.blendMode, layer.opacity, w, h)
            System.arraycopy(tempOutputPixels, 0, backdropPixels, 0, backdropPixels.size)
        }
        return backdropPixels
    }

    fun compositeDocument(
        document: ProjectDocument,
        width: Int = document.canvasSize.width,
        height: Int = document.canvasSize.height,
        mediaResolver: ((String) -> Bitmap?)? = null
    ): Bitmap {
        val w = maxOf(1, width)
        val h = maxOf(1, height)
        val finalBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(finalBitmap)

        val backdropPixels = compositeLayerListToPixels(
            layersTopFirst = document.activeLayers,
            document = document,
            width = w,
            height = h,
            mediaResolver = mediaResolver
        )

        val bgColor = document.editorSettings.backgroundColor
        if (bgColor != 0L) {
            canvas.drawColor(bgColor.toInt())
        }
        val layerCompositeBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        layerCompositeBmp.setPixels(backdropPixels, 0, w, 0, 0, w, h)
        canvas.drawBitmap(layerCompositeBmp, 0f, 0f, null)
        layerCompositeBmp.recycle()

        return finalBitmap
    }

    fun buildVectorPath(data: VectorPathData): Path {
        val path = Path()
        val points = data.points
        if (points.isNotEmpty()) {
            path.moveTo(points[0].x, points[0].y)
            val segments = if (data.isClosed) points.size else points.size - 1
            for (i in 0 until segments) {
                val p0 = points[i]
                val p1 = points[(i + 1) % points.size]
                if (p0.hasOutHandle || p1.hasInHandle) {
                    path.cubicTo(p0.outHandleX, p0.outHandleY, p1.inHandleX, p1.inHandleY, p1.x, p1.y)
                } else {
                    path.lineTo(p1.x, p1.y)
                }
            }
            if (data.isClosed) path.close()
        }
        return path
    }
}
