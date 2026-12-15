package com.motionssalt.saltygraphics.uikit.structure

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import com.motionssalt.saltygraphics.uikit.controls.SaltySearchField
import com.motionssalt.saltygraphics.uikit.tokens.SaltyIcons

data class SaltyFontEntry(
    val id: String,
    val displayName: String,
    val familyName: String,
    val styleName: String,
    val isBuiltIn: Boolean,
    val isImported: Boolean,
    val fontFamily: FontFamily = FontFamily.Default,
    val licenseLabel: String = "",
)

@Composable
fun SaltyFontItemCard(
    font: SaltyFontEntry,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    SaltyCard(
        isSelected = isSelected,
        padding = SaltySpace.SM,
        spacing = SaltySpace.XXS,
        onClick = onSelect,
        modifier = modifier.testTag("font_item_${font.id}"),
    ) {
        SaltyRow(
            modifier = Modifier.saltyFillMaxWidth(),
            justify = SaltyJustify.SPACE_BETWEEN,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SaltyColumn(modifier = Modifier.weight(1f), spacing = SaltySpace.XXS) {
                SaltyText(
                    text = font.displayName,
                    fontFamily = font.fontFamily,
                    style = SaltyTextStyle.BODY_LARGE,
                    weight = if (isSelected) SaltyTextWeight.BOLD else SaltyTextWeight.NORMAL,
                    tone = if (isSelected) SaltyTextTone.ACCENT else SaltyTextTone.PRIMARY,
                )
                val subtitle = if (font.licenseLabel.isNotBlank()) {
                    "${font.familyName} • ${font.styleName} • ${font.licenseLabel}"
                } else {
                    "${font.familyName} • ${font.styleName}"
                }
                SaltyText(
                    text = subtitle,
                    style = SaltyTextStyle.LABEL_SMALL,
                    tone = SaltyTextTone.SECONDARY,
                )
            }
            SaltyRow(spacing = SaltySpace.XS, verticalAlignment = Alignment.CenterVertically) {
                if (font.isBuiltIn) {
                    SaltyBadge(text = "built-in", tone = SaltyTextTone.SECONDARY)
                } else if (font.isImported) {
                    SaltyBadge(text = "imported", tone = SaltyTextTone.ACCENT)
                    if (onDelete != null) {
                        SaltyIconButton(
                            icon = SaltyIcons.Delete,
                            contentDescription = "Delete font",
                            tone = SaltyTextTone.ERROR,
                            compact = true,
                            onClick = onDelete,
                            modifier = Modifier.testTag("font_delete_${font.id}"),
                        )
                    }
                }
                if (isSelected) {
                    SaltyIcon(
                        icon = SaltyIcons.Check,
                        tone = SaltyTextTone.ACCENT,
                        size = SaltyIconSize.MD,
                    )
                }
            }
        }
    }
}

@Composable
fun SaltyFontSelectionPage(
    currentFontFamily: String,
    fonts: List<SaltyFontEntry>,
    onSelectFont: (String) -> Unit,
    onDeleteFont: (String) -> Unit,
    onImportFont: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    selectedFontId: String? = null,
    errorMessage: String? = null,
    onDismissError: (() -> Unit)? = null,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStyleFilter by remember { mutableStateOf<String?>(null) }
    val filteredFonts = remember(fonts, searchQuery, selectedStyleFilter) {
        fonts.filter { font ->
            val matchQuery = searchQuery.isBlank() ||
                font.displayName.contains(searchQuery, ignoreCase = true) ||
                font.familyName.contains(searchQuery, ignoreCase = true)
            val matchStyle = selectedStyleFilter == null ||
                font.styleName.equals(selectedStyleFilter, ignoreCase = true)
            matchQuery && matchStyle
        }
    }
    SaltyPanelPage(
        title = "Fonts",
        onBack = onBack,
        scrollable = false,
        modifier = modifier.testTag("font_selection_page"),
    ) {
        SaltyColumn(
            modifier = Modifier.saltyFillMaxSize(),
            padding = SaltySpace.XS,
            spacing = SaltySpace.SM,
        ) {
            if (!errorMessage.isNullOrBlank()) {
                SaltyWarningCard(
                    title = "Font import notice",
                    message = errorMessage,
                    modifier = Modifier.testTag("font_error_banner"),
                )
                if (onDismissError != null) {
                    SaltyRow(modifier = Modifier.saltyFillMaxWidth(), justify = SaltyJustify.END) {
                        SaltyTextButton(text = "Dismiss", onClick = onDismissError)
                    }
                }
            }
            SaltyRow(
                modifier = Modifier.saltyFillMaxWidth(),
                spacing = SaltySpace.SM,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SaltySearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search fonts...",
                    modifier = Modifier.weight(1f).testTag("font_search_field"),
                )
                SaltyButton(
                    text = "Import",
                    icon = SaltyIcons.Add,
                    onClick = onImportFont,
                    modifier = Modifier.testTag("font_import_button"),
                )
            }
            SaltyRow(
                modifier = Modifier.saltyFillMaxWidth(),
                spacing = SaltySpace.XS,
                scrollable = true,
            ) {
                val styles = listOf("All", "Regular", "Bold", "Italic", "Condensed")
                styles.forEach { style ->
                    val isSelected = (style == "All" && selectedStyleFilter == null) || (selectedStyleFilter == style)
                    SaltyChip(
                        label = style,
                        selected = isSelected,
                        onClick = { selectedStyleFilter = if (style == "All") null else style },
                    )
                }
            }
            if (filteredFonts.isEmpty()) {
                SaltyEmptyState(
                    message = "No fonts match your filter",
                    icon = SaltyIcons.TextFields,
                )
            } else {
                SaltyLazyColumn(
                    modifier = Modifier.saltyFillMaxSize().weight(1f),
                    spacing = SaltySpace.XS,
                ) {
                    saltyListItems(filteredFonts, key = { it.id }) { font ->
                        val isSelected = if (selectedFontId != null) {
                            font.id == selectedFontId
                        } else {
                            font.familyName.equals(currentFontFamily, ignoreCase = true)
                        }
                        SaltyFontItemCard(
                            font = font,
                            isSelected = isSelected,
                            onSelect = { onSelectFont(font.id) },
                            onDelete = if (font.isImported) { { onDeleteFont(font.id) } } else null,
                        )
                    }
                }
            }
        }
    }
}
