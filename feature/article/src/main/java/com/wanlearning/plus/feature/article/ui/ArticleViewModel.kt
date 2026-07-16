package com.wanlearning.plus.feature.article.ui

import androidx.lifecycle.ViewModel
import com.wanlearning.plus.core.network.api.WanAndroidApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.viewModelScope

data class ArticleUiState(
    val isCollected: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class ArticleViewModel @Inject constructor(
    private val api: WanAndroidApi
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArticleUiState())
    val uiState: StateFlow<ArticleUiState> = _uiState.asStateFlow()

    fun setCollected(isCollected: Boolean) {
        _uiState.value = _uiState.value.copy(isCollected = isCollected)
    }

    fun toggleCollect(articleId: Long, currentState: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = if (currentState) {
                    api.uncollectArticle(articleId)
                } else {
                    api.collectArticle(articleId)
                }
                if (response.errorCode == 0) {
                    _uiState.value = _uiState.value.copy(
                        isCollected = !currentState,
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}
