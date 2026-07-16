package com.wanlearning.plus.feature.mine.data

import com.wanlearning.plus.core.common.datastore.TokenManager
import com.wanlearning.plus.core.model.ApiResponse
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.CoinInfo
import com.wanlearning.plus.core.model.LoginResponse
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.network.api.WanAndroidApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MineRepositoryTest {

    private lateinit var api: WanAndroidApi
    private lateinit var tokenManager: TokenManager
    private lateinit var repository: MineRepository

    @Before
    fun setup() {
        api = mockk()
        tokenManager = mockk(relaxed = true)
        repository = MineRepository(api, tokenManager)
    }

    // --- login tests ---

    @Test
    fun `login success saves token and returns login data`() = runTest {
        val loginResponse = LoginResponse(
            id = 1,
            username = "testUser",
            token = "testToken",
            nickname = "Test"
        )
        coEvery { api.login("testUser", "pass") } returns ApiResponse(
            data = loginResponse, errorCode = 0
        )

        val result = repository.login("testUser", "pass")
        assertTrue(result.isSuccess)
        assertEquals("testToken", result.getOrNull()?.token)
        assertEquals("testUser", result.getOrNull()?.username)

        coVerify { tokenManager.saveLoginInfo(token = "testToken", username = "testUser", userId = 1) }
    }

    @Test
    fun `login failure on error code`() = runTest {
        coEvery { api.login("user", "pass") } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Wrong credentials"
        )

        val result = repository.login("user", "pass")
        assertTrue(result.isFailure)
        assertEquals("Wrong credentials", result.exceptionOrNull()?.message)
    }

    @Test
    fun `login failure on exception`() = runTest {
        coEvery { api.login(any(), any()) } throws Exception("Network error")

        val result = repository.login("user", "pass")
        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    // --- register tests ---

    @Test
    fun `register success saves token and returns login data`() = runTest {
        val loginResponse = LoginResponse(
            id = 2,
            username = "newUser",
            token = "newToken"
        )
        coEvery { api.register("newUser", "pass", "pass") } returns ApiResponse(
            data = loginResponse, errorCode = 0
        )

        val result = repository.register("newUser", "pass", "pass")
        assertTrue(result.isSuccess)
        assertEquals("newToken", result.getOrNull()?.token)

        coVerify { tokenManager.saveLoginInfo(token = "newToken", username = "newUser", userId = 2) }
    }

    @Test
    fun `register failure on error code`() = runTest {
        coEvery { api.register(any(), any(), any()) } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "User exists"
        )

        val result = repository.register("user", "pass", "pass")
        assertTrue(result.isFailure)
    }

    // --- logout tests ---

    @Test
    fun `logout calls api and clears token`() = runTest {
        coEvery { api.logout() } returns ApiResponse(errorCode = 0)

        val result = repository.logout()
        assertTrue(result.isSuccess)

        coVerify { tokenManager.clearLoginInfo() }
    }

    // --- getCoinInfo tests ---

    @Test
    fun `getCoinInfo returns success with coin data`() = runTest {
        val coinInfo = CoinInfo(coinCount = 500, level = 5, username = "testUser")
        coEvery { api.getUserCoinInfo() } returns ApiResponse(data = coinInfo, errorCode = 0)

        val result = repository.getCoinInfo()
        assertTrue(result.isSuccess)
        assertEquals(500, result.getOrNull()?.coinCount)
        assertEquals(5, result.getOrNull()?.level)
    }

    @Test
    fun `getCoinInfo returns failure on error code`() = runTest {
        coEvery { api.getUserCoinInfo() } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Not logged in"
        )

        val result = repository.getCoinInfo()
        assertTrue(result.isFailure)
        assertEquals("Not logged in", result.exceptionOrNull()?.message)
    }

    // --- getCollectList tests ---

    @Test
    fun `getCollectList returns success with page data`() = runTest {
        val pageData = PageData(
            datas = listOf(Article(id = 1, title = "Collect1")),
            curPage = 0,
            pageCount = 3
        )
        coEvery { api.getCollectList(0) } returns ApiResponse(data = pageData, errorCode = 0)

        val result = repository.getCollectList(0)
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.datas?.size)
    }

    @Test
    fun `getCollectList returns failure on error`() = runTest {
        coEvery { api.getCollectList(any()) } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Failed"
        )

        val result = repository.getCollectList(0)
        assertTrue(result.isFailure)
    }

    // --- uncollect tests ---

    @Test
    fun `uncollect returns success on success response`() = runTest {
        coEvery { api.uncollectArticleFromList(1L, 1L) } returns ApiResponse(errorCode = 0)

        val result = repository.uncollect(1L, 1L)
        assertTrue(result.isSuccess)
    }

    @Test
    fun `uncollect returns failure on error code`() = runTest {
        coEvery { api.uncollectArticleFromList(any(), any()) } returns ApiResponse(
            errorCode = -1, errorMsg = "Uncollect failed"
        )

        val result = repository.uncollect(1L, 1L)
        assertTrue(result.isFailure)
        assertEquals("Uncollect failed", result.exceptionOrNull()?.message)
    }
}
