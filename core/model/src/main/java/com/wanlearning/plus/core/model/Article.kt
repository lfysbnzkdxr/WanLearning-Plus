package com.wanlearning.plus.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 文章数据模型
 */
@Serializable
data class Article(
    val id: Long = 0,
    val title: String = "",
    val author: String = "",
    @SerialName("shareUser")
    val shareUser: String = "",
    @SerialName("superChapterName")
    val superChapterName: String = "",
    @SerialName("chapterName")
    val chapterName: String = "",
    val link: String = "",
    @SerialName("publishTime")
    val publishTime: Long = 0,
    @SerialName("niceDate")
    val niceDate: String = "",
    val collect: Boolean = false,
    @SerialName("envelopePic")
    val envelopePic: String = "",
    val originId: Long = -1,
    val fresh: Boolean = false,
    val tags: List<Tag> = emptyList()
)

@Serializable
data class Tag(
    val name: String = "",
    val url: String = ""
)

/**
 * 分页数据封装
 */
@Serializable
data class PaginateData<T>(
    val datas: List<T> = emptyList(),
    val curPage: Int = 0,
    @SerialName("pageCount")
    val pageCount: Int = 0,
    val total: Int = 0,
    val offset: Int = 0,
    val size: Int = 0
)

/**
 * 首页文章列表响应
 */
@Serializable
data class ArticleListResponse(
    val datas: List<Article> = emptyList(),
    val curPage: Int = 0,
    @SerialName("pageCount")
    val pageCount: Int = 0,
    val total: Int = 0,
    val offset: Int = 0,
    val size: Int = 0
)

/**
 * Banner 数据模型
 */
@Serializable
data class Banner(
    val id: Long = 0,
    val title: String = "",
    val imagePath: String = "",
    val url: String = "",
    val desc: String = "",
    val isVisible: Int = 0,
    val order: Int = 0,
    val type: Int = 0
)
