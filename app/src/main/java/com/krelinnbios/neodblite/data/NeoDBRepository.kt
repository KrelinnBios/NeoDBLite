package com.krelinnbios.neodblite.data

import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.Collection
import com.krelinnbios.neodblite.data.model.CommunityEntry
import com.krelinnbios.neodblite.data.model.CommunityEntryType
import com.krelinnbios.neodblite.data.model.FeaturedCollectionStats
import com.krelinnbios.neodblite.data.model.PagedCollectionItems
import com.krelinnbios.neodblite.data.model.PagedCollections
import com.krelinnbios.neodblite.data.model.PagedTagItems
import com.krelinnbios.neodblite.data.model.PagedTags
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkInRequest
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.data.model.NeoUser
import com.krelinnbios.neodblite.data.model.PagedMarks
import com.krelinnbios.neodblite.data.model.SearchResult
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.data.model.Tag
import com.krelinnbios.neodblite.data.model.filterByShelf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import com.krelinnbios.neodblite.util.CommunityHtmlParser
import com.krelinnbios.neodblite.util.DiscoverHtmlParser
import com.krelinnbios.neodblite.util.ProfileHtmlParser
import com.krelinnbios.neodblite.util.profileWebUrl
import java.io.IOException

/** 业务数据仓库：包装 [NeoDBApi]，统一在 IO 线程执行并返回 Result。 */
class NeoDBRepository(private val client: NeoDBClient) {

    private val api get() = client.api

    private data class TagsCache(
        val sessionKey: String,
        val tags: List<Tag>,
        val isComplete: Boolean,
        val cachedMaxPages: Int,
        val fetchedAtMs: Long
    )

    @Volatile
    private var tagsCache: TagsCache? = null

    fun invalidateTagsCache() {
        tagsCache = null
    }

    suspend fun me(): Result<NeoUser> = io { api.me() }

    suspend fun profileBio(user: NeoUser, host: String): Result<String?> = io {
        val url = profileWebUrl(user, host)
        if (url.isNullOrBlank()) null else ProfileHtmlParser.parseBio(api.htmlPage(url).string())
    }

    suspend fun search(query: String, category: Category?, page: Int): Result<SearchResult> =
        io { api.search(query, category?.apiValue, page) }

    suspend fun trending(category: Category): Result<List<ItemBrief>> = io {
        api.trending(category.trendingPath ?: category.apiValue)
    }

    /**
     * 「当前热门」：优先解析 /discover/ 页面的 #spotlight 模块，与网页端完全对齐；
     * 若实例网页无该模块，则回退为合并各类目趋势榜。
     */
    suspend fun trendingNow(): Result<List<ItemBrief>> = io {
        val spotlight = runCatching {
            DiscoverHtmlParser.parseSpotlight(api.htmlPage("discover/").string(), client.host)
        }.getOrNull().orEmpty()
        if (spotlight.isNotEmpty()) return@io spotlight

        val results = coroutineScope {
            Category.entries
                .filter { it.trendingPath != null }
                .map { category -> async { runCatching { api.trending(category.trendingPath!!) } } }
                .awaitAll()
        }
        val lists = results.mapNotNull { it.getOrNull() }
        if (lists.isEmpty()) results.firstOrNull()?.getOrThrow()
        interleave(lists).take(60)
    }

    /** 「为你推荐」：优先拉取网页端「为你推荐」(source=self)，为空时回退混合推荐。 */
    suspend fun recommendations(): Result<List<ItemBrief>> = io {
        val selfResp = api.recommendations(30, "self")
        when {
            selfResp.isSuccessful -> {
                val selfItems = selfResp.body()?.data.orEmpty()
                if (selfItems.isNotEmpty()) return@io selfItems
            }
            selfResp.code() == 401 -> throw IOException("请先登录后再查看推荐")
            else -> throw IOException("读取推荐失败：HTTP ${selfResp.code()}")
        }
        val fallbackResp = api.recommendations(30, null)
        when {
            fallbackResp.isSuccessful -> fallbackResp.body()?.data ?: emptyList()
            fallbackResp.code() == 401 -> throw IOException("请先登录后再查看推荐")
            else -> throw IOException("读取推荐失败：HTTP ${fallbackResp.code()}")
        }
    }

