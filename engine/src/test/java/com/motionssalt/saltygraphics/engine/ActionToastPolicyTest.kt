package com.motionssalt.saltygraphics.engine

import com.motionssalt.saltygraphics.engine.action.ActionIdentity
import com.motionssalt.saltygraphics.engine.action.ActionToastPolicy
import com.motionssalt.saltygraphics.engine.action.ActionVerb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** V49: a toast for each discrete editor action and none for continuous adjustments. */
class ActionToastPolicyTest {
    @Test fun discreteActionsToastWithTheirHistoryLabel() {
        val discrete = listOf(
            ActionIdentity.of(ActionVerb.DUPLICATE, "Layer"),
            ActionIdentity.of(ActionVerb.GROUP, "Layers"),
            ActionIdentity.of(ActionVerb.UNGROUP, "Group"),
            ActionIdentity.of(ActionVerb.PASTE, "Layer", "Properties"),
            ActionIdentity.of(ActionVerb.REORDER, "Layer"),
            ActionIdentity.of(ActionVerb.RENAME, "Layer"),
            ActionIdentity.of(ActionVerb.ENABLE, "Layer", "Lock"),
            ActionIdentity.of(ActionVerb.DISABLE, "Layer", "Visibility"),
            ActionIdentity.of("Reset", "Layer", "Transform"),
            ActionIdentity.of("Rasterize", "Layers"),
            ActionIdentity.of("Merge", "Layers"),
            ActionIdentity.of("Align", "Layer", "Left"),
            ActionIdentity.of("Fit", "Layer", "Canvas")
        )
        for (id in discrete) assertEquals(id.toLabel(), ActionToastPolicy.messageFor(id))
        assertNotNull(ActionToastPolicy.messageFor("Duplicate Layer"))
        // Recorded-by-description paths in EditorScreen (unknown verbs must still toast).
        for (d in listOf("Rasterize Layers", "Rasterize Group", "Duplicate and rasterize layers", "Toggle Lock", "Toggle Visibility",
            "Paste Properties (All)", "Add Text Layer", "Ungroup Layers", "Rename Layer")) {
            assertEquals(d, ActionToastPolicy.messageFor(d))
        }
        // Quick align / fit / reset actions (QuickTransformAction labels) toast.
        for (a in listOf("Align Left", "Align Vertical Center", "Fit to Composition", "Fill Composition", "Stretch to Composition", "Reset to Actual Size")) {
            assertNotNull(a, ActionToastPolicy.messageFor(ActionIdentity(a.substringBefore(' '), "Logo")))
        }
        // Effect stack operations.
        for (v in listOf("Add", "Remove", "Turn on", "Turn off", "Move earlier", "Move later")) assertNotNull(v, ActionToastPolicy.messageFor(ActionIdentity(v, "Blur")))
    }

    @Test fun continuousAdjustmentsNeverToast() {
        val continuous = listOf(
            ActionIdentity.of(ActionVerb.MOVE, "Layer"),
            ActionIdentity.of(ActionVerb.RESIZE, "Layer"),
            ActionIdentity.of(ActionVerb.SCALE, "Layer"),
            ActionIdentity.of(ActionVerb.ROTATE, "Layer"),
            ActionIdentity.of(ActionVerb.TRANSFORM, "Layer"),
            ActionIdentity.of(ActionVerb.INCREASE, "Blur", "Radius"),
            ActionIdentity.of(ActionVerb.DECREASE, "Glow", "Intensity"),
            ActionIdentity.of(ActionVerb.CHANGE, "Fill", "Colour"),
            ActionIdentity.of(ActionVerb.SET, "Opacity"),
            ActionIdentity.of(ActionVerb.EDIT, "Text")
        )
        for (id in continuous) assertNull(id.toLabel(), ActionToastPolicy.messageFor(id))
        assertNull(ActionToastPolicy.messageFor("Move Layer"))
        // Description-recorded continuous commits and repeated precision nudges.
        for (d in listOf("Transform Layer", "Resize Text Box", "Edit vector points", "Update Blending", "Update Mask", "Update Text Settings", "Nudge Logo")) {
            assertNull(d, ActionToastPolicy.messageFor(d))
        }
        assertNull(ActionToastPolicy.messageFor(ActionIdentity("Nudge", "Logo")))
        assertNull(ActionToastPolicy.messageFor(ActionIdentity("Transform", "Logo")))
    }

    @Test fun deleteAndImportKeepTheirOwnToasts() {
        assertNull(ActionToastPolicy.messageFor(ActionIdentity.of(ActionVerb.DELETE, "Layer")))
        assertNull(ActionToastPolicy.messageFor(ActionIdentity.of(ActionVerb.IMPORT, "SVG")))
    }
}
