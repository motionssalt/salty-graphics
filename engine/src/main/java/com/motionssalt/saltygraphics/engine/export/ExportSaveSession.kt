package com.motionssalt.saltygraphics.engine.export

/**
 * V45/V46: pure logic behind "Save to Device" on the post-export screen.
 *
 * The platform part (MediaStore) hides behind [GalleryImageSink] so the rules (unique names, save once,
 * failure then retry, no picker) are testable on the JVM with a fake sink.
 */
interface GalleryImageSink {
    /** File names already present in the Salty Graphics gallery folder. */
    fun existingNames(): Set<String>

    /** Writes the image into the gallery (no picker). Returns a reference (uri) on success. */
    fun write(fileName: String, mimeType: String, bytes: ByteArray): Result<String>
}

sealed class ExportSaveState {
    /** Nothing saved yet for this exported image. */
    data object NotSaved : ExportSaveState()
    data object Saving : ExportSaveState()
    data class Saved(val fileName: String, val reference: String) : ExportSaveState()
    data class Failed(val message: String) : ExportSaveState()
}

object ExportFileNames {
    /** Same collision rule as the folder save: "name.png" -> "name_1.png" -> "name_2.png". */
    fun unique(existing: Set<String>, target: String): String {
        val lower = existing.map { it.lowercase() }.toSet()
        if (target.lowercase() !in lower) return target
        val base = target.substringBeforeLast('.')
        val ext = target.substringAfterLast('.', "")
        val suffix = if (ext.isNotEmpty()) ".$ext" else ""
        var n = 1
        while ("${base}_$n$suffix".lowercase() in lower) n++
        return "${base}_$n$suffix"
    }

    fun sanitize(projectName: String): String =
        projectName.trim().replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_").trim('_').ifEmpty { "Salty_Graphics" }
}

/**
 * One exported image and its single save. Saving a second time while [state] is Saved is a no-op, so
 * tapping the button twice never creates a duplicate file. After a failure, [save] again is the Retry.
 */
class ExportSaveSession(
    private val sink: GalleryImageSink,
    private val baseName: String,
    private val extension: String,
    private val mimeType: String,
    private val encode: () -> ByteArray
) {
    var state: ExportSaveState = ExportSaveState.NotSaved
        private set

    fun save(): ExportSaveState {
        when (state) {
            is ExportSaveState.Saved, ExportSaveState.Saving -> return state
            else -> Unit
        }
        state = ExportSaveState.Saving
        state = try {
            val name = ExportFileNames.unique(sink.existingNames(), "${ExportFileNames.sanitize(baseName)}.$extension")
            val result = sink.write(name, mimeType, encode())
            result.fold(
                onSuccess = { ExportSaveState.Saved(name, it) },
                onFailure = { ExportSaveState.Failed(it.message ?: "Could not save the image") }
            )
        } catch (t: Throwable) {
            ExportSaveState.Failed(t.message ?: "Could not save the image")
        }
        return state
    }
}
