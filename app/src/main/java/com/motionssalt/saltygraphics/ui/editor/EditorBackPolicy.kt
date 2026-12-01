package com.motionssalt.saltygraphics.ui.editor

/**
 * V44: ONE decision for "Back" in the editor, used by BOTH the Android system back
 * (BackHandler) and the top-left Back icon, so they can never diverge again.
 *
 * Earlier the two used different handlers: the icon skipped open panels and jumped straight to the
 * project root, and the exit path waited for a save that could stall, so on the phone the tap
 * appeared to do nothing.
 */
enum class EditorBackAction { DISMISS_SAVE_ERROR, CLOSE_OPEN_PANELS, LEAVE_GROUP, EXIT_EDITOR, IGNORE_ALREADY_EXITING }

object EditorBackPolicy {
    /** Max time the exit waits for the save before navigating anyway (the save itself is NonCancellable). */
    const val EXIT_SAVE_WAIT_MS = 1500L

    fun resolve(
        hasSaveError: Boolean,
        anyPanelOpen: Boolean,
        activeGroupId: String?,
        isExiting: Boolean
    ): EditorBackAction = when {
        isExiting -> EditorBackAction.IGNORE_ALREADY_EXITING
        hasSaveError -> EditorBackAction.DISMISS_SAVE_ERROR
        anyPanelOpen -> EditorBackAction.CLOSE_OPEN_PANELS
        activeGroupId != null -> EditorBackAction.LEAVE_GROUP
        else -> EditorBackAction.EXIT_EDITOR
    }

    /** Parent group id when leaving a nested group: the previous breadcrumb, or null for the root. */
    fun parentGroupId(breadcrumbs: List<Pair<String, String>>): String? =
        if (breadcrumbs.size > 1) breadcrumbs[breadcrumbs.size - 2].first else null
}
