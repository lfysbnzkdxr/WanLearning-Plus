package com.wanlearning.plus.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.ui.graphics.vector.ImageVector
import com.wanlearning.plus.core.common.constant.Constants

/**
 * 底部导航 Tab 定义
 */
sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem(
        route = Constants.ROUTE_HOME,
        label = "首页",
        icon = Icons.Default.Home
    )

    data object Project : BottomNavItem(
        route = Constants.ROUTE_PROJECT,
        label = "项目",
        icon = Icons.Default.Article
    )

    data object WeChat : BottomNavItem(
        route = Constants.ROUTE_WECHAT,
        label = "公众号",
        icon = Icons.Default.QuestionAnswer
    )

    data object Mine : BottomNavItem(
        route = Constants.ROUTE_MINE,
        label = "我的",
        icon = Icons.Default.Person
    )

    companion object {
        val items = listOf(Home, Project, WeChat, Mine)
    }
}

/**
 * 所有导航路由定义（引用 Constants 中的路由常量）
 */
object Screen {
    const val HOME = Constants.ROUTE_HOME
    const val PROJECT = Constants.ROUTE_PROJECT
    const val WECHAT = Constants.ROUTE_WECHAT
    const val MINE = Constants.ROUTE_MINE

    const val SEARCH = Constants.ROUTE_SEARCH
    const val ARTICLE = Constants.ROUTE_ARTICLE
    const val LOGIN = Constants.ROUTE_LOGIN

    fun article(articleId: Long, url: String, title: String): String {
        return "article/$articleId/$url/$title"
    }
}
