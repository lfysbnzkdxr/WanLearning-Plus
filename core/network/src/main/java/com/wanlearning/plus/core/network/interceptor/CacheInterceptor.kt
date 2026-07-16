package com.wanlearning.plus.core.network.interceptor

import com.wanlearning.plus.core.common.constant.Constants
import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 离线缓存拦截器
 * - 在线：缓存 60s
 * - 离线：读取缓存（7天内）
 */
@Singleton
class CacheInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // 有网络时，缓存 60 秒
        val onlineRequest = request.newBuilder()
            .cacheControl(
                CacheControl.Builder()
                    .maxAge(60, TimeUnit.SECONDS)
                    .build()
            )
            .build()

        val originalResponse = chain.proceed(onlineRequest)

        // 无网络时，缓存 7 天
        return originalResponse.newBuilder()
            .header("Cache-Control", "public, only-if-cached, max-stale=${7 * 24 * 60 * 60}")
            .removeHeader("Pragma")
            .build()
    }
}
