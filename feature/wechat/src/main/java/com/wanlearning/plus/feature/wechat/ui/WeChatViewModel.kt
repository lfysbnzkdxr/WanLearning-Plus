package com.wanlearning.plus.feature.wechat.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.Chapter
import com.wanlearning.plus.feature.wechat.data.WeChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WeChatUiState(
    val chapters: UiState<List<Chapter>> = UiState.Loading,
    val selectedIndex: Int = 0,
    val articles: List<Article> = emptyList(),
    val articlesState: UiState<List<Article>> = UiState.Loading,
    val currentPage: Int = 0,
    val isLoadMore: Boolean = false,
    val hasMore: Boolean = true
)

@HiltViewModel
class WeChatViewModel @Inject constructor(
    private val repository: WeChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeChatUiState())
    val uiState: StateFlow<WeChatUiState> = _uiState.asStateFlow()

    init {
        loadChapters()
    }

    private fun loadChapters() {
        viewModelScope.launch {
            repository.getChapters()
                .onSuccess { chapters ->
                    _uiState.value = _uiState.value.copy(chapters = UiState.Success(chapters))
                    if (chapters.isNotEmpty()) loadArticles(chapters[0].id, 0)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        chapters = UiState.Error(e.message ?: "加载失败")
                    )
                }
        }
    }

    fun selectChapter(index: Int) {
        val chapters = (_uiState.value.chapters as? UiState.Success)?.data ?: return
        if (index == _uiState.value.selectedIndex) return
        _uiState.value = _uiState.value.copy(
            selectedIndex = index, articles = emptyList(),
            articlesState = UiState.Loading, currentPage = 0, hasMore = true
        )
        loadArticles(chapters[index].id, 0)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadMore || !state.hasMore) return
        val chapters = (state.chapters as? UiState.Success)?.data ?: return
        _uiState.value = state.copy(isLoadMore = true)
        loadArticles(chapters[state.selectedIndex].id, state.currentPage + 1)
    }

    private fun loadArticles(id: Long, page: Int) {
        viewModelScope.launch {
            repository.getArticles(id, page)
                .onSuccess { pageData ->
                    val list = _uiState.value.articles.toMutableList()
                    if (page == 0) list.clear()
                    list.addAll(pageData.datas)
                    _uiState.value = _uiState.value.copy(
                        articles = list, articlesState = UiState.Success(list),
                        currentPage = page, isLoadMore = false,
                        hasMore = pageData.curPage < pageData.pageCount - 1
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(isLoadMore = false)
                    if (page == 0) _uiState.value = _uiState.value.copy(
                        articlesState = UiState.Error(it.message ?: "加载失败")
                    )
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
