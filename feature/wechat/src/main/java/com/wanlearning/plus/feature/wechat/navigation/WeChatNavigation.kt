package com.wanlearning.plus.feature.wechat.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wanlearning.plus.core.common.constant.Constants
import com.wanlearning.plus.feature.wechat.ui.WeChatScreen

fun NavGraphBuilder.wechatScreen(
    onArticleClick: (Long, String, String) -> Unit
) {
    composable(route = Constants.ROUTE_WECHAT) {
        WeChatScreen(onArticleClick = onArticleClick)
    }
}
