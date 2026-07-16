package com.wanlearning.plus.feature.project.data

import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.PageData
import com.wanlearning.plus.core.model.ProjectCategory
import com.wanlearning.plus.core.network.api.WanAndroidApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val api: WanAndroidApi
) {
    suspend fun getCategories(): Result<List<ProjectCategory>> = runCatching {
        val response = api.getProjectCategories()
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }

    suspend fun getProjects(page: Int, cid: Long): Result<PageData<Article>> = runCatching {
        val response = api.getProjectList(page, cid)
        if (response.errorCode == 0 && response.data != null) response.data!!
        else throw Exception(response.errorMsg)
    }
}
