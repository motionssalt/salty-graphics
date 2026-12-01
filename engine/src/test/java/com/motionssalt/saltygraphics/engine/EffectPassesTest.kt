package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.effect.*
import org.junit.Assert.*
import org.junit.Test

class EffectPassesTest {
    // Throwaway two-level blur: highpass -> blur1(1/2) -> blur2(1/4) -> composite
    private val graph = EffectPassGraph(listOf(
        PassSpec("high", 1f, listOf(EffectPassGraph.SOURCE), setOf("threshold")),
        PassSpec("b1", 0.5f, listOf("high"), setOf("radius")),
        PassSpec("b2", 0.25f, listOf("b1"), setOf("radius")),
        PassSpec("final", 1f, listOf(EffectPassGraph.SOURCE, "b1", "b2"), setOf("intensity", "exposure", "tint"))
    ))

    @Test fun cheapParamsRerunOnlyFinal() {
        assertEquals(listOf("final"), graph.passesToRun(setOf("intensity")))
        assertEquals(listOf("final"), graph.passesToRun(setOf("exposure", "tint")))
    }
    @Test fun thresholdAndRadiusRerunUpstream() {
        assertEquals(listOf("high", "b1", "b2", "final"), graph.passesToRun(setOf("threshold")))
        assertEquals(listOf("b1", "b2", "final"), graph.passesToRun(setOf("radius")))
    }
    @Test fun firstRunRunsAll() = assertEquals(4, graph.passesToRun(emptySet(), true).size)
    @Test fun targetSizesScaleWithMinOneTexel() {
        assertEquals(50 to 25, graph.targetSize(graph.passes[1], 100, 50))
        assertEquals(1 to 1, graph.targetSize(graph.passes[2], 2, 2))
    }
    @Test fun rejectsForwardInputs() {
        try { EffectPassGraph(listOf(PassSpec("a", 1f, listOf("b"), emptySet()))); fail() } catch (e: IllegalArgumentException) {}
    }
    @Test fun poolReusesTargets() {
        var freed = 0
        val pool = RenderTargetPool<Any>({ _, _, _ -> Any() }, { freed++ })
        val a = pool.acquire(64, 64, TargetFormat.RGBA8); pool.release(64, 64, TargetFormat.RGBA8, a)
        val b = pool.acquire(64, 64, TargetFormat.RGBA8)
        assertSame(a, b); assertEquals(1, pool.allocations)
        pool.release(64, 64, TargetFormat.RGBA8, b); pool.clear(); assertEquals(1, freed)
    }
    @Test fun paddingCappedByTextureLimit() {
        val p = EffectPadding.uniform(5000).cappedFor(1000, 1000, 4096)
        assertTrue(1000 + p.left + p.right <= 4096)
    }
    @Test fun halfFloatFallbackLogs() {
        assertEquals(TargetFormat.RGBA16F, TargetFormats.choose(true).first)
        val (f, note) = TargetFormats.choose(false); assertEquals(TargetFormat.RGBA8, f); assertNotNull(note)
    }
    @Test fun unitsAreResolutionIndependent() {
        val full = EffectUnits.toPixels(0.02f, 1000, 2000); val half = EffectUnits.toPixels(0.02f, 500, 1000)
        assertEquals(full / 2, half, 1e-4f)
        assertEquals(1f, EffectUnits.toPixels(0.0001f, 100, 100), 0f)
    }
}
