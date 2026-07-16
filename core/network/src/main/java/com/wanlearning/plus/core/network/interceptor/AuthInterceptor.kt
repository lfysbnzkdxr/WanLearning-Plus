package com.wanlearning.plus.core.network.interceptor

import com.wanlearning.plus.core.common.datastore.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 自动附加 Token 到请求头的拦截器
 * 玩 Android API 使用 Cookie 认证，但部分接口需要 set-cookie 中的 token
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 获取 Token
        val token = runBlocking {
            tokenManager.getToken()
        }

        if (!token.isNullOrEmpty()) {
            val authenticatedRequest = originalRequest.newBuilder()
                .header("Cookie", "loginUserName_wanandroid.com=$token")
                .addHeader("token", token)
                .build()
            return chain.proceed(authenticatedRequest)
        }

        return chain.proceed(originalRequest)
    }
}
