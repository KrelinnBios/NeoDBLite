package com.krelinnbios.neodblite.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krelinnbios.neodblite.data.model.Collection
import com.krelinnbios.neodblite.data.model.CollectionItem
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.global.MarkEventBus
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.friendlyMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 单个合集：元信息 + 成员条目（分页）。 */
class CollectionDetailViewModel : ViewModel() {
    private val repo = App.container.repository

    private val _collection = MutableStateFlow<Collection?>(null)
    val collection: StateFlow<Collection?> = _collection.asStateFlow()

    private val _state = MutableStateFlow<UiState<List<CollectionItem>>>(UiState.Loading)
    val state: StateFlow<UiState<List<CollectionItem>>> = _state.asStateFlow()

    private val _loadingMore = MutableStateFlow(false)
    val loadingMore: StateFlow<Boolean> = _loadingMore.asStateFlow()

    private val _liked = MutableStateFlow(false)
    val liked: StateFlow<Boolean> = _liked.asStateFlow()

    private val _likePending = MutableStateFlow(false)
    val likePending: StateFlow<Boolean> = _likePending.asStateFlow()

    private val _featured = MutableStateFlow(false)
    val featured: StateFlow<Boolean> = _featured.asStateFlow()

    private val _featurePending = MutableStateFlow(false)
    val featurePending: StateFlow<Boolean> = _featurePending.asStateFlow()

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    private var loadedUuid: String? = null
    private var loadJob: Job? = null
    private var page = 1
    private var pages = 1
    private val accumulated = mutableListOf<CollectionItem>()

    fun loadOnce(uuid: String) {
        if (loadedUuid == uuid && _state.value is UiState.Success) return
        loadedUuid = uuid
        load(uuid)
    }

    fun load(uuid: String) {
        loadJob?.cancel()
        page = 1
        accumulated.clear()
        _collection.value = null
        _liked.value = false
        _featured.value = false
        _state.value = UiState.Loading
        loadJob = viewModelScope.launch {
            launch {
                repo.featuredCollectionStats(uuid).onSuccess { _featured.value = it != null }
            }
            launch {
                repo.collection(uuid).onSuccess { collection ->
                    _collection.value = collection
                    collection.postId?.let { postId ->
                        launch {
                            repo.collectionLiked(postId).onSuccess { _liked.value = it }
                        }
                    }
                }
            }
            launch {
                repo.collectionItems(uuid, page)
                    .onSuccess {
                        pages = it.pages
                        accumulated.addAll(it.data)
                        _state.value = UiState.Success(accumulated.toList())
                    }
                    .onFailure { _state.value = UiState.Error(it.friendlyMessage()) }
            }
        }
    }

    /** 收藏/取消收藏合集；先更新按钮，失败时回滚。 */
    fun toggleLike(likedMessage: String, unlikedMessage: String) {
        val postId = _collection.value?.postId ?: return
        if (_likePending.value) return
        val target = !_liked.value
        _liked.value = target
        _likePending.value = true
        viewModelScope.launch {
            val result = if (target) repo.likeCollection(postId) else repo.unlikeCollection(postId)
            result
                .onSuccess {
                    _toast.value = if (target) likedMessage else unlikedMessage
                }
                .onFailure {
                    _liked.value = !target
                    _toast.value = it.friendlyMessage()
                }
            _likePending.value = false
        }
    }

    /** 设为/取消当前账号的「目标」；成功后通知主页刷新目标进度模块。 */
    fun toggleFeatured(addedMessage: String, removedMessage: String) {
        val uuid = _collection.value?.uuid ?: loadedUuid ?: return
        if (_featurePending.value) return
        val target = !_featured.value
        _featured.value = target
        _featurePending.value = true
        viewModelScope.launch {
            val result = if (target) {
                repo.setFeaturedCollection(uuid)
            } else {
                repo.unsetFeaturedCollection(uuid)
            }
            result
                .onSuccess {
                    MarkEventBus.markDirty()
                    _toast.value = if (target) addedMessage else removedMessage
                }
                .onFailure {
                    _featured.value = !target
                    _toast.value = it.friendlyMessage()
                }
            _featurePending.value = false
        }
    }

    fun consumeToast() {
        _toast.value = null
    }

    fun loadMore() {
        val uuid = loadedUuid ?: return
        if (_loadingMore.value || page >= pages) return
        _loadingMore.value = true
        viewModelScope.launch {
            repo.collectionItems(uuid, page + 1)
                .onSuccess {
                    page += 1
                    pages = it.pages
                    accumulated.addAll(it.data)
                    _state.value = UiState.Success(accumulated.toList())
                }
            _loadingMore.value = false
        }
    }
}
