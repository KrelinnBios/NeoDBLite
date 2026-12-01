package com.krelinnbios.neodblite.ui.vm

import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.data.model.PagedMarks
import com.krelinnbios.neodblite.data.model.PagedTagItems
import com.krelinnbios.neodblite.data.model.TagItem
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ShelfTagCategoryTest {
    private val tv = TagItem(ItemBrief(uuid = "tv", category = "tv"))
    private val game = TagItem(ItemBrief(uuid = "game", type = "game"))
    private val anotherGame = TagItem(ItemBrief(uuid = "second", category = "game"))

    @Test
    fun countsTagsAcrossAllPagesOfTheSelectedShelf() = runBlocking {
        val pages = listOf(
            PagedMarks(listOf(mark("first", "BDSM"), mark("second", "BDSM", "GL")), pages = 2),
            PagedMarks(listOf(mark("third", "BDSM"), mark("fourth", "GL")), pages = 2)
        )
        assertEquals(mapOf("BDSM" to 3, "GL" to 2), countShelfTags { pages[it - 1] })
    }

    @Test
    fun countsAnItemOncePerTagEvenIfPaginationReturnsItTwice() = runBlocking {
        val repeated = mark("first", "BDSM", "BDSM")
        val pages = listOf(
            PagedMarks(listOf(repeated, MarkSchema(tags = listOf("GL"))), pages = 2),
            PagedMarks(listOf(repeated, mark("second", "GL")), pages = 2)
        )
        assertEquals(mapOf("BDSM" to 1, "GL" to 1), countShelfTags { pages[it - 1] })
    }

    @Test
    fun includesUnknownAndMissingCategoriesWhenCategoryIsNotSelected() {
        val members = listOf(TagItem(ItemBrief(category = "unknown")), TagItem(ItemBrief()), TagItem())
        val page = PagedTagItems(members, pages = 1)
        assertEquals(members, page.membersIn(null))
    }

    @Test
    fun selectedCategoryFiltersMembersInServerOrder() {
        val page = PagedTagItems(listOf(anotherGame, tv, game))
        assertEquals(listOf(anotherGame, game), page.membersIn(Category.GAME))
        assertEquals(emptyList<TagItem>(), page.membersIn(Category.BOOK))
    }

    private fun mark(uuid: String, vararg tags: String) =
        MarkSchema(item = ItemBrief(uuid = uuid), tags = tags.toList())
}
