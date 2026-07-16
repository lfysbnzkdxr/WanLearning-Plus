package com.wanlearning.plus.feature.mine.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wanlearning.plus.core.common.constant.Constants
import com.wanlearning.plus.feature.mine.ui.LoginScreen
import com.wanlearning.plus.feature.mine.ui.MineScreen

fun NavGraphBuilder.mineScreen(
    onLoginClick: () -> Unit,
    onCollectClick: (Long, String, String) -> Unit
) {
    composable(route = Constants.ROUTE_MINE) {
        MineScreen(
            onLoginClick = onLoginClick,
            onCollectClick = onCollectClick
        )
    }
}

fun NavGraphBuilder.loginScreen(
    onLoginSuccess: () -> Unit
) {
    composable(route = Constants.ROUTE_LOGIN) {
        LoginScreen(onLoginSuccess = onLoginSuccess)
    }
}
