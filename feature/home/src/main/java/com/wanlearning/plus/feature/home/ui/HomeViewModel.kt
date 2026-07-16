package com.wanlearning.plus.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Banner
import com.wanlearning.plus.feature.home.data.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val bannerState: UiState<List<Banner>> = UiState.Loading,
    val articles: List<Article> = emptyList(),
    val articlesState: UiState<List<Article>> = UiState.Loading,
    val currentPage: Int = 0,
    val isRefreshing: Boolean = false,
    val isLoadMore: Boolean = false,
    val hasMore: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadBanner()
        refreshArticles()
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        loadBanner()
        refreshArticles()
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadMore || !state.hasMore) return
        _uiState.value = state.copy(isLoadMore = true)
        loadArticles(state.currentPage + 1)
    }

    private fun loadBanner() {
        viewModelScope.launch {
            repository.getBanner()
                .onSuccess { banners ->
                    _uiState.value = _uiState.value.copy(bannerState = UiState.Success(banners))
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(bannerState = UiState.Error(e.message ?: "加载Banner失败"))
                }
        }
    }

    private fun refreshArticles() {
        _uiState.value = _uiState.value.copy(articlesState = UiState.Loading)
        viewModelScope.launch {
            repository.getArticleList(0)
                .onSuccess { pageData ->
                    _uiState.value = _uiState.value.copy(
                        articles = pageData.datas,
                        articlesState = UiState.Success(pageData.datas),
                        currentPage = 0,
                        isRefreshing = false,
                        hasMore = pageData.curPage < pageData.pageCount - 1
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        articlesState = UiState.Error(e.message ?: "加载文章失败"),
                        isRefreshing = false
                    )
                }
        }
    }

    private fun loadArticles(page: Int) {
        viewModelScope.launch {
            repository.getArticleList(page)
                .onSuccess { pageData ->
                    val currentList = _uiState.value.articles.toMutableList()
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
