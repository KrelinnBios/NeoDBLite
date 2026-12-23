package com.krelinnbios.neodblite.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.friendlyMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 首页信息流：两个全局入口在类目按钮之前。 */
sealed interface DiscoverFeed {
    data object TrendingNow : DiscoverFeed
    data object ForYou : DiscoverFeed
    data class CategoryFeed(val category: Category) : DiscoverFeed
}

class DiscoverViewModel : ViewModel() {
    private val repo = App.container.repository

    private val _feed = MutableStateFlow<DiscoverFeed>(DiscoverFeed.TrendingNow)
    val feed: StateFlow<DiscoverFeed> = _feed.asStateFlow()

    private val _state = MutableStateFlow<UiState<List<ItemBrief>>>(UiState.Loading)
    val state: StateFlow<UiState<List<ItemBrief>>> = _state.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val feedCache = mutableMapOf<DiscoverFeed, List<ItemBrief>>()
    private var loadJob: Job? = null

    init {
        load()
    }

    /** 下拉刷新：保留当前列表，仅在成功后整体替换；失败不清空已有内容。 */
    fun refresh(clearCache: Boolean = false) {
        if (clearCache) feedCache.clear()
        if (_refreshing.value) return
        val targetFeed = _feed.value
        _refreshing.value = true
        viewModelScope.launch {
            loadData(targetFeed)
                .onSuccess {
                    feedCache[targetFeed] = it
                    if (_feed.value == targetFeed) _state.value = UiState.Success(it)
                }
                .onFailure {
                    if (_feed.value == targetFeed && _state.value !is UiState.Success) {
                        _state.value = UiState.Error(it.friendlyMessage())
                    }
                }
            _refreshing.value = false
        }
    }

    fun selectFeed(feed: DiscoverFeed) {
        if (_feed.value == feed && _state.value is UiState.Success) return
        _feed.value = feed
        val cached = feedCache[feed]
        if (cached != null) {
            loadJob?.cancel()
            _state.value = UiState.Success(cached)
        } else {
            load(feed)
        }
    }

    fun load(feed: DiscoverFeed = _feed.value) {
        loadJob?.cancel()
        _state.value = UiState.Loading
        loadJob = viewModelScope.launch {
            loadData(feed)
                .onSuccess {
                    feedCache[feed] = it
                    if (_feed.value == feed) _state.value = UiState.Success(it)
                }
                .onFailure { if (_feed.value == feed) _state.value = UiState.Error(it.friendlyMessage()) }
        }
    }

    private suspend fun loadData(feed: DiscoverFeed): Result<List<ItemBrief>> = when (feed) {
        DiscoverFeed.TrendingNow -> repo.trendingNow()
        DiscoverFeed.ForYou -> repo.recommendations()
        is DiscoverFeed.CategoryFeed -> repo.trending(feed.category)
    }
}
