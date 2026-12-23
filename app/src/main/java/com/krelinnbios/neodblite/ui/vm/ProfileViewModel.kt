package com.krelinnbios.neodblite.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krelinnbios.neodblite.data.model.Collection
import com.krelinnbios.neodblite.data.model.FeaturedCollectionStats
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.NeoUser
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.global.MarkEventBus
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
import kotlinx.coroutines.supervisorScope

data class FeaturedCollectionTarget(
    val collection: Collection,
    val stats: FeaturedCollectionStats?
)

class ProfileViewModel : ViewModel() {
    private val repo = App.container.repository

    data class ProfileStats(
        val counts: Map<ShelfType, Int>,
        val recent: List<ItemBrief>,
        val bio: String?,
        val targets: List<FeaturedCollectionTarget> = emptyList()
    )

    private val _state = MutableStateFlow<UiState<ProfileStats>>(UiState.Loading)
    val state: StateFlow<UiState<ProfileStats>> = _state.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private var boundUser: NeoUser? = null
    private var boundHost: String = ""
    private var fetchJob: Job? = null

    fun bind(user: NeoUser, host: String) {
        val changed = boundUser != user || boundHost != host
        boundUser = user
        boundHost = host
        // 消费一次「标记已变动」信号：即使 user/host 未变，只要有标记在别处被改过，进入本页也要重新拉取。
        val markedDirty = MarkEventBus.consumeDirty()
        if (changed || markedDirty || _state.value is UiState.Loading) load()
    }

    fun load() {
        fetchJob?.cancel()
        _state.value = UiState.Loading
        fetchJob = viewModelScope.launch { fetch() }
    }

    fun refresh() {
        if (_refreshing.value) return
        _refreshing.value = true
        viewModelScope.launch {
            fetch(keepOnError = true)
            _refreshing.value = false
        }
    }

    private suspend fun fetch(keepOnError: Boolean = false) = supervisorScope {
        val user = boundUser
        val host = boundHost
        val bioDeferred = async {
            user?.let { currentUser ->
                val fromPage = if (host.isNotBlank()) {
                    repo.profileBio(currentUser, host).getOrNull()
                } else null
                fromPage?.takeIf { it.isNotBlank() } ?: currentUser.bioText
            }
        }
        val targetsDeferred = async { loadTargets() }
        val shelfDeferreds = ShelfType.entries.associateWith { type ->
            async { repo.shelf(type, null, 1) }
        }

        val counts = linkedMapOf<ShelfType, Int>()
        var recent: List<ItemBrief> = emptyList()
        var lastError: Throwable? = null

        for ((type, deferred) in shelfDeferreds) {
            deferred.await()
                .onSuccess { paged ->
                    counts[type] = paged.count
                    if (type == ShelfType.COMPLETE) {
                        recent = paged.data.mapNotNull { it.item }.take(12)
                    }
                }
                .onFailure { lastError = it }
        }

        val error = lastError
        if (counts.isEmpty() && error != null) {
            bioDeferred.cancel()
            targetsDeferred.cancel()
            if (!keepOnError || _state.value !is UiState.Success) {
                _state.value = UiState.Error(error.friendlyMessage())
            }
        } else {
            val bio = bioDeferred.await()
            val targets = targetsDeferred.await()
            _state.value = UiState.Success(ProfileStats(counts, recent, bio, targets))
        }
    }

    /** 读取当前账号设为目标的收藏单及完成统计；老实例不支持该接口时静默返回空列表。 */
    private suspend fun loadTargets(): List<FeaturedCollectionTarget> {
        val list = repo.featuredCollections().getOrNull()?.data.orEmpty()
        if (list.isEmpty()) return emptyList()
        return coroutineScope {
            list.map { collection ->
                async {
                    val stats = collection.uuid?.let { repo.featuredCollectionStats(it).getOrNull() }
                    FeaturedCollectionTarget(collection = collection, stats = stats)
                }
            }.awaitAll()
        }
    }
}
