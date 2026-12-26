package com.alger.music.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.Song
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 本地音乐页组件
 *
 * @param localSongs 本地歌曲列表
 * @param isLoading 是否加载中
 * @param onSongClick 歌曲点击回调
 * @param onPlayAll 播放全部回调
 * @param onScan 扫描本地音乐回调
 * @param onSettings 设置回调
 */
@Composable
fun LocalMusicScreen(
    modifier: Modifier = Modifier,
    localSongs: List<Song> = emptyList(),
    isLoading: Boolean = false,
    onSongClick: (Song) -> Unit = {},
    onPlayAll: () -> Unit = {},
    onScan: () -> Unit = {},
    onSettings: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 头部
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "本地音乐",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            if (localSongs.isNotEmpty()) {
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

        // 操作栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 扫描
            OutlinedButton(
                onClick = onScan,
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "扫描",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("扫描音乐")
            }

            // 设置
            IconButton(onClick = onSettings) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "设置",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        // 歌曲列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        if (localSongs.isEmpty()) {
            EmptyState(
                type = EmptyStateType.NO_SONGS,
                message = "暂无本地音乐，点击扫描添加",
                actionText = "扫描音乐",
                onAction = onScan
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = localSongs,
                    key = { song -> song.id }
                ) { song ->
                    SongItem(
                        song = song,
                        onClick = { onSongClick(song) }
                    )
                }
            }
        }
    }
}

/**
 * 本地音乐页预览
 */
@Composable
fun LocalMusicScreenPreview() {
    val sampleSongs = listOf(
        Song(
            id = 1L,
            name = "本地歌曲1",
            ar = listOf(com.alger.music.data.model.Artist(id = 0, name = "本地歌手")),
            isFirstPlay = true
        ),
        Song(
            id = 2L,
            name = "本地歌曲2",
            ar = listOf(com.alger.music.data.model.Artist(id = 0, name = "本地歌手")),
            isFirstPlay = true
        )
    )

    AlgerMusicTheme {
        LocalMusicScreen(
            localSongs = sampleSongs
        )
    }
}