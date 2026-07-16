package com.wanlearning.plus.feature.mine.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.model.Article
import com.wanlearning.plus.core.model.CoinInfo
import com.wanlearning.plus.core.model.LoginResponse
import com.wanlearning.plus.feature.mine.data.MineRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MineUiState(
    val isLogin: Boolean = false,
    val username: String? = null,
    val coinInfo: UiState<CoinInfo> = UiState.Empty,
    val collectList: UiState<List<Article>> = UiState.Empty,
    val collects: List<Article> = emptyList(),
    val currentPage: Int = 0,
    val isLoadMore: Boolean = false,
    val hasMore: Boolean = true
)

@HiltViewModel
class MineViewModel @Inject constructor(
    private val repository: MineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MineUiState())
    val uiState: StateFlow<MineUiState> = _uiState.asStateFlow()

    init {
        observeLoginState()
    }

    private fun observeLoginState() {
        viewModelScope.launch {
            repository.isLogin().collect { isLogin ->
                _uiState.value = _uiState.value.copy(isLogin = isLogin)
                if (isLogin) {
                    loadCoinInfo()
                    loadCollectList(0)
                } else {
                    _uiState.value = _uiState.value.copy(
                        coinInfo = UiState.Empty,
                        collectList = UiState.Empty,
                        collects = emptyList()
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.getUsername().collect { username ->
                _uiState.value = _uiState.value.copy(username = username)
            }
        }
    }

    private fun loadCoinInfo() {
        viewModelScope.launch {
            repository.getCoinInfo()
                .onSuccess { info ->
                    _uiState.value = _uiState.value.copy(coinInfo = UiState.Success(info))
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        coinInfo = UiState.Error(e.message ?: "加载积分信息失败")
                    )
                }
        }
    }

    private fun loadCollectList(page: Int) {
        viewModelScope.launch {
            repository.getCollectList(page)
                .onSuccess { pageData ->
                    val list = _uiState.value.collects.toMutableList()
                    if (page == 0) list.clear()
                    list.addAll(pageData.datas)
                    _uiState.value = _uiState.value.copy(
                        collects = list,
                        collectList = UiState.Success(list),
                        currentPage = page,
                        isLoadMore = false,
                        hasMore = pageData.curPage < pageData.pageCount - 1
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoadMore = false)
                    if (page == 0) {
                        _uiState.value = _uiState.value.copy(
                            collectList = UiState.Error(e.message ?: "加载收藏列表失败")
                        )
                    }
                }
        }
    }

    fun loadMoreCollects() {
        val state = _uiState.value
        if (state.isLoadMore || !state.hasMore || !state.isLogin) return
        _uiState.value = state.copy(isLoadMore = true)
        loadCollectList(state.currentPage + 1)
    }

    fun uncollect(id: Long, originId: Long) {
        viewModelScope.launch {
            repository.uncollect(id, originId)
                .onSuccess {
                    val list = _uiState.value.collects.filter { it.id != id }
                    _uiState.value = _uiState.value.copy(
                        collects = list,
                        collectList = UiState.Success(list)
                    )
                }
        }
    }

    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return repository.login(username, password)
    }

    suspend fun register(username: String, password: String, repassword: String): Result<LoginResponse> {
        return repository.register(username, password, repassword)
    }

    fun refresh() {
        if (_uiState.value.isLogin) {
            loadCoinInfo()
            loadCollectList(0)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = MineUiState()
        }
    }
}
