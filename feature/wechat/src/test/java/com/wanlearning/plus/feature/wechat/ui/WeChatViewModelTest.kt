package com.wanlearning.plus.feature.wechat.ui

import app.cash.turbine.test
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Chapter
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.testing.MainDispatcherRule
import com.wanlearning.plus.feature.wechat.data.WeChatRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeChatViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: WeChatRepository
    private lateinit var viewModel: WeChatViewModel

    private val testChapters = listOf(
        Chapter(id = 10, name = "公众号1"),
        Chapter(id = 20, name = "公众号2")
    )

    private val testArticles = listOf(
        Article(id = 1, title = "WeChatArticle1"),
        Article(id = 2, title = "WeChatArticle2")
    )

    private val testPageData = PageData(
        datas = testArticles,
        curPage = 0,
        pageCount = 3
    )

    @Before
    fun setup() {
        repository = mockk()
        coEvery { repository.getChapters() } returns Result.success(testChapters)
        coEvery { repository.getArticles(any(), any()) } returns Result.success(testPageData)
    }

    @Test
    fun `init loads chapters and first chapter articles`() = runTest {
        viewModel = WeChatViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.chapters is UiState.Success)
            assertEquals(testChapters, (state.chapters as UiState.Success).data)
            assertTrue(state.articlesState is UiState.Success)
            assertEquals(testArticles, state.articles)
            assertEquals(0, state.selectedIndex)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `init handles chapters load failure`() = runTest {
        coEvery { repository.getChapters() } returns Result.failure(Exception("Network error"))

        viewModel = WeChatViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.chapters is UiState.Error)
            assertEquals("Network error", (state.chapters as UiState.Error).message)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `selectChapter switches chapter and loads articles`() = runTest {
        val newPageData = PageData(
            datas = listOf(Article(id = 100, title = "NewArticle")),
            curPage = 0,
            pageCount = 2
        )
        coEvery { repository.getArticles(20L, 0) } returns Result.success(newPageData)

        viewModel = WeChatViewModel(repository)
        viewModel.selectChapter(1)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.selectedIndex)
            assertEquals(1, state.articles.size)
            assertEquals(100L, state.articles[0].id)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `selectChapter same index does nothing`() = runTest {
        viewModel = WeChatViewModel(repository)
        val stateBefore = viewModel.uiState.value

        viewModel.selectChapter(0)

        val stateAfter = viewModel.uiState.value
        assertEquals(stateBefore.selectedIndex, stateAfter.selectedIndex)
    }

    @Test
    fun `loadMore loads next page for current chapter`() = runTest {
        val page2Data = PageData(
            datas = listOf(Article(id = 50, title = "More")),
            curPage = 1,
            pageCount = 3
        )
        coEvery { repository.getArticles(10L, 1) } returns Result.success(page2Data)

        viewModel = WeChatViewModel(repository)
        viewModel.loadMore()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.currentPage)
            assertEquals(3, state.articles.size)
            cancelAndConsumeRemainingEvents()
        }
    }
}
