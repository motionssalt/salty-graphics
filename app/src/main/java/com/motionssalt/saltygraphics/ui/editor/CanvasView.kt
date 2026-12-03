package com.motionssalt.saltygraphics.ui.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint as NativePaint
import android.graphics.Path as NativePath
import android.graphics.RectF
import com.motionssalt.saltygraphics.uikit.structure.SaltyDrawCanvas
import com.motionssalt.saltygraphics.uikit.structure.saltyAwaitEachGesture
import com.motionssalt.saltygraphics.uikit.structure.saltyAwaitFirstDown
import com.motionssalt.saltygraphics.uikit.structure.saltyCanvasBackground
import com.motionssalt.saltygraphics.engine.action.ActionIdentity
import com.motionssalt.saltygraphics.uikit.registry.OverlayRenderContext
import com.motionssalt.saltygraphics.uikit.registry.ScaffoldCanvasOverlay
import com.motionssalt.saltygraphics.uikit.registry.SelectionOverlayBindings
import com.motionssalt.saltygraphics.uikit.structure.SaltyCanvasSurface
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxSize
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTokens
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.motionssalt.saltygraphics.uikit.controls.SaltyHaptics
import com.motionssalt.saltygraphics.uikit.controls.SaltyEyedropperHost
import com.motionssalt.saltygraphics.uikit.controls.SaltyEyedropperLoupe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.unit.IntSize
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import com.motionssalt.saltygraphics.data.FontManager
import com.motionssalt.saltygraphics.engine.model.*
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import com.motionssalt.saltygraphics.engine.render.FillRenderer
import com.motionssalt.saltygraphics.engine.render.PreviewQuality
import com.motionssalt.saltygraphics.engine.render.TextLayoutEngine
import com.motionssalt.saltygraphics.media.MediaCache
import com.motionssalt.saltygraphics.theme.*
import kotlin.math.*

fun toComposeBlendMode(mode: com.motionssalt.saltygraphics.engine.model.BlendMode): androidx.compose.ui.graphics.BlendMode {
    return when (mode) {
        com.motionssalt.saltygraphics.engine.model.BlendMode.NORMAL -> androidx.compose.ui.graphics.BlendMode.SrcOver
        com.motionssalt.saltygraphics.engine.model.BlendMode.DARKEN -> androidx.compose.ui.graphics.BlendMode.Darken
        com.motionssalt.saltygraphics.engine.model.BlendMode.MULTIPLY -> androidx.compose.ui.graphics.BlendMode.Multiply
        com.motionssalt.saltygraphics.engine.model.BlendMode.COLOR_BURN -> androidx.compose.ui.graphics.BlendMode.ColorBurn
        com.motionssalt.saltygraphics.engine.model.BlendMode.LINEAR_BURN -> androidx.compose.ui.graphics.BlendMode.Plus
        com.motionssalt.saltygraphics.engine.model.BlendMode.LIGHTEN -> androidx.compose.ui.graphics.BlendMode.Lighten
        com.motionssalt.saltygraphics.engine.model.BlendMode.SCREEN -> androidx.compose.ui.graphics.BlendMode.Screen
        com.motionssalt.saltygraphics.engine.model.BlendMode.COLOR_DODGE -> androidx.compose.ui.graphics.BlendMode.ColorDodge
        com.motionssalt.saltygraphics.engine.model.BlendMode.LINEAR_DODGE -> androidx.compose.ui.graphics.BlendMode.Plus
        com.motionssalt.saltygraphics.engine.model.BlendMode.OVERLAY -> androidx.compose.ui.graphics.BlendMode.Overlay
        com.motionssalt.saltygraphics.engine.model.BlendMode.SOFT_LIGHT -> androidx.compose.ui.graphics.BlendMode.Softlight
        com.motionssalt.saltygraphics.engine.model.BlendMode.HARD_LIGHT -> androidx.compose.ui.graphics.BlendMode.Hardlight
        com.motionssalt.saltygraphics.engine.model.BlendMode.VIVID_LIGHT -> androidx.compose.ui.graphics.BlendMode.Overlay
        com.motionssalt.saltygraphics.engine.model.BlendMode.LINEAR_LIGHT -> androidx.compose.ui.graphics.BlendMode.Hardlight
        com.motionssalt.saltygraphics.engine.model.BlendMode.PIN_LIGHT -> androidx.compose.ui.graphics.BlendMode.Darken
        com.motionssalt.saltygraphics.engine.model.BlendMode.DIFFERENCE -> androidx.compose.ui.graphics.BlendMode.Difference
        com.motionssalt.saltygraphics.engine.model.BlendMode.EXCLUSION -> androidx.compose.ui.graphics.BlendMode.Exclusion
        com.motionssalt.saltygraphics.engine.model.BlendMode.SUBTRACT -> androidx.compose.ui.graphics.BlendMode.Difference
        com.motionssalt.saltygraphics.engine.model.BlendMode.DIVIDE -> androidx.compose.ui.graphics.BlendMode.Screen
        com.motionssalt.saltygraphics.engine.model.BlendMode.HUE -> androidx.compose.ui.graphics.BlendMode.Hue
        com.motionssalt.saltygraphics.engine.model.BlendMode.SATURATION -> androidx.compose.ui.graphics.BlendMode.Saturation
        com.motionssalt.saltygraphics.engine.model.BlendMode.COLOR -> androidx.compose.ui.graphics.BlendMode.Color
        com.motionssalt.saltygraphics.engine.model.BlendMode.LUMINOSITY -> androidx.compose.ui.graphics.BlendMode.Luminosity
        com.motionssalt.saltygraphics.engine.model.BlendMode.ALPHA_CUTOUT_INWARD -> androidx.compose.ui.graphics.BlendMode.DstOut
        com.motionssalt.saltygraphics.engine.model.BlendMode.ALPHA_CUTOUT_OUTWARD -> androidx.compose.ui.graphics.BlendMode.DstIn
    }
}

