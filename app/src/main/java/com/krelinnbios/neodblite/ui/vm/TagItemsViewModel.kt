package com.krelinnbios.neodblite.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.data.model.PagedTagItems
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.data.model.TagItem
import com.krelinnbios.neodblite.data.model.category
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.ui.UiState
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** 某个标签下的全部条目（分页）。 */
class TagItemsViewModel : ViewModel() {
    private val repo = App.container.repository
    internal val pagination = ShelfPagination(viewModelScope)

    private var loadedUuid: String? = null
    private var category: Category? = null
    private var shelfType: ShelfType? = null

    fun loadOnce(uuid: String, category: Category?, shelfType: ShelfType? = null) {
        if (loadedUuid == uuid && this.category == category && this.shelfType == shelfType &&
            pagination.state.value !is UiState.Error
        ) return
        loadedUuid = uuid
        this.category = category
        this.shelfType = shelfType
        val markRequests = Mutex()
        pagination.reset { number ->
            val result = repo.tagItems(uuid, number).getOrThrow()
            // 并发读取标签分页时，每次只补取一页的个人标记。
            val marks = markRequests.withLock { loadMarks(result.membersIn(category), shelfType) }
            ShelfEntries(number, result.pages, marks)
        }
    }

    /** 标签接口只返回条目；补取个人标记后与普通书架共用完整行样式。 */
    private suspend fun loadMarks(members: List<TagItem>, shelfType: ShelfType?): List<MarkSchema> = coroutineScope {
        members.mapNotNull { it.item }.map { item ->
            async {
                val uuid = item.uuid?.takeIf { it.isNotBlank() }
                val mark = uuid?.let { repo.mark(it).getOrNull() }
                mark?.copy(item = mark.item ?: item) ?: MarkSchema(item = item)
            }
        }.awaitAll().filter { mark ->
            shelfType?.let { it.apiValue == mark.shelfType } ?: true
        }
    }
}

internal fun PagedTagItems.membersIn(category: Category?): List<TagItem> =
    if (category == null) data else data.filter { it.category == category }
