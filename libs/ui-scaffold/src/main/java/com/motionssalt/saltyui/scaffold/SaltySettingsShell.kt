package com.motionssalt.saltyui.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.controls.SaltyProgressSlider
import com.motionssalt.saltygraphics.uikit.controls.SaltySegmentedChips
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.controls.SegmentChipItem
import com.motionssalt.saltygraphics.uikit.structure.SaltyColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyColumnScope
import com.motionssalt.saltygraphics.uikit.structure.SaltyScreenScaffold
import com.motionssalt.saltygraphics.uikit.structure.SaltySectionCard
import com.motionssalt.saltygraphics.uikit.structure.SaltySpace
import com.motionssalt.saltygraphics.uikit.structure.SaltySpacer
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxSize
import com.motionssalt.saltygraphics.uikit.structure.saltyPadding
import com.motionssalt.saltygraphics.uikit.tokens.SaltyThemeMode

/**
 * Domain-free Settings shell (DS row 42): theme (Dark/Light/System), UI scale, haptics mode,
 * and extensible domain sections (preview quality, cache budget, scrub/snap, storage info).
 */
@Composable
fun SaltySettingsShell(
    themeMode: SaltyThemeMode,
    onThemeModeChange: (SaltyThemeMode) -> Unit,
    uiScale: Float,
    onUiScaleChange: (Float) -> Unit,
    hapticsMode: ScrollHapticsMode,
    onHapticsModeChange: (ScrollHapticsMode) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    uiScaleRange: ClosedFloatingPointRange<Float> = 0.85f..1.30f,
    extraSections: @Composable SaltyColumnScope.() -> Unit = {}
) {
    SaltyScreenScaffold(
        title = "Settings",
        onBack = onNavigateBack,
        modifier = modifier.testTag("settings_shell")
    ) { innerPadding ->
        SaltyColumn(
            modifier = Modifier
                .saltyFillMaxSize()
                .saltyPadding(innerPadding)
                .saltyPadding(horizontal = SaltySpace.LG, vertical = SaltySpace.SM),
            spacing = SaltySpace.LG,
            scrollable = true
        ) {
            SaltySectionCard(title = "Appearance") {
                SaltySegmentedChips(
                    label = "Theme",
                    selected = themeMode,
                    options = listOf(
                        SegmentChipItem(SaltyThemeMode.DARK, "Dark"),
                        SegmentChipItem(SaltyThemeMode.LIGHT, "Light"),
                        SegmentChipItem(SaltyThemeMode.SYSTEM, "System")
                    ),
                    onSelect = onThemeModeChange,
                    modifier = Modifier.testTag("settings_theme")
                )
                SaltySpacer(SaltySpace.SM)
                SaltyProgressSlider(
                    label = "UI scale",
                    value = uiScale,
                    onValueChange = onUiScaleChange,
                    onValueCommit = onUiScaleChange,
                    range = uiScaleRange,
                    step = 0.05f,
                    defaultValue = 1.0f,
                    unit = "x",
                    modifier = Modifier.testTag("settings_ui_scale")
                )
            }

            SaltySectionCard(title = "Haptics") {
                SaltySegmentedChips(
                    label = "Scroll & snap haptics",
                    selected = hapticsMode,
                    options = ScrollHapticsMode.entries.map { SegmentChipItem(it, it.label) },
                    onSelect = onHapticsModeChange,
                    modifier = Modifier.testTag("settings_haptics")
                )
            }

            extraSections()

            SaltySpacer(SaltySpace.XXL)
        }
    }
}
