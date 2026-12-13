package com.motionssalt.saltyui.history

import kotlinx.serialization.Serializable
import java.util.UUID

/** Immutable documents may share unchanged structure across snapshots; this module stores references. */
@Serializable
data class ActionNode<D : Any>(
    val id: String = UUID.randomUUID().toString(),
    val description: String,
    val identity: ActionIdentity? = null,
    val parentId: String? = null,
    val childrenIds: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val snapshot: D? = null // Periodic or state snapshot for fast O(1) jumps
)

/**
 * Tree-based action and history manager.
 */
@Serializable
data class ActionTreeSnapshot<D : Any>(
    val rootNodeId: String = "root",
    val currentNodeId: String = "root",
    val nodes: Map<String, ActionNode<D>> = emptyMap(),
    val preferredChildren: Map<String, String> = emptyMap()
)

open class ActionTree<D : Any>(
    initialDocument: D,
    private val normalize: (D) -> D = { it },
    private val equivalent: (D, D) -> Boolean = { a, b -> a == b }
) {
    private val _nodes = mutableMapOf<String, ActionNode<D>>()
    val nodes: Map<String, ActionNode<D>> get() = _nodes

    var rootNodeId: String private set
    var currentNodeId: String private set

    // Cached states for each node
    private val documentStates = mutableMapOf<String, D>()
    private val preferredChildren = mutableMapOf<String, String>()

    private val initialState = normalize(initialDocument)

    init {
        val root = ActionNode<D>(
            id = "root",
            description = "Initial Project",
            identity = ActionIdentity("Initial", "Project"),
            parentId = null,
            snapshot = initialState
        )
        rootNodeId = root.id
        currentNodeId = root.id
        _nodes[root.id] = root
        documentStates[root.id] = initialState
    }

    val currentDocument: D
        get() = documentStates[currentNodeId] ?: _nodes[rootNodeId]?.snapshot ?: initialState

    /**
     * Records a per-property command that applies only its own mutation to currentDocument.
     * Guaranteed never to overwrite unrelated properties or use a stale document.
     */
    fun recordCommand(
        identity: ActionIdentity,
        mutation: (D) -> D
    ): ActionNode<D> {
        val base = currentDocument
        val updated = mutation(base)
        return recordActionWithIdentity(identity, updated)
    }

    fun recordActionWithIdentity(
        identity: ActionIdentity,
        newDocument: D
    ): ActionNode<D> {
        return recordAction(identity.toLabel(), newDocument, identity)
    }

    /**
     * Records a new action command and transitions the document.
     * If currentNode is not a leaf (e.g. after undo), creates a new branch!
     */
    fun recordAction(
        description: String,
        newDocument: D,
        identity: ActionIdentity? = null
    ): ActionNode<D> {
        val state = normalize(newDocument)
        if (equivalent(state, currentDocument)) {
            return _nodes.getValue(currentNodeId)
        }
        val newNodeId = UUID.randomUUID().toString()
        val parent = _nodes[currentNodeId]
        val resolvedIdentity = identity ?: ActionIdentity.inferFromDescription(description)
        val finalDescription = identity?.toLabel() ?: description

        val newNode = ActionNode<D>(
            id = newNodeId,
            description = finalDescription,
            identity = resolvedIdentity,
            parentId = currentNodeId,
            childrenIds = emptyList(),
            timestamp = System.currentTimeMillis(),
            snapshot = state
        )

        _nodes[newNodeId] = newNode
        documentStates[newNodeId] = state

        // Update parent's children list
        if (parent != null) {
            _nodes[parent.id] = parent.copy(childrenIds = parent.childrenIds + newNodeId)
            preferredChildren[parent.id] = newNodeId
        }

        currentNodeId = newNodeId
        return newNode
    }

    /**
     * Undoes to parent node on the active branch.
     */
    fun undo(): Boolean {
        val current = _nodes[currentNodeId] ?: return false
        val parentId = current.parentId ?: return false
        preferredChildren[parentId] = current.id
        currentNodeId = parentId
        return true
    }

    /**
     * Redoes along the most recently active child branch (including explicit jumps).
     */
    fun redo(): Boolean {
        val current = _nodes[currentNodeId] ?: return false
        if (current.childrenIds.isEmpty()) return false
        val nextId = preferredChildren[current.id]?.takeIf { it in current.childrenIds }
            ?: current.childrenIds.last()
        if (nextId !in _nodes) return false
        preferredChildren[current.id] = nextId
        currentNodeId = nextId
        return true
    }

    val canUndo: Boolean
        get() = _nodes[currentNodeId]?.parentId != null

    val canRedo: Boolean
        get() = _nodes[currentNodeId]?.childrenIds?.isNotEmpty() == true

    val undoActionName: String?
        get() {
            val node = _nodes[currentNodeId]?.takeIf { it.parentId != null } ?: return null
            return node.identity?.toLabel() ?: node.description
        }

    val redoActionName: String?
        get() {
            val current = _nodes[currentNodeId] ?: return null
            val nextId = preferredChildren[current.id]?.takeIf { it in current.childrenIds }
                ?: current.childrenIds.lastOrNull() ?: return null
            val nextNode = _nodes[nextId] ?: return null
            return nextNode.identity?.toLabel() ?: nextNode.description
        }

    /**
     * Jumps directly to ANY node across ANY branch in the tree.
     * Clipboard is untouched and survives!
     */
    fun jumpTo(nodeId: String): D? {
        val targetNode = _nodes[nodeId] ?: return null
        // Remember the entire visited path, not merely the target's direct parent.
        val visited = mutableSetOf<String>()
        var child = targetNode
        while (visited.add(child.id)) {
            val parentId = child.parentId ?: break
            val parent = _nodes[parentId] ?: break
            if (child.id in parent.childrenIds) preferredChildren[parentId] = child.id
            child = parent
        }
        currentNodeId = nodeId
        return documentStates[nodeId] ?: targetNode.snapshot
    }

    /**
     * Returns list of all branch tips (leaves) for tree visualization.
     */
    fun getBranchTips(): List<ActionNode<D>> {
        return _nodes.values.filter { it.childrenIds.isEmpty() }
    }

    /**
     * Reconstructs the path from root to current node.
     */
    fun getCurrentBranchPath(): List<ActionNode<D>> {
        val path = mutableListOf<ActionNode<D>>()
        var curr: ActionNode<D>? = _nodes[currentNodeId]
        val visited = mutableSetOf<String>()
        while (curr != null && visited.add(curr.id)) {
            path.add(0, curr)
            curr = curr.parentId?.let { _nodes[it] }
        }
        return path
    }

    fun toSnapshot(): ActionTreeSnapshot<D> {
        return ActionTreeSnapshot<D>(
            rootNodeId = rootNodeId,
            currentNodeId = currentNodeId,
            nodes = _nodes.toMap(),
            preferredChildren = preferredChildren.toMap()
        )
    }

    protected fun restore(snapshot: ActionTreeSnapshot<D>, fallbackDocument: D) {
        if (snapshot.nodes.isNotEmpty()) {
            _nodes.clear()
            documentStates.clear()
            preferredChildren.clear()
            _nodes.putAll(snapshot.nodes.mapValues { (_, node) ->
                node.copy(snapshot = node.snapshot?.let { normalize(it) })
            })
            rootNodeId = snapshot.rootNodeId
            currentNodeId = snapshot.currentNodeId
            preferredChildren.putAll(snapshot.preferredChildren.filter { (parent, child) ->
                child in (_nodes[parent]?.childrenIds ?: emptyList())
            })
            for ((id, node) in _nodes) {
                node.snapshot?.let { documentStates[id] = it }
            }
            if (!documentStates.containsKey(currentNodeId)) {
                documentStates[currentNodeId] = normalize(fallbackDocument)
            }
        }
    }

    companion object {
        fun <D : Any> fromSnapshot(
            snapshot: ActionTreeSnapshot<D>,
            fallbackDocument: D,
            normalize: (D) -> D = { it },
            equivalent: (D, D) -> Boolean = { a, b -> a == b },
        ): ActionTree<D> = ActionTree(fallbackDocument, normalize, equivalent).also {
            it.restore(snapshot, fallbackDocument)
        }
    }
}
