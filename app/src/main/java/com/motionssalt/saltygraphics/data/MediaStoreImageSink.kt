package com.motionssalt.saltygraphics.data

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.motionssalt.saltygraphics.engine.export.GalleryImageSink
import java.io.File

/**
 * V46: writes exported images straight into the gallery (Pictures/Salty Graphics), never through a file picker.
 *  - Android 10+ (API 29): MediaStore.Images.Media.EXTERNAL_CONTENT_URI with RELATIVE_PATH, no permission needed.
 *  - Android 9 and below: legacy public Pictures folder, which needs WRITE_EXTERNAL_STORAGE (manifest maxSdkVersion=28).
 */
class MediaStoreImageSink(private val context: Context) : GalleryImageSink {
    private val folderName = "Salty Graphics"
    private val relativePath = "${Environment.DIRECTORY_PICTURES}/$folderName"

    override fun existingNames(): Set<String> = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val names = mutableSetOf<String>()
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Images.Media.DISPLAY_NAME),
                "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?",
                arrayOf("$relativePath%"),
                null
            )?.use { c -> while (c.moveToNext()) names += c.getString(0) }
            names
        } else {
            legacyDir().list()?.toSet() ?: emptySet()
        }
    } catch (_: Throwable) {
        emptySet()
    }

    override fun write(fileName: String, mimeType: String, bytes: ByteArray): Result<String> = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("The gallery refused the new image")
            try {
                resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Could not open the gallery file")
                resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
            } catch (t: Throwable) {
                runCatching { resolver.delete(uri, null, null) }
                throw t
            }
            uri.toString()
        } else {
            val dir = legacyDir()
            if (!dir.exists() && !dir.mkdirs()) error("Could not create $folderName in Pictures")
            val file = File(dir, fileName)
            file.outputStream().use { it.write(bytes) }
            MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf(mimeType), null)
            file.absolutePath
        }
    }

    private fun legacyDir() = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), folderName)

    companion object {
        /** True when saving needs the legacy write permission (API 28 and below). */
        fun needsLegacyPermission() = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
    }
}