@Composable
fun CanvasView(
    document: ProjectDocument,
    selectedLayerIds: Set<String>,
    zoom: Float,
    panOffset: Offset,
    showGrid: Boolean,
    gridSize: Int,
    onZoomPanChange: (newZoom: Float, newPan: Offset) -> Unit,
    onSelectLayer: (String?) -> Unit,
    onUpdateLayerTransform: (String, Transform2D) -> Unit,
    onCommitLayerTransform: ((String, Transform2D) -> Unit)? = null,
    modifier: Modifier = Modifier,
    previewQuality: PreviewQuality = PreviewQuality.FULL,
    isCanvasLocked: Boolean = false,
    onUpdateLayerTransforms: ((Map<String, Transform2D>) -> Unit)? = null,
    onCommitLayerTransforms: ((Map<String, Transform2D>) -> Unit)? = null,
    onUpdateTextData: ((String, TextLayerData) -> Unit)? = null,
    onCommitTextData: ((String, TextLayerData) -> Unit)? = null,
    externalSmartGuides: List<SmartGuideLine> = emptyList(),
    externalSnappedGridX: Float? = null,
    externalSnappedGridY: Float? = null,
    isTextEditing: Boolean = false
) {
    val colors = SaltyTokens.colors
    val sizes = SaltyTokens.sizes
    val context = LocalContext.current
    val hostView = LocalView.current
    val density = LocalDensity.current
    val mediaGeneration by MediaCache.revision.collectAsState()
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    val stackCache = remember { StackLayerCache() }
    // W9: flattened snapshot of the final composite, taken once when eyedropper sampling starts.
    var eyeSnapshot by remember { mutableStateOf<Bitmap?>(null) }
    val eyeActive = SaltyEyedropperHost.request != null
    LaunchedEffect(eyeActive) {
        if (!eyeActive) { eyeSnapshot = null; return@LaunchedEffect }
        val doc = document
        val sc = minOf(1f, EYEDROPPER_MAX_SIDE / maxOf(doc.canvasSize.width, doc.canvasSize.height).toFloat())
        eyeSnapshot = withContext(Dispatchers.Default) {
            runCatching { EyedropperSampler.composite(context, doc, maxOf(1, (doc.canvasSize.width * sc).toInt()), maxOf(1, (doc.canvasSize.height * sc).toInt())) }.getOrNull()
        }
    }

    val fit = if (viewport.width > 0 && viewport.height > 0)
        minOf(viewport.width / document.canvasSize.width.toFloat(), viewport.height / document.canvasSize.height.toFloat()) * .94f else 1f
    val effectiveZoom = fit * zoom

    // Active rotating angle pill readout
    var rotatingAnglePill by remember { mutableStateOf<String?>(null) }
    var rotatingPillPosition by remember { mutableStateOf<Offset?>(null) }
    var activeSmartGuides by remember { mutableStateOf<List<SmartGuideLine>>(emptyList()) }
    var activeSnappedGridX by remember { mutableStateOf<Float?>(null) }
    var activeSnappedGridY by remember { mutableStateOf<Float?>(null) }
    var isGestureZooming by remember { mutableStateOf(false) }
    var gestureCachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var gestureBaseZoom by remember { mutableFloatStateOf(1f) }
    var gestureBasePan by remember { mutableStateOf(Offset.Zero) }

    val displaySmartGuides = if (activeSmartGuides.isNotEmpty()) activeSmartGuides else externalSmartGuides
    val displaySnappedGridX = activeSnappedGridX ?: externalSnappedGridX
    val displaySnappedGridY = activeSnappedGridY ?: externalSnappedGridY

    // Use rememberUpdatedState to avoid gesture coroutine teardown on rapid zoom/pan changes
    val currentZoom by rememberUpdatedState(zoom)
    val currentPan by rememberUpdatedState(panOffset)
    val currentDoc by rememberUpdatedState(document)
    val currentSelectedIds by rememberUpdatedState(selectedLayerIds)
    val currentFit by rememberUpdatedState(fit)
    val canvasLocked by rememberUpdatedState(isCanvasLocked)
    val textEditingActive by rememberUpdatedState(isTextEditing)

    val updateTransform by rememberUpdatedState(onUpdateLayerTransform)
    val commitTransform by rememberUpdatedState(onCommitLayerTransform)
    val updateTransforms by rememberUpdatedState(onUpdateLayerTransforms)
    val commitTransforms by rememberUpdatedState(onCommitLayerTransforms)
    val updateTextData by rememberUpdatedState(onUpdateTextData)
    val commitTextData by rememberUpdatedState(onCommitTextData)
    val selectLayer by rememberUpdatedState(onSelectLayer)
    val changeZoomPan by rememberUpdatedState(onZoomPanChange)
    val selectedLayer = remember(document, selectedLayerIds) { selectionProxy(context, document, selectedLayerIds) }
    val selectedBounds = remember(document, selectedLayer, isTextEditing) { selectedLayer?.let { selectionBounds(context,document,it,isTextEditing) } }

    SaltyCanvasSurface(
        modifier = modifier
            .saltyFillMaxSize()
            .testTag("editor_canvas")
            .semantics { stateDescription = if (selectedLayerIds.isEmpty()) "No layers selected" else "${selectedLayerIds.size} layers selected" }
            .clipToBounds()
            .onSizeChanged { viewport = it }
            .saltyCanvasBackground(colors.background)
            .pointerInput(Unit) {
                val touchSlop = viewConfiguration.touchSlop
                val touchRadius = sizes.touchTargetRadius.toPx() // 44dp minimum target, independent of zoom.
                saltyAwaitEachGesture {
                    val down = saltyAwaitFirstDown(requireUnconsumed = false)
                    val activeDoc = currentDoc
                    val effZoom = currentFit * currentZoom
                    if (!effZoom.isFinite() || effZoom <= 0f) return@saltyAwaitEachGesture
                    val screenCenter = Offset(size.width/2f+currentPan.x,size.height/2f+currentPan.y)
                    // V28/V33 eyedropper: while the colour page asked for it, a touch samples the composite instead of editing.
                    val eyeRequest = SaltyEyedropperHost.request
                    if (eyeRequest != null) {
                        val w = activeDoc.canvasSize.width
                        val h = activeDoc.canvasSize.height
                        // W9: the sampler reads a flattened snapshot of the FINAL composite at project resolution
                        // (capped at 4096 px on the long side), taken once when sampling started (LaunchedEffect below).
                        val scale = minOf(1f, EYEDROPPER_MAX_SIDE / maxOf(w, h).toFloat())
                        val sw = maxOf(1, (w * scale).toInt()); val sh = maxOf(1, (h * scale).toInt())
                        val composite = eyeSnapshot ?: EyedropperSampler.composite(context, activeDoc, sw, sh)
                        fun pixelAt(p: Offset): Pair<Int, Int> {
                            val dx = (p.x - screenCenter.x) / effZoom + w / 2f
                            val dy = (p.y - screenCenter.y) / effZoom + h / 2f
                            return (dx * scale).toInt().coerceIn(0, composite.width - 1) to (dy * scale).toInt().coerceIn(0, composite.height - 1)
                        }
                        fun sampleAt(p: Offset): Long { val (px, py) = pixelAt(p); return EyedropperSampler.pixel(composite, px, py) }
                        fun showLoupe(p: Offset): Long {
                            val (px, py) = pixelAt(p)
                            val n = EYEDROPPER_CROP
                            val crop = IntArray(n * n) { i ->
                                composite.getPixel((px + i % n - n / 2).coerceIn(0, composite.width - 1), (py + i / n - n / 2).coerceIn(0, composite.height - 1))
                            }
                            val c = EyedropperSampler.pixel(composite, px, py)
                            SaltyEyedropperHost.loupe = SaltyEyedropperHost.Loupe(p.x, p.y, c, crop, n)
                            return c
                        }
                        down.consume()
                        var last = showLoupe(down.position)
                        var multi = false
                        var pinchDist = 0f
                        var pinchCtr = Offset.Zero
                        while (true) {
                            val ev = awaitPointerEvent()
                            val pressed = ev.changes.filter { it.pressed }
                            if (pressed.size >= 2) {
                                // Two-finger zoom and pan stay usable while sampling; the loupe hides and nothing is sampled.
                                multi = true
                                SaltyEyedropperHost.loupe = null
                                val a = pressed[0].position; val b = pressed[1].position
                                val distance = (a - b).getDistance(); val centroid = (a + b) / 2f
                                if (!canvasLocked && pinchDist > 0f && distance > 0f) {
                                    val factor = (distance / pinchDist).coerceIn(.8f, 1.25f)
                                    val newZoom = (currentZoom * factor).coerceIn(.1f, 10f)
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val relative = pinchCtr - center - currentPan
                                    changeZoomPan(newZoom, currentPan + (centroid - pinchCtr) - relative * (newZoom / currentZoom - 1f))
                                }
                                pinchDist = distance; pinchCtr = centroid
                                ev.changes.forEach { it.consume() }
                                continue
                            }
                            val ch = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull() ?: break
                            ch.consume()
                            if (ch.changedToUpIgnoreConsumed() || !ch.pressed) break
                            if (!multi) last = showLoupe(ch.position)
                        }
                        SaltyEyedropperHost.loupe = null
                        if (!multi) {
                            // Release-to-sample: the exact pixel under the crosshair becomes the pending colour (live preview);
                            // Apply in the slim bar commits it, Cancel reverts.
                            SaltyEyedropperHost.pending = last
                            eyeRequest.onSample(last, false)
                        }
                        return@saltyAwaitEachGesture
                    }
                    fun documentPoint(p: Offset) = SelectionPoint((p.x-screenCenter.x)/effZoom,(p.y-screenCenter.y)/effZoom)
                    val downPoint = documentPoint(down.position)
                    var target = selectionProxy(context,activeDoc,currentSelectedIds)
                    var bounds = target?.let { selectionBounds(context,activeDoc,it,textEditingActive) }
                    var handle = SelectionHandle.NONE
                    var isTextFrameDrag = false
                    var textStartBoxWidth = 0f
                    var textStartBoxHeight = 0f
                    var latestTextData: TextLayerData? = null
                    var ids = currentSelectedIds
                    val isSelectedTextLayer = target != null && target.type == LayerType.TEXT && target.textData != null
                    if(target != null && bounds != null && !target.isLocked) {
                        val t=target.transform; val box=bounds
                        val local=VectorEditing.toLocal(downPoint.x,downPoint.y,t)
                        if (isSelectedTextLayer && textEditingActive) {
                            // V42: While editing text, only left and right width handles are active (plus body drag).
                            val widthCandidates = listOf(SelectionHandle.EDGE_LEFT, SelectionHandle.EDGE_RIGHT).map { h ->
                                val point = SelectionGeometry.world(SelectionPoint(if (h.x < 0) box.left else box.right, box.center.y), t)
                                h to hypot(point.x - downPoint.x, point.y - downPoint.y) * effZoom
                            }
                            val within = widthCandidates.filter { it.second <= touchRadius }
                            val picked = when {
                                within.isEmpty() -> null
                                within.size == 1 -> within.first().first
                                else -> {
                                    val d0 = within[0].second
                                    val d1 = within[1].second
                                    if (abs(d0 - d1) < 1f) {
                                        if (local.first >= box.center.x) SelectionHandle.EDGE_RIGHT else SelectionHandle.EDGE_LEFT
                                    } else within.minByOrNull { it.second }?.first
                                }
                            }
                            if (picked != null) {
                                handle = picked
                                isTextFrameDrag = true
                                val data = target.textData!!
                                val paint = selectionTextPaint(context, data)
                                val minCharW = data.text.filter { it != '\n' && it != '\r' }
                                    .maxOfOrNull { ch -> paint.measureText(ch.toString()) }
                                    ?.coerceAtLeast(8f) ?: 8f
                                textStartBoxWidth = max(minCharW, box.width)
                                textStartBoxHeight = max(20f, data.boxHeight)
                            } else {
                                handle = if (local.first in box.left..box.right && local.second in box.top..box.bottom) SelectionHandle.BODY else SelectionHandle.NONE
                            }
                        } else {
                            val candidates=SelectionHandle.entries.filter { it != SelectionHandle.NONE && it != SelectionHandle.BODY }.map { h ->
                                val point=if(h==SelectionHandle.ROTATE) {
                                    val edge=SelectionGeometry.world(SelectionPoint(box.center.x,box.top),t)
                                    val stem=SelectionPoint(0f,-sizes.rotateStemLength.toPx()/effZoom).rotated(t.rotationDegrees)
                                    edge+stem
                                } else SelectionGeometry.world(SelectionPoint(
                                    if(h.x<0) box.left else if(h.x>0) box.right else box.center.x,
                                    if(h.y<0) box.top else if(h.y>0) box.bottom else box.center.y),t)
                                h to hypot(point.x-downPoint.x,point.y-downPoint.y)*effZoom
                            }
                            handle = candidates.filter { it.second<=touchRadius }.minByOrNull { it.second }?.first
                                ?: if(local.first in box.left..box.right && local.second in box.top..box.bottom) SelectionHandle.BODY else SelectionHandle.NONE
                        }
                    }
                    var didHitLayer = false
                    if(handle==SelectionHandle.NONE) {
                        // Hit-test from topmost layer (index 0 = top of panel = topmost on canvas)
                        target=activeDoc.activeLayers.firstOrNull { layer ->
                            if(!layer.isVisible || layer.isLocked || layer.type==LayerType.ADJUSTMENT) false
                            else {
                                val local=VectorEditing.toLocal(downPoint.x,downPoint.y,layer.transform)
                                val box=layerSelectionBounds(context,activeDoc,layer)
                                local.first in box.left..box.right && local.second in box.top..box.bottom
                            }
                        }
                        if(target!=null) {
                            didHitLayer = true
                            ids=setOf(target.id); selectLayer(target.id)
                            bounds=selectionBounds(context,activeDoc,target); handle=SelectionHandle.BODY
                        }
                    }
                    val start=target?.transform ?: Transform2D()
                    val targetId=target?.id
                    val originals=ids.mapNotNull { id -> activeDoc.findLayerById(id)?.let { id to it.transform } }.toMap()
                    var transform=start
                    var dragDistance=0f
                    var prevSnappedX=false
                    var prevSnappedY=false
                    var prevSnappedCenterX=false
                    var prevSnappedCenterY=false
                    var last=down.position
                    var multiTouch=false
                    var pinchDistance=0f
                    var pinchCenter=Offset.Zero
                    var finished=false
                    fun values(t: Transform2D): Map<String,Transform2D> {
                        if(targetId!="__selection__") return targetId?.let { mapOf(it to t) } ?: emptyMap()
                        return originals.mapValues { (_,base) ->
                            val relative=SelectionPoint((base.translationX-start.translationX)*t.scaleX,
                                (base.translationY-start.translationY)*t.scaleY).rotated(t.rotationDegrees)
                            base.copy(translationX=t.translationX+relative.x,translationY=t.translationY+relative.y,
                                scaleX=base.scaleX*t.scaleX,scaleY=base.scaleY*t.scaleY,
                                rotationDegrees=(base.rotationDegrees+t.rotationDegrees)%360f)
                        }
                    }
                    fun preview(t: Transform2D) {
                        val batch=values(t)
                        if(batch.values.all { SelectionGeometry.valid(it) }) {
                            if(updateTransforms!=null) updateTransforms!!.invoke(batch)
                            else batch.forEach { (id,value) -> updateTransform(id,value) }
                        }
                    }
                    try {
                        while(true) {
                            val event=awaitPointerEvent()
                            val pressed=event.changes.filter { it.pressed }
                            if(pressed.isEmpty()) {
                                // Android cancellation synthesizes consumed up changes. They are not a release/commit.
                                val cancelled=event.changes.any { it.isConsumed }
                                if(cancelled && transform!=start) preview(start)
                                if(cancelled && isTextFrameDrag && targetId != null) {
                                    val originalText = activeDoc.findLayerById(targetId)?.textData
                                    if(originalText != null) updateTextData?.invoke(targetId, originalText)
                                }
                                // A tap is selection, not a transform/history command.
                                if(!cancelled && !multiTouch && isTextFrameDrag && targetId != null && dragDistance >= touchSlop) {
                                    val finalData = latestTextData ?: currentDoc.findLayerById(targetId)?.textData
                                    if (finalData != null) {
                                        commitTextData?.invoke(targetId, finalData)
                                    }
                                } else if(!cancelled && !multiTouch && transform!=start) {
                                    val batch=values(transform)
                                    if(commitTransforms!=null) commitTransforms!!.invoke(batch)
                                    else batch.forEach { (id,t) -> (commitTransform ?: updateTransform).invoke(id,t) }
                                } else if(!cancelled && !multiTouch && !didHitLayer && (handle==SelectionHandle.NONE || target==null) && dragDistance<touchSlop) selectLayer(null)
                                activeSmartGuides = emptyList()
                                activeSnappedGridX = null
                                activeSnappedGridY = null
                                rotatingAnglePill = null
                                rotatingPillPosition = null
                                if (isGestureZooming) {
                                    isGestureZooming = false
                                    gestureCachedBitmap?.recycle()
                                    gestureCachedBitmap = null
                                }
                                finished=true
                                break
                            }
                            if(pressed.size>=2) {
                                if(!multiTouch && transform!=start) { preview(start);transform=start }
                                if(!multiTouch && !canvasLocked) {
                                    isGestureZooming = true
                                    gestureBaseZoom = currentZoom
                                    gestureBasePan = currentPan
                                    // Capture fast composite for lag-free hardware transformation
                                    try {
                                        val snapW = maxOf(1, (document.canvasSize.width * 0.75f).toInt())
                                        val snapH = maxOf(1, (document.canvasSize.height * 0.75f).toInt())
                                        gestureCachedBitmap = LayerCompositor.compositeDocument(document, snapW, snapH)
                                    } catch (_: Throwable) {
                                        gestureCachedBitmap = null
                                    }
                                }
                                multiTouch=true
                                val a=pressed[0].position; val b=pressed[1].position
                                val distance=(a-b).getDistance();val centroid=(a+b)/2f
                                if(!canvasLocked && pinchDistance>0f && distance>0f) {
                                    val factor=(distance/pinchDistance).coerceIn(.8f,1.25f)
                                    val newZoom=(currentZoom*factor).coerceIn(.1f,10f)
                                    // Keep the artwork under the pinch centroid stationary.
                                    val center=Offset(size.width/2f,size.height/2f)
                                    val relative=pinchCenter-center-currentPan
                                    changeZoomPan(newZoom,currentPan+(centroid-pinchCenter)-relative*(newZoom/currentZoom-1f))
                                }
                                pinchDistance=distance;pinchCenter=centroid
                                event.changes.forEach { it.consume() }
                                continue
                            }
                            if(multiTouch) continue // Never resume a partially cancelled layer drag.
                            val change=pressed.first()
                            val delta=change.position-last
                            dragDistance+=delta.getDistance()
                            if(handle==SelectionHandle.NONE) {
                                if(!canvasLocked && dragDistance>=touchSlop) {changeZoomPan(currentZoom,currentPan+delta);change.consume()}
                            } else if(isTextFrameDrag && targetId != null && bounds != null && dragDistance>=touchSlop) {
                                val currentPoint = documentPoint(change.position)
                                val t = start
                                val localCurrent = VectorEditing.toLocal(currentPoint.x, currentPoint.y, t)
                                val localDown = VectorEditing.toLocal(downPoint.x, downPoint.y, t)
                                val dx = localCurrent.first - localDown.first
                                val layerText = (activeDoc.findLayerById(targetId) ?: currentDoc.findLayerById(targetId))?.textData
                                if (layerText != null) {
                                    val paint = selectionTextPaint(context, layerText)
                                    val minCharW = layerText.text.filter { it != '\n' && it != '\r' }
                                        .maxOfOrNull { ch -> paint.measureText(ch.toString()) }
                                        ?.coerceAtLeast(8f) ?: 8f
                                    val newBoxW = when (handle) {
                                        SelectionHandle.EDGE_RIGHT -> max(minCharW, textStartBoxWidth + (dx * 2f))
                                        SelectionHandle.EDGE_LEFT -> max(minCharW, textStartBoxWidth - (dx * 2f))
                                        else -> textStartBoxWidth
                                    }
                                    val updatedText = layerText.copy(boxWidth = newBoxW, boxHeight = textStartBoxHeight, boxMode = TextBoxMode.PARAGRAPH)
                                    latestTextData = updatedText
                                    updateTextData?.invoke(targetId, updatedText)
                                }
                                change.consume()
                            } else if(bounds!=null && dragDistance>=touchSlop) {
                                var rawTransform = SelectionGeometry.drag(start,bounds,handle,downPoint,documentPoint(change.position))
                                
                                val prevGuides = activeSmartGuides.map { it.orientation to it.position }.toSet()
                                val prevGridX = activeSnappedGridX
                                val prevGridY = activeSnappedGridY
                                var newRotSnap = false
                                var centerLockedX = false
                                var centerLockedY = false
                                // T21 + V38: Smart Guides & Canvas-Center-Priority Snapping
                                if (activeDoc.editorSettings.snapEnabled) {
                                    if (handle == SelectionHandle.BODY) {
                                        val otherLayersList = activeDoc.activeLayers
                                            .filter { it.id != targetId && it.isVisible && it.type != LayerType.ADJUSTMENT }
                                            .map { (selectionBounds(context, activeDoc, it) ?: SelectionBounds(-100f, -100f, 100f, 100f)) to it.transform }
                                        val snapRes = SmartSnapEngine.snapTranslation(
                                            targetBounds = bounds,
                                            targetTransform = rawTransform,
                                            otherLayers = otherLayersList,
                                            canvasWidth = activeDoc.canvasSize.width.toFloat(),
                                            canvasHeight = activeDoc.canvasSize.height.toFloat(),
                                            effectiveZoom = effZoom,
                                            tolerancePx = activeDoc.editorSettings.snapTolerancePx,
                                            previouslySnappedX = prevSnappedX,
                                            previouslySnappedY = prevSnappedY,
                                            previouslySnappedCenterX = prevSnappedCenterX,
                                            previouslySnappedCenterY = prevSnappedCenterY
                                        )
                                        rawTransform = snapRes.snappedTransform
                                        activeSmartGuides = snapRes.activeGuides
                                        prevSnappedX = snapRes.didSnapX
                                        prevSnappedY = snapRes.didSnapY
                                        prevSnappedCenterX = snapRes.didSnapCenterX
                                        prevSnappedCenterY = snapRes.didSnapCenterY
                                        centerLockedX = snapRes.didSnapCenterX
                                        centerLockedY = snapRes.didSnapCenterY
                                    } else if (handle == SelectionHandle.ROTATE) {
                                        val otherAngles = activeDoc.activeLayers.filter { it.id != targetId }.map { it.transform.rotationDegrees }
                                        val (snappedDeg, didSnap) = SmartSnapEngine.snapRotation(rawTransform.rotationDegrees, otherAngles)
                                        if (didSnap) {
                                            rawTransform = rawTransform.copy(rotationDegrees = snappedDeg)
                                            newRotSnap = true
                                        }
                                        prevSnappedX = false; prevSnappedY = false
                                        prevSnappedCenterX = false; prevSnappedCenterY = false
                                        activeSmartGuides = emptyList()
                                    } else {
                                        val scaleSnap = SmartSnapEngine.snapScaleHandleToCanvasCenter(
                                            targetBounds = bounds,
                                            startTransform = start,
                                            rawTransform = rawTransform,
                                            handle = handle,
                                            canvasWidth = activeDoc.canvasSize.width.toFloat(),
                                            canvasHeight = activeDoc.canvasSize.height.toFloat(),
                                            effectiveZoom = effZoom,
                                            tolerancePx = activeDoc.editorSettings.snapTolerancePx,
                                            previouslySnappedCenterX = prevSnappedCenterX,
                                            previouslySnappedCenterY = prevSnappedCenterY
                                        )
                                        rawTransform = scaleSnap.snappedTransform
                                        activeSmartGuides = scaleSnap.activeGuides
                                        prevSnappedCenterX = scaleSnap.didSnapCenterX
                                        prevSnappedCenterY = scaleSnap.didSnapCenterY
                                        prevSnappedX = false; prevSnappedY = false
                                    }
                                } else {
                                    prevSnappedX = false; prevSnappedY = false
                                    prevSnappedCenterX = false; prevSnappedCenterY = false
                                    activeSmartGuides = emptyList()
                                }

                                // V15 + V38: Optional grid-line snapping without overriding canvas center lock
                                if (activeDoc.editorSettings.snapToGrid && activeDoc.editorSettings.showGrid && handle == SelectionHandle.BODY) {
                                    val gridSnap = SmartSnapEngine.snapToGridLines(
                                        targetBounds = bounds,
                                        targetTransform = rawTransform,
                                        canvasWidth = activeDoc.canvasSize.width.toFloat(),
                                        canvasHeight = activeDoc.canvasSize.height.toFloat(),
                                        gridSize = activeDoc.editorSettings.gridSize,
                                        isSquareGrid = activeDoc.editorSettings.isSquareGrid,
                                        effectiveZoom = effZoom,
                                        tolerancePx = activeDoc.editorSettings.snapTolerancePx,
                                        previouslySnappedX = prevGridX != null,
                                        previouslySnappedY = prevGridY != null
                                    )
                                    val resolvedX = if (centerLockedX) rawTransform.translationX else gridSnap.snappedTransform.translationX
                                    val resolvedY = if (centerLockedY) rawTransform.translationY else gridSnap.snappedTransform.translationY
                                    rawTransform = rawTransform.copy(translationX = resolvedX, translationY = resolvedY)
                                    activeSnappedGridX = if (centerLockedX) null else gridSnap.snappedGridX
                                    activeSnappedGridY = if (centerLockedY) null else gridSnap.snappedGridY
                                } else if (!activeDoc.editorSettings.snapToGrid) {
                                    activeSnappedGridX = null
                                    activeSnappedGridY = null
                                }

                                val nextGuides = activeSmartGuides.map { it.orientation to it.position }.toSet()
                                val guideLocked = nextGuides.any { it !in prevGuides }
                                val gridSnappedNew = (activeSnappedGridX != null && activeSnappedGridX != prevGridX) ||
                                    (activeSnappedGridY != null && activeSnappedGridY != prevGridY)
                                if (guideLocked) {
                                    SaltyHaptics.onGuideLocked(hostView)
                                } else if (gridSnappedNew || newRotSnap) {
                                    SaltyHaptics.onSnapEngaged(hostView)
                                }
                                transform = rawTransform
                                preview(transform);change.consume()
                                if(handle==SelectionHandle.ROTATE) {
                                    rotatingAnglePill="${transform.rotationDegrees.roundToInt()}°"
                                    rotatingPillPosition=change.position-Offset(0f,sizes.anglePillOffset.toPx())
                                }
                            }
                            last=change.position
                        }
                    } finally {
                        if(!finished && transform!=start) preview(start)
                        rotatingAnglePill=null;rotatingPillPosition=null;activeSmartGuides=emptyList()
                    }
                }
            }
    ) {
        SaltyDrawCanvas(modifier = Modifier.saltyFillMaxSize()) {
            @Suppress("UNUSED_VARIABLE") val cacheGeneration=mediaGeneration
            val center = Offset(size.width / 2f + panOffset.x, size.height / 2f + panOffset.y)
            val canvasW = document.canvasSize.width.toFloat()
            val canvasH = document.canvasSize.height.toFloat()

            // Scaled canvas boundary
            val scaledW = canvasW * effectiveZoom
            val scaledH = canvasH * effectiveZoom
            val topLeft = Offset(center.x - (scaledW / 2f), center.y - (scaledH / 2f))

            // Checkerboard background
            clipRect(topLeft.x, topLeft.y, topLeft.x + scaledW, topLeft.y + scaledH) {
                val cell = sizes.checkerCell.toPx()
                val cols = (scaledW / cell).toInt().coerceAtMost(2000) + 1
                val rows = (scaledH / cell).toInt().coerceAtMost(2000) + 1
                for (row in 0..rows) for (col in 0..cols) {
                    drawRect(
                        if ((row + col) % 2 == 0) colors.checkerLight else colors.checkerDark,
                        Offset(topLeft.x + col * cell, topLeft.y + row * cell),
                        Size(cell, cell)
                    )
                }
                drawRect(safeColor(document.editorSettings.backgroundColor), topLeft, Size(scaledW, scaledH))
            }

            // Gridlines (T26: Square toggle and canvas-matched aspect ratio; V15: Snapping transient feedback)
            if (showGrid && gridSize > 0) {
                val gridColor = safeColor(document.editorSettings.gridColor)
                val snapHighlightColor = colors.snapGuideGridHighlight
                if (document.editorSettings.isSquareGrid) {
                    // Square grid mode: equal-sized cells
                    val cellPx = gridSize * effectiveZoom
                    if (cellPx > 4f) {
                        var x = topLeft.x
                        while (x <= topLeft.x + scaledW + 0.1f) {
                            val docX = (x - center.x) / effectiveZoom
                            val isSnapped = displaySnappedGridX != null && abs(docX - displaySnappedGridX!!) < (4f / effectiveZoom)
                            drawLine(
                                color = if (isSnapped) snapHighlightColor else gridColor,
                                start = Offset(x, topLeft.y),
                                end = Offset(x, topLeft.y + scaledH),
                                strokeWidth = if (isSnapped) 2.5f else 1f
                            )
                            x += cellPx
                        }
                        var y = topLeft.y
                        while (y <= topLeft.y + scaledH + 0.1f) {
                            val docY = (y - center.y) / effectiveZoom
                            val isSnapped = displaySnappedGridY != null && abs(docY - displaySnappedGridY!!) < (4f / effectiveZoom)
                            drawLine(
                                color = if (isSnapped) snapHighlightColor else gridColor,
                                start = Offset(topLeft.x, y),
                                end = Offset(topLeft.x + scaledW, y),
                                strokeWidth = if (isSnapped) 2.5f else 1f
                            )
                            y += cellPx
                        }
                    }
                } else {
                    // Default mode: match grid's aspect ratio to the canvas so lines wrap corner to corner
                    val cols = maxOf(1, (canvasW / gridSize).roundToInt())
                    val rows = maxOf(1, (canvasH / gridSize).roundToInt())
                    val colSpacing = scaledW / cols
                    val rowSpacing = scaledH / rows
                    if (colSpacing > 2f && rowSpacing > 2f) {
                        for (c in 0..cols) {
                            val x = topLeft.x + c * colSpacing
                            val docX = (x - center.x) / effectiveZoom
                            val isSnapped = displaySnappedGridX != null && abs(docX - displaySnappedGridX!!) < (4f / effectiveZoom)
                            drawLine(
                                color = if (isSnapped) snapHighlightColor else gridColor,
                                start = Offset(x, topLeft.y),
                                end = Offset(x, topLeft.y + scaledH),
                                strokeWidth = if (isSnapped) 2.5f else 1f
                            )
                        }
                        for (r in 0..rows) {
                            val y = topLeft.y + r * rowSpacing
                            val docY = (y - center.y) / effectiveZoom
                            val isSnapped = displaySnappedGridY != null && abs(docY - displaySnappedGridY!!) < (4f / effectiveZoom)
                            drawLine(
                                color = if (isSnapped) snapHighlightColor else gridColor,
                                start = Offset(topLeft.x, y),
                                end = Offset(topLeft.x + scaledW, y),
                                strokeWidth = if (isSnapped) 2.5f else 1f
                            )
                        }
                    }
                }
            }

            // W3: layers with any effect instance are drawn through the export renderer so the canvas shows the stack.
            fun drawStackLayer(nativeCanvas: NativeCanvas, layer: Layer, originX: Float, originY: Float, pxPerDoc: Float) {
                @Suppress("UNUSED_VARIABLE") val mediaGen = mediaGeneration // media arriving later redraws and re-renders
                val docW = document.canvasSize.width; val docH = document.canvasSize.height
                val s = StackLayerCache.previewScale(pxPerDoc, docW, docH)
                val bmp = stackCache.get(layer, document, s) { asset -> MediaCache.getOrRequest(context, document.id, asset) }
                val k = pxPerDoc * docW / bmp.width.coerceAtLeast(1)
                nativeCanvas.save()
                nativeCanvas.translate(originX - docW / 2f * pxPerDoc, originY - docH / 2f * pxPerDoc)
                nativeCanvas.scale(k, k)
                nativeCanvas.drawBitmap(bmp, 0f, 0f, NativePaint(NativePaint.ANTI_ALIAS_FLAG or NativePaint.FILTER_BITMAP_FLAG))
                nativeCanvas.restore()
            }

            fun drawLayerElements(nativeCanvas: NativeCanvas, layer: Layer) {
                when (layer.type) {
                    LayerType.SHAPE -> {
                        val shape = layer.shapeData ?: ShapeData()
                        val halfW = shape.width / 2f
                        val halfH = shape.height / 2f
                        val rect = RectF(-halfW, -halfH, halfW, halfH)
                        val shapePath = when (shape.type) {
                            ShapeType.RECTANGLE -> NativePath().apply { addRect(rect, NativePath.Direction.CW) }
                            ShapeType.ROUNDED_RECTANGLE -> NativePath().apply { addRoundRect(rect, shape.cornerRadius, shape.cornerRadius, NativePath.Direction.CW) }
                            ShapeType.CIRCLE -> NativePath().apply { addOval(rect, NativePath.Direction.CW) }
                            else -> nativeVectorPath(shape.toVectorPath())
                        }
                        val fill = layer.effectiveFill
                        val stroke = layer.effectiveStroke
                        val shadow = layer.effectiveShadow

                        // 1. Drop Shadow (full visible silhouette: fill plus stroke)
                        if (shadow.isEnabled) {
                            val shadowPaint = NativePaint()
                            if (FillRenderer.configureShadowPaint(shadowPaint, shadow)) {
                                FillRenderer.drawPathShadowWithStroke(nativeCanvas, shapePath, stroke, shadow, shadowPaint)
                            }
                        }

                        // 2. Fill (solid, gradient, media)
                        val shapeMediaAsset = fill.mediaAssetPath
                        if (fill.type == FillType.MEDIA && shapeMediaAsset != null) {
                            val bmp = MediaCache.getOrRequest(context, document.id, shapeMediaAsset)
                            if (bmp != null) {
                                nativeCanvas.save()
                                nativeCanvas.clipPath(shapePath)
                                FillRenderer.drawMediaFill(nativeCanvas, bmp, fill, rect, shapePath)
                                nativeCanvas.restore()
                            }
                        } else {
                            val fillPaint = NativePaint()
                            if (FillRenderer.configureFillPaint(fillPaint, fill, rect)) {
                                nativeCanvas.drawPath(shapePath, fillPaint)
                            } else if (shape.hasFill && fill.type == FillType.SOLID && fill.solidOpacity > 0f) {
                                fillPaint.color = shape.fillColor.toInt()
                                fillPaint.style = NativePaint.Style.FILL
                                nativeCanvas.drawPath(shapePath, fillPaint)
                            }
                        }

                        // 3. Stroke
                        val strokePaint = NativePaint()
                        if (FillRenderer.configureStrokePaint(strokePaint, stroke)) {
                            FillRenderer.drawPathWithStroke(nativeCanvas, shapePath, stroke, strokePaint)
                        } else if (shape.hasStroke && shape.strokeWidth > 0) {
                            val legacyStroke = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                                color = shape.strokeColor.toInt()
                                strokeWidth = shape.strokeWidth
                                style = NativePaint.Style.STROKE
                            }
                            nativeCanvas.drawPath(shapePath, legacyStroke)
                        }
                    }
                    LayerType.TEXT -> {
                        val textData = layer.textData ?: TextLayerData()
                        val fill = layer.effectiveFill
                        val stroke = layer.effectiveStroke
                        val shadow = layer.effectiveShadow
                        val paint = selectionTextPaint(context, textData).apply {
                            color = fill.effectiveSolidArgb.toInt()
                        }
                        val bounds = RectF(-textData.boxWidth / 2f, -textData.boxHeight / 2f, textData.boxWidth / 2f, textData.boxHeight / 2f)
                        FillRenderer.configureFillPaint(paint, fill, bounds) { asset -> MediaCache.getOrRequest(context, document.id, asset) }
                        val pathLayer = if (textData.followPathLayerId != null) document.findLayerById(textData.followPathLayerId!!) else null
                        val vectorPath = pathLayer?.vectorPathData ?: pathLayer?.shapeData?.toVectorPath()
                        val nativePath = if (vectorPath != null && vectorPath.points.size >= 2) {
                            val path = nativeVectorPath(vectorPath)
                            val targetMatrix = android.graphics.Matrix().apply {
                                setTranslate(pathLayer!!.transform.translationX, pathLayer.transform.translationY)
                                preRotate(pathLayer.transform.rotationDegrees)
                                preScale(pathLayer.transform.scaleX, pathLayer.transform.scaleY)
                            }
                            val textMatrix = android.graphics.Matrix().apply {
                                setTranslate(layer.transform.translationX, layer.transform.translationY)
                                preRotate(layer.transform.rotationDegrees)
                                preScale(layer.transform.scaleX, layer.transform.scaleY)
                            }
                            val inverse = android.graphics.Matrix()
                            if (textMatrix.invert(inverse)) {
                                inverse.preConcat(targetMatrix)
                                path.transform(inverse)
                            }
                            path
                        } else null

                        var strokePaint: NativePaint? = null
                        if (stroke.isEnabled && stroke.width > 0f) {
                            strokePaint = NativePaint(paint)
                            FillRenderer.configureStrokePaint(strokePaint, stroke)
                        } else if (textData.hasOutline) {
                            strokePaint = NativePaint(paint).apply {
                                style = NativePaint.Style.STROKE
                                strokeWidth = textData.outlineWidth
                                color = textData.outlineColor.toInt()
                            }
                        }

                        var shadowPaint: NativePaint? = null
                        if (shadow.isEnabled) {
                            shadowPaint = NativePaint(paint)
                            FillRenderer.configureShadowPaint(shadowPaint, shadow)
                        }

                        TextLayoutEngine.drawTextLayout(
                            canvas = nativeCanvas,
                            textData = textData,
                            textPaint = paint,
                            strokePaint = strokePaint,
                            shadowPaint = shadowPaint,
                            path = nativePath
                        )
                    }
                    LayerType.MEDIA -> {
                        val fill = layer.effectiveFill
                        val stroke = layer.effectiveStroke
                        val shadow = layer.effectiveShadow
                        val mediaAsset = if (fill.type == FillType.MEDIA) fill.mediaAssetPath ?: layer.mediaAssetPath else null
                        val bmp = if (mediaAsset != null) {
                            MediaCache.getOrRequest(context, document.id, mediaAsset)
                        } else null
                        val mw = layer.mediaWidth ?: 300f
                        val mh = layer.mediaHeight ?: 300f
                        val halfW = mw / 2f
                        val halfH = mh / 2f
                        val dst = RectF(-halfW, -halfH, halfW, halfH)
                        if (shadow.isEnabled) {
                            val shadowPaint = NativePaint()
                            if (FillRenderer.configureShadowPaint(shadowPaint, shadow)) {
                                nativeCanvas.save()
                                nativeCanvas.translate(shadow.offsetX, shadow.offsetY)
                                nativeCanvas.drawRect(dst, shadowPaint)
                                nativeCanvas.restore()
                            }
                        }
                        if (bmp != null) {
                            FillRenderer.drawMediaFill(nativeCanvas, bmp, fill, dst)
                        } else {
                            val fillPaint = NativePaint()
                            if (FillRenderer.configureFillPaint(fillPaint, fill, dst)) nativeCanvas.drawRect(dst, fillPaint)
                            else if (layer.fillData == null && layer.mediaAssetPath == null) {
                                nativeCanvas.drawRect(dst, NativePaint().apply { color = 0xFF888888.toInt() })
                            }
                        }
                        val strokePaint = NativePaint()
                        if (FillRenderer.configureStrokePaint(strokePaint, stroke)) {
                            val mediaPath = NativePath().apply { addRect(dst, NativePath.Direction.CW) }
                            FillRenderer.drawPathWithStroke(nativeCanvas, mediaPath, stroke, strokePaint)
                        }
                    }
                    LayerType.VECTOR -> {
                        val fill = layer.effectiveFill
                        val stroke = layer.effectiveStroke
                        val shadow = layer.effectiveShadow
                        layer.editablePaths.forEach { data ->
                            val path = nativeVectorPath(data)
                            val bounds = RectF()
                            path.computeBounds(bounds, true)
                            if (shadow.isEnabled) {
                                val shadowPaint = NativePaint()
                                if (FillRenderer.configureShadowPaint(shadowPaint, shadow)) {
                                    FillRenderer.drawPathShadowWithStroke(nativeCanvas, path, stroke, shadow, shadowPaint)
                                }
                            }
                            val fillPaint = NativePaint()
                            if (FillRenderer.configureFillPaint(fillPaint, fill, bounds) { asset -> MediaCache.getOrRequest(context, document.id, asset) }) {
                                nativeCanvas.drawPath(path, fillPaint)
                            } else if (data.hasFill && fill.type == FillType.SOLID && fill.solidOpacity > 0f) {
                                fillPaint.color = data.fillColor.toInt()
                                fillPaint.style = NativePaint.Style.FILL
                                nativeCanvas.drawPath(path, fillPaint)
                            }
                            val strokePaint = NativePaint()
                            if (FillRenderer.configureStrokePaint(strokePaint, stroke)) {
                                FillRenderer.drawPathWithStroke(nativeCanvas, path, stroke, strokePaint)
                            } else if (data.hasStroke && data.strokeWidth > 0f) {
                                drawNativeVector(nativeCanvas, data, 1f)
                            }
                        }
                    }
                    LayerType.GROUP -> {
                        for (child in layer.children.asReversed()) {
                            if (!child.isVisible) continue
                            val childPaint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                                alpha = (child.opacity * 255).roundToInt().coerceIn(0, 255)
                                LayerCompositor.applyLayerBlendMode(this, child.blendMode)
                            }
                            nativeCanvas.saveLayer(null, childPaint)
                            nativeCanvas.save()
                            nativeCanvas.translate(child.transform.translationX, child.transform.translationY)
                            nativeCanvas.rotate(child.transform.rotationDegrees)
                            nativeCanvas.scale(child.transform.scaleX, child.transform.scaleY)
                            drawLayerElements(nativeCanvas, child)
                            nativeCanvas.restore()
                            nativeCanvas.restore()
                        }
                    }
                    LayerType.ADJUSTMENT -> Unit
                    LayerType.QUARANTINED -> {
                        val qPaint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                            color = 0x40FF0000.toInt()
                        }
                        nativeCanvas.drawRoundRect(RectF(-120f, -60f, 120f, 60f), 8f, 8f, qPaint)
                    }
                }
            }

            fun drawActiveLayers(nativeCanvas: NativeCanvas, alphaMult: Float = 1.0f) {
                for (layer in document.activeLayers.asReversed()) {
                    if (!layer.isVisible) continue
                    if (layer.type == LayerType.ADJUSTMENT) continue // Adjustment layers draw no direct shape

                    val layerCenterX = center.x + (layer.transform.translationX * effectiveZoom)
                    val layerCenterY = center.y + (layer.transform.translationY * effectiveZoom)

                    val layerPaint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                        alpha = (layer.opacity * 255 * alphaMult).roundToInt().coerceIn(0, 255)
                        if (layer.blendMode == com.motionssalt.saltygraphics.engine.model.BlendMode.ALPHA_CUTOUT_INWARD || layer.maskMode == MaskMode.IN_MASK) {
                            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
                        } else if (layer.blendMode == com.motionssalt.saltygraphics.engine.model.BlendMode.ALPHA_CUTOUT_OUTWARD || layer.maskMode == MaskMode.OUT_MASK) {
                            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                        } else {
                            LayerCompositor.applyLayerBlendMode(this, layer.blendMode)
                        }
                    }

                    // saveLayer isolates the layer and applies blend mode and opacity upon restore
                    nativeCanvas.saveLayer(null, layerPaint)

                    if (StackLayerCache.needsStack(layer)) {
                        drawStackLayer(nativeCanvas, layer, center.x, center.y, effectiveZoom)
                    } else {
                    nativeCanvas.save()
                    nativeCanvas.translate(layerCenterX, layerCenterY)
                    nativeCanvas.rotate(layer.transform.rotationDegrees)
                    nativeCanvas.scale(layer.transform.scaleX * effectiveZoom, layer.transform.scaleY * effectiveZoom)

                    drawLayerElements(nativeCanvas, layer)

                    nativeCanvas.restore() // Restores layer transform
                    }

                    // Apply non-destructive mask if configured
                    if (layer.effectiveMaskType != MaskType.NONE) {
                        val maskSourceId = layer.effectiveMaskSourceLayerId
                        val maskLayer = if (maskSourceId != null) document.findLayerById(maskSourceId) else null
                        if (maskLayer != null) {
                            val maskPaint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                                xfermode = PorterDuffXfermode(
                                    if (layer.effectiveMaskInverted) PorterDuff.Mode.DST_OUT else PorterDuff.Mode.DST_IN
                                )
                                if (layer.effectiveMaskType == MaskType.LUMINANCE) {
                                    colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                                        0f, 0f, 0f, 0f, 0f,
                                        0f, 0f, 0f, 0f, 0f,
                                        0f, 0f, 0f, 0f, 0f,
                                        0.299f, 0.587f, 0.114f, 0f, 0f
                                    )))
                                }
                            }
                            val maskCenterX = center.x + (maskLayer.transform.translationX * effectiveZoom)
                            val maskCenterY = center.y + (maskLayer.transform.translationY * effectiveZoom)
                            nativeCanvas.save()
                            nativeCanvas.translate(maskCenterX, maskCenterY)
                            nativeCanvas.rotate(maskLayer.transform.rotationDegrees)
                            nativeCanvas.scale(maskLayer.transform.scaleX * effectiveZoom, maskLayer.transform.scaleY * effectiveZoom)
                            drawLayerMask(nativeCanvas, maskLayer, maskPaint, context)
                            nativeCanvas.restore()
                        }
                    }

                    nativeCanvas.restore() // Restores saveLayer, blending into canvas backdrop
                }
            }

            drawIntoCanvas { composeCanvas ->
                val nativeCanvas = composeCanvas.nativeCanvas

                // V12: Outside canvas: objects outside the canvas stay visible but very faint (30% opacity)
                nativeCanvas.save()
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    nativeCanvas.clipOutRect(topLeft.x, topLeft.y, topLeft.x + scaledW, topLeft.y + scaledH)
                } else {
                    nativeCanvas.clipRect(topLeft.x, topLeft.y, topLeft.x + scaledW, topLeft.y + scaledH, android.graphics.Region.Op.DIFFERENCE)
                }
                drawActiveLayers(nativeCanvas, alphaMult = 0.30f)
                nativeCanvas.restore()

                // V6 & V12: Inside canvas: objects rendered at selected preview quality proxy resolution
                nativeCanvas.save()
                nativeCanvas.clipRect(topLeft.x, topLeft.y, topLeft.x + scaledW, topLeft.y + scaledH)

                val qScale = previewQuality.scaleFactor
                if (qScale >= 0.999f) {
                    // Full resolution: direct render at native resolution
                    drawActiveLayers(nativeCanvas, alphaMult = 1.0f)
                } else {
                    // Fractional proxy render (2/3, 1/2, 1/4):
                    // Render layers into an off-screen proxy bitmap sized according to scaleFactor,
                    // then draw proxy bitmap scaled back up to canvas bounds with nearest/low filtering
                    // so pixel detail visibly drops at lower proxy resolutions.
                    val (proxyW, proxyH) = previewQuality.proxySize(canvasW.roundToInt(), canvasH.roundToInt())
                    var proxyBmp: Bitmap? = null
                    try {
                        proxyBmp = Bitmap.createBitmap(proxyW, proxyH, Bitmap.Config.ARGB_8888)
                        val proxyCanvas = android.graphics.Canvas(proxyBmp)

                        // Center of proxy bitmap
                        val proxyCenterX = proxyW / 2f
                        val proxyCenterY = proxyH / 2f

                        for (layer in document.activeLayers.asReversed()) {
                            if (!layer.isVisible) continue
                            if (layer.type == LayerType.ADJUSTMENT) continue

                            val layerCenterX = proxyCenterX + (layer.transform.translationX * qScale)
                            val layerCenterY = proxyCenterY + (layer.transform.translationY * qScale)

                            val layerPaint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                                alpha = (layer.opacity * 255).roundToInt().coerceIn(0, 255)
                                if (layer.maskMode == MaskMode.IN_MASK) {
                                    xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
                                } else if (layer.maskMode == MaskMode.OUT_MASK) {
                                    xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                                } else {
                                    LayerCompositor.applyLayerBlendMode(this, layer.blendMode)
                                }
                            }

                            proxyCanvas.saveLayer(null, layerPaint)
                            if (StackLayerCache.needsStack(layer)) {
                                drawStackLayer(proxyCanvas, layer, proxyCenterX, proxyCenterY, qScale)
                            } else {
                            proxyCanvas.save()
                            proxyCanvas.translate(layerCenterX, layerCenterY)
                            proxyCanvas.rotate(layer.transform.rotationDegrees)
                            proxyCanvas.scale(layer.transform.scaleX * qScale, layer.transform.scaleY * qScale)

                            drawLayerElements(proxyCanvas, layer)

                            proxyCanvas.restore()
                            }

                            if (layer.effectiveMaskType != MaskType.NONE) {
                                val maskSourceId = layer.effectiveMaskSourceLayerId
                                val maskLayer = if (maskSourceId != null) document.findLayerById(maskSourceId) else null
                                if (maskLayer != null) {
                                    val maskPaint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
                                        xfermode = PorterDuffXfermode(
                                            if (layer.effectiveMaskInverted) PorterDuff.Mode.DST_OUT else PorterDuff.Mode.DST_IN
                                        )
                                        if (layer.effectiveMaskType == MaskType.LUMINANCE) {
                                            colorFilter = ColorMatrixColorFilter(ColorMatrix(floatArrayOf(
                                                0f, 0f, 0f, 0f, 0f,
                                                0f, 0f, 0f, 0f, 0f,
                                                0f, 0f, 0f, 0f, 0f,
                                                0.299f, 0.587f, 0.114f, 0f, 0f
                                            )))
                                        }
                                    }
                                    val maskCenterX = proxyCenterX + (maskLayer.transform.translationX * qScale)
                                    val maskCenterY = proxyCenterY + (maskLayer.transform.translationY * qScale)
                                    proxyCanvas.save()
                                    proxyCanvas.translate(maskCenterX, maskCenterY)
                                    proxyCanvas.rotate(maskLayer.transform.rotationDegrees)
                                    proxyCanvas.scale(maskLayer.transform.scaleX * qScale, maskLayer.transform.scaleY * qScale)
                                    drawLayerMask(proxyCanvas, maskLayer, maskPaint, context)
                                    proxyCanvas.restore()
                                }
                            }

                            proxyCanvas.restore()
                        }

                        // Draw proxy bitmap onto main canvas over [topLeft, topLeft + (scaledW, scaledH)]
                        val destRect = RectF(topLeft.x, topLeft.y, topLeft.x + scaledW, topLeft.y + scaledH)
                        PreviewProxy.blit(nativeCanvas, proxyBmp, destRect)
                    } catch (oom: OutOfMemoryError) {
                        // Fallback gracefully to direct active layers if proxy allocation fails
                        drawActiveLayers(nativeCanvas, alphaMult = 1.0f)
                    } finally {
                        proxyBmp?.recycle()
                    }
                }
                nativeCanvas.restore()
            }

            // Canvas Border (distinct boundary between full opacity inside and faint outside)
            drawRect(
                color = colors.outline,
                topLeft = topLeft,
                size = Size(scaledW, scaledH),
                style = Stroke(width = 1.5f)
            )

        }

        if (selectedLayer != null && selectedBounds != null) {
            val shape = selectedLayer.shapeData
            ScaffoldCanvasOverlay(
                id = "selection_box",
                context = OverlayRenderContext(
                    document = document,
                    layer = selectedLayer,
                    canvasSize = document.canvasSize,
                    zoom = zoom,
                    pan = panOffset,
                    selectionEditing = SelectionOverlayBindings(
                        bounds = selectedBounds,
                        isTextEditing = isTextEditing,
                        isShapeCornerHandleEnabled = selectedLayer.type == LayerType.SHAPE && shape?.type == ShapeType.ROUNDED_RECTANGLE,
                        shapeCornerRadius = shape?.cornerRadius ?: 0f,
                        isShapeStarHandleEnabled = selectedLayer.type == LayerType.SHAPE && shape?.type == ShapeType.STAR,
                        starInnerRadiusRatio = shape?.starInnerRadiusRatio ?: 0.4f,
                        smartGuides = displaySmartGuides,
                        rotatingAngleLabel = rotatingAnglePill,
                        rotatingPillScreenPosition = rotatingPillPosition,
                        handleGesturesInternally = false,
                        onPreviewTransform = { t -> onUpdateLayerTransform(selectedLayer.id, t) },
                        onCommitTransform = { _, t ->
                            (onCommitLayerTransform ?: onUpdateLayerTransform)(selectedLayer.id, t)
                        },
                        onCancelTransform = {}
                    )
                )
            )
        }
        // W9: universal magnifier overlay (reads SaltyEyedropperHost; draws nothing unless a finger is sampling).
        SaltyEyedropperLoupe()
    }
}

