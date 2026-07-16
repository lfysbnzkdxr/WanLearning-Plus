package com.wanlearning.plus.feature.home.data

import com.wanlearning.plus.core.model.ApiResponse
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Banner
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.network.api.WanAndroidApi
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeRepositoryTest {

    private lateinit var api: WanAndroidApi
    private lateinit var repository: HomeRepository

    @Before
    fun setup() {
        api = mockk()
        repository = HomeRepository(api)
    }

    // --- getBanner tests ---

    @Test
    fun `getBanner returns success with data`() = runTest {
        val banners = listOf(Banner(id = 1, title = "Test Banner"))
        coEvery { api.getBanner() } returns ApiResponse(data = banners, errorCode = 0)

        val result = repository.getBanner()
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        assertEquals("Test Banner", result.getOrNull()?.first()?.title)
    }

    @Test
    fun `getBanner returns failure on error code`() = runTest {
        coEvery { api.getBanner() } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Server error"
        )

        val result = repository.getBanner()
        assertTrue(result.isFailure)
        assertEquals("Server error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getBanner returns failure on network exception`() = runTest {
        coEvery { api.getBanner() } throws Exception("Network timeout")

        val result = repository.getBanner()
        assertTrue(result.isFailure)
        assertEquals("Network timeout", result.exceptionOrNull()?.message)
    }

    // --- getArticleList tests ---

    @Test
    fun `getArticleList returns success with page data`() = runTest {
        val pageData = PageData(
            datas = listOf(Article(id = 1, title = "Article1")),
            curPage = 0,
            pageCount = 5
        )
        coEvery { api.getArticleList(0) } returns ApiResponse(data = pageData, errorCode = 0)

        val result = repository.getArticleList(0)
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.datas?.size)
        assertEquals(0, result.getOrNull()?.curPage)
    }

    @Test
    fun `getArticleList returns failure on error code`() = runTest {
        coEvery { api.getArticleList(0) } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Failed"
        )

        val result = repository.getArticleList(0)
        assertTrue(result.isFailure)
    }

    @Test
    fun `getArticleList returns failure on exception`() = runTest {
        coEvery { api.getArticleList(any()) } throws Exception("Connection refused")

        val result = repository.getArticleList(0)
        assertTrue(result.isFailure)
        assertEquals("Connection refused", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getArticleList with different page numbers`() = runTest {
        val page2Data = PageData(
            datas = listOf(Article(id = 20, title = "Page2")),
            curPage = 2,
            pageCount = 10
        )
        coEvery { api.getArticleList(2) } returns ApiResponse(data = page2Data, errorCode = 0)

        val result = repository.getArticleList(2)
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.curPage)
    }
}
