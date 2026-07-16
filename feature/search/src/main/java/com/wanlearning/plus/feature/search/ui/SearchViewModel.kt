package com.wanlearning.plus.feature.search.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.database.entity.SearchHistoryEntity
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.HotKey
import com.wanlearning.plus.feature.search.data.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val hotKeys: UiState<List<HotKey>> = UiState.Loading,
    val searchHistory: List<SearchHistoryEntity> = emptyList(),
    val searchResults: UiState<List<Article>> = UiState.Empty,
    val articles: List<Article> = emptyList(),
    val currentPage: Int = 0,
    val isLoadMore: Boolean = false,
    val hasMore: Boolean = true
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: SearchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadHotKeys()
        loadSearchHistory()
    }

    private fun loadHotKeys() {
        viewModelScope.launch {
            repository.getHotKeys()
                .onSuccess { keys ->
                    _uiState.value = _uiState.value.copy(hotKeys = UiState.Success(keys))
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        hotKeys = UiState.Error(e.message ?: "加载热门搜索失败")
                    )
                }
        }
    }

    private fun loadSearchHistory() {
        viewModelScope.launch {
            repository.getSearchHistory().collect { history ->
                _uiState.value = _uiState.value.copy(searchHistory = history)
            }
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                searchResults = UiState.Empty,
                articles = emptyList(),
                currentPage = 0,
                hasMore = true
            )
            return
        }
        searchJob = viewModelScope.launch {
            delay(500)
            performSearch(query, 0)
        }
    }

    fun onSearch(keyword: String) {
        _uiState.value = _uiState.value.copy(query = keyword)
        searchJob?.cancel()
        viewModelScope.launch {
            repository.saveSearchHistory(keyword)
            performSearch(keyword, 0)
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadMore || !state.hasMore || state.query.isBlank()) return
        _uiState.value = state.copy(isLoadMore = true)
        viewModelScope.launch {
            performSearch(state.query, state.currentPage + 1)
        }
    }

    private suspend fun performSearch(keyword: String, page: Int) {
        repository.search(page, keyword)
            .onSuccess { pageData ->
                val list = _uiState.value.articles.toMutableList()
                if (page == 0) list.clear()
                list.addAll(pageData.datas)
                _uiState.value = _uiState.value.copy(
                    articles = list,
                    searchResults = if (list.isEmpty()) UiState.Empty else UiState.Success(list),
                    currentPage = page,
                    isLoadMore = false,
                    hasMore = pageData.curPage < pageData.pageCount - 1
                )
            }
            .onFailure {
                _uiState.value = _uiState.value.copy(isLoadMore = false)
                if (page == 0) {
                    _uiState.value = _uiState.value.copy(
                        searchResults = UiState.Error(it.message ?: "搜索失败")
                    )
                }
            }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteSearchHistory(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    fun updateArticleCollect(articleId: Long, isCollected: Boolean) {
        val updatedArticles = _uiState.value.articles.map { article ->
            if (article.id == articleId) article.copy(collect = isCollected) else article
        }
        _uiState.value = _uiState.value.copy(articles = updatedArticles)
    }
}
