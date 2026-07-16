package com.wanlearning.plus.feature.mine.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wanlearning.plus.feature.mine.ui.LoginScreen
import com.wanlearning.plus.feature.mine.ui.MineScreen

fun NavGraphBuilder.mineScreen(
    onLoginClick: () -> Unit,
    onCollectClick: (Long, String, String) -> Unit
) {
    composable(route = "mine") {
        MineScreen(
            onLoginClick = onLoginClick,
            onCollectClick = onCollectClick
        )
    }
}

fun NavGraphBuilder.loginScreen(
    onLoginSuccess: () -> Unit
) {
    composable(route = "login") {
        LoginScreen(onLoginSuccess = onLoginSuccess)
    }
}
