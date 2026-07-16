package com.wanlearning.plus.feature.wechat.data

import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Chapter
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.network.api.WanAndroidApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeChatRepository @Inject constructor(
    private val api: WanAndroidApi
) {
    suspend fun getChapters(): Result<List<Chapter>> = runCatching {
        val response = api.getWeChatChapters()
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }

    suspend fun getArticles(id: Long, page: Int): Result<PageData<Article>> = runCatching {
        val response = api.getWeChatArticles(id, page)
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }
}
