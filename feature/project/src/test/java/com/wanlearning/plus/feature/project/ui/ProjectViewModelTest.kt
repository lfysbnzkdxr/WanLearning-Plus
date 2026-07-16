package com.wanlearning.plus.feature.project.ui

import app.cash.turbine.test
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.model.ProjectCategory
import com.wanlearning.plus.core.testing.MainDispatcherRule
import com.wanlearning.plus.feature.project.data.ProjectRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: ProjectRepository
    private lateinit var viewModel: ProjectViewModel

    private val testCategories = listOf(
        ProjectCategory(id = 100, name = "分类1"),
        ProjectCategory(id = 200, name = "分类2")
    )

    private val testArticles = listOf(
        Article(id = 1, title = "Project1"),
        Article(id = 2, title = "Project2")
    )

    private val testPageData = PageData(
        datas = testArticles,
        curPage = 0,
        pageCount = 3
    )

    @Before
    fun setup() {
        repository = mockk()
        coEvery { repository.getCategories() } returns Result.success(testCategories)
        coEvery { repository.getProjects(any(), any()) } returns Result.success(testPageData)
    }

    @Test
    fun `init loads categories and first category articles`() = runTest {
        viewModel = ProjectViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.categories is UiState.Success)
            assertEquals(testCategories, (state.categories as UiState.Success).data)
            assertTrue(state.articlesState is UiState.Success)
            assertEquals(testArticles, state.articles)
            assertEquals(0, state.selectedIndex)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `init handles categories load failure`() = runTest {
        coEvery { repository.getCategories() } returns Result.failure(Exception("Failed"))

        viewModel = ProjectViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.categories is UiState.Error)
            assertEquals("Failed", (state.categories as UiState.Error).message)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `selectCategory switches to new category`() = runTest {
        val newPageData = PageData(
            datas = listOf(Article(id = 10, title = "NewProject")),
            curPage = 0,
            pageCount = 2
        )
        coEvery { repository.getProjects(0, 200L) } returns Result.success(newPageData)

        viewModel = ProjectViewModel(repository)
        viewModel.selectCategory(1)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.selectedIndex)
            assertEquals(1, state.articles.size)
            assertEquals(10L, state.articles[0].id)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `selectCategory same index does nothing`() = runTest {
        viewModel = ProjectViewModel(repository)
        val stateBefore = viewModel.uiState.value

        viewModel.selectCategory(0)

        val stateAfter = viewModel.uiState.value
        assertEquals(stateBefore.selectedIndex, stateAfter.selectedIndex)
    }

    @Test
    fun `loadMore loads next page`() = runTest {
        val page2Data = PageData(
            datas = listOf(Article(id = 3, title = "More")),
            curPage = 1,
            pageCount = 3
        )
        coEvery { repository.getProjects(1, 100L) } returns Result.success(page2Data)

        viewModel = ProjectViewModel(repository)
        viewModel.loadMore()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.currentPage)
            assertEquals(3, state.articles.size)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `loadMore does nothing when no more pages`() = runTest {
        // Setup: last page (curPage=2, pageCount=3, so hasMore = 2 < 2 = false)
        val lastPageData = PageData(
            datas = listOf(Article(id = 3, title = "Last")),
            curPage = 2,
            pageCount = 3
        )
        coEvery { repository.getProjects(0, 100L) } returns Result.success(lastPageData)

        viewModel = ProjectViewModel(repository)

        // Verify hasMore is false
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.hasMore)
            cancelAndConsumeRemainingEvents()
        }

        // loadMore should be ignored
        viewModel.loadMore()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoadMore)
            assertEquals(1, state.articles.size) // Only original articles
            cancelAndConsumeRemainingEvents()
        }

        // getProjects called only once (init), loadMore should NOT trigger another call
        coVerify(exactly = 1) { repository.getProjects(any(), any()) }
    }
}
