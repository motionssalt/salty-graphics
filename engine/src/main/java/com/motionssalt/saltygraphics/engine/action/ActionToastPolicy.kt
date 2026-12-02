package com.motionssalt.saltygraphics.engine.action

/**
 * V49: which history actions show a toast. One place, defined as data, next to the history labels.
 *
 * - Discrete, state-changing actions (duplicate, group, ungroup, paste, reorder, rename, lock, hide,
 *   reset transform, rasterize or merge, align, fit, ...) toast with their history label.
 * - CONTINUOUS verbs never toast: slider, scrub, trackpad, nudge repeat, handle drags, effect parameter
 *   tweaks and colour dragging all commit as Move/Resize/Scale/Rotate/Transform/Nudge/Update/Increase/Decrease/Change/Set/Edit.
 * - HANDLED_ELSEWHERE verbs already show a richer, count-aware toast at the call site (Delete) or while loading (Import).
 * - Undo/redo toast in the editor ("Undid <label>") and Copy toasts at its call site (it has no history entry).
 */
object ActionToastPolicy {
    val CONTINUOUS_VERBS: Set<String> = setOf(
        "move", "resize", "scale", "rotate", "transform", "increase", "decrease", "change", "set", "edit", "nudge", "update"
    )
    val HANDLED_ELSEWHERE_VERBS: Set<String> = setOf("delete", "import")

    /** The toast text for [identity], or null when this action must stay silent. */
    fun messageFor(identity: ActionIdentity): String? {
        val verb = identity.verb.trim().lowercase()
        if (verb.isEmpty() || verb in CONTINUOUS_VERBS || verb in HANDLED_ELSEWHERE_VERBS) return null
        return identity.toLabel().takeIf { it.isNotBlank() }
    }

    /**
     * For history entries recorded as a plain description ("Rasterize Layers", "Toggle Lock", "Update Blending").
     * The first word is the verb. (ActionIdentity.inferFromDescription is NOT used: it maps every unknown
     * verb to "Change", which would silence Rasterize, Merge and similar discrete actions.)
     */
    fun messageFor(description: String): String? {
        val text = description.trim()
        val verb = text.substringBefore(' ').lowercase()
        if (verb.isEmpty() || verb in CONTINUOUS_VERBS || verb in HANDLED_ELSEWHERE_VERBS) return null
        return text
    }
}
