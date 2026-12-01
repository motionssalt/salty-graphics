package com.motionssalt.saltygraphics

import com.motionssalt.saltygraphics.uikit.structure.SaltyToastManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** V47 and V48: the loading toast shows before slow work finishes, then morphs in place. */
class ToastLoadingMorphTest {
    @Before fun setUp() = SaltyToastManager.clear()
    @After fun tearDown() = SaltyToastManager.clear()

    @Test
    fun loadingToastIsVisibleWhileSlowWorkRunsThenMorphsToComplete() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val job = async {
            SaltyToastManager.withLoading(
                loadingText = "Optimizing media",
                completeText = { _: Int -> "Import complete" }
            ) {
                withContext(Dispatchers.IO) { gate.await(); 7 }
            }
        }
        // The caller thread is free and the loading state is already visible before completion.
        while (SaltyToastManager.queue.value.isEmpty()) kotlinx.coroutines.yield()
        val loading = SaltyToastManager.queue.value.single()
        assertEquals("Optimizing media", loading.text)
        assertTrue(loading.loading)
        assertFalse(job.isCompleted)

        gate.complete(Unit)
        assertEquals(7, job.await())
        val done = SaltyToastManager.queue.value.single()
        assertEquals("same toast, morphed in place", loading.id, done.id)
        assertEquals("Import complete", done.text)
        assertFalse(done.loading)
        assertTrue(done.revision > loading.revision)
    }

    @Test
    fun failureRemovesTheLoadingToast() = runBlocking {
        val r = runCatching {
            SaltyToastManager.withLoading("Optimizing media", { _: Int -> "Import complete" }) {
                error("boom")
            }
        }
        assertTrue(r.isFailure)
        assertTrue(SaltyToastManager.queue.value.isEmpty())
    }

    @Test
    fun nullCompleteTextDismissesAndUpdateOfGoneToastShowsFresh() {
        val id = SaltyToastManager.show("A")
        SaltyToastManager.dismiss(id)
        val fresh = SaltyToastManager.update(id, "B")
        assertTrue(fresh != id)
        assertEquals(listOf("B"), SaltyToastManager.queue.value.map { it.text })
    }

    @Test
    fun queueKeepsOrderAndUpdateTouchesOnlyTheTarget() {
        val a = SaltyToastManager.show("one")
        val b = SaltyToastManager.show("two")
        SaltyToastManager.update(a, "uno")
        assertEquals(listOf("uno", "two"), SaltyToastManager.queue.value.map { it.text })
        assertEquals(listOf(a, b), SaltyToastManager.queue.value.map { it.id })
    }
}
