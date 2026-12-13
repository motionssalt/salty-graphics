package com.motionssalt.saltygraphics.uikit.tokens

import androidx.compose.runtime.Composable
import com.motionssalt.saltygraphics.uikit.structure.saltyIsSystemInDarkTheme

/** Theme choice shown in Settings. Dark is the default for editors. */
enum class SaltyThemeMode {
    SYSTEM, DARK, LIGHT;

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        SYSTEM -> systemDark
        DARK -> true
        LIGHT -> false
    }

    companion object {
        val Default: SaltyThemeMode = DARK

        /** Unknown or missing stored names fall back to the dark default. */
        fun fromName(name: String?): SaltyThemeMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: Default
    }
}

/** Theme entry point that understands [SaltyThemeMode.SYSTEM]. */
@Composable
fun SaltyTheme(
    mode: SaltyThemeMode = SaltyThemeMode.Default,
    dynamicColor: Boolean = false,
    uiScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    SaltyGraphicsTheme(
        darkTheme = mode.isDark(saltyIsSystemInDarkTheme()),
        dynamicColor = dynamicColor,
        uiScale = uiScale,
        content = content
    )
}
