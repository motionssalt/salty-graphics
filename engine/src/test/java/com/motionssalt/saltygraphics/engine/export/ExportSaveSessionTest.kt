package com.motionssalt.saltygraphics.engine.export

import org.junit.Assert.*
import org.junit.Test

class ExportSaveSessionTest {
    private class FakeSink(val names: MutableSet<String> = mutableSetOf(), var failNext: Boolean = false) : GalleryImageSink {
        val writes = mutableListOf<String>()
        override fun existingNames() = names.toSet()
        override fun write(fileName: String, mimeType: String, bytes: ByteArray): Result<String> {
            if (failNext) { failNext = false; return Result.failure(IllegalStateException("disk full")) }
            names += fileName; writes += fileName
            return Result.success("content://media/$fileName")
        }
    }

    private fun session(sink: FakeSink, name: String = "My Poster") =
        ExportSaveSession(sink, name, "png", "image/png") { byteArrayOf(1, 2, 3) }

    @Test fun firstSaveWritesDirectlyAndReportsSaved() {
        val sink = FakeSink()
        val s = session(sink)
        assertEquals(ExportSaveState.NotSaved, s.state)
        val r = s.save()
        assertEquals(listOf("My_Poster.png"), sink.writes)
        assertTrue(r is ExportSaveState.Saved && r.fileName == "My_Poster.png")
    }

    @Test fun savingTwiceDoesNotCreateADuplicate() {
        val sink = FakeSink()
        val s = session(sink)
        s.save(); s.save(); s.save()
        assertEquals(1, sink.writes.size)
    }

    @Test fun nameCollisionsAddANumberAcrossSessions() {
        val sink = FakeSink()
        session(sink).save(); session(sink).save(); session(sink).save()
        assertEquals(listOf("My_Poster.png", "My_Poster_1.png", "My_Poster_2.png"), sink.writes)
    }

    @Test fun collisionRuleIsCaseInsensitiveAndKeepsExtension() {
        assertEquals("a_1.jpg", ExportFileNames.unique(setOf("A.JPG"), "a.jpg"))
        assertEquals("a_2.jpg", ExportFileNames.unique(setOf("a.jpg", "a_1.jpg"), "a.jpg"))
        assertEquals("b.jpg", ExportFileNames.unique(setOf("a.jpg"), "b.jpg"))
    }

    @Test fun failureIsReportedAndRetrySucceedsWithoutDuplicates() {
        val sink = FakeSink(failNext = true)
        val s = session(sink)
        val first = s.save()
        assertTrue(first is ExportSaveState.Failed && first.message == "disk full")
        assertTrue(sink.writes.isEmpty())
        val retry = s.save()
        assertTrue(retry is ExportSaveState.Saved)
        assertEquals(1, sink.writes.size)
    }

    @Test fun encoderOrSinkExceptionsBecomeFailedNotCrashes() {
        val s = ExportSaveSession(FakeSink(), "x", "png", "image/png") { throw OutOfMemoryError("big") }
        assertTrue(s.save() is ExportSaveState.Failed)
    }

    @Test fun sanitizeKeepsFileNamesSafe() {
        assertEquals("a_b_c", ExportFileNames.sanitize(" a/b:c "))
        assertEquals("Salty_Graphics", ExportFileNames.sanitize("///"))
    }
}
