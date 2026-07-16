package com.wanlearning.plus.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wanlearning.plus.core.common.constant.Constants
import com.wanlearning.plus.feature.home.ui.HomeScreen

fun NavGraphBuilder.homeScreen(
    onArticleClick: (Long, String, String) -> Unit,
    onSearchClick: () -> Unit
) {
    composable(route = Constants.ROUTE_HOME) {
        HomeScreen(
            onArticleClick = onArticleClick,
            onSearchClick = onSearchClick
        )
    }
}
