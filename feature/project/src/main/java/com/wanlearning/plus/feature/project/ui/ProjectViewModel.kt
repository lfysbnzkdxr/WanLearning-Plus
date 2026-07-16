package com.wanlearning.plus.feature.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.ProjectCategory
import com.wanlearning.plus.feature.project.data.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProjectUiState(
    val categories: UiState<List<ProjectCategory>> = UiState.Loading,
    val selectedIndex: Int = 0,
    val articles: List<Article> = emptyList(),
    val articlesState: UiState<List<Article>> = UiState.Loading,
    val currentPage: Int = 0,
    val isLoadMore: Boolean = false,
    val hasMore: Boolean = true
)

@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectUiState())
    val uiState: StateFlow<ProjectUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories()
                .onSuccess { categories ->
                    _uiState.value = _uiState.value.copy(
                        categories = UiState.Success(categories)
                    )
                    if (categories.isNotEmpty()) {
                        loadArticles(0, categories[0].id)
                    }
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        categories = UiState.Error(e.message ?: "加载分类失败")
                    )
                }
        }
    }

    fun selectCategory(index: Int) {
        val categories = (_uiState.value.categories as? UiState.Success)?.data ?: return
        if (index == _uiState.value.selectedIndex) return
        _uiState.value = _uiState.value.copy(
            selectedIndex = index,
            articles = emptyList(),
            articlesState = UiState.Loading,
            currentPage = 0,
            hasMore = true
        )
        loadArticles(0, categories[index].id)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadMore || !state.hasMore) return
        val categories = (state.categories as? UiState.Success)?.data ?: return
        _uiState.value = state.copy(isLoadMore = true)
        loadArticles(state.currentPage + 1, categories[state.selectedIndex].id)
    }

    private fun loadArticles(page: Int, cid: Long) {
        viewModelScope.launch {
            repository.getProjects(page, cid)
                .onSuccess { pageData ->
                    val currentList = _uiState.value.articles.toMutableList()
                    if (page == 0) currentList.clear()
                    currentList.addAll(pageData.datas)
                    _uiState.value = _uiState.value.copy(
                        articles = currentList,
                        articlesState = UiState.Success(currentList),
                        currentPage = page,
                        isLoadMore = false,
                        hasMore = pageData.curPage < pageData.pageCount - 1
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoadMore = false)
                    if (page == 0) {
                        _uiState.value = _uiState.value.copy(
                            articlesState = UiState.Error(it.message ?: "加载失败")
                        )
                    }
                }
        }
    }

    fun updateArticleCollect(articleId: Long, isCollected: Boolean) {
        val updatedArticles = _uiState.value.articles.map { article ->
            if (article.id == articleId) article.copy(collect = isCollected) else article
        }
        _uiState.value = _uiState.value.copy(articles = updatedArticles)
    }
}
