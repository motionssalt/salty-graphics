package com.motionssalt.saltygraphics.ui.editor

import android.content.Context
import android.graphics.Bitmap
import com.motionssalt.saltygraphics.engine.model.ProjectDocument
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import com.motionssalt.saltygraphics.media.MediaCache

/** V28: samples the real composite (what export would contain), clamped to the canvas, as ARGB. */
object EyedropperSampler {
    fun composite(context: Context, doc: ProjectDocument, width: Int, height: Int): Bitmap =
        LayerCompositor.compositeDocument(doc, width, height) { path -> MediaCache.getOrLoad(context, doc.id, path) }

    fun pixel(bitmap: Bitmap, x: Int, y: Int): Long =
        bitmap.getPixel(x.coerceIn(0, bitmap.width - 1), y.coerceIn(0, bitmap.height - 1)).toLong() and 0xFFFFFFFFL
}
