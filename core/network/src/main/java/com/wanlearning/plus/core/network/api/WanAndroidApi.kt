package com.wanlearning.plus.core.network.api

import com.wanlearning.plus.core.model.*
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface WanAndroidApi {

    // ==================== 首页 ====================

    @GET("banner/json")
    suspend fun getBanner(): ApiResponse<List<Banner>>

    @GET("article/list/{page}/json")
    suspend fun getArticleList(@Path("page") page: Int): ApiResponse<PageData<Article>>

    // ==================== 知识体系 ====================

    @GET("tree/json")
    suspend fun getKnowledgeTree(): ApiResponse<List<Chapter>>

    @GET("article/list/{page}/json")
    suspend fun getKnowledgeArticles(
        @Path("page") page: Int,
        @retrofit2.http.Query("cid") cid: Long
    ): ApiResponse<PageData<Article>>

    // ==================== 项目 ====================

    @GET("project/tree/json")
    suspend fun getProjectCategories(): ApiResponse<List<ProjectCategory>>

    @GET("project/list/{page}/json")
    suspend fun getProjectList(
        @Path("page") page: Int,
        @retrofit2.http.Query("cid") cid: Long
    ): ApiResponse<PageData<Article>>

    // ==================== 公众号 ====================

    @GET("wxarticle/chapters/json")
    suspend fun getWeChatChapters(): ApiResponse<List<Chapter>>

    @GET("wxarticle/list/{id}/{page}/json")
    suspend fun getWeChatArticles(
        @Path("id") id: Long,
        @Path("page") page: Int
    ): ApiResponse<PageData<Article>>

    // ==================== 登录/注册 ====================

    @FormUrlEncoded
    @POST("user/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): ApiResponse<LoginResponse>

    @FormUrlEncoded
    @POST("user/register")
    suspend fun register(
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("repassword") repassword: String
    ): ApiResponse<LoginResponse>

    @GET("user/logout/json")
    suspend fun logout(): ApiResponse<Any>

    // ==================== 收藏 ====================

    @GET("lg/collect/list/{page}/json")
    suspend fun getCollectList(@Path("page") page: Int): ApiResponse<PageData<Article>>

    @POST("lg/collect/{id}/json")
    suspend fun collectArticle(@Path("id") id: Long): ApiResponse<Any>

    @POST("lg/uncollect/{originId}/json")
    suspend fun uncollectArticle(@Path("originId") originId: Long): ApiResponse<Any>

    @FormUrlEncoded
    @POST("lg/uncollect/{id}/json")
    suspend fun uncollectArticleFromList(
        @Path("id") id: Long,
        @Field("originId") originId: Long
    ): ApiResponse<Any>

    // ==================== 搜索 ====================

    @FormUrlEncoded
    @POST("article/query/{page}/json")
    suspend fun search(
        @Path("page") page: Int,
        @Field("k") keyword: String
    ): ApiResponse<PageData<Article>>

    @GET("hotkey/json")
    suspend fun getHotKeys(): ApiResponse<List<HotKey>>

    // ==================== 积分 ====================

    @GET("lg/coin/userinfo/json")
    suspend fun getUserCoinInfo(): ApiResponse<CoinInfo>

    @GET("lg/coin/list/{page}/json")
    suspend fun getCoinHistory(@Path("page") page: Int): ApiResponse<PageData<CoinHistory>>

    // ==================== 我的收藏（文章内操作） ====================

    @POST("lg/collect/{id}/json")
    suspend fun collectArticleFromWeb(@Path("id") id: Long): ApiResponse<Any>

    @POST("lg/uncollect_originId/{originId}/json")
    suspend fun uncollectArticleFromWeb(@Path("originId") originId: Long): ApiResponse<Any>
}
