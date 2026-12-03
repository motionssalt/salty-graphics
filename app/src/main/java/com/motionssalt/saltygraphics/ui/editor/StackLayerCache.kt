package com.motionssalt.saltygraphics.ui.editor

import android.graphics.Bitmap
import com.motionssalt.saltygraphics.engine.model.Layer
import com.motionssalt.saltygraphics.engine.model.ProjectDocument
import com.motionssalt.saltygraphics.engine.render.LayerCompositor

/**
 * W3: the live canvas draws a layer through the SAME renderer as export ([LayerCompositor.renderLayerContent],
 * which runs the layer's enabled effect stack in order) whenever the layer, or a child of a group, has any effect
 * instance. Rendered bitmaps are cached per layer id and reused while the Layer value (including every nested
 * effect parameter) and the preview scale are unchanged, so any parameter change, toggle, reorder, add or delete
 * invalidates and redraws, and an idle canvas costs nothing.
 *
 * Old bitmaps are never recycled here: the hardware canvas may still reference them in a recorded frame.
 */
class StackLayerCache {
    private class Entry(val layer: Layer, val docW: Int, val docH: Int, val scale: Float, val bitmap: Bitmap)
    private val entries = HashMap<String, Entry>()
    var renders = 0; private set

    fun get(layer: Layer, doc: ProjectDocument, scale: Float, media: (String) -> Bitmap?): Bitmap {
        val w = doc.canvasSize.width; val h = doc.canvasSize.height
        val hit = entries[layer.id]
        if (hit != null && hit.scale == scale && hit.docW == w && hit.docH == h && (hit.layer === layer || hit.layer == layer)) return hit.bitmap
        var missing = false
        val bmp = LayerCompositor.renderLayerContent(layer, w, h, doc, { a -> media(a).also { if (it == null) missing = true } },
            forceVisible = true, scale = scale)
        renders++
        // A render that lacked a still-loading media bitmap must not be cached, or it would stay media-less.
        if (missing) entries.remove(layer.id) else entries[layer.id] = Entry(layer, w, h, scale, bmp)
        return bmp
    }

    fun retainOnly(ids: Set<String>) { entries.keys.retainAll(ids) }

    companion object {
        /** True when the layer (or a group child) has any effect instance, i.e. it must go through the stack renderer. */
        fun needsStack(layer: Layer): Boolean =
            layer.effects.isNotEmpty() ||
                // W4: a raster layer with a visible border or shadow must be drawn from its alpha silhouette (stack renderer),
                // never the legacy rectangle path.
                (layer.type == com.motionssalt.saltygraphics.engine.model.LayerType.MEDIA &&
                    (layer.effectiveStroke.isEnabled || layer.effectiveShadow.isEnabled)) ||
                layer.children.any { needsStack(it) }

        /** Bitmap scale for a screen scale of [pxPerDoc] screen pixels per document pixel: quantised (no thrash while pinching), capped. */
        fun previewScale(pxPerDoc: Float, docW: Int, docH: Int): Float {
            val steps = floatArrayOf(0.125f, 0.25f, 0.5f, 1f)
            val want = pxPerDoc.coerceIn(0.05f, 1f)
            var s = steps.firstOrNull { it >= want } ?: 1f
            val longSide = maxOf(docW, docH).coerceAtLeast(1)
            while (longSide * s > 2048f && s > 0.0625f) s /= 2f
            return s
        }
    }
}
