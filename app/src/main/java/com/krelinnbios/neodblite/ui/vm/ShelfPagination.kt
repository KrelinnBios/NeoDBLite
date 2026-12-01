package com.krelinnbios.neodblite.ui.vm

import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.friendlyMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

internal data class ShelfEntries(
    val number: Int,
    val totalPages: Int,
    val marks: List<MarkSchema>,
    val allMarks: List<MarkSchema>? = null
)

/** 普通书架和标签列表共用翻页、原位刷新和全量搜索行为。 */
internal class ShelfPagination(private val scope: CoroutineScope) {
    private val _state = MutableStateFlow<UiState<ShelfEntries>>(UiState.Loading)
    val state = _state.asStateFlow()

    private val _loadingPage = MutableStateFlow(false)
    val loadingPage = _loadingPage.asStateFlow()

    private val _loadingAll = MutableStateFlow(false)
    val loadingAll = _loadingAll.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors = _errors.asSharedFlow()

    private var fetchPage: (suspend (Int) -> ShelfEntries)? = null
    private var pageJob: Job? = null
    private var requestedPage = 1
    private var allJob: Job? = null
    private var needsAll = false
    private var loadedAll = false
    private val current get() = (_state.value as? UiState.Success)?.data

    fun reset(fetchPage: suspend (Int) -> ShelfEntries) {
        this.fetchPage = fetchPage
        _state.value = UiState.Loading
        loadPage(1)
    }

    fun refresh() = loadPage(requestedPage)

    fun turnPage(number: Int) {
        val page = current ?: return
        if (_loadingPage.value || number == page.number || number !in 1..page.totalPages) return
        loadPage(number)
    }

    fun setNeedsAll(enabled: Boolean) {
        if (!enabled && !needsAll) return
        needsAll = enabled
        if (enabled) {
            if (!_loadingPage.value && !_loadingAll.value && !loadedAll) current?.let { loadAll(it) }
        } else {
            stopLoadingAll()
            current?.let { _state.value = UiState.Success(it.copy(allMarks = null)) }
        }
    }

    private fun loadPage(number: Int) {
        val fetch = fetchPage ?: return
        requestedPage = number
        pageJob?.cancel()
        stopLoadingAll()
        if (current == null) _state.value = UiState.Loading
        _loadingPage.value = true
        pageJob = scope.launch {
            try {
                var page = fetch(number)
                // 删除或移走末页最后一项时，回退到仍然存在的最后一页。
                while (page.number > page.totalPages.coerceAtLeast(1)) {
                    page = fetch(page.totalPages.coerceAtLeast(1))
                }
                ensureActive()
                requestedPage = page.number
                page = page.copy(allMarks = current?.allMarks)
                _state.value = UiState.Success(page)
                if (needsAll) loadAll(page)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                requestedPage = current?.number ?: 1
                if (current == null) {
                    _state.value = UiState.Error(e.friendlyMessage())
                } else {
                    _errors.tryEmit(e.friendlyMessage())
                    if (needsAll && current?.allMarks == null) current?.let { loadAll(it) }
                }
            } finally {
                if (isActive) _loadingPage.value = false
            }
        }
    }

    private fun stopLoadingAll() {
        allJob?.cancel()
        _loadingAll.value = false
        loadedAll = false
    }

    private fun loadAll(page: ShelfEntries) {
        val fetch = fetchPage ?: return
        if (page.totalPages <= 1) {
            loadedAll = true
            _state.value = UiState.Success(page.copy(allMarks = page.marks))
            return
        }
        _loadingAll.value = true
        allJob = scope.launch {
            try {
                val marks = mutableListOf<MarkSchema>()
                supervisorScope {
                    val remaining = (1..page.totalPages).filter { it != page.number }
                        .associateWith { number -> async { fetch(number).marks } }
                    for (number in 1..page.totalPages) {
                        marks.addAll(remaining[number]?.await() ?: page.marks)
                        ensureActive()
                        // 首次展开时逐页显示，刷新时保留旧结果直至新结果齐全。
                        if (page.allMarks == null && number < page.totalPages) {
                            _state.value = UiState.Success(page.copy(allMarks = marks.toList()))
                        }
                    }
                }
                ensureActive()
                loadedAll = true
                _state.value = UiState.Success(page.copy(allMarks = marks.toList()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                _errors.tryEmit(e.friendlyMessage())
            } finally {
                if (isActive) _loadingAll.value = false
            }
        }
    }
}
