package com.motionssalt.saltyui.scaffold

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import com.motionssalt.saltygraphics.uikit.controls.ScrollHapticsMode
import com.motionssalt.saltygraphics.uikit.tokens.SaltyTheme
import com.motionssalt.saltygraphics.uikit.tokens.SaltyThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
class ShellsGestureTest {
    @get:Rule val compose = createComposeRule()

    @Test fun homeShellSelectsDuplicatesRenamesAndDeletesInlineWithoutDialogs() {
        var items by mutableStateOf(
            listOf(
                SaltyHomeItem("1", "Intro", 1080, 1920, "23.976 fps"),
                SaltyHomeItem("2", "Outro", 1920, 1080, "30 fps")
            )
        )
        var selected by mutableStateOf<Set<String>>(emptySet())
        var search by mutableStateOf("")
        var sortId by mutableStateOf("modified")
        var opened by mutableStateOf<String?>(null)

        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                val visible = items.filter { search.isBlank() || it.name.contains(search, ignoreCase = true) }
                SaltyHomeShell(
                    title = "Salty Motion",
                    items = visible,
                    selectedIds = selected,
                    searchQuery = search,
                    onSearchQueryChange = { search = it },
                    sortOptions = listOf(SaltySortOption("modified", "Last edited"), SaltySortOption("name", "Name")),
                    selectedSortId = sortId,
                    onSortSelect = { sortId = it },
                    storageSummary = "2 projects",
                    onSelectionChange = { selected = it },
                    onOpenItem = { opened = it },
                    onNewItem = {},
                    onDuplicateItem = { id ->
                        val src = items.first { it.id == id }
                        items = items + src.copy(id = "3", name = "${src.name} copy")
                    },
                    onRenameItem = { id, name -> items = items.map { if (it.id == id) it.copy(name = name) else it } },
                    onDeleteItems = { ids -> items = items.filterNot { it.id in ids } },
                    onOpenSettings = {}
                )
            }
        }

        // Long-press enters selection mode; tap duplicate creates copy.
        compose.onNodeWithTag("home_item_1").performTouchInput { longClick() }
        compose.onNodeWithContentDescription("Duplicate").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals(3, items.size)

        // Long-press and inline rename with blank refusal then valid save.
        compose.onNodeWithTag("home_item_3").performTouchInput { longClick() }
        compose.onNodeWithContentDescription("Rename").performTouchInput { click() }
        compose.onNodeWithTag("home_rename_field").performTextReplacement("   ")
        compose.onNodeWithTag("home_rename_error").assertExists()
        compose.onNodeWithTag("home_rename_save").assertIsNotEnabled()
        compose.onNodeWithTag("home_rename_field").performTextReplacement("AMV Edit")
        compose.onNodeWithTag("home_rename_save").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals("AMV Edit", items.first { it.id == "3" }.name)

        // Delete uses inline confirm (zero dialogs).
        compose.onNodeWithTag("home_item_3").performTouchInput { longClick() }
        compose.onNodeWithContentDescription("Delete").performTouchInput { click() }
        compose.onAllNodes(isDialog()).assertCountEquals(0)
        compose.onNodeWithTag("home_delete_confirm").assertExists()
        compose.onNodeWithText("Confirm Delete").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals(2, items.size)

        // Normal tap opens item.
        compose.onNodeWithTag("home_item_1").performTouchInput { click() }
        assertEquals("1", opened)
    }

    @Test fun newProjectShellValidatesCustomEntryAndOpensInlineColorPicker() {
        var name by mutableStateOf("Test Clip")
        var aspect by mutableStateOf("custom")
        var customW by mutableIntStateOf(1080)
        var customH by mutableIntStateOf(1920)
        var fps by mutableStateOf("24000/1001")
        var quality by mutableStateOf("STANDARD")
        var bg by mutableStateOf(0xFF000000L)
        var created = false

        compose.setContent {
            SaltyTheme(mode = SaltyThemeMode.DARK) {
                SaltyNewProjectShell(
                    projectName = name,
                    onProjectNameChange = { name = it },
                    nameError = null,
                    aspects = listOf(
                        SaltyAspectOption("16_9", "16:9", 16f, 9f, "Wide"),
                        SaltyAspectOption("custom", "Custom", 1f, 1f, "Custom", custom = true)
                    ),
                    selectedAspectId = aspect,
                    onSelectAspect = { aspect = it },
                    resolutions = listOf(SaltyResolutionOption(1080, "1080p")),
                    selectedResolution = 1080,
                    onSelectResolution = {},
                    customWidth = customW,
                    customHeight = customH,
                    customRange = 16f..8192f,
                    onCustomWidthCommit = { customW = it },
                    onCustomHeightCommit = { customH = it },
                    sizeError = null,
                    fpsOptions = listOf(SaltyFpsOption("24000/1001", "23.976"), SaltyFpsOption("30", "30")),
                    selectedFpsId = fps,
                    onSelectFps = { fps = it },
                    qualityOptions = listOf(SaltyQualityOption("STANDARD", "Standard")),
                    selectedQualityId = quality,
                    onSelectQuality = { quality = it },
                    backgroundArgb = bg,
                    onBackgroundColorCommit = { bg = it },
                    resolvedWidth = customW,
                    resolvedHeight = customH,
                    resolvedSummary = "23.976 fps",
                    canCreate = true,
                    onNavigateBack = {},
                    onCreate = { created = true }
                )
            }
        }

        // Open custom width strip and verify out-of-range refusal.
        compose.onNodeWithTag("new_custom_width").performTouchInput { click() }
        compose.onNodeWithText("OK").assertExists()
        // Replace text in the value entry strip.
        val entryNodes = compose.onAllNodes(hasSetTextAction())
        entryNodes[1].performTextReplacement("99999")
        compose.onNodeWithText("OK").assertIsNotEnabled()
        entryNodes[1].performTextReplacement("1280")
        compose.onNodeWithText("OK").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals(1280, customW)

        // Open inline background color picker (no dialog).
        compose.onNodeWithTag("new_project_bg_color").performScrollTo().performTouchInput { click() }
        compose.onNodeWithTag("new_project_color_screen").assertExists()
        compose.onAllNodes(isDialog()).assertCountEquals(0)
        compose.onNodeWithText("Use colour").performTouchInput { click() }
        compose.waitForIdle()

        compose.onNodeWithTag("new_project_create").performTouchInput { click() }
        assertTrue(created)
    }

    @Test fun settingsShellUpdatesThemeAndHapticsByPointer() {
        var mode by mutableStateOf(SaltyThemeMode.DARK)
        var scale by mutableFloatStateOf(1.0f)
        var haptics by mutableStateOf(ScrollHapticsMode.NORMAL)

        compose.setContent {
            SaltyTheme(mode = mode) {
                SaltySettingsShell(
                    themeMode = mode,
                    onThemeModeChange = { mode = it },
                    uiScale = scale,
                    onUiScaleChange = { scale = it },
                    hapticsMode = haptics,
                    onHapticsModeChange = { haptics = it },
                    onNavigateBack = {}
                )
            }
        }

        compose.onNode(hasText("Light") and hasAnyAncestor(hasTestTag("settings_theme"))).performTouchInput { click() }
        compose.onNodeWithText("Off").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals(SaltyThemeMode.LIGHT, mode)
        assertEquals(ScrollHapticsMode.OFF, haptics)
    }
}
