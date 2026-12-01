package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.effect.*
import org.junit.Assert.*
import org.junit.Test

class DeepGlowEffectTest {
    private val inst = EffectInstance(DeepGlowEffect.ID)
    @Test fun looksSetParamsAndName() {
        val c = DeepGlowEffect.applyLook(inst, "Cyberpunk")
        assertEquals(4.2f, c.getFloat("intensity"), 0f); assertTrue(c.getBool("tint")); assertEquals("Cyberpunk", c.getString("look"))
        assertEquals(0xFF00F0FFL, c.getColor("tint_color"))
        val off = DeepGlowEffect.applyLook(c, "Off"); assertEquals(0f, off.getFloat("intensity"), 0f); assertFalse(off.getBool("tint"))
    }
    @Test fun defaultsMatchSpec() {
        val p = DeepGlowEffect.toParams(inst)
        assertEquals(0.10f, p.threshold, 0f); assertEquals(3.5f, p.intensity, 0f); assertEquals(1.2f, p.radius, 0f)
        assertEquals(1.6f, p.exposure, 0f); assertFalse(p.tintEnabled)
    }
    @Test fun cheapParamsOnlyRerunComposite() {
        for (k in listOf("intensity", "exposure", "tint", "output")) assertEquals(listOf("composite"), DeepGlowEffect.GRAPH.passesToRun(setOf(k)))
        assertEquals(DeepGlowEffect.GRAPH.passes.map { it.id }, DeepGlowEffect.GRAPH.passesToRun(setOf("threshold")))
    }
    @Test fun definitionHasAllControls() = assertEquals(8, DeepGlowEffect.DEFINITION.controls.size)
}
