package com.motionssalt.saltygraphics.ui.export

import com.motionssalt.saltygraphics.uikit.structure.SaltyToastManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.motionssalt.saltygraphics.data.ProjectRepository
import com.motionssalt.saltygraphics.data.MediaStoreImageSink
import com.motionssalt.saltygraphics.data.StorageManager
import com.motionssalt.saltygraphics.engine.export.ExportSaveSession
import com.motionssalt.saltygraphics.engine.export.ExportSaveState
import com.motionssalt.saltygraphics.engine.model.ProjectDocument
import com.motionssalt.saltygraphics.engine.render.LayerCompositor
import com.motionssalt.saltygraphics.media.MediaCache
import com.motionssalt.saltygraphics.uikit.sublibs.export.SaltyExportFormat
import com.motionssalt.saltygraphics.uikit.sublibs.export.SaltyExportResultScreen
import com.motionssalt.saltygraphics.uikit.sublibs.export.SaltyExportSaveButtonState
import com.motionssalt.saltygraphics.uikit.sublibs.export.SaltyExportScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class ExportFormat(val displayName: String, val extension: String, val mimeType: String) {
    PNG("PNG (Lossless)", "png", "image/png"),
    JPEG("JPEG (Photo)", "jpg", "image/jpeg"),
    WEBP("WebP (Modern)", "webp", "image/webp")
}

/** V45: one finished export held in memory for the result screen (preview, encoded bytes, save session). */
private class ExportedImage(
    val preview: Bitmap,
    val bytes: ByteArray,
    val format: SaltyExportFormat,
    val session: ExportSaveSession
)

private fun encodeBitmap(bitmap: Bitmap, format: SaltyExportFormat, quality: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val fmt = when (format) {
        SaltyExportFormat.PNG -> Bitmap.CompressFormat.PNG
        SaltyExportFormat.JPEG -> Bitmap.CompressFormat.JPEG
        SaltyExportFormat.WEBP -> if (android.os.Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY else @Suppress("DEPRECATION") Bitmap.CompressFormat.WEBP
    }
    bitmap.compress(fmt, if (format == SaltyExportFormat.PNG) 100 else quality, out)
    return out.toByteArray()
}

private fun fileSizeLabel(bytes: Int): String = when {
    bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024f * 1024f))
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}

