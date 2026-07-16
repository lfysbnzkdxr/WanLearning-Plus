package com.wanlearning.plus.feature.article.navigation

import android.net.Uri
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.wanlearning.plus.feature.article.ui.ArticleScreen

const val ARTICLE_ROUTE = "article/{articleId}/{url}/{title}"

fun NavGraphBuilder.articleScreen(
    onBack: () -> Unit
) {
    composable(
        route = ARTICLE_ROUTE,
        arguments = listOf(
            navArgument("articleId") { type = NavType.LongType },
            navArgument("url") { type = NavType.StringType },
            navArgument("title") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val articleId = backStackEntry.arguments?.getLong("articleId") ?: 0L
        val url = Uri.decode(backStackEntry.arguments?.getString("url") ?: "")
        val title = Uri.decode(backStackEntry.arguments?.getString("title") ?: "")
        ArticleScreen(
            articleId = articleId,
            url = url,
            title = title,
            onBack = onBack
        )
    }
}

fun articleRoute(articleId: Long, url: String, title: String): String {
    return "article/$articleId/${Uri.encode(url)}/${Uri.encode(title)}"
}
