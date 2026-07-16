package com.wanlearning.plus.feature.search.data

import app.cash.turbine.test
import com.wanlearning.plus.core.database.dao.SearchHistoryDao
import com.wanlearning.plus.core.database.entity.SearchHistoryEntity
import com.wanlearning.plus.core.model.ApiResponse
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.HotKey
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.network.api.WanAndroidApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchRepositoryTest {

    private lateinit var api: WanAndroidApi
    private lateinit var searchHistoryDao: SearchHistoryDao
    private lateinit var repository: SearchRepository

    @Before
    fun setup() {
        api = mockk()
        searchHistoryDao = mockk(relaxed = true)
        repository = SearchRepository(api, searchHistoryDao)
    }

    // --- getHotKeys tests ---

    @Test
    fun `getHotKeys returns success with hot keys`() = runTest {
        val hotKeys = listOf(
            HotKey(id = 1, name = "Kotlin"),
            HotKey(id = 2, name = "Compose")
        )
        coEvery { api.getHotKeys() } returns ApiResponse(data = hotKeys, errorCode = 0)

        val result = repository.getHotKeys()
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("Kotlin", result.getOrNull()?.first()?.name)
    }

    @Test
    fun `getHotKeys returns failure on error code`() = runTest {
        coEvery { api.getHotKeys() } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Error"
        )

        val result = repository.getHotKeys()
        assertTrue(result.isFailure)
    }

    @Test
    fun `getHotKeys returns failure on exception`() = runTest {
        coEvery { api.getHotKeys() } throws Exception("Network error")

        val result = repository.getHotKeys()
        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    // --- search tests ---

    @Test
    fun `search returns success with page data`() = runTest {
        val pageData = PageData(
            datas = listOf(Article(id = 1, title = "Result1")),
            curPage = 0,
            pageCount = 3
        )
        coEvery { api.search(0, "Kotlin") } returns ApiResponse(data = pageData, errorCode = 0)

        val result = repository.search(0, "Kotlin")
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.datas?.size)
        assertEquals("Result1", result.getOrNull()?.datas?.first()?.title)
    }

    @Test
    fun `search returns failure on error code`() = runTest {
        coEvery { api.search(any(), any()) } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Search failed"
        )

        val result = repository.search(0, "test")
        assertTrue(result.isFailure)
    }

    @Test
    fun `search returns failure on exception`() = runTest {
        coEvery { api.search(any(), any()) } throws Exception("Timeout")

        val result = repository.search(0, "test")
        assertTrue(result.isFailure)
        assertEquals("Timeout", result.exceptionOrNull()?.message)
    }

    // --- getSearchHistory tests ---

    @Test
    fun `getSearchHistory returns flow from dao`() = runTest {
        val history = listOf(
            SearchHistoryEntity(id = 1, keyword = "test1"),
            SearchHistoryEntity(id = 2, keyword = "test2")
        )
        every { searchHistoryDao.getRecentHistory() } returns flowOf(history)

        repository.getSearchHistory().test {
            val result = awaitItem()
            assertEquals(2, result.size)
            assertEquals("test1", result[0].keyword)
            cancelAndConsumeRemainingEvents()
        }
    }

    // --- saveSearchHistory tests ---

    @Test
    fun `saveSearchHistory inserts new keyword when not exists`() = runTest {
        coEvery { searchHistoryDao.exists("NewKeyword") } returns 0

        repository.saveSearchHistory("NewKeyword")

        coVerify { searchHistoryDao.insert(match { it.keyword == "NewKeyword" }) }
    }

    @Test
    fun `saveSearchHistory skips insert when keyword already exists`() = runTest {
        coEvery { searchHistoryDao.exists("Existing") } returns 1

        repository.saveSearchHistory("Existing")

        coVerify(exactly = 0) { searchHistoryDao.insert(any()) }
    }

    // --- deleteSearchHistory tests ---

    @Test
    fun `deleteSearchHistory delegates to dao`() = runTest {
        repository.deleteSearchHistory(5L)

        coVerify { searchHistoryDao.deleteById(5L) }
    }

    // --- clearSearchHistory tests ---

    @Test
    fun `clearSearchHistory delegates to dao`() = runTest {
        repository.clearSearchHistory()

        coVerify { searchHistoryDao.deleteAll() }
    }
}
