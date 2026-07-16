package com.wanlearning.plus.feature.project.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wanlearning.plus.core.common.constant.Constants
import com.wanlearning.plus.feature.project.ui.ProjectScreen

fun NavGraphBuilder.projectScreen(
    onArticleClick: (Long, String, String) -> Unit
) {
    composable(route = Constants.ROUTE_PROJECT) {
        ProjectScreen(onArticleClick = onArticleClick)
    }
}
