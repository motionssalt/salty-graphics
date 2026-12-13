package com.motionssalt.saltygraphics.uikit

import android.view.HapticFeedbackConstants
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticEvent
import com.motionssalt.saltygraphics.uikit.controls.SaltyHapticTable
import com.motionssalt.saltygraphics.uikit.structure.SaltyJobFormat
import com.motionssalt.saltygraphics.uikit.tokens.SaltyThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeAndHapticsTest {
    @Test fun systemModeFollowsTheSystemAndFixedModesIgnoreIt() {
        assertTrue(SaltyThemeMode.SYSTEM.isDark(true))
        assertFalse(SaltyThemeMode.SYSTEM.isDark(false))
        assertTrue(SaltyThemeMode.DARK.isDark(false))
        assertFalse(SaltyThemeMode.LIGHT.isDark(true))
    }

    @Test fun darkIsTheDefaultAndUnknownStoredNamesFallBackToIt() {
        assertEquals(SaltyThemeMode.DARK, SaltyThemeMode.Default)
        assertEquals(SaltyThemeMode.DARK, SaltyThemeMode.fromName(null))
        assertEquals(SaltyThemeMode.DARK, SaltyThemeMode.fromName("nonsense"))
        assertEquals(SaltyThemeMode.SYSTEM, SaltyThemeMode.fromName("system"))
        assertEquals(SaltyThemeMode.LIGHT, SaltyThemeMode.fromName("LIGHT"))
    }

    @Test fun everyHapticEventHasAConstantOnEverySdkLevel() {
        for (sdk in listOf(26, 29, 30, 33, 34, 35)) {
            for (event in SaltyHapticEvent.entries) {
                assertTrue("$event sdk $sdk", SaltyHapticTable.constantFor(event, sdk) != 0)
            }
        }
    }

    @Test fun newEditorEventsUseConfirmWhereAvailableAndTickBefore() {
        assertEquals(HapticFeedbackConstants.CONFIRM, SaltyHapticTable.constantFor(SaltyHapticEvent.KEYFRAME_ADD, 30))
        assertEquals(HapticFeedbackConstants.CONFIRM, SaltyHapticTable.constantFor(SaltyHapticEvent.MARKER_ADD, 34))
        assertEquals(HapticFeedbackConstants.CLOCK_TICK, SaltyHapticTable.constantFor(SaltyHapticEvent.KEYFRAME_ADD, 29))
        assertEquals(HapticFeedbackConstants.SEGMENT_TICK, SaltyHapticTable.constantFor(SaltyHapticEvent.TIMELINE_SNAP, 34))
        assertEquals(HapticFeedbackConstants.SEGMENT_TICK, SaltyHapticTable.constantFor(SaltyHapticEvent.HANDLE_SNAP, 35))
        assertEquals(HapticFeedbackConstants.CLOCK_TICK, SaltyHapticTable.constantFor(SaltyHapticEvent.HANDLE_SNAP, 33))
    }

    @Test fun jobProgressFormatting() {
        assertEquals("", SaltyJobFormat.percent(null))
        assertEquals("0%", SaltyJobFormat.percent(-1f))
        assertEquals("42%", SaltyJobFormat.percent(0.425f))
        assertEquals("100%", SaltyJobFormat.percent(7f))
        assertEquals("", SaltyJobFormat.eta(null))
        assertEquals("9s left", SaltyJobFormat.eta(9))
        assertEquals("1m 05s left", SaltyJobFormat.eta(65))
        assertEquals("2h 01m left", SaltyJobFormat.eta(7260))
    }
}
