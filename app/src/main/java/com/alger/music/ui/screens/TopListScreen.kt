package com.alger.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
 * 排行榜页组件
 *
 * @param topLists 排行榜列表
 * @param isLoading 是否加载中
 * @param onTopListClick 排行榜点击回调
 */
@Composable
fun TopListScreen(
    modifier: Modifier = Modifier,
    topLists: List<Playlist> = emptyList(),
    isLoading: Boolean = false,
    onTopListClick: (Playlist) -> Unit = {}
) {
    if (isLoading) {
        FullScreenLoading()
        return
    }

    if (topLists.isEmpty()) {
        EmptyState(type = EmptyStateType.NO_DATA)
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(
            items = topLists,
            key = { _, playlist -> playlist.id }
        ) { index, playlist ->
            TopListItem(
                playlist = playlist,
                rank = index + 1,
                onClick = { onTopListClick(playlist) }
            )
        }
    }
}

/**
 * 排行榜项组件
 */
@Composable
private fun TopListItem(
    playlist: Playlist,
    rank: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 排名
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (rank <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 歌单信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "播放${formatPlayCount(playlist.playCount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 播放按钮
            IconButton(
                onClick = onClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "播放",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * 排行榜页预览
 */
@Composable
fun TopListScreenPreview() {
    val sampleTopLists = listOf(
        Playlist(id = 1, name = "飙升榜", playCount = 10000000),
        Playlist(id = 2, name = "新歌榜", playCount = 8000000),
        Playlist(id = 3, name = "热歌榜", playCount = 50000000)
    )

    AlgerMusicTheme {
        TopListScreen(
            topLists = sampleTopLists
        )
    }
}