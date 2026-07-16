package com.wanlearning.plus.feature.wechat.data

import com.wanlearning.plus.core.model.ApiResponse
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Chapter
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
class WeChatRepositoryTest {

    private lateinit var api: WanAndroidApi
    private lateinit var repository: WeChatRepository

    @Before
    fun setup() {
        api = mockk()
        repository = WeChatRepository(api)
    }

    // --- getChapters tests ---

    @Test
    fun `getChapters returns success with chapters`() = runTest {
        val chapters = listOf(
            Chapter(id = 1, name = "公众号1"),
            Chapter(id = 2, name = "公众号2")
        )
        coEvery { api.getWeChatChapters() } returns ApiResponse(data = chapters, errorCode = 0)

        val result = repository.getChapters()
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("公众号1", result.getOrNull()?.first()?.name)
    }

    @Test
    fun `getChapters returns failure on error code`() = runTest {
        coEvery { api.getWeChatChapters() } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Server error"
        )

        val result = repository.getChapters()
        assertTrue(result.isFailure)
        assertEquals("Server error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getChapters returns failure on exception`() = runTest {
        coEvery { api.getWeChatChapters() } throws Exception("Timeout")

        val result = repository.getChapters()
        assertTrue(result.isFailure)
        assertEquals("Timeout", result.exceptionOrNull()?.message)
    }

    // --- getArticles tests ---

    @Test
    fun `getArticles returns success with page data`() = runTest {
        val pageData = PageData(
            datas = listOf(Article(id = 1, title = "Article1")),
            curPage = 0,
            pageCount = 5
        )
        coEvery { api.getWeChatArticles(10L, 0) } returns ApiResponse(data = pageData, errorCode = 0)

        val result = repository.getArticles(10L, 0)
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.datas?.size)
    }

    @Test
    fun `getArticles returns failure on error code`() = runTest {
        coEvery { api.getWeChatArticles(any(), any()) } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Failed"
        )

        val result = repository.getArticles(10L, 0)
        assertTrue(result.isFailure)
        assertEquals("Failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getArticles returns failure on exception`() = runTest {
        coEvery { api.getWeChatArticles(any(), any()) } throws Exception("Network error")

        val result = repository.getArticles(10L, 0)
        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getArticles with different id and page combinations`() = runTest {
        val page2 = PageData(
            datas = listOf(Article(id = 20, title = "P2")),
            curPage = 2,
            pageCount = 10
        )
        coEvery { api.getWeChatArticles(20L, 2) } returns ApiResponse(data = page2, errorCode = 0)

        val result = repository.getArticles(20L, 2)
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.curPage)
    }
}