@Composable
fun ExportScreen(
    projectId: String,
    repository: ProjectRepository,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var projectDocument by remember { mutableStateOf<ProjectDocument?>(null) }
    var selectedFormat by remember { mutableStateOf(SaltyExportFormat.PNG) }
    var exportQualityPercent by remember { mutableStateOf(100f) }
    var resolutionScale by remember { mutableStateOf(1.0f) }
    var isExporting by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        projectDocument = repository.getProject(projectId)
    }

    val doc = projectDocument
    val finalWidth = ((doc?.canvasSize?.width ?: 1) * resolutionScale).toInt()
    val finalHeight = ((doc?.canvasSize?.height ?: 1) * resolutionScale).toInt()

    fun renderFullDocumentBitmap(activeDoc: ProjectDocument): Bitmap {
        val composite = LayerCompositor.compositeDocument(
            document = activeDoc,
            width = finalWidth,
            height = finalHeight,
            mediaResolver = { path -> MediaCache.getOrLoad(context, activeDoc.id, path) }
        )
        if (selectedFormat == SaltyExportFormat.JPEG && activeDoc.editorSettings.backgroundColor == 0L) {
            val flattened = Bitmap.createBitmap(finalWidth, finalHeight, Bitmap.Config.ARGB_8888)
            val c = Canvas(flattened)
            c.drawColor(android.graphics.Color.WHITE)
            c.drawBitmap(composite, 0f, 0f, null)
            return flattened
        }
        return composite
    }

    var currentFolderName by remember { mutableStateOf(StorageManager.getSavedFolderName(context)) }
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri: Uri? ->
        if (treeUri != null) {
            StorageManager.setSavedFolder(context, treeUri)
            currentFolderName = StorageManager.getSavedFolderName(context)
        }
    }

    // V45/V46: Export renders once, then the result screen offers Save to Device (direct to the gallery, no picker).
    var exported by remember { mutableStateOf<ExportedImage?>(null) }
    var saveState by remember { mutableStateOf<ExportSaveState>(ExportSaveState.NotSaved) }

    fun renderAndShowResult() {
        val activeDoc = doc ?: return
        if (isExporting) return
        coroutineScope.launch {
            isExporting = true
            val format = selectedFormat
            val quality = exportQualityPercent.toInt()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val bitmap = renderFullDocumentBitmap(activeDoc)
                    val bytes = encodeBitmap(bitmap, format, quality)
                    ExportedImage(
                        preview = bitmap,
                        bytes = bytes,
                        format = format,
                        session = ExportSaveSession(
                            sink = MediaStoreImageSink(context.applicationContext),
                            baseName = activeDoc.name,
                            extension = format.extension,
                            mimeType = format.mimeType,
                            encode = { bytes }
                        )
                    )
                }
            }
            isExporting = false
            result.onSuccess { saveState = ExportSaveState.NotSaved; exported = it }
                .onFailure { SaltyToastManager.show("Export failed: ${it.message ?: "unknown error"}") }
        }
    }

    fun saveExportedToGallery() {
        val current = exported ?: return
        if (saveState is ExportSaveState.Saving || saveState is ExportSaveState.Saved) return
        saveState = ExportSaveState.Saving
        coroutineScope.launch {
            val outcome = withContext(Dispatchers.IO) { current.session.save() }
            saveState = outcome
            when (outcome) {
                is ExportSaveState.Saved -> SaltyToastManager.show("Saved to Pictures/Salty Graphics")
                is ExportSaveState.Failed -> SaltyToastManager.show("Could not save: ${outcome.message}")
                else -> Unit
            }
        }
    }

    val legacyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) saveExportedToGallery()
        else saveState = ExportSaveState.Failed("Storage permission was denied")
    }

    fun requestSave() {
        if (MediaStoreImageSink.needsLegacyPermission() &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            legacyPermissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            saveExportedToGallery()
        }
    }

    fun shareExported(image: ExportedImage) {
        val activeDoc = doc ?: return
        coroutineScope.launch {
            val uri = withContext(Dispatchers.IO) {
                val cacheFile = File(context.cacheDir, "${activeDoc.name.replace(" ", "_")}.${image.format.extension}")
                FileOutputStream(cacheFile).use { it.write(image.bytes) }
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = image.format.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Image via"))
        }
    }

    val saveSgFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        val currentDoc = projectDocument ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            coroutineScope.launch {
                isExporting = true
                withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            repository.exportProjectToStream(currentDoc.id, os)
                        }
                    } catch (_: Exception) {
                    }
                }
                isExporting = false
                SaltyToastManager.show("Saved .sg project file successfully")
                onNavigateBack()
            }
        }
    }

    val shown = exported
    if (shown != null) {
        BackHandler { onNavigateBack() }
        SaltyExportResultScreen(
            preview = shown.preview,
            outputWidth = shown.preview.width,
            outputHeight = shown.preview.height,
            fileSizeLabel = fileSizeLabel(shown.bytes.size),
            formatLabel = shown.format.displayName.substringBefore(" ("),
            saveState = when (saveState) {
                is ExportSaveState.Saved -> SaltyExportSaveButtonState.SAVED
                is ExportSaveState.Saving -> SaltyExportSaveButtonState.SAVING
                else -> SaltyExportSaveButtonState.SAVE
            },
            errorMessage = (saveState as? ExportSaveState.Failed)?.message,
            onSave = { requestSave() },
            onShare = { shareExported(shown) },
            onExit = onNavigateBack
        )
        return
    }

    SaltyExportScreen(
        isLoading = doc == null,
        finalWidth = finalWidth,
        finalHeight = finalHeight,
        selectedFormat = selectedFormat,
        onSelectFormat = { selectedFormat = it },
        exportQualityPercent = exportQualityPercent,
        onQualityChange = { exportQualityPercent = it },
        resolutionScale = resolutionScale,
        onResolutionScaleChange = { resolutionScale = it },
        currentFolderName = currentFolderName,
        onChangeFolder = { folderPickerLauncher.launch(null) },
        onExportSg = {
            val activeDoc = doc ?: return@SaltyExportScreen
            saveSgFileLauncher.launch("${activeDoc.name.replace(" ", "_")}.sg")
        },
        onSaveImage = { renderAndShowResult() },
        isExporting = isExporting,
        onNavigateBack = onNavigateBack
    )
}
