package com.wanlearning.plus.feature.home.ui

import app.cash.turbine.test
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Banner
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.testing.MainDispatcherRule
import com.wanlearning.plus.feature.home.data.HomeRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: HomeRepository
    private lateinit var viewModel: HomeViewModel

    private val testBanners = listOf(
        Banner(id = 1, title = "Banner1", url = "https://example.com/1"),
        Banner(id = 2, title = "Banner2", url = "https://example.com/2")
    )

    private val testArticles = listOf(
        Article(id = 1, title = "Article1"),
        Article(id = 2, title = "Article2")
    )

    private val testPageData = PageData(
        datas = testArticles,
        curPage = 0,
        pageCount = 5,
        total = 100
    )

    @Before
    fun setup() {
        repository = mockk()
        coEvery { repository.getBanner() } returns Result.success(testBanners)
        coEvery { repository.getArticleList(any()) } returns Result.success(testPageData)
    }

    @Test
    fun `init loads banner and articles successfully`() = runTest {
        viewModel = HomeViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            // Banner loaded
            assertTrue(state.bannerState is UiState.Success)
            assertEquals(testBanners, (state.bannerState as UiState.Success).data)
            // Articles loaded
            assertTrue(state.articlesState is UiState.Success)
            assertEquals(testArticles, state.articles)
            assertEquals(0, state.currentPage)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `init handles banner load failure`() = runTest {
        coEvery { repository.getBanner() } returns Result.failure(Exception("Network error"))

        viewModel = HomeViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.bannerState is UiState.Error)
            assertEquals("Network error", (state.bannerState as UiState.Error).message)
            // Articles should still load
            assertTrue(state.articlesState is UiState.Success)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `init handles articles load failure`() = runTest {
        coEvery { repository.getArticleList(any()) } returns Result.failure(Exception("Load failed"))

        viewModel = HomeViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.articlesState is UiState.Error)
            assertEquals("Load failed", (state.articlesState as UiState.Error).message)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `loadMore loads next page`() = runTest {
        val page2Data = PageData(
            datas = listOf(Article(id = 3, title = "Article3")),
            curPage = 1,
            pageCount = 5
        )
        coEvery { repository.getArticleList(1) } returns Result.success(page2Data)

        viewModel = HomeViewModel(repository)
        viewModel.loadMore()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.currentPage)
            assertEquals(3, state.articles.size)
            assertTrue(state.articles.any { it.id == 3L })
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `loadMore does nothing when no more pages`() = runTest {
        val lastPageData = PageData(
            datas = testArticles,
            curPage = 4,
            pageCount = 5
        )
        coEvery { repository.getArticleList(0) } returns Result.success(lastPageData)

        viewModel = HomeViewModel(repository)

        // hasMore should be false (curPage 4 < pageCount-1 4 => false)
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.hasMore)
            cancelAndConsumeRemainingEvents()
        }

        viewModel.loadMore()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoadMore)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `updateArticleCollect updates correct article`() = runTest {
        viewModel = HomeViewModel(repository)

        viewModel.updateArticleCollect(1L, true)

        viewModel.uiState.test {
            val state = awaitItem()
            val updated = state.articles.find { it.id == 1L }
            assertNotNull(updated)
            assertTrue(updated!!.collect)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `refresh reloads banner and articles`() = runTest {
        val refreshedBanners = listOf(Banner(id = 10, title = "NewBanner"))
        val refreshedArticles = listOf(Article(id = 10, title = "NewArticle"))
        val refreshedPageData = PageData(
            datas = refreshedArticles,
            curPage = 0,
            pageCount = 5
        )
        coEvery { repository.getBanner() } returns Result.success(refreshedBanners)
        coEvery { repository.getArticleList(0) } returns Result.success(refreshedPageData)

        viewModel = HomeViewModel(repository)
        viewModel.refresh()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.bannerState is UiState.Success)
            assertEquals("NewBanner", (state.bannerState as UiState.Success).data[0].title)
            assertTrue(state.articlesState is UiState.Success)
            assertEquals(1, state.articles.size)
            assertEquals("NewArticle", state.articles[0].title)
            assertEquals(0, state.currentPage)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `refresh handles banner failure gracefully`() = runTest {
        coEvery { repository.getBanner() } returns Result.failure(Exception("Banner error"))

        viewModel = HomeViewModel(repository)
        viewModel.refresh()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.bannerState is UiState.Error)
            assertEquals("Banner error", (state.bannerState as UiState.Error).message)
            cancelAndConsumeRemainingEvents()
        }
    }
}
