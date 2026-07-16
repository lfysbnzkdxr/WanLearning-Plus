package com.wanlearning.plus.feature.home.data

import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Banner
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.network.api.WanAndroidApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeRepository @Inject constructor(
    private val api: WanAndroidApi
) {

    suspend fun getBanner(): Result<List<Banner>> = runCatching {
        val response = api.getBanner()
        if (response.errorCode == 0 && response.data != null) {
            response.data!!
        } else {
            throw Exception(response.errorMsg)
        }
    }

    suspend fun getArticleList(page: Int): Result<PageData<Article>> = runCatching {
        val response = api.getArticleList(page)
        if (response.errorCode == 0 && response.data != null) {
            response.data!!
        } else {
            throw Exception(response.errorMsg)
        }
    }
}
