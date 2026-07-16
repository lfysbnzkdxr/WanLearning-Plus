package com.wanlearning.plus.feature.search.data

import com.wanlearning.plus.core.database.dao.SearchHistoryDao
import com.wanlearning.plus.core.database.entity.SearchHistoryEntity
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.HotKey
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.network.api.WanAndroidApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val api: WanAndroidApi,
    private val searchHistoryDao: SearchHistoryDao
) {
    suspend fun getHotKeys(): Result<List<HotKey>> = runCatching {
        val response = api.getHotKeys()
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }

    suspend fun search(page: Int, keyword: String): Result<PageData<Article>> = runCatching {
        val response = api.search(page, keyword)
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }

    fun getSearchHistory(): Flow<List<SearchHistoryEntity>> = searchHistoryDao.getRecentHistory()

    suspend fun saveSearchHistory(keyword: String) {
        if (searchHistoryDao.exists(keyword) == 0) {
            searchHistoryDao.insert(SearchHistoryEntity(keyword = keyword))
        }
    }

    suspend fun deleteSearchHistory(id: Long) = searchHistoryDao.deleteById(id)

    suspend fun clearSearchHistory() = searchHistoryDao.deleteAll()
}
