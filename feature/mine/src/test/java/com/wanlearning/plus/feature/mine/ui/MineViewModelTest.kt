package com.wanlearning.plus.feature.mine.ui

import app.cash.turbine.test
import com.wanlearning.plus.core.common.datastore.TokenManager
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.CoinInfo
import com.wanlearning.plus.core.model.LoginResponse
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.testing.MainDispatcherRule
import com.wanlearning.plus.feature.mine.data.MineRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MineViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: MineRepository
    private lateinit var viewModel: MineViewModel

    private val isLoginFlow = MutableStateFlow(false)
    private val usernameFlow = MutableStateFlow<String?>(null)

    @Before
    fun setup() {
        repository = mockk()
        every { repository.isLogin() } returns isLoginFlow
        every { repository.getUsername() } returns usernameFlow
        coEvery { repository.getCoinInfo() } returns Result.success(CoinInfo(coinCount = 100, level = 3))
        coEvery { repository.getCollectList(any()) } returns Result.success(
            PageData(
                datas = listOf(Article(id = 1, title = "Collect1")),
                curPage = 0,
                pageCount = 2
            )
        )
    }

    @Test
    fun `init observes login state - not logged in`() = runTest {
        viewModel = MineViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLogin)
            assertTrue(state.coinInfo is UiState.Empty)
            assertTrue(state.collectList is UiState.Empty)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `init observes login state - logged in loads data`() = runTest {
        isLoginFlow.value = true
        usernameFlow.value = "testUser"

        viewModel = MineViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isLogin)
            assertEquals("testUser", state.username)
            assertTrue(state.coinInfo is UiState.Success)
            assertEquals(100, (state.coinInfo as UiState.Success).data.coinCount)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `login success returns login response`() = runTest {
        val loginResponse = LoginResponse(
            id = 1,
            username = "testUser",
            token = "testToken"
        )
        coEvery { repository.login("testUser", "pass") } returns Result.success(loginResponse)

        viewModel = MineViewModel(repository)

        val result = viewModel.login("testUser", "pass")
        assertTrue(result.isSuccess)
        assertEquals("testToken", result.getOrNull()?.token)
    }

    @Test
    fun `login failure returns error`() = runTest {
        coEvery { repository.login("user", "pass") } returns Result.failure(Exception("Wrong password"))

        viewModel = MineViewModel(repository)

        val result = viewModel.login("user", "pass")
        assertTrue(result.isFailure)
        assertEquals("Wrong password", result.exceptionOrNull()?.message)
    }

    @Test
    fun `register success returns login response`() = runTest {
        val loginResponse = LoginResponse(
            id = 2,
            username = "newUser",
            token = "newToken"
        )
        coEvery { repository.register("newUser", "pass", "pass") } returns Result.success(loginResponse)

        viewModel = MineViewModel(repository)

        val result = viewModel.register("newUser", "pass", "pass")
        assertTrue(result.isSuccess)
        assertEquals("newToken", result.getOrNull()?.token)
        assertEquals("newUser", result.getOrNull()?.username)
    }

    @Test
    fun `register failure returns error`() = runTest {
        coEvery { repository.register("user", "pass", "pass") } returns Result.failure(Exception("User exists"))

        viewModel = MineViewModel(repository)

        val result = viewModel.register("user", "pass", "pass")
        assertTrue(result.isFailure)
        assertEquals("User exists", result.exceptionOrNull()?.message)
    }

    @Test
    fun `uncollect removes article from collect list`() = runTest {
        isLoginFlow.value = true
        coEvery { repository.uncollect(1L, 1L) } returns Result.success(Unit)

        viewModel = MineViewModel(repository)

        viewModel.uncollect(1L, 1L)

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.collects.any { it.id == 1L })
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `loadMoreCollects loads next page`() = runTest {
        isLoginFlow.value = true
        val page2Data = PageData(
            datas = listOf(Article(id = 2, title = "Collect2")),
            curPage = 1,
            pageCount = 3
        )
        coEvery { repository.getCollectList(1) } returns Result.success(page2Data)

        viewModel = MineViewModel(repository)
        viewModel.loadMoreCollects()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.currentPage)
            assertEquals(2, state.collects.size)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `loadMoreCollects does nothing when not logged in`() = runTest {
        viewModel = MineViewModel(repository)
        viewModel.loadMoreCollects()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoadMore)
            assertEquals(emptyList<Article>(), state.collects)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `coin info load failure sets error state`() = runTest {
        isLoginFlow.value = true
        coEvery { repository.getCoinInfo() } returns Result.failure(Exception("Coin load failed"))

        viewModel = MineViewModel(repository)

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.coinInfo is UiState.Error)
            assertEquals("Coin load failed", (state.coinInfo as UiState.Error).message)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `refresh reloads coin info and collect list when logged in`() = runTest {
        isLoginFlow.value = true
        val updatedCoinInfo = CoinInfo(coinCount = 200, level = 5)
        coEvery { repository.getCoinInfo() } returns Result.success(updatedCoinInfo)
        val updatedCollects = PageData(
            datas = listOf(Article(id = 10, title = "RefreshedCollect")),
            curPage = 0,
            pageCount = 2
        )
        coEvery { repository.getCollectList(0) } returns Result.success(updatedCollects)

        viewModel = MineViewModel(repository)
        viewModel.refresh()

        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.coinInfo is UiState.Success)
            assertEquals(200, (state.coinInfo as UiState.Success).data.coinCount)
            assertEquals(1, state.collects.size)
            assertEquals("RefreshedCollect", state.collects[0].title)
            cancelAndConsumeRemainingEvents()
        }
    }

    @Test
    fun `refresh does nothing when not logged in`() = runTest {
        viewModel = MineViewModel(repository)
        // Should not trigger any API calls
        viewModel.refresh()

        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLogin)
            assertTrue(state.coinInfo is UiState.Empty)
            cancelAndConsumeRemainingEvents()
        }
    }
}