/** W9: longest side of the eyedropper snapshot (project resolution up to this cap) and the loupe crop size in pixels. */
private const val EYEDROPPER_MAX_SIDE = 4096f
private const val EYEDROPPER_CROP = 11

private fun drawLayerMask(
    canvas: android.graphics.Canvas,
    layer: Layer,
    maskPaint: NativePaint,
    context: Context
) {
    val mw = layer.localWidth
    val mh = layer.localHeight
    val halfW = mw / 2f
    val halfH = mh / 2f
    val rect = RectF(-halfW, -halfH, halfW, halfH)

    when (layer.type) {
        LayerType.SHAPE -> {
            val shape = layer.shapeData ?: ShapeData()
            when (shape.type) {
                ShapeType.RECTANGLE -> canvas.drawRect(rect, maskPaint)
                ShapeType.ROUNDED_RECTANGLE -> canvas.drawRoundRect(rect, shape.cornerRadius, shape.cornerRadius, maskPaint)
                ShapeType.CIRCLE -> canvas.drawOval(rect, maskPaint)
                else -> {
                    val path = nativeVectorPath(shape.toVectorPath())
                    canvas.drawPath(path, maskPaint)
                }
            }
        }
        LayerType.TEXT -> {
            val textData = layer.textData ?: TextLayerData()
            val textPaint = selectionTextPaint(context, textData).apply {
                color = 0xFFFFFFFF.toInt()
                xfermode = maskPaint.xfermode
                colorFilter = maskPaint.colorFilter
            }
            TextLayoutEngine.drawTextLayout(canvas, textData, textPaint)
        }
        LayerType.MEDIA -> {
            val mediaAsset = layer.mediaAssetPath
            val bmp = if (mediaAsset != null) MediaCache.getOrRequest(context, "", mediaAsset) else null
            if (bmp != null) {
                canvas.drawBitmap(bmp, null, rect, maskPaint)
            } else {
                canvas.drawRect(rect, maskPaint)
            }
        }
        LayerType.VECTOR -> {
            layer.editablePaths.forEach { data ->
                val path = nativeVectorPath(data)
                canvas.drawPath(path, maskPaint)
            }
        }
        else -> canvas.drawRect(rect, maskPaint)
    }
}
