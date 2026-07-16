package com.wanlearning.plus.feature.search.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wanlearning.plus.feature.search.ui.SearchScreen

fun NavGraphBuilder.searchScreen(
    onArticleClick: (Long, String, String) -> Unit
) {
    composable(route = "search") {
        SearchScreen(onArticleClick = onArticleClick)
    }
}
