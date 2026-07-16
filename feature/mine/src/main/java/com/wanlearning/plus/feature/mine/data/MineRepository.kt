package com.wanlearning.plus.feature.mine.data

import com.wanlearning.plus.core.common.datastore.TokenManager
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.CoinInfo
import com.wanlearning.plus.core.model.LoginResponse
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.network.api.WanAndroidApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MineRepository @Inject constructor(
    private val api: WanAndroidApi,
    private val tokenManager: TokenManager
) {
    suspend fun login(username: String, password: String): Result<LoginResponse> = runCatching {
        val response = api.login(username, password)
        if (response.errorCode == 0 && response.data != null) {
            val loginData = response.data!!
            tokenManager.saveLoginInfo(
                token = loginData.token,
                username = loginData.username,
                userId = loginData.id.toInt()
            )
            loginData
        } else throw Exception(response.errorMsg)
    }

    suspend fun register(
        username: String,
        password: String,
        repassword: String
    ): Result<LoginResponse> = runCatching {
        val response = api.register(username, password, repassword)
        if (response.errorCode == 0 && response.data != null) {
            val loginData = response.data!!
            tokenManager.saveLoginInfo(
                token = loginData.token,
                username = loginData.username,
                userId = loginData.id.toInt()
            )
            loginData
        } else throw Exception(response.errorMsg)
    }

    suspend fun logout(): Result<Unit> = runCatching {
        api.logout()
        tokenManager.clearLoginInfo()
    }

    suspend fun getCoinInfo(): Result<CoinInfo> = runCatching {
        val response = api.getUserCoinInfo()
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }

    suspend fun getCollectList(page: Int): Result<PageData<Article>> = runCatching {
        val response = api.getCollectList(page)
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }

    suspend fun uncollect(id: Long, originId: Long): Result<Unit> = runCatching {
        val response = api.uncollectArticleFromList(id, originId)
        if (response.errorCode != 0) throw Exception(response.errorMsg)
    }

    fun isLogin() = tokenManager.isLoginFlow

    fun getUsername() = tokenManager.usernameFlow
}
