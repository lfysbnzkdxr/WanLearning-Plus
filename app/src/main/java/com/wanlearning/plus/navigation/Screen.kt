package com.wanlearning.plus.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 底部导航 Tab 定义
 */
sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem(
        route = "home",
        label = "首页",
        icon = Icons.Default.Home
    )

    data object Project : BottomNavItem(
        route = "project",
        label = "项目",
        icon = Icons.Default.Article
    )

    data object WeChat : BottomNavItem(
        route = "wechat",
        label = "公众号",
        icon = Icons.Default.QuestionAnswer
    )

    data object Mine : BottomNavItem(
        route = "mine",
        label = "我的",
        icon = Icons.Default.Person
    )

    companion object {
        val items = listOf(Home, Project, WeChat, Mine)
    }
}

/**
 * 所有导航路由定义
 */
object Screen {
    const val HOME = "home"
    const val PROJECT = "project"
    const val WECHAT = "wechat"
    const val MINE = "mine"

    const val SEARCH = "search"
    const val ARTICLE = "article/{articleId}/{url}/{title}"
    const val LOGIN = "login"

    fun article(articleId: Long, url: String, title: String): String {
        return "article/$articleId/$url/$title"
    }
}
