package com.wanlearning.plus.feature.project.data

import com.wanlearning.plus.core.model.ApiResponse
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.model.ProjectCategory
import com.wanlearning.plus.core.network.api.WanAndroidApi
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectRepositoryTest {

    private lateinit var api: WanAndroidApi
    private lateinit var repository: ProjectRepository

    @Before
    fun setup() {
        api = mockk()
        repository = ProjectRepository(api)
    }

    // --- getCategories tests ---

    @Test
    fun `getCategories returns success with categories`() = runTest {
        val categories = listOf(
            ProjectCategory(id = 1, name = "Category1"),
            ProjectCategory(id = 2, name = "Category2")
        )
        coEvery { api.getProjectCategories() } returns ApiResponse(data = categories, errorCode = 0)

        val result = repository.getCategories()
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("Category1", result.getOrNull()?.first()?.name)
    }

    @Test
    fun `getCategories returns failure on error code`() = runTest {
        coEvery { api.getProjectCategories() } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Error"
        )

        val result = repository.getCategories()
        assertTrue(result.isFailure)
        assertEquals("Error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getCategories returns failure on exception`() = runTest {
        coEvery { api.getProjectCategories() } throws Exception("Timeout")

        val result = repository.getCategories()
        assertTrue(result.isFailure)
        assertEquals("Timeout", result.exceptionOrNull()?.message)
    }

    // --- getProjects tests ---

    @Test
    fun `getProjects returns success with page data`() = runTest {
        val pageData = PageData(
            datas = listOf(Article(id = 1, title = "Project1")),
            curPage = 0,
            pageCount = 5
        )
        coEvery { api.getProjectList(0, 100L) } returns ApiResponse(data = pageData, errorCode = 0)

        val result = repository.getProjects(0, 100L)
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.datas?.size)
    }

    @Test
    fun `getProjects returns failure on error code`() = runTest {
        coEvery { api.getProjectList(any(), any()) } returns ApiResponse(
            data = null, errorCode = -1, errorMsg = "Load failed"
        )

        val result = repository.getProjects(0, 100L)
        assertTrue(result.isFailure)
        assertEquals("Load failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getProjects returns failure on exception`() = runTest {
        coEvery { api.getProjectList(any(), any()) } throws Exception("Network error")

        val result = repository.getProjects(0, 100L)
        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `getProjects with different pages and category ids`() = runTest {
        val page2 = PageData(
            datas = listOf(Article(id = 10, title = "P2")),
            curPage = 2,
            pageCount = 10
        )
        coEvery { api.getProjectList(2, 200L) } returns ApiResponse(data = page2, errorCode = 0)

        val result = repository.getProjects(2, 200L)
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.curPage)
        assertEquals(1, result.getOrNull()?.datas?.size)
        assertEquals("P2", result.getOrNull()?.datas?.first()?.title)
    }
}
