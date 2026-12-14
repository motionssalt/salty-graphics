package com.motionssalt.saltyui.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.motionssalt.saltygraphics.uikit.controls.SaltyAspectRatioTile
import com.motionssalt.saltygraphics.uikit.controls.SaltyColorPickerPage
import com.motionssalt.saltygraphics.uikit.controls.SaltyColorSwatchRow
import com.motionssalt.saltygraphics.uikit.controls.SaltySegmentedChips
import com.motionssalt.saltygraphics.uikit.controls.SaltyTextField
import com.motionssalt.saltygraphics.uikit.controls.SaltyValueEntryStrip
import com.motionssalt.saltygraphics.uikit.controls.SegmentChipItem
import com.motionssalt.saltygraphics.uikit.structure.SaltyBox
import com.motionssalt.saltygraphics.uikit.structure.SaltyButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyCard
import com.motionssalt.saltygraphics.uikit.structure.SaltyChip
import com.motionssalt.saltygraphics.uikit.structure.SaltyColumn
import com.motionssalt.saltygraphics.uikit.structure.SaltyJustify
import com.motionssalt.saltygraphics.uikit.structure.SaltyRow
import com.motionssalt.saltygraphics.uikit.structure.SaltyScreenScaffold
import com.motionssalt.saltygraphics.uikit.structure.SaltySectionCard
import com.motionssalt.saltygraphics.uikit.structure.SaltySpace
import com.motionssalt.saltygraphics.uikit.structure.SaltySpacer
import com.motionssalt.saltygraphics.uikit.structure.SaltyText
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextStyle
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextWeight
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxSize
import com.motionssalt.saltygraphics.uikit.structure.saltyFillMaxWidth
import com.motionssalt.saltygraphics.uikit.structure.saltyPadding

data class SaltyAspectOption(
    val id: String,
    val label: String,
    val ratioWidth: Float,
    val ratioHeight: Float,
    val shortName: String,
    val custom: Boolean = false
)

data class SaltyFpsOption(val id: String, val label: String)
data class SaltyResolutionOption(val value: Int, val label: String)
data class SaltyQualityOption(val id: String, val label: String)

/**
 * Domain-free New project shell (DS row 42): name, aspect ratio tiles incl. custom with docked
 * numeric entry strip, short-side resolution, rational fps, background colour (inline page), quality.
 */
