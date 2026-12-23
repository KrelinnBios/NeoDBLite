package com.krelinnbios.neodblite.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.friendlyMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {
    private val repo = App.container.repository
    private val historyStore = App.container.searchHistory

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _history = MutableStateFlow(historyStore.load())
    val history: StateFlow<List<String>> = _history.asStateFlow()

    /** null 表示全部类目。 */
    private val _category = MutableStateFlow<Category?>(null)
    val category: StateFlow<Category?> = _category.asStateFlow()

    private val _state = MutableStateFlow<UiState<List<MarkSchema>>?>(null)
    val state: StateFlow<UiState<List<MarkSchema>>?> = _state.asStateFlow()

    private var page = 1
    private var pages = 1
    private val accumulated = mutableListOf<MarkSchema>()

    /** 请求序号：每次新的搜索、刷新或重置 +1；在途回包序号落后即整体丢弃，避免旧结果覆盖新状态。 */
    private var epoch = 0
    private var searchJob: Job? = null
    private val markJobs = mutableSetOf<Job>()

    private fun cancelInFlight() {
        searchJob?.cancel()
        searchJob = null
        markJobs.forEach { it.cancel() }
        markJobs.clear()
        _refreshing.value = false
    }

    private val _loadingMore = MutableStateFlow(false)
    val loadingMore: StateFlow<Boolean> = _loadingMore.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    /** 从入口打开新的搜索界面前调用：清掉上次残留的关键词和结果，回到未搜索的初始状态。 */
    fun resetForNewScreen() {
        resetResults()
        _query.value = ""
    }

    /** 清空当前结果状态，并作废仍在途的旧回包。 */
    private fun resetResults() {
        epoch++
        cancelInFlight()
        page = 1
        pages = 1
        accumulated.clear()
        _state.value = null
    }

    /** 下拉刷新：重跑当前关键词第一页，保留旧结果直到成功。 */
    fun refresh() {
        val q = _query.value.trim()
        if (q.isBlank() || _refreshing.value) return
        val requestEpoch = ++epoch
        cancelInFlight()
        _refreshing.value = true
        searchJob = viewModelScope.launch {
            val result = repo.search(q, _category.value, 1)
            _refreshing.value = false
            if (requestEpoch != epoch) return@launch
            result
                .onSuccess {
                    page = 1
                    pages = it.pages
                    accumulated.clear()
                    appendUnique(it.data.map { item -> MarkSchema(item = item) })
                    _state.value = UiState.Success(accumulated.toList())
                    enrichMarks(it.data, requestEpoch)
                }
                .onFailure {
                    if (requestEpoch != epoch) return@onFailure
                    if (_state.value !is UiState.Success) _state.value = UiState.Error(it.friendlyMessage())
                }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
        if (value.isBlank()) resetResults()
    }

    fun selectCategory(category: Category?) {
        if (_category.value == category) return
        _category.value = category
        if (_query.value.isNotBlank()) submit()
    }

    /** 点击历史项：填入并立即搜索。 */
    fun searchFor(query: String) {
        _query.value = query
        submit()
    }

    fun removeHistory(query: String) {
        _history.value = historyStore.remove(query)
    }

    fun clearHistory() {
        historyStore.clear()
        _history.value = emptyList()
    }

    fun submit() {
        val q = _query.value.trim()
        if (q.isBlank()) return
        _history.value = historyStore.add(q)
        page = 1
        accumulated.clear()
        _state.value = UiState.Loading
        val requestEpoch = ++epoch
        cancelInFlight()
        searchJob = viewModelScope.launch {
            val result = repo.search(q, _category.value, page)
            if (requestEpoch != epoch) return@launch
            result
                .onSuccess {
                    pages = it.pages
                    appendUnique(it.data.map { item -> MarkSchema(item = item) })
                    _state.value = UiState.Success(accumulated.toList())
                    enrichMarks(it.data, requestEpoch)
                }
                .onFailure {
                    if (requestEpoch != epoch) return@onFailure
                    _state.value = UiState.Error(it.friendlyMessage())
                }
        }
    }

    fun loadMore() {
        if (_loadingMore.value || page >= pages) return
        val q = _query.value.trim().ifBlank { return }
        _loadingMore.value = true
        val requestEpoch = epoch
        viewModelScope.launch {
            val result = repo.search(q, _category.value, page + 1)
            _loadingMore.value = false
            if (requestEpoch != epoch) return@launch
            result.onSuccess {
                page += 1
                pages = it.pages
                appendUnique(it.data.map { item -> MarkSchema(item = item) })
                _state.value = UiState.Success(accumulated.toList())
                enrichMarks(it.data, requestEpoch)
            }
        }
    }

    private fun enrichMarks(items: List<ItemBrief>, requestEpoch: Int) {
        if (items.isEmpty()) return
        lateinit var job: Job
        job = viewModelScope.launch {
            try {
                val enriched = loadMarks(items)
                if (requestEpoch != epoch) return@launch
                val byKey = enriched.associateBy(::itemKey)
                var changed = false
                for (index in accumulated.indices) {
                    val existing = accumulated[index]
                    val updated = byKey[itemKey(existing)] ?: continue
                    if (updated != existing) {
                        accumulated[index] = updated
                        changed = true
                    }
                }
                if (changed) {
                    _state.value = UiState.Success(accumulated.toList())
                }
            } finally {
                markJobs.remove(job)
            }
        }
        markJobs.add(job)
    }

    val canLoadMore: Boolean get() = page < pages

    /** 某些实例的分页结果可能重复返回同一条目，搜索结果中只保留一份。 */
    private fun appendUnique(items: List<MarkSchema>) {
        val existing = accumulated.mapTo(mutableSetOf(), ::itemKey)
        items.forEach { mark ->
            if (existing.add(itemKey(mark))) accumulated += mark
        }
    }

    private fun itemKey(mark: MarkSchema): String {
        val item = mark.item
        return item?.uuid?.takeIf { it.isNotBlank() }
            ?: item?.fetchPath?.takeIf { it.isNotBlank() }
            ?: "${item?.category ?: item?.type}:${item?.bestTitle}"
    }

    /** 搜索接口不含个人标记；逐条补取后与书架共用 MarkRow 样式，未标记的条目保留 item。 */
    private suspend fun loadMarks(items: List<ItemBrief>): List<MarkSchema> = coroutineScope {
        items.map { item ->
            async {
                val uuid = item.uuid?.takeIf { it.isNotBlank() }
                val mark = uuid?.let { repo.mark(it).getOrNull() }
                mark?.copy(item = mark.item ?: item) ?: MarkSchema(item = item)
            }
        }.awaitAll()
    }
}
