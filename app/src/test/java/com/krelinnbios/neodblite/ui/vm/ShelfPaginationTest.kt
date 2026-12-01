package com.krelinnbios.neodblite.ui.vm

import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.ui.UiState
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShelfPaginationTest {
    @Test
    fun turnsPagesOnlyOnRequestWithoutAppending() = runBlocking {
        val pagination = ShelfPagination(this)
        val requested = mutableListOf<Int>()
        pagination.reset { page ->
            requested += page
            ShelfEntries(page, 2, listOf(mark(page)))
        }

        pagination.awaitIdle()
        assertEquals(listOf(1), requested)
        pagination.turnPage(0)
        pagination.turnPage(2)
        pagination.awaitIdle()
        assertEquals(ShelfEntries(2, 2, listOf(mark(2))), pagination.currentPage())
        pagination.turnPage(3)
        pagination.turnPage(1)
        pagination.awaitIdle()
        assertEquals(listOf(1, 2, 1), requested)
    }

    @Test
    fun jumpsDirectlyToTheSelectedPage() = runBlocking {
        val pagination = ShelfPagination(this)
        val requested = mutableListOf<Int>()
        pagination.reset { page ->
            requested += page
            ShelfEntries(page, 8, listOf(mark(page)))
        }
        pagination.awaitIdle()
        pagination.turnPage(7)
        pagination.awaitIdle()

        assertEquals(listOf(1, 7), requested)
        assertEquals(ShelfEntries(7, 8, listOf(mark(7))), pagination.currentPage())
    }

    @Test
    fun refreshingKeepsCurrentPageVisibleUntilUpdatedRatingArrives() = runBlocking {
        val pagination = ShelfPagination(this)
        val updated = CompletableDeferred<ShelfEntries>()
        var refreshing = false
        pagination.reset { page ->
            if (refreshing) updated.await() else ShelfEntries(page, 2, listOf(mark(page)))
        }
        pagination.awaitIdle()
        pagination.turnPage(2)
        pagination.awaitIdle()

        refreshing = true
        pagination.refresh()
        assertTrue(pagination.loadingPage.value)
        assertEquals(2, pagination.currentPage().number)
        assertNull(pagination.currentPage().marks.single().ratingGrade)
        updated.complete(ShelfEntries(2, 2, listOf(mark(2, rating = 9))))
        pagination.awaitIdle()
        assertEquals(ShelfEntries(2, 2, listOf(mark(2, rating = 9))), pagination.currentPage())
    }

    @Test
    fun failedPageRequestKeepsListAndCanBeRetried() = runBlocking {
        val pagination = ShelfPagination(this)
        var fail = true
        pagination.reset { page ->
            if (page == 2 && fail) throw IOException("离线")
            ShelfEntries(page, 2, listOf(mark(page)))
        }
        pagination.awaitIdle()
        pagination.turnPage(2)
        pagination.awaitIdle()
        assertEquals(ShelfEntries(1, 2, listOf(mark(1))), pagination.currentPage())

        fail = false
        pagination.turnPage(2)
        pagination.awaitIdle()
        assertEquals(2, pagination.currentPage().number)
    }

    @Test
    fun saveRefreshDuringPageTurnKeepsRequestedDestination() = runBlocking {
        val pagination = ShelfPagination(this)
        val pending = CompletableDeferred<ShelfEntries>()
        var pageTwoRequests = 0
        pagination.reset { page ->
            if (page == 2 && ++pageTwoRequests == 1) pending.await()
            else ShelfEntries(page, 2, listOf(mark(page)))
        }
        pagination.awaitIdle()
        pagination.turnPage(2)
        yield()
        pagination.refresh()
        pagination.awaitIdle()
        assertEquals(2, pageTwoRequests)
        assertEquals(2, pagination.currentPage().number)
    }

    @Test
    fun refreshFallsBackWhenLastPageDisappears() = runBlocking {
        val pagination = ShelfPagination(this)
        var pages = 2
        pagination.reset { page ->
            ShelfEntries(page, pages, listOfNotNull(mark(page).takeIf { page <= pages }))
        }
        pagination.awaitIdle()
        pagination.turnPage(2)
        pagination.awaitIdle()

        pages = 1
        pagination.refresh()
        pagination.awaitIdle()
        assertEquals(ShelfEntries(1, 1, listOf(mark(1))), pagination.currentPage())
    }

    @Test
    fun allPagesStayInServerOrderWithoutChangingCurrentPage() = runBlocking {
        val pagination = ShelfPagination(this)
        pagination.reset { page -> ShelfEntries(page, 3, listOf(mark(page))) }
        pagination.awaitIdle()
        pagination.turnPage(2)
        pagination.awaitIdle()

        pagination.setNeedsAll(true)
        withTimeout(5_000) { pagination.loadingAll.first { !it } }
        val page = pagination.currentPage()
        assertEquals(2, page.number)
        assertEquals(listOf(mark(2)), page.marks)
        assertEquals((1..3).map { mark(it) }, page.allMarks)

        pagination.setNeedsAll(false)
        assertFalse(pagination.loadingAll.value)
        assertNull(pagination.currentPage().allMarks)
    }

    @Test
    fun refreshingSearchKeepsAllResultsUntilReplacementIsReady() = runBlocking {
        val pagination = ShelfPagination(this)
        val secondPage = CompletableDeferred<ShelfEntries>()
        var refreshing = false
        pagination.reset { page ->
            if (page == 2 && refreshing) secondPage.await() else ShelfEntries(page, 2, listOf(mark(page)))
        }
        pagination.awaitIdle()
        pagination.setNeedsAll(true)
        withTimeout(5_000) { pagination.loadingAll.first { !it } }

        refreshing = true
        pagination.refresh()
        pagination.awaitIdle()
        assertEquals(listOf(mark(1), mark(2)), pagination.currentPage().allMarks)
        secondPage.complete(ShelfEntries(2, 2, listOf(mark(2, rating = 9))))
        withTimeout(5_000) { pagination.loadingAll.first { !it } }
        assertEquals(listOf(mark(1), mark(2, rating = 9)), pagination.currentPage().allMarks)
    }

    @Test
    fun changingFiltersCancelsInFlightRefresh() = runBlocking {
        val pagination = ShelfPagination(this)
        val pending = CompletableDeferred<ShelfEntries>()
        var refreshing = false
        pagination.reset { page ->
            if (refreshing) pending.await() else ShelfEntries(page, 2, listOf(mark(page)))
        }
        pagination.awaitIdle()
        refreshing = true
        pagination.refresh()
        yield()
        pagination.reset { page -> ShelfEntries(page, 1, listOf(mark(3))) }
        pagination.awaitIdle()
        pending.complete(ShelfEntries(1, 2, listOf(mark(1, rating = 9))))
        assertEquals(ShelfEntries(1, 1, listOf(mark(3))), pagination.currentPage())
    }

    private suspend fun ShelfPagination.awaitIdle() {
        withTimeout(5_000) { loadingPage.first { !it } }
    }

    private fun ShelfPagination.currentPage() = (state.value as UiState.Success).data

    private fun mark(number: Int, rating: Int? = null) =
        MarkSchema(item = ItemBrief(uuid = "$number"), ratingGrade = rating)
}
