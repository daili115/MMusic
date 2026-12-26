package com.alger.music.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 播放历史页组件
 *
 * @param historySongs 播放历史歌曲列表
 * @param isLoading 是否加载中
 * @param onSongClick 歌曲点击回调
 * @param onPlayAll 播放全部回调
 * @param onClearHistory 清空历史回调
 * @param onRemoveHistory 移除历史回调
 */
@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    historySongs: List<Song> = emptyList(),
    isLoading: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onPlayAll: () -> Unit = {},
    onClearHistory: () -> Unit = {},
    onRemoveHistory: (Song) -> Unit = {}
) {
    // 清空历史确认弹窗（防止误触一键清空）
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 头部：返回 + 标题 + 操作
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "播放历史",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )

            if (historySongs.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPlayAll,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "播放全部",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("播放全部")
                    }

                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "清空历史",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Divider(modifier = Modifier.fillMaxWidth())

        // 歌曲列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        if (historySongs.isEmpty()) {
            EmptyState(
                type = EmptyStateType.NO_HISTORY,
                actionText = "去发现",
                onAction = {}
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = historySongs,
                    key = { song -> song.id }
                ) { song ->
                    // 每行"更多"按钮弹出菜单，支持单条删除
                    var menuExpanded by remember(song.id) { mutableStateOf(false) }
                    Box {
                        SongItem(
                            song = song,
                            style = SongItemStyle.COMPACT,
                            onClick = { onSongClick(song) },
                            onMoreClick = { menuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "从历史中删除",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onRemoveHistory(song)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    // 清空历史确认弹窗
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(text = "清空播放历史", style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Text(
                    text = "将清除全部 ${historySongs.size} 条播放记录，此操作不可恢复。仅删除单条请点击歌曲右侧的「更多」按钮。",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearHistory()
                    }
                ) {
                    Text("清空", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 播放历史页预览
 */
@Composable
fun HistoryScreenPreview() {
    val sampleSongs = listOf(
        Song(id = 1, name = "起风了", ar = listOf(Artist(id = 1, name = "买辣椒也用券"))),
        Song(id = 2, name = "晴天", ar = listOf(Artist(id = 2, name = "周杰伦")))
    )

    AlgerMusicTheme {
        HistoryScreen(
            historySongs = sampleSongs
        )
    }
}