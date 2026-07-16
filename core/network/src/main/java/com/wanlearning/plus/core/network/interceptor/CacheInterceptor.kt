package com.wanlearning.plus.core.network.interceptor

import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 响应缓存拦截器
 * - 仅对 GET 请求生效
 * - 跳过登录/收藏等不可缓存接口
 * - 可缓存响应统一设置 60 秒客户端缓存
 * - 合理使用 Cache-Control 指令（only-if-cached 是请求指令，不可用于响应头）
 */
@Singleton
class CacheInterceptor @Inject constructor() : Interceptor {

    companion object {
        private val NON_CACHEABLE_PATHS = listOf(
            "/user/",
            "/lg/collect",
            "/lg/uncollect",
            "/lg/coin"
        )

        private fun isCacheable(request: okhttp3.Request): Boolean {
            if (request.method != "GET") return false
            val path = request.url.encodedPath
            return NON_CACHEABLE_PATHS.none { path.contains(it) }
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // 只缓存 GET 请求，并排除不可缓存的接口
        if (!isCacheable(request)) {
            return chain.proceed(
                request.newBuilder()
                    .cacheControl(CacheControl.Builder().noCache().noStore().build())
                    .build()
            )
        }

        val originalResponse = chain.proceed(request)

        // 仅当服务端未禁止缓存时，才应用客户端 60 秒缓存策略
        if (originalResponse.cacheControl.noStore) {
            return originalResponse
        }

        return originalResponse.newBuilder()
            .header("Cache-Control", "public, max-age=60")
            .removeHeader("Pragma")
            .removeHeader("Expires")
            .build()
    }
}
