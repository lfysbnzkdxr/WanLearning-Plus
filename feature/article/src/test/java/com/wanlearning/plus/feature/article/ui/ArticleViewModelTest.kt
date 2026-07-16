package com.wanlearning.plus.feature.article.ui

import app.cash.turbine.test
import com.wanlearning.plus.core.network.api.WanAndroidApi
import com.wanlearning.plus.core.model.ApiResponse
import com.wanlearning.plus.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArticleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var api: WanAndroidApi
    private lateinit var viewModel: ArticleViewModel

    @Before
    fun setup() {
        api = mockk()
    }

    @Test
    fun `initial state is not collected and not loading`() = runTest {
        viewModel = ArticleViewModel(api)

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isCollected)
            assertFalse(state.isLoading)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `setCollected updates collect state`() = runTest {
        viewModel = ArticleViewModel(api)
        viewModel.setCollected(true)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isCollected)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `toggleCollect collects article when not collected`() = runTest {
        coEvery { api.collectArticle(1L) } returns ApiResponse(errorCode = 0)

        viewModel = ArticleViewModel(api)
        viewModel.toggleCollect(1L, false)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isCollected)
            assertFalse(state.isLoading)
            cancelAndConsumeRemainingEvents()
        }

        coVerify { api.collectArticle(1L) }
    }

    @Test
    fun `toggleCollect uncollects article when already collected`() = runTest {
        coEvery { api.uncollectArticle(1L) } returns ApiResponse(errorCode = 0)

        viewModel = ArticleViewModel(api)
        viewModel.setCollected(true)
        viewModel.toggleCollect(1L, true)

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isCollected)
            assertFalse(state.isLoading)
            cancelAndConsumeRemainingEvents()
        }

        coVerify { api.uncollectArticle(1L) }
    }

    @Test
    fun `toggleCollect handles API error and rolls back state`() = runTest {
        coEvery { api.collectArticle(1L) } throws Exception("Network error")

        viewModel = ArticleViewModel(api)

        // Before toggle: not collected, not loading
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isCollected)
            assertFalse(state.isLoading)
            cancelAndConsumeRemainingEvents()
        }

        viewModel.toggleCollect(1L, false)

        // After error: isCollected should remain false (unchanged), isLoading should be false
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isCollected)
            assertFalse(state.isLoading)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `toggleCollect error preserves original collect state`() = runTest {
        // Scenario: article IS collected, try to uncollect, API fails
        // Expected: isCollected should remain true (preserved original state)
        coEvery { api.uncollectArticle(1L) } throws Exception("Network error")

        viewModel = ArticleViewModel(api)
        viewModel.setCollected(true)

        viewModel.toggleCollect(1L, true)

        // isCollected should remain true (not rolled back to false)
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isCollected)
            assertFalse(state.isLoading)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `toggleCollect sets isLoading true then false on success`() = runTest {
        // Use CompletableDeferred to pause the API call, allowing us to observe isLoading=true
        val apiGate = CompletableDeferred<ApiResponse<Any>>()
        coEvery { api.collectArticle(any()) } coAnswers { apiGate.await() }

        viewModel = ArticleViewModel(api)

        // Start toggle - with UnconfinedTestDispatcher, coroutine runs eagerly
        // isLoading=true is set synchronously, then API call suspends at apiGate
        viewModel.toggleCollect(1L, false)

        // Observe intermediate state: isLoading=true, API still pending
        viewModel.uiState.test {
            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)
            assertFalse(loadingState.isCollected)
            cancelAndConsumeRemainingEvents()
        }

        // Complete the API call
        apiGate.complete(ApiResponse(errorCode = 0))

        // Final state: isLoading=false, isCollected=true
        viewModel.uiState.test {
            val finalState = awaitItem()
            assertFalse(finalState.isLoading)
            assertTrue(finalState.isCollected)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `toggleCollect sets isLoading true then false on error`() = runTest {
        // Use CompletableDeferred to pause the API call, allowing us to observe isLoading=true
        val apiGate = CompletableDeferred<ApiResponse<Any>>()
        coEvery { api.collectArticle(any()) } coAnswers { apiGate.await() }

        viewModel = ArticleViewModel(api)

        // Start toggle
        viewModel.toggleCollect(1L, false)

        // Observe intermediate state: isLoading=true
        viewModel.uiState.test {
            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)
            assertFalse(loadingState.isCollected)
            cancelAndConsumeRemainingEvents()
        }

        // Complete with error
        apiGate.completeExceptionally(Exception("Network error"))

        // Final state: isLoading=false, isCollected unchanged (false)
        viewModel.uiState.test {
            val finalState = awaitItem()
            assertFalse(finalState.isLoading)
            assertFalse(finalState.isCollected)
            cancelAndConsumeRemainingEvents()
        }
    }
}
