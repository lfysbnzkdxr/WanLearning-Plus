package com.wanlearning.plus.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 热门搜索关键词
 */
@Serializable
data class HotKey(
    val id: Long = 0,
    val name: String = "",
    val link: String = "",
    val visible: Int = 1,
    val order: Int = 1
)

/**
 * 项目分类
 */
@Serializable
data class ProjectCategory(
    @SerialName("children")
    val children: List<ProjectCategory> = emptyList(),
    val courseId: Long = 0,
    val id: Long = 0,
    val name: String = "",
    val order: Int = 0,
    @SerialName("parentChapterId")
    val parentChapterId: Int = 0,
    val visible: Int = 0
)

/**
 * 公众号/知识体系 分类
 */
@Serializable
data class Chapter(
    val children: List<Chapter> = emptyList(),
    val courseId: Long = 0,
    val id: Long = 0,
    val name: String = "",
    val order: Int = 0,
    @SerialName("parentChapterId")
    val parentChapterId: Int = 0,
    val visible: Int = 1
)

/**
 * 用户积分信息
 */
@Serializable
data class CoinInfo(
    @SerialName("coinCount")
    val coinCount: Int = 0,
    val level: Int = 0,
    val nickname: String = "",
    val rank: String = "",
    @SerialName("userId")
    val userId: Long = 0,
    val username: String = ""
)

/**
 * 积分历史记录
 */
@Serializable
data class CoinHistory(
    val coinCount: Int = 0,
    val date: Long = 0,
    val desc: String = "",
    val id: Long = 0,
    val reason: String = "",
    val type: Int = 0,
    val userId: Long = 0,
    val userName: String = ""
)

/**
 * 登录响应
 */
@Serializable
data class LoginResponse(
    @SerialName("admin")
    val admin: Boolean = false,
    @SerialName("chapterTops")
    val chapterTops: List<Long> = emptyList(),
    @SerialName("coinCount")
    val coinCount: Int = 0,
    @SerialName("collectIds")
    val collectIds: List<Long> = emptyList(),
    @SerialName("email")
    val email: String = "",
    @SerialName("icon")
    val icon: String = "",
    @SerialName("id")
    val id: Long = 0,
    @SerialName("nickname")
    val nickname: String = "",
    @SerialName("password")
    val password: String = "",
    @SerialName("publicName")
    val publicName: String = "",
    @SerialName("token")
    val token: String = "",
    @SerialName("type")
    val type: Int = 0,
    @SerialName("username")
    val username: String = ""
)
