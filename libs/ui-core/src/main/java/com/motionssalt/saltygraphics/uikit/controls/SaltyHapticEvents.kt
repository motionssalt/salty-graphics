package com.motionssalt.saltygraphics.uikit.controls

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/** Every haptic moment of the editor, in one table so feel stays consistent. */
enum class SaltyHapticEvent {
    SCROLL_TICK, SNAP, GUIDE_LOCK, KEY_TOGGLE,
    TIMELINE_SNAP, KEYFRAME_ADD, MARKER_ADD, HANDLE_SNAP
}

object SaltyHapticTable {
    /** Pure mapping, testable for any SDK level. */
    fun constantFor(event: SaltyHapticEvent, sdk: Int = Build.VERSION.SDK_INT): Int = when (event) {
        SaltyHapticEvent.SCROLL_TICK ->
            if (sdk >= 34) HapticFeedbackConstants.SEGMENT_FREQUENT_TICK else HapticFeedbackConstants.CLOCK_TICK
        SaltyHapticEvent.SNAP, SaltyHapticEvent.TIMELINE_SNAP, SaltyHapticEvent.HANDLE_SNAP ->
            if (sdk >= 34) HapticFeedbackConstants.SEGMENT_TICK else HapticFeedbackConstants.CLOCK_TICK
        SaltyHapticEvent.GUIDE_LOCK ->
            if (sdk >= 30) HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE else HapticFeedbackConstants.CLOCK_TICK
        SaltyHapticEvent.KEY_TOGGLE -> HapticFeedbackConstants.CLOCK_TICK
        SaltyHapticEvent.KEYFRAME_ADD, SaltyHapticEvent.MARKER_ADD ->
            if (sdk >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CLOCK_TICK
    }

    /** Fires through [SaltyHaptics.performer] and respects the system touch-feedback setting. */
    fun fire(event: SaltyHapticEvent, view: View?) {
        if (view == null) return
        if (!SaltyHaptics.isSystemTouchFeedbackEnabled(view.context)) return
        SaltyHaptics.performer(view, constantFor(event))
    }
}