@Composable
fun SaltyNewProjectShell(
    projectName: String,
    onProjectNameChange: (String) -> Unit,
    nameError: String?,
    aspects: List<SaltyAspectOption>,
    selectedAspectId: String,
    onSelectAspect: (String) -> Unit,
    resolutions: List<SaltyResolutionOption>,
    selectedResolution: Int,
    onSelectResolution: (Int) -> Unit,
    customWidth: Int,
    customHeight: Int,
    customRange: ClosedFloatingPointRange<Float>,
    onCustomWidthCommit: (Int) -> Unit,
    onCustomHeightCommit: (Int) -> Unit,
    sizeError: String?,
    fpsOptions: List<SaltyFpsOption>,
    selectedFpsId: String,
    onSelectFps: (String) -> Unit,
    qualityOptions: List<SaltyQualityOption>,
    selectedQualityId: String,
    onSelectQuality: (String) -> Unit,
    backgroundArgb: Long,
    onBackgroundColorCommit: (Long) -> Unit,
    resolvedWidth: Int,
    resolvedHeight: Int,
    resolvedSummary: String,
    canCreate: Boolean,
    onNavigateBack: () -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickingColor by remember { mutableStateOf(false) }
    var editingDim by remember { mutableStateOf<String?>(null) }

    if (pickingColor) {
        SaltyScreenScaffold(
            title = "Background colour",
            onBack = { pickingColor = false },
            modifier = modifier.testTag("new_project_color_screen")
        ) { innerPadding ->
            SaltyBox(modifier = Modifier.saltyFillMaxSize().saltyPadding(innerPadding)) {
                SaltyColorPickerPage(
                    title = "Canvas background",
                    colorArgb = backgroundArgb,
                    onPreview = {},
                    onCommit = {
                        onBackgroundColorCommit(it)
                        pickingColor = false
                    },
                    onBack = { pickingColor = false },
                    supportsTransparent = false,
                    applyLabel = "Use colour"
                )
            }
        }
        return
    }

    val isCustom = aspects.firstOrNull { it.id == selectedAspectId }?.custom == true

    SaltyScreenScaffold(
        title = "New Project",
        onBack = onNavigateBack,
        modifier = modifier.testTag("new_project_shell"),
        bottomBar = {
            SaltyColumn(modifier = Modifier.saltyFillMaxWidth()) {
                val activeDim = editingDim
                if (activeDim != null) {
                    val isW = activeDim == "w"
                    SaltyValueEntryStrip(
                        label = if (isW) "Width" else "Height",
                        currentValue = (if (isW) customWidth else customHeight).toFloat(),
                        range = customRange,
                        unit = "px",
                        onConfirm = { v ->
                            if (isW) onCustomWidthCommit(v.toInt()) else onCustomHeightCommit(v.toInt())
                            editingDim = null
                        },
                        onDismiss = { editingDim = null }
                    )
                }
                SaltyRow(
                    modifier = Modifier
                        .saltyFillMaxWidth()
                        .saltyPadding(horizontal = SaltySpace.LG, vertical = SaltySpace.MD),
                    justify = SaltyJustify.SPACE_BETWEEN,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SaltyColumn(spacing = SaltySpace.XXS) {
                        SaltyText(
                            text = "$resolvedWidth x $resolvedHeight px",
                            style = SaltyTextStyle.TITLE_MEDIUM,
                            weight = SaltyTextWeight.BOLD,
                            modifier = Modifier.testTag("new_project_size_summary")
                        )
                        SaltyText(
                            text = resolvedSummary,
                            style = SaltyTextStyle.BODY_SMALL,
                            tone = SaltyTextTone.SECONDARY
                        )
                    }
                    SaltyButton(
                        text = "Create Project",
                        enabled = canCreate,
                        modifier = Modifier.testTag("new_project_create"),
                        onClick = onCreate
                    )
                }
            }
        }
    ) { innerPadding ->
        SaltyColumn(
            modifier = Modifier
                .saltyFillMaxSize()
                .saltyPadding(innerPadding)
                .saltyPadding(horizontal = SaltySpace.LG, vertical = SaltySpace.SM),
            spacing = SaltySpace.LG,
            scrollable = true
        ) {
            SaltySectionCard(title = "Project Title") {
                SaltyTextField(
                    value = projectName,
                    onValueChange = onProjectNameChange,
                    label = "Title",
                    isError = nameError != null,
                    modifier = Modifier.testTag("new_project_name")
                )
                if (nameError != null) {
                    SaltyText(nameError, style = SaltyTextStyle.BODY_SMALL, tone = SaltyTextTone.ERROR)
                }
            }

            SaltySectionCard(title = "Aspect Ratio") {
                SaltyRow(
                    modifier = Modifier.saltyFillMaxWidth(),
                    spacing = SaltySpace.SM,
                    scrollable = true
                ) {
                    aspects.forEach { aspect ->
                        SaltyAspectRatioTile(
                            ratioWidth = if (aspect.custom) customWidth.toFloat() else aspect.ratioWidth,
                            ratioHeight = if (aspect.custom) customHeight.toFloat() else aspect.ratioHeight,
                            displayRatio = aspect.label,
                            shortName = if (aspect.custom) "${customWidth}x${customHeight}" else aspect.shortName,
                            isSelected = aspect.id == selectedAspectId,
                            onClick = { onSelectAspect(aspect.id) },
                            modifier = Modifier.testTag("aspect_${aspect.id}"),
                            compactWidth = true
                        )
                    }
                }

                if (isCustom) {
                    SaltySpacer(SaltySpace.SM)
                    SaltyRow(modifier = Modifier.saltyFillMaxWidth(), spacing = SaltySpace.MD) {
                        SaltyCard(
                            modifier = Modifier.weight(1f).testTag("new_custom_width"),
                            isSelected = editingDim == "w",
                            padding = SaltySpace.MD,
                            spacing = SaltySpace.XXS,
                            onClick = { editingDim = "w" }
                        ) {
                            SaltyText("Width", style = SaltyTextStyle.LABEL_SMALL, tone = SaltyTextTone.SECONDARY)
                            SaltyText("$customWidth px", style = SaltyTextStyle.TITLE_MEDIUM, tone = SaltyTextTone.ACCENT, weight = SaltyTextWeight.BOLD)
                        }
                        SaltyCard(
                            modifier = Modifier.weight(1f).testTag("new_custom_height"),
                            isSelected = editingDim == "h",
                            padding = SaltySpace.MD,
                            spacing = SaltySpace.XXS,
                            onClick = { editingDim = "h" }
                        ) {
                            SaltyText("Height", style = SaltyTextStyle.LABEL_SMALL, tone = SaltyTextTone.SECONDARY)
                            SaltyText("$customHeight px", style = SaltyTextStyle.TITLE_MEDIUM, tone = SaltyTextTone.ACCENT, weight = SaltyTextWeight.BOLD)
                        }
                    }
                    if (sizeError != null) {
                        SaltyText(
                            text = sizeError,
                            style = SaltyTextStyle.BODY_SMALL,
                            tone = SaltyTextTone.ERROR,
                            modifier = Modifier.testTag("new_size_error")
                        )
                    }
                } else {
                    SaltySpacer(SaltySpace.SM)
                    SaltyText("Resolution (short side)", style = SaltyTextStyle.LABEL_MEDIUM, tone = SaltyTextTone.SECONDARY)
                    SaltyRow(modifier = Modifier.saltyFillMaxWidth(), spacing = SaltySpace.XS, scrollable = true) {
                        resolutions.forEach { res ->
                            SaltyChip(
                                label = res.label,
                                selected = res.value == selectedResolution,
                                onClick = { onSelectResolution(res.value) },
                                modifier = Modifier.testTag("res_${res.value}")
                            )
                        }
                    }
                }
            }

            SaltySectionCard(title = "Frame Rate") {
                SaltyRow(modifier = Modifier.saltyFillMaxWidth(), spacing = SaltySpace.XS, scrollable = true) {
                    fpsOptions.forEach { fps ->
                        SaltyChip(
                            label = fps.label,
                            selected = fps.id == selectedFpsId,
                            onClick = { onSelectFps(fps.id) },
                            modifier = Modifier.testTag("fps_${fps.id}")
                        )
                    }
                }
            }

            SaltySectionCard(title = "Preview Quality & Background") {
                SaltySegmentedChips(
                    selected = selectedQualityId,
                    options = qualityOptions.map { SegmentChipItem(it.id, it.label) },
                    onSelect = onSelectQuality,
                    label = "Quality",
                    modifier = Modifier.testTag("new_project_quality")
                )
                SaltySpacer(SaltySpace.SM)
                SaltyColorSwatchRow(
                    label = "Background",
                    colorArgb = backgroundArgb,
                    onClick = { pickingColor = true },
                    buttonTag = "new_project_bg_color"
                )
            }

            SaltySpacer(SaltySpace.XXL)
        }
    }
}
