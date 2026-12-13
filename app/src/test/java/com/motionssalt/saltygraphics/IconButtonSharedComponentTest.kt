package com.motionssalt.saltygraphics

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/** V51 lint: every icon-only button must come from the shared component (SaltyIconButton / SaltyTooltipIconButton), so it gets the long-press tooltip. */
class IconButtonSharedComponentTest {
    private val roots = listOf("app/src/main", "ui-kit/src/main", "libs/ui-core/src/main")
    private val allowed = "libs/ui-core/src/main/java/com/motionssalt/saltygraphics/uikit/structure/SaltyPrimitives.kt"
    private val rawCall = Regex("(?<![A-Za-z.])IconButton\\s*\\(")
    private val rawImport = Regex("^\\s*import\\s+androidx\\.compose\\.material3\\.IconButton\\s*$", RegexOption.MULTILINE)

    @Test fun noRawIconButtonOutsideTheSharedComponent() {
        val repo = sequenceOf(File("."), File("..")).firstOrNull { r -> roots.all { File(r, it).isDirectory } }
            ?: error("source roots not found")
        val bad = roots.flatMap { root ->
            File(repo, root).walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        }.mapNotNull { f ->
            val path = f.relativeTo(repo).invariantSeparatorsPath
            if (path == allowed) return@mapNotNull null
            val t = f.readText()
            if (rawCall.containsMatchIn(t) || rawImport.containsMatchIn(t)) path else null
        }
        assertTrue("Raw IconButton used outside the shared component: $bad", bad.isEmpty())
    }
}
