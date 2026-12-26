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
 * 我的收藏页组件
 *
 * @param favoriteSongs 收藏歌曲列表
 * @param isLoading 是否加载中
 * @param onSongClick 歌曲点击回调
 * @param onPlayAll 播放全部回调
 * @param onRemoveFavorite 取消收藏回调
 */
@Composable
fun FavoriteScreen(
    modifier: Modifier = Modifier,
    favoriteSongs: List<Song> = emptyList(),
    isLoading: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onPlayAll: () -> Unit = {},
    onRemoveFavorite: (Song) -> Unit = {}
) {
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
                text = "我的收藏",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )

            if (favoriteSongs.isNotEmpty()) {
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
            }
        }

        Divider(modifier = Modifier.fillMaxWidth())

        // 歌曲列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        if (favoriteSongs.isEmpty()) {
            EmptyState(
                type = EmptyStateType.NO_FAVORITES,
                actionText = "去发现",
                onAction = {}
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = favoriteSongs,
                    key = { song -> song.id }
                ) { song ->
                    // 每行"更多"按钮弹出菜单，提供明确的单条移除入口（红心也可取消收藏）
                    var menuExpanded by remember(song.id) { mutableStateOf(false) }
                    Box {
                        SongItem(
                            song = song,
                            isFavorite = true,
                            onClick = { onSongClick(song) },
                            onFavoriteClick = { onRemoveFavorite(song) },
                            onMoreClick = { menuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "从收藏中移除",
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
                                    onRemoveFavorite(song)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 我的收藏页预览
 */
@Composable
fun FavoriteScreenPreview() {
    val sampleSongs = listOf(
        Song(id = 1, name = "起风了", ar = listOf(Artist(id = 1, name = "买辣椒也用券"))),
        Song(id = 2, name = "晴天", ar = listOf(Artist(id = 2, name = "周杰伦")))
    )

    AlgerMusicTheme {
        FavoriteScreen(
            favoriteSongs = sampleSongs
        )
    }
}