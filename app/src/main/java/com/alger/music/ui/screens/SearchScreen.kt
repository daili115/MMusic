package com.alger.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 搜索页组件
 *
 * @param hotSearches 热搜列表
 * @param searchHistory 搜索历史
 * @param onSearch 搜索回调
 * @param onHotSearchClick 热搜点击回调
 * @param onHistoryClick 历史点击回调
 * @param onClearHistory 清空历史回调
 */
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    hotSearches: List<HotSearch> = emptyList(),
    searchHistory: List<String> = emptyList(),
    isLoading: Boolean = false,
    onSearch: (String) -> Unit = {},
    onHotSearchClick: (HotSearch) -> Unit = {},
    onHistoryClick: (String) -> Unit = {},
    onClearHistory: () -> Unit = {},
    onRemoveHistory: (String) -> Unit = {}
) {
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 搜索栏
        SearchBar(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.padding(16.dp),
            showLeadingIcon = true,
            leadingIcon = Icons.Filled.ArrowBack,
            onSearch = { onSearch(searchText) },
            onLeadingClick = {}
        )

        if (isLoading) {
            FullScreenLoading()
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 搜索历史
            if (searchHistory.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "搜索历史",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            TextButton(onClick = onClearHistory) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "清空历史",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "清空",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        SearchHistoryList(
                            history = searchHistory,
                            onItemClick = onHistoryClick,
                            onRemoveClick = onRemoveHistory
                        )
                    }
                }
            }

            // 热搜榜
            if (hotSearches.isNotEmpty()) {
                item {
                    Column {
                        Text(
                            text = "热搜榜",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        HotSearchList(
                            hotSearches = hotSearches,
                            onItemClick = onHotSearchClick
                        )
                    }
                }
            }
        }
    }
}

/**
 * 搜索历史列表组件
 */
@Composable
private fun SearchHistoryList(
    history: List<String>,
    modifier: Modifier = Modifier,
    onItemClick: (String) -> Unit = {},
    onRemoveClick: (String) -> Unit = {}
) {
    // 嵌套在 LazyColumn item 内，必须用普通 Column（嵌套 LazyColumn 会因无限高度约束崩溃）
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        history.forEach { keyword ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onItemClick(keyword) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = "历史",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = keyword,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { onRemoveClick(keyword) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * 热搜列表组件
 */
@Composable
private fun HotSearchList(
    hotSearches: List<HotSearch>,
    modifier: Modifier = Modifier,
    onItemClick: (HotSearch) -> Unit = {}
) {
    // 嵌套在 LazyColumn item 内，必须用普通 Column（嵌套 LazyColumn 会因无限高度约束崩溃）
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        hotSearches.forEachIndexed { index, hotSearch ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onItemClick(hotSearch) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 序号
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (index < 3)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(32.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // 搜索词
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = hotSearch.searchWord,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // 热度图标
                        if (hotSearch.iconType == 1) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "热",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                        } else if (hotSearch.iconType == 2) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.NewReleases,
                                contentDescription = "新",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // 描述
                    if (!hotSearch.content.isNullOrBlank()) {
                        Text(
                            text = hotSearch.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * 搜索页预览
 */
@Composable
fun SearchScreenPreview() {
    val sampleHotSearches = listOf(
        HotSearch(searchWord = "周杰伦", score = 1000000, iconType = 1, content = "华语天王"),
        HotSearch(searchWord = "起风了", score = 800000, iconType = 2),
        HotSearch(searchWord = "新歌", score = 500000)
    )

    val sampleHistory = listOf("周杰伦", "晴天", "稻香")

    AlgerMusicTheme {
        SearchScreen(
            hotSearches = sampleHotSearches,
            searchHistory = sampleHistory
        )
    }
}