package com.krelinnbios.neodblite.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.MarkInRequest
import com.krelinnbios.neodblite.data.model.PagedMarks
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.data.model.Tag
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.global.MarkEventBus
import com.krelinnbios.neodblite.ui.friendlyMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class ShelfViewModel : ViewModel() {
    private val repo = App.container.repository

    private val _shelfType = MutableStateFlow(ShelfType.WISHLIST)
    val shelfType: StateFlow<ShelfType> = _shelfType.asStateFlow()

    private val _category = MutableStateFlow<Category?>(null)
    val category: StateFlow<Category?> = _category.asStateFlow()

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()
    internal val pagination = ShelfPagination(viewModelScope)

    data class TagMenuState(val tags: List<Tag> = emptyList(), val loading: Boolean = true, val failed: Boolean = false)

    private val _userTags = MutableStateFlow(TagMenuState())
    val userTags = _userTags.asStateFlow()

    private val _categoryCounts = MutableStateFlow<Map<Category, Int>>(emptyMap())
    val categoryCounts: StateFlow<Map<Category, Int>> = _categoryCounts.asStateFlow()

    private var initialized = false
    private var tagsJob: Job? = null
    private var categoryCountsJob: Job? = null
    private var categoryCountsLoadingType: ShelfType? = null
    private val categoryCountsCache = mutableMapOf<ShelfType, Map<Category, Int>>()
    private val tagCounts = mutableMapOf<Pair<ShelfType, Category?>, Map<String, Int>>()

    fun ensureLoaded() {
        if (initialized) return
        initialized = true
        loadShelf()
    }

    fun closeTagMenu() {
        tagsJob?.cancel()
        tagsJob = null
    }

    fun invalidateTagCounts() {
        tagCounts.clear()
        if (tagsJob != null) loadTags()
    }

    fun loadTags() {
        tagsJob?.cancel()
        val type = _shelfType.value
        val category = _category.value
        val filter = type to category
        _userTags.value = TagMenuState()
        tagsJob = viewModelScope.launch {
            try {
                supervisorScope {
                    val counts = async {
                        tagCounts[filter] ?: countShelfTags { number ->
                            repo.shelf(type, category, number).getOrThrow()
                        }
                    }
                    val tags = repo.allMyTags().getOrThrow()

                    val sorted = tags.filter { !it.uuid.isNullOrBlank() && it.bestTitle.isNotBlank() }
                        .sortedBy { it.bestTitle }
                    if (category == null) {
                        _userTags.value = TagMenuState(sorted.map { it.copy(itemCount = null) })
                    }
                    val totals = counts.await()
                    ensureActive()
                    tagCounts[filter] = totals
                    val visible = sorted.mapNotNull { tag ->
                        val count = totals[tag.bestTitle] ?: 0
                        tag.copy(itemCount = count).takeIf { count > 0 || category == null }
                    }
                    _userTags.value = TagMenuState(visible, loading = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                _userTags.value = _userTags.value.copy(loading = false, failed = true)
            }
        }
    }

    fun loadCategoryCounts(force: Boolean = false) {
        val type = _shelfType.value
        if (!force) {
            categoryCountsCache[type]?.let {
                _categoryCounts.value = it
                return
            }
            if (categoryCountsJob?.isActive == true && categoryCountsLoadingType == type) return
        }
        categoryCountsJob?.cancel()
        categoryCountsLoadingType = type
        categoryCountsJob = viewModelScope.launch {
            val counts = Category.entries
                .map { category ->
                    async { category to repo.shelf(type, category, 1).getOrNull()?.count }
                }
                .awaitAll()
                .mapNotNull { (category, count) -> count?.let { category to it } }
                .toMap()
            if (counts.size == Category.entries.size) {
                categoryCountsCache[type] = counts
            }
            if (_shelfType.value == type) _categoryCounts.value = counts
            if (categoryCountsLoadingType == type) categoryCountsLoadingType = null
        }
    }

    fun refresh() {
        categoryCountsCache.clear()
        categoryCountsJob?.cancel()
        categoryCountsLoadingType = null
        _categoryCounts.value = emptyMap()
        repo.invalidateTagsCache()
        invalidateTagCounts()
        if (initialized) pagination.refresh()
    }

    fun selectShelf(type: ShelfType) {
        if (initialized && _shelfType.value == type) return
        val changed = _shelfType.value != type
        initialized = true
        _shelfType.value = type
        if (changed) {
            categoryCountsJob?.cancel()
            categoryCountsLoadingType = null
            _categoryCounts.value = categoryCountsCache[type].orEmpty()
        }
        loadShelf()
    }

    fun selectCategory(category: Category?) {
        if (_category.value == category) return
        _category.value = category
        loadShelf()
    }

    private fun loadShelf() {
        val type = _shelfType.value
        val category = _category.value
        pagination.reset { number ->
            val result = repo.shelf(type, category, number).getOrThrow()
            ShelfEntries(number, result.pages, result.data)
        }
    }

    fun saveMark(
        uuid: String,
        request: MarkInRequest,
        savedMessage: String = "已保存",
        onSuccess: (() -> Unit)? = null
    ) {
        if (uuid.isBlank()) return
        viewModelScope.launch {
            repo.postMark(uuid, request)
                .onSuccess {
                    _toast.value = savedMessage
                    refresh()
                    MarkEventBus.markDirty()
                    onSuccess?.invoke()
                }
                .onFailure { _toast.value = it.friendlyMessage() }
        }
    }

    fun deleteMark(
        uuid: String,
        deletedMessage: String = "已删除标记",
        onSuccess: (() -> Unit)? = null
    ) {
        if (uuid.isBlank()) return
        viewModelScope.launch {
            repo.deleteMark(uuid)
                .onSuccess {
                    _toast.value = deletedMessage
                    refresh()
                    MarkEventBus.markDirty()
                    onSuccess?.invoke()
                }
                .onFailure { _toast.value = it.friendlyMessage() }
        }
    }

    fun consumeToast() {
        _toast.value = null
    }
}

/** 统计当前书架的标记标签，分批读取后即可释放各页条目。 */
internal suspend fun countShelfTags(loadPage: suspend (Int) -> PagedMarks): Map<String, Int> = coroutineScope {
    val counts = mutableMapOf<String, Int>()
    val countedItems = mutableSetOf<String>()
    fun count(page: PagedMarks) {
        for (mark in page.data) {
            val uuid = mark.item?.uuid?.takeIf { it.isNotBlank() } ?: continue
            if (!countedItems.add(uuid)) continue
            for (tag in mark.tags.distinct()) {
                counts[tag] = counts.getOrDefault(tag, 0) + 1
            }
        }
    }

    val firstPage = loadPage(1)
    count(firstPage)
    for (batch in (2..firstPage.pages).chunked(4)) {
        batch.map { number -> async { loadPage(number) } }
            .awaitAll()
            .forEach(::count)
    }
    counts
}
