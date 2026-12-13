package com.motionssalt.saltyui.scaffold

import androidx.compose.runtime.Composable

/**
 * Library components a feature may reference by id (control type LIBRARY_COMPONENT). A component
 * is registered once by the library, never by feature code, so layouts stay in the library.
 */
class LibraryComponentRegistry {
    fun interface Renderer {
        @Composable
        fun Render(label: String, current: Any?, onPreview: (Any?) -> Unit, onCommit: (Any?) -> Unit)
    }

    private val renderers = LinkedHashMap<String, Renderer>()

    fun register(id: String, renderer: Renderer) {
        require(id.isNotBlank()) { "Component id is required" }
        renderers[id] = renderer
    }

    fun contains(id: String): Boolean = renderers.containsKey(id)
    fun ids(): Set<String> = renderers.keys.toSet()
    internal fun get(id: String): Renderer? = renderers[id]

    companion object { val Default = LibraryComponentRegistry() }
}