    /** 每轮从各个列表各取一条，保持类目交错；同一 uuid 只保留一次。 */
    private fun interleave(lists: List<List<ItemBrief>>): List<ItemBrief> {
        val out = mutableListOf<ItemBrief>()
        val seen = mutableSetOf<String>()
        val longest = lists.maxOfOrNull { it.size } ?: 0
        for (index in 0 until longest) {
            for (list in lists) {
                val item = list.getOrNull(index) ?: continue
                val key = item.uuid ?: item.fetchPath ?: item.bestTitle
                if (seen.add(key)) out.add(item)
            }
        }
        return out
    }

    /** 首页精选合集；老实例没有该接口时返回失败，由调用方隐藏模块。 */
    suspend fun trendingCollections(): Result<List<Collection>> = io {
        val host = client.host
        coroutineScope {
            val previewJob = async {
                try {
                    DiscoverHtmlParser.parseCollectionCovers(
                        api.htmlPage("discover/collections/").string(), host
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyMap()
                }
            }
            val collections = api.trendingCollections()
            if (collections.isEmpty()) {
                previewJob.cancel()
                return@coroutineScope collections
            }
            // Fetch the public card thumbnails concurrently in one request.
            val previews = previewJob.await()
            collections.map { collection ->
                val covers = previews[collection.uuid].orEmpty()
                collection.copy(coverPreviewUrls = covers.ifEmpty {
                    listOf("https://$host/static/img/default-cover-collection.png")
                })
            }
        }
    }

    /** 首页联邦宇宙原创（认证播客）；老实例没有该接口时返回失败，由调用方隐藏模块。 */
    suspend fun verifiedPodcasts(): Result<List<ItemBrief>> = io { api.verifiedPodcasts().data }

    suspend fun myCollections(page: Int): Result<PagedCollections> = io { api.myCollections(page) }

    suspend fun likedCollections(handle: String, page: Int): Result<PagedCollections> =
        io { api.likedCollections(handle, page) }

    suspend fun collection(uuid: String): Result<Collection> = io { api.collection(uuid) }

    suspend fun featuredCollections(page: Int = 1): Result<PagedCollections> =
        io { api.featuredCollections(page) }

    /** 查询合集作为当前账号「目标」的进度；未设为目标（404）返回 null。 */
    suspend fun featuredCollectionStats(uuid: String): Result<FeaturedCollectionStats?> = io {
        val resp = api.featuredCollectionStats(uuid)
        when {
            resp.isSuccessful -> resp.body()
            resp.code() == 404 -> null
            else -> throw IOException("读取目标进度失败：HTTP ${resp.code()}")
        }
    }

    suspend fun setFeaturedCollection(uuid: String): Result<Unit> = io {
        val resp = api.setFeaturedCollection(uuid)
        if (!resp.isSuccessful) throw IOException("设为目标失败：HTTP ${resp.code()}")
        Unit
    }

    suspend fun unsetFeaturedCollection(uuid: String): Result<Unit> = io {
        val resp = api.unsetFeaturedCollection(uuid)
        if (!resp.isSuccessful) throw IOException("取消目标失败：HTTP ${resp.code()}")
        Unit
    }

    /** 当前账号是否收藏了该合集（按合集对应帖子的收藏状态）。 */
    suspend fun collectionLiked(postId: Long): Result<Boolean> = io { api.status(postId).favourited }

    suspend fun likeCollection(postId: Long): Result<Unit> = io {
        val resp = api.favouriteStatus(postId)
        if (!resp.isSuccessful) throw IOException("收藏合集失败：HTTP ${resp.code()}")
        Unit
    }

    suspend fun unlikeCollection(postId: Long): Result<Unit> = io {
        val resp = api.unfavouriteStatus(postId)
        if (!resp.isSuccessful) throw IOException("取消收藏合集失败：HTTP ${resp.code()}")
        Unit
    }

    suspend fun collectionItems(uuid: String, page: Int): Result<PagedCollectionItems> =
        io { api.collectionItems(uuid, page) }

    suspend fun myTags(page: Int): Result<PagedTags> = io { api.myTags(page) }

    /**
     * 并发拉取用户标签并做会话级短期内存缓存，避免打开标记编辑器或标签菜单时反复串行翻页。
     */
    suspend fun allMyTags(
        maxPages: Int = Int.MAX_VALUE,
        forceRefresh: Boolean = false
    ): Result<List<Tag>> = io {
        val key = client.sessionKey
        val now = System.currentTimeMillis()
        val cached = tagsCache
        if (
            !forceRefresh &&
            cached != null &&
            cached.sessionKey == key &&
            (now - cached.fetchedAtMs) < TAGS_CACHE_TTL_MS &&
            (cached.isComplete || maxPages <= cached.cachedMaxPages)
        ) {
            return@io cached.tags
        }

        val first = api.myTags(1)
        val totalPages = first.pages.coerceAtLeast(1)
        val targetPages = minOf(totalPages, maxPages.coerceAtLeast(1))
        val tags = if (targetPages > 1) {
            val rest = coroutineScope {
                (2..targetPages).map { page -> async { api.myTags(page) } }.awaitAll()
            }
            buildList {
                addAll(first.data)
                rest.forEach { addAll(it.data) }
            }
        } else {
            first.data
        }
        tagsCache = TagsCache(
            sessionKey = key,
            tags = tags,
            isComplete = totalPages <= targetPages,
            cachedMaxPages = targetPages,
            fetchedAtMs = System.currentTimeMillis()
        )
        tags
    }

    suspend fun tagItems(uuid: String, page: Int): Result<PagedTagItems> =
        io { api.tagItems(uuid, page) }

    /** 用条目的 api_url/url（相对 baseUrl）拉详情。 */
    suspend fun item(path: String): Result<ItemBrief> = io {
        api.itemByPath(path.removePrefix("/"))
    }
    suspend fun itemCommunity(item: ItemBrief, host: String): Result<List<CommunityEntry>> = io {
        val path = item.url?.takeIf { it.isNotBlank() }
            ?: item.id?.takeIf { it.startsWith("http", ignoreCase = true) }
                ?.substringAfter(host, missingDelimiterValue = "")
        val normalized = path?.removePrefix("/")?.substringBefore('?')?.trimEnd('/').orEmpty()
        if (normalized.isBlank()) {
            emptyList()
        } else {
            coroutineScope {
                listOf(
                    CommunityEntryType.COMMENT to "comments",
                    CommunityEntryType.REVIEW to "reviews",
                    CommunityEntryType.NOTE to "notes"
                ).map { (type, suffix) ->
                    async {
                        try {
                            val html = api.htmlFragment("$normalized/$suffix").string()
                            CommunityHtmlParser.parse(type, html, host)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            emptyList()
                        }
                    }
                }.awaitAll().flatten()
            }
                // 三类内容合并后按发布时间新到旧排序，默认只展示最新的 10 条；
                // 每类片段本身已是新到旧，稳定排序保持同龄条目的原有顺序，
                // 解析不出时间的排在最后。更多内容走详情页的“打开网页端查看全部”。
                .sortedBy { CommunityHtmlParser.relativeAgeMinutes(it.date) ?: Long.MAX_VALUE }
                .take(10)
        }
    }

    suspend fun shelf(type: ShelfType, category: Category?, page: Int): Result<PagedMarks> =
        io {
            api.shelf(type.apiValue, category?.apiValue, page)
                .filterByShelf(type)
        }

    /** 查询某条目的当前标记；未标记（404）返回 null。 */
    suspend fun mark(uuid: String): Result<MarkSchema?> = io {
        val resp = api.getMark(uuid)
        when {
            resp.isSuccessful -> resp.body()
            resp.code() == 404 -> null
            else -> throw IOException("读取标记失败：HTTP ${resp.code()}")
        }
    }

    suspend fun postMark(uuid: String, body: MarkInRequest): Result<Unit> = io {
        val resp = api.postMark(uuid, body)
        if (!resp.isSuccessful) throw IOException("保存标记失败：HTTP ${resp.code()}")
        invalidateTagsCache()
        Unit
    }

    suspend fun deleteMark(uuid: String): Result<Unit> = io {
        val resp = api.deleteMark(uuid)
        if (!resp.isSuccessful && resp.code() != 404) {
            throw IOException("删除标记失败：HTTP ${resp.code()}")
        }
        invalidateTagsCache()
        Unit
    }

    private suspend inline fun <T> io(crossinline block: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) { runCatching { block() } }

    companion object {
        private const val TAGS_CACHE_TTL_MS = 5L * 60 * 1000
    }
}
