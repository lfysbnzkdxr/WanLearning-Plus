package com.wanlearning.plus.feature.search.ui

import app.cash.turbine.test
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.database.entity.SearchHistoryEntity
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.HotKey
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.testing.MainDispatcherRule
import com.wanlearning.plus.feature.search.data.SearchRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: SearchRepository
    private lateinit var viewModel: SearchViewModel

    private val testHotKeys = listOf(
        HotKey(id = 1, name = "Kotlin"),
        HotKey(id = 2, name = "Compose")
    )

    private val testHistory = listOf(
        SearchHistoryEntity(id = 1, keyword = "test1", timestamp = 1000),
        SearchHistoryEntity(id = 2, keyword = "test2", timestamp = 2000)
    )

    private val searchHistoryFlow = MutableStateFlow(testHistory)

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        coEvery { repository.getHotKeys() } returns Result.success(testHotKeys)
        every { repository.getSearchHistory() } returns searchHistoryFlow
    }

    @Test
    fun `init loads hot keys and search history`() = runTest {
        viewModel = SearchViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.hotKeys is UiState.Success)
            assertEquals(testHotKeys, (state.hotKeys as UiState.Success).data)
            assertEquals(testHistory, state.searchHistory)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `init handles hot keys load failure`() = runTest {
        coEvery { repository.getHotKeys() } returns Result.failure(Exception("Failed"))

        viewModel = SearchViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.hotKeys is UiState.Error)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `onQueryChanged updates query and clears results for blank query`() = runTest {
        viewModel = SearchViewModel(repository)

        viewModel.onQueryChanged("")

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals("", state.query)
            assertTrue(state.searchResults is UiState.Empty)
            assertTrue(state.articles.isEmpty())
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `onQueryChanged with non-blank query triggers debounced search`() = runTest {
        val searchResults = PageData(
            datas = listOf(Article(id = 1, title = "Result1")),
            curPage = 0,
            pageCount = 1
        )
        coEvery { repository.search(0, "Kotlin") } returns Result.success(searchResults)

        viewModel = SearchViewModel(repository)
        viewModel.onQueryChanged("Kotlin")

        // Advance time past the 500ms debounce
        advanceTimeBy(600)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals("Kotlin", state.query)
            assertTrue(state.searchResults is UiState.Success)
            assertEquals(1, state.articles.size)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `onSearch saves history and performs search immediately`() = runTest {
        val searchResults = PageData(
            datas = listOf(Article(id = 10, title = "SearchResult")),
            curPage = 0,
            pageCount = 1
        )
        coEvery { repository.search(0, "Jetpack") } returns Result.success(searchResults)

        viewModel = SearchViewModel(repository)
        viewModel.onSearch("Jetpack")

        coVerify { repository.saveSearchHistory("Jetpack") }

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals("Jetpack", state.query)
            assertTrue(state.searchResults is UiState.Success)
            assertEquals(10L, state.articles[0].id)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `loadMore loads next page of search results`() = runTest {
        val firstPage = PageData(
            datas = listOf(Article(id = 1, title = "First")),
            curPage = 0,
            pageCount = 3
        )
        coEvery { repository.search(0, "Test") } returns Result.success(firstPage)

        val secondPage = PageData(
            datas = listOf(Article(id = 2, title = "Second")),
            curPage = 1,
            pageCount = 3
        )
        coEvery { repository.search(1, "Test") } returns Result.success(secondPage)

        viewModel = SearchViewModel(repository)
        viewModel.onSearch("Test")
        viewModel.loadMore()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.currentPage)
            assertEquals(2, state.articles.size)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `loadMore does nothing when query is blank`() = runTest {
        viewModel = SearchViewModel(repository)
        viewModel.loadMore()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoadMore)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `deleteHistoryItem deletes specific history entry`() = runTest {
        viewModel = SearchViewModel(repository)
        viewModel.deleteHistoryItem(1L)

        coVerify { repository.deleteSearchHistory(1L) }
    }

    @Test
    fun `clearHistory clears all search history`() = runTest {
        viewModel = SearchViewModel(repository)
        viewModel.clearHistory()

        coVerify { repository.clearSearchHistory() }
    }

    @Test
    fun `search failure sets error state`() = runTest {
        coEvery { repository.search(0, "Fail") } returns Result.failure(Exception("Search failed"))

        viewModel = SearchViewModel(repository)
        viewModel.onSearch("Fail")

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.searchResults is UiState.Error)
            assertEquals("Search failed", (state.searchResults as UiState.Error).message)
            cancelAndConsumeRemainingEvents()
        }
    }
}
