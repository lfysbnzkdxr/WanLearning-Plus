package com.wanlearning.plus.core.common.constant

/**
 * 全局常量定义
 */
object Constants {
    const val BASE_URL = "https://www.wanandroid.com/"
    const val CONNECT_TIMEOUT = 15L
    const val READ_TIMEOUT = 15L
    const val WRITE_TIMEOUT = 15L
    const val PAGE_SIZE = 20
    const val CACHE_SIZE = 10 * 1024 * 1024L // 10MB
    const val CACHE_DIR = "cache/wanandroid"

    // 导航路由常量
    const val ROUTE_HOME = "home"
    const val ROUTE_PROJECT = "project"
    const val ROUTE_WECHAT = "wechat"
    const val ROUTE_MINE = "mine"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_LOGIN = "login"
    const val ROUTE_ARTICLE = "article/{articleId}/{url}/{title}"
}
