package com.motionssalt.saltygraphics

import com.motionssalt.saltygraphics.ui.controls.BorderShadowFeature
import com.motionssalt.saltygraphics.ui.editor.EditorToolFeatures
import com.motionssalt.saltygraphics.ui.editor.ProjectSettingsFeature
import com.motionssalt.saltygraphics.ui.editor.ShapePickerFeature
import com.motionssalt.saltygraphics.ui.editor.ShapeSettingsFeature
import com.motionssalt.saltygraphics.ui.editor.VectorCreationFeature
import com.motionssalt.saltygraphics.uikit.registry.BoundControlType
import com.motionssalt.saltygraphics.uikit.registry.FeatureCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * V0 binding audit over every PRODUCTION feature catalog (not the throwaway/template ones).
 * Each catalog is built with requireTypedBindings = true, so merely constructing it already runs
 * the strict registry validation; this test additionally pins the rules so a future feature
 * cannot weaken them: title, icon, typed property path on every control, no feature-owned
 * renderers, unique ids, and slider defaults inside their declared range.
 */
class ProductionFeatureBindingAuditTest {

    private val catalogs: Map<String, FeatureCatalog> = mapOf(
        "ProjectSettingsFeature" to ProjectSettingsFeature.catalog,
        "ShapeSettingsFeature" to ShapeSettingsFeature.catalog,
        "VectorCreationFeature" to VectorCreationFeature.catalog,
        "EditorToolFeatures" to EditorToolFeatures.catalog,
        "ShapePickerFeature" to ShapePickerFeature.catalog,
        "BorderShadowFeature" to BorderShadowFeature.catalog,
    )

    @Test
    fun everyProductionCatalogHasFeatures() {
        for ((name, catalog) in catalogs) {
            assertTrue("$name registers no features", catalog.getAllFeatures().isNotEmpty())
        }
    }

    @Test
    fun everyProductionFeatureHasTitleIconAndUniqueIds() {
        for ((name, catalog) in catalogs) {
            val features = catalog.getAllFeatures()
            assertEquals("$name has duplicate feature ids", features.size, features.map { it.id }.distinct().size)
            for (feature in features) {
                assertTrue("$name: blank id", feature.id.isNotBlank())
                assertTrue("$name/${feature.id}: blank title", feature.title.isNotBlank())
                assertNotNull("$name/${feature.id}: missing icon", feature.icon)
            }
        }
    }

    @Test
    fun everyProductionControlHasATypedBindingAndNoFeatureRenderer() {
        for ((name, catalog) in catalogs) {
            for (feature in catalog.getAllFeatures()) {
                for (page in feature.pages) {
                    assertNull("$name/${feature.id}/${page.id}: typed pages must not bypass the scaffold", page.customPageContent)
                    for (control in page.sections.flatMap { it.controls }) {
                        val where = "$name/${feature.id}/${page.id}/${control.id}"
                        assertNotNull("$where: binding path missing", control.binding.path)
                        assertNull("$where: feature-owned renderer is forbidden", control.customRenderer)
                        assertTrue("$where: label blank", control.label.isNotBlank())
                        assertTrue(
                            "$where: CUSTOM control type is not allowed in production features",
                            control.type != BoundControlType.CUSTOM
                        )
                        val range = control.range
                        val default = control.defaultValue
                        if (range != null && default is Float) {
                            assertTrue("$where: default $default outside $range", default in range)
                        }
                    }
                }
            }
        }
    }
}
