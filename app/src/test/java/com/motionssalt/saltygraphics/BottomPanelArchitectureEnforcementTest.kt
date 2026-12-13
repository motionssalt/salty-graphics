package com.motionssalt.saltygraphics

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Keep editing controls in the workspace even when their implementation moves into ui-kit. */
class BottomPanelArchitectureEnforcementTest {
    private val appUi = "app/src/main/java/com/motionssalt/saltygraphics/ui/"
    private val kit = "ui-kit/src/main/java/com/motionssalt/saltygraphics/uikit/"
    private val core = "libs/ui-core/src/main/java/com/motionssalt/saltygraphics/uikit/"
    private val editor = appUi + "editor/EditorScreen.kt"
    private val confirm = core + "structure/SaltyToast.kt"
    private val nonCanvasScreens = setOf("home", "settings", "newproject", "export")
    private val banned = "Dialog|AlertDialog|BasicAlertDialog|Popup|DropdownMenu|DropdownMenuItem|" +
        "ExposedDropdownMenu|ExposedDropdownMenuBox|ModalBottomSheet|BottomSheetDialog|Popover|" +
        "TooltipBox|PlainTooltip|RichTooltip|DialogFragment|BottomSheetDialogFragment|" +
        "PopupWindow|ListPopupWindow|PopupMenu"
    private val windowUse = Regex("\\b($banned)\\s*\\(|^\\s*import\\s+[\\w.]+\\.($banned)\\b", RegexOption.MULTILINE)
    private val confirmCall = Regex("\\bSaltyConfirmDialog\\s*\\(")

    @Test
    fun editingModulesOnlyUseExplicitWindowExceptions() {
        val repo = sequenceOf(File("."), File("..")).firstOrNull {
            File(it, appUi).isDirectory && File(it, kit).isDirectory && File(it, core).isDirectory
        } ?: error("Could not locate both app UI and ui-kit source roots")
        val sources = listOf(appUi, kit, core).flatMap { directory ->
            File(repo, directory).walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        }
        val violations = sources.flatMap { file ->
            val path = file.relativeTo(repo).invariantSeparatorsPath
            if (nonCanvasScreens.any { path.startsWith("$appUi$it/") || path.startsWith("${kit}sublibs/$it/") }) {
                emptyList()
            } else {
                val text = file.readText()
                windowUse.findAll(text).mapNotNull { use ->
                    val component = use.groupValues[1].ifEmpty { use.groupValues[2] }
                    if (path == confirm && component == "AlertDialog") null
                    // V51 allow-list: transient long-press tooltips, only inside the shared icon button.
                    else if (path == core + "structure/SaltyPrimitives.kt" && component in setOf("TooltipBox", "PlainTooltip")) null
                    else "$path:${text.take(use.range.first).count { it == '\n' } + 1}: $component"
                }.toList() + if (path !in setOf(editor, confirm) && confirmCall.containsMatchIn(text)) {
                    listOf("$path: confirmation outside allow-list")
                } else emptyList()
            }
        }
        assertTrue(violations.joinToString("\n", prefix = "Forbidden editing overlays:\n"), violations.isEmpty())

        val screen = File(repo, editor).readText()
        assertEquals("Only rasterize or save-error recovery may request a confirmation", 2, confirmCall.findAll(screen).count())
        assertTrue(Regex("if \\(exitSaveError != null\\) \\{\\s*SaltyConfirmDialog\\(\\s*title = \"Save Error\"").containsMatchIn(screen))
        assertTrue(Regex("SaltyConfirmDialog\\(\\s*title = dlgTitle,\\s*message = dlgMessage,\\s*confirmText = \"Rasterize\"").containsMatchIn(screen))
        assertEquals("Only the shared confirmation may create a Material dialog", 1,
            Regex("\\bAlertDialog\\s*\\(").findAll(File(repo, confirm).readText()).count())
    }
}
