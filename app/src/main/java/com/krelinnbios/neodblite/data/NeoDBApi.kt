package com.krelinnbios.neodblite.data

import com.krelinnbios.neodblite.data.model.Collection
import com.krelinnbios.neodblite.data.model.FeaturedCollectionStats
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkInRequest
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.data.model.MastodonStatus
import com.krelinnbios.neodblite.data.model.NeoUser
import com.krelinnbios.neodblite.data.model.PagedCollectionItems
import com.krelinnbios.neodblite.data.model.PagedCollections
import com.krelinnbios.neodblite.data.model.PagedItems
import com.krelinnbios.neodblite.data.model.PagedMarks
import com.krelinnbios.neodblite.data.model.PagedTagItems
import com.krelinnbios.neodblite.data.model.PagedTags
import com.krelinnbios.neodblite.data.model.SearchResult
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * NeoDB REST API（含 Mastodon 兼容子集）。baseUrl 在 [NeoDBClient] 按实例 host 注入，
 * 鉴权 token 由拦截器统一附加。
 */
interface NeoDBApi {

    @GET("api/me")
    suspend fun me(): NeoUser

    @GET("api/catalog/search")
    suspend fun search(
        @Query("query") query: String,
        @Query("category") category: String?,
        @Query("page") page: Int
    ): SearchResult

    /** 趋势榜。cat 为路径段（book/movie/tv/music/game/podcast/performance）。 */
    @GET("api/trending/{cat}/")
    suspend fun trending(@Path("cat") cat: String): List<ItemBrief>

    /** 当前账号的个性化推荐（发现页「为你推荐」）。 */
    @GET("api/me/recommendations")
    suspend fun recommendations(
        @Query("limit") limit: Int,
        @Query("source") source: String? = null
    ): Response<PagedItems>

    /** 首页「精选合集」：站点按最近更新轮换的公开合集。 */
    @GET("api/trending/collection/")
    suspend fun trendingCollections(): List<Collection>

    /** 首页「联邦宇宙原创」：有认证创作者的播客（发现页 original_episodes 的数据源）。 */
    @GET("api/trending/podcast/verified/")
    suspend fun verifiedPodcasts(): PagedItems

    /** 用条目自带的 api_url（相对 baseUrl）拉取详情，避免各类目路径差异。 */
    @GET
    suspend fun itemByPath(@Url path: String): ItemBrief
    /** 网页端 htmx 片段，用于读取条目公开短评/长评/笔记。 */
    @GET
    suspend fun htmlFragment(
        @Url path: String,
        @Header("HX-Request") hxRequest: String = "true"
    ): ResponseBody

    @GET
    suspend fun htmlPage(@Url path: String): ResponseBody

    @GET("api/me/shelf/{type}")
    suspend fun shelf(
        @Path("type") type: String,
        @Query("category") category: String?,
        @Query("page") page: Int
    ): PagedMarks

    @GET("api/me/shelf/item/{uuid}")
    suspend fun getMark(@Path("uuid") uuid: String): Response<MarkSchema>

    @POST("api/me/shelf/item/{uuid}")
    suspend fun postMark(
        @Path("uuid") uuid: String,
        @Body body: MarkInRequest
    ): Response<ResponseBody>

    @DELETE("api/me/shelf/item/{uuid}")
    suspend fun deleteMark(@Path("uuid") uuid: String): Response<ResponseBody>

    @GET("api/me/collection/")
    suspend fun myCollections(@Query("page") page: Int): PagedCollections

    @GET("api/user/{handle}/collection/liked/")
    suspend fun likedCollections(
        @Path("handle") handle: String,
        @Query("page") page: Int
    ): PagedCollections

    @GET("api/collection/{uuid}")
    suspend fun collection(@Path("uuid") uuid: String): Collection

    @GET("api/me/collection/featured/")
    suspend fun featuredCollections(@Query("page") page: Int): PagedCollections

    @GET("api/me/collection/featured/{uuid}/stats")
    suspend fun featuredCollectionStats(@Path("uuid") uuid: String): Response<FeaturedCollectionStats>

    @POST("api/me/collection/featured/{uuid}")
    suspend fun setFeaturedCollection(@Path("uuid") uuid: String): Response<ResponseBody>

    @DELETE("api/me/collection/featured/{uuid}")
    suspend fun unsetFeaturedCollection(@Path("uuid") uuid: String): Response<ResponseBody>

    /** 合集对应 Fediverse 帖子的收藏状态（Mastodon 兼容接口）。 */
    @GET("api/v1/statuses/{id}")
    suspend fun status(@Path("id") id: Long): MastodonStatus

    @POST("api/v1/statuses/{id}/favourite")
    suspend fun favouriteStatus(@Path("id") id: Long): Response<ResponseBody>

    @POST("api/v1/statuses/{id}/unfavourite")
    suspend fun unfavouriteStatus(@Path("id") id: Long): Response<ResponseBody>

    @GET("api/collection/{uuid}/item/")
    suspend fun collectionItems(
        @Path("uuid") uuid: String,
        @Query("page") page: Int
    ): PagedCollectionItems

    @GET("api/me/tag/")
    suspend fun myTags(@Query("page") page: Int): PagedTags

    @GET("api/me/tag/{uuid}/item/")
    suspend fun tagItems(
        @Path("uuid") uuid: String,
        @Query("page") page: Int
    ): PagedTagItems
}
