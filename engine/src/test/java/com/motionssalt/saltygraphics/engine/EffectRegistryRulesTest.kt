package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.effect.EffectRegistry
import org.junit.Assert.*
import org.junit.Test

/** W5 registry rule: effects are data. No navigation routes; larger editors only from the allow-listed in-panel pages. */
class EffectRegistryRulesTest {
    /** In-panel editor pages the scaffold knows how to open inside the bottom panel (never a separate route). */
    private val allowedEditorPages = setOf("fill", "border_shadow")

    @Test fun noEffectIsRegisteredWithANavigationRoute() {
        for (d in EffectRegistry.getAvailableEffects(includeDebug = true)) {
            val page = d.editorPage
            assertTrue("${d.id}: editorPage '$page' is not an allow-listed in-panel page", page == null || page in allowedEditorPages)
        }
    }

    @Test fun everyEffectDeclaresControlsForTheGeneratedInlineCard() {
        for (d in EffectRegistry.getAvailableEffects(includeDebug = true)) {
            assertTrue("${d.id} must declare controls so its inline card is generated", d.controls.isNotEmpty())
            assertEquals("${d.id} control ids unique", d.controls.size, d.controls.map { it.id }.toSet().size)
            assertTrue("${d.id} has a name", d.name.isNotBlank())
        }
    }
}
