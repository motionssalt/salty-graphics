package com.motionssalt.saltyui.history

import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class SharedHistoryTest {
    @Test fun repeatedBranchSwitchSurvivesSerializationAndLaysOutBothTips() {
        val tree = ActionTree("start")
        val first = tree.recordAction("First", "one")
        val old = tree.recordAction("Old branch", "old")
        assertTrue(tree.undo())
        val fresh = tree.recordAction("New branch", "new")
        assertEquals(setOf(old.id, fresh.id), tree.getBranchTips().map { it.id }.toSet())
        assertEquals("old", tree.jumpTo(old.id))
        val serializer = ActionTreeSnapshot.serializer(kotlinx.serialization.serializer<String>())
        val stored = Json.encodeToString(serializer, tree.toSnapshot())
        val loaded = ActionTree.fromSnapshot(Json.decodeFromString(serializer, stored), "unused")
        assertTrue(loaded.undo())
        assertEquals(first.id, loaded.currentNodeId)
        assertTrue(loaded.redo())
        assertEquals("old", loaded.currentDocument)
        val graph = HistoryGraphCalculator.computeGraph(loaded.nodes, loaded.rootNodeId, loaded.currentNodeId)
        assertTrue(graph.nodes.single { it.node.id == first.id }.isBranchPoint)
        assertTrue(graph.nodes.single { it.node.id == old.id }.isCurrent)
        assertTrue(graph.nodes.single { it.node.id == fresh.id }.isUndone)
    }

    @Test fun equivalentUpdatesDoNotRecordANode() {
        val tree = ActionTree(" start ", normalize = String::trim, equivalent = String::equals)
        assertEquals(tree.rootNodeId, tree.recordAction("No change", "start").id)
        assertFalse(tree.canUndo)
    }
}
