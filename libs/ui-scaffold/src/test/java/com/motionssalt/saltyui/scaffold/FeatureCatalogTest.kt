package com.motionssalt.saltyui.scaffold

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureCatalogTest {
    @Test fun registrationOrderIsKeptAndReplaceKeepsPosition() {
        val c = testCatalog()
        c.register(testFeature("one")); c.register(testFeature("two")); c.register(testFeature("one"))
        assertEquals(listOf("one", "two"), c.getAllFeatures().map { it.id })
        c.unregister("one")
        assertEquals(listOf("two"), c.getAllFeatures().map { it.id })
    }

    @Test fun invalidDeclarationsAreRejected() {
        val c = testCatalog()
        assertThrows(IllegalArgumentException::class.java) {
            c.register(testFeature(controls = listOf(opacityControl(), opacityControl())))
        }
        assertThrows("default outside range", IllegalArgumentException::class.java) {
            c.register(testFeature(controls = listOf(opacityControl().copy(defaultValue = 150f))))
        }
        assertThrows("dropdown default must be one of its options", IllegalArgumentException::class.java) {
            c.register(testFeature(controls = listOf(modeControl().copy(defaultValue = "missing"))))
        }
        assertThrows("wrong default type for a switch", IllegalArgumentException::class.java) {
            @Suppress("UNCHECKED_CAST")
            c.register(testFeature(controls = listOf((flipControl() as FeatureControlDef<TestDoc, Any?>).copy(defaultValue = 1f))))
        }
        assertThrows("unknown library component", IllegalArgumentException::class.java) {
            @Suppress("UNCHECKED_CAST")
            c.register(testFeature(controls = listOf(
                FeatureControlDef("x", "X", BoundControlType.LIBRARY_COMPONENT, TestLenses.flip, false, componentId = "nope")
            )))
        }
        assertTrue(c.getAllFeatures().isEmpty())
    }

    @Test fun toolsFollowPlacementAndSelectedKinds() {
        val c = testCatalog()
        c.register(testFeature("always", placement = ToolPlacement.ALWAYS))
        c.register(testFeature("none", placement = ToolPlacement.NO_SELECTION))
        c.register(testFeature("any", placement = ToolPlacement.LAYER_SELECTED))
        c.register(testFeature("textOnly", placement = ToolPlacement.LAYER_SELECTED, kinds = setOf("text")))
        val doc = TestDoc()
        assertEquals(listOf("always", "none"), c.queryTools(doc, emptySet()).map { it.id })
        assertEquals(listOf("always", "any"), c.queryTools(doc, setOf("a")).map { it.id })
        assertEquals(listOf("always", "any", "textOnly"), c.queryTools(doc, setOf("b")).map { it.id })
        // A selected id that no longer exists counts as no selection.
        assertEquals(listOf("always", "none"), c.queryTools(doc, setOf("gone")).map { it.id })
        // Mixed kinds: the text-only tool needs every selected item to be text.
        assertFalse(c.queryTools(doc, setOf("a", "b")).any { it.id == "textOnly" })
    }

    @Test fun changeValidatesTypeRangeAndOptions() {
        val op = opacityControl()
        assertEquals(40f, op.change(null, 40f).value)
        assertThrows(IllegalArgumentException::class.java) { op.change(null, 101f) }
        assertThrows(IllegalArgumentException::class.java) { op.change(null, Float.NaN) }
        assertThrows(IllegalArgumentException::class.java) { modeControl().change(null, "bogus") }
        @Suppress("UNCHECKED_CAST")
        assertThrows(IllegalArgumentException::class.java) { (op as FeatureControlDef<TestDoc, Any?>).change(null, "text") }
    }

    @Test fun changeWritesOnlyItsOwnPropertyAndLabelsTheAction() {
        val ch = opacityControl().change(null, 30f)
        val doc = TestDoc(opacity = 80f, flip = true)
        assertEquals(TestDoc(opacity = 30f, flip = true), ch.apply(doc))
        assertEquals("Decrease opacity", ch.label(doc))
        assertEquals("Enable flip", flipControl().change(null, true).label(TestDoc()))
        val gone = TestLenses.opacity.let { PropertyLens<TestDoc, Float>("layer.opacity", it.read, it.write, exists = { _, _ -> false }) }
        assertEquals(doc, opacityControl().copy(lens = gone).change(null, 10f).apply(doc))
    }
}
