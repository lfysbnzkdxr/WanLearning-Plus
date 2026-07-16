package com.wanlearning.plus.feature.search.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wanlearning.plus.core.common.constant.Constants
import com.wanlearning.plus.feature.search.ui.SearchScreen

fun NavGraphBuilder.searchScreen(
    onArticleClick: (Long, String, String) -> Unit
) {
    composable(route = Constants.ROUTE_SEARCH) {
        SearchScreen(onArticleClick = onArticleClick)
    }
}
