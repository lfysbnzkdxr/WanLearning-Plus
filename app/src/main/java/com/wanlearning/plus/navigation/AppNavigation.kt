package com.wanlearning.plus.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.wanlearning.plus.feature.article.navigation.articleRoute
import com.wanlearning.plus.feature.article.navigation.articleScreen
import com.wanlearning.plus.feature.home.navigation.homeScreen
import com.wanlearning.plus.feature.mine.navigation.loginScreen
import com.wanlearning.plus.feature.mine.navigation.mineScreen
import com.wanlearning.plus.feature.project.navigation.projectScreen
import com.wanlearning.plus.feature.search.navigation.searchScreen
import com.wanlearning.plus.feature.wechat.navigation.wechatScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.HOME,
        modifier = modifier
    ) {
        // Bottom nav destinations
        homeScreen(
            onArticleClick = { articleId, url, title ->
                navController.navigate(articleRoute(articleId, url, title))
            },
            onSearchClick = {
                navController.navigate(Screen.SEARCH)
            }
        )

        projectScreen(
            onArticleClick = { articleId, url, title ->
                navController.navigate(articleRoute(articleId, url, title))
            }
        )

        wechatScreen(
            onArticleClick = { articleId, url, title ->
                navController.navigate(articleRoute(articleId, url, title))
            }
        )

        mineScreen(
            onLoginClick = {
                navController.navigate(Screen.LOGIN)
            },
            onCollectClick = { articleId, url, title ->
                navController.navigate(articleRoute(articleId, url, title))
            }
        )

        // Standalone screens
        searchScreen(
            onArticleClick = { articleId, url, title ->
                navController.navigate(articleRoute(articleId, url, title))
            }
        )

        articleScreen(
            onBack = { navController.popBackStack() }
        )

        loginScreen(
            onLoginSuccess = { navController.popBackStack() }
        )
    }
}
