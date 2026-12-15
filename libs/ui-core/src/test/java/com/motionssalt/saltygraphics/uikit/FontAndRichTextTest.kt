package com.motionssalt.saltygraphics.uikit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.motionssalt.saltygraphics.uikit.controls.SaltyRichTextControl
import com.motionssalt.saltygraphics.uikit.controls.SaltyTextAlignOption
import com.motionssalt.saltygraphics.uikit.structure.SaltyFontEntry
import com.motionssalt.saltygraphics.uikit.structure.SaltyFontSelectionPage
import com.motionssalt.saltygraphics.uikit.tokens.SaltyGraphicsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h860dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
class FontAndRichTextTest {
    @get:Rule val compose = createComposeRule()

    @Test fun fontSelectionFiltersSelectsImportsDeletesAndShowsNotice() {
        var selectedId = "builtin_inter"
        var deletedId: String? = null
        var imported = 0
        val fonts = listOf(
            SaltyFontEntry("builtin_inter", "Inter", "Inter", "Regular", isBuiltIn = true, isImported = false),
            SaltyFontEntry("imported_custom", "Custom Serif", "Custom Serif", "Bold", isBuiltIn = false, isImported = true),
        )
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                SaltyFontSelectionPage(
                    currentFontFamily = "Inter",
                    selectedFontId = selectedId,
                    fonts = fonts,
                    onSelectFont = { selectedId = it },
                    onDeleteFont = { deletedId = it },
                    onImportFont = { imported++ },
                    onBack = {},
                    errorMessage = "Corrupt font file",
                )
            }
        }
        compose.onNodeWithTag("font_error_banner").assertExists()
        compose.onNodeWithText("Corrupt font file").assertExists()
        compose.onNodeWithTag("font_import_button").performClick()
        assertEquals(1, imported)
        compose.onNodeWithTag("font_item_imported_custom").performClick()
        assertEquals("imported_custom", selectedId)
        compose.onNodeWithTag("font_delete_imported_custom").performClick()
        assertEquals("imported_custom", deletedId)
    }

    @Test fun richTextControlForwardsImeInputAndFormattingClicks() {
        var latestValue = TextFieldValue("Hello")
        var bold = false
        var italic = false
        var align = SaltyTextAlignOption.CENTER
        compose.setContent {
            SaltyGraphicsTheme(darkTheme = true, dynamicColor = false) {
                var value by remember { mutableStateOf(TextFieldValue("Hello", selection = TextRange(0, 5))) }
                SaltyRichTextControl(
                    value = value,
                    onValueChange = { value = it; latestValue = it },
                    isBold = bold,
                    isItalic = italic,
                    alignment = align,
                    onToggleBold = { bold = !bold },
                    onToggleItalic = { italic = !italic },
                    onSelectAlignment = { align = it },
                )
            }
        }
        compose.onNodeWithText("Selection").assertExists()
        compose.onNodeWithTag("rich_text_bold").performClick()
        compose.onNodeWithTag("rich_text_italic").performClick()
        compose.onNodeWithText("Start").performClick()
        compose.onNodeWithTag("rich_text_field").performTextInput("!")
        assertEquals(true, bold)
        assertEquals(true, italic)
        assertEquals(SaltyTextAlignOption.START, align)
        assertEquals(true, latestValue.text.contains("!"))
    }
}
