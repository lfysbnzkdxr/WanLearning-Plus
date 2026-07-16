package com.wanlearning.plus.core.network.interceptor

import com.wanlearning.plus.core.common.datastore.TokenManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 自动附加 Token 到请求头的拦截器
 * - Token 缓存在内存中，避免在 OkHttp 分发线程上执行 DataStore 磁盘 I/O
 * - 持续观察 TokenManager 的 tokenFlow，登录/登出后自动同步内存缓存
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    @Volatile
    private var cachedToken: String? = null

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        // 持续观察 Token 变化，登录/登出/重启后自动同步内存缓存
        scope.launch {
            tokenManager.tokenFlow.collect { token ->
                cachedToken = token
            }
        }
    }

    /** 手动更新缓存的 Token（备用） */
    fun updateToken(token: String?) {
        cachedToken = token
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = cachedToken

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
