package com.wanlearning.plus.feature.project.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wanlearning.plus.core.common.result.UiState
import com.wanlearning.plus.core.ui.component.ErrorView
import com.wanlearning.plus.core.ui.component.ArticleListItem
import com.wanlearning.plus.core.ui.component.LoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectScreen(
    onArticleClick: (Long, String, String) -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= listState.layoutInfo.totalItemsCount - 3
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && uiState.hasMore && !uiState.isLoadMore) {
            viewModel.loadMore()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("项目") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Category Tabs
        when (val categories = uiState.categories) {
            is UiState.Success -> {
                ScrollableTabRow(selectedTabIndex = uiState.selectedIndex) {
                    categories.data.forEachIndexed { index, category ->
                        Tab(
                            selected = uiState.selectedIndex == index,
                            onClick = { viewModel.selectCategory(index) },
                            text = { Text(category.name) }
                        )
                    }
                }
            }
            is UiState.Error -> {
                ErrorView(message = categories.message)
            }
            else -> {}
        }

        // Article list
        Box(modifier = Modifier.fillMaxSize()) {
            when (val articlesState = uiState.articlesState) {
                is UiState.Success -> {
                    LazyColumn(state = listState) {
                        items(uiState.articles, key = { it.id }) { article ->
                            ArticleListItem(
                                article = article,
                                onItemClick = {
                                    onArticleClick(article.id, article.link, article.title)
                                },
                                onCollectClick = { isCollected ->
                                    viewModel.updateArticleCollect(article.id, isCollected)
                                }
                            )
                        }
                        if (uiState.isLoadMore) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                        }
                    }
                }
                is UiState.Loading -> LoadingIndicator()
                is UiState.Error -> ErrorView(message = articlesState.message)
                else -> {}
            }
        }
    }
}
