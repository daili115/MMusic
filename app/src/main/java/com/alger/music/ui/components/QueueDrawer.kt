package com.alger.music.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alger.music.player.model.Song
import com.alger.music.player.PlayerState
import com.alger.music.ui.theme.*

/**
 * 播放队列抽屉组件
 *
 * @param playerState 播放器状态
 * @param isVisible 是否可见
 * @param onDismiss 关闭回调
 * @param onSongClick 歌曲点击回调
 * @param onRemoveSong 移除歌曲回调
 * @param onClearQueue 清空队列回调
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueDrawer(
    playerState: PlayerState,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
    onSongClick: (Int) -> Unit = {},
    onRemoveSong: (Int) -> Unit = {},
    onClearQueue: () -> Unit = {},
    onMoveSong: (Int, Int) -> Unit = { _, _ -> }
) {
    BottomSheet(
        isVisible = isVisible,
        modifier = modifier,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // 标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "播放队列 (${playerState.playList.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                // 清空按钮
                if (playerState.playList.isNotEmpty()) {
                    IconButton(
                        onClick = onClearQueue,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = "清空队列",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 关闭按钮
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "关闭",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Divider(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // 队列列表
            if (playerState.playList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "播放队列空空如也",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                ) {
                    itemsIndexed(playerState.playList) { index, song ->
                        QueueItem(
                            song = song,
                            index = index,
                            currentIndex = playerState.currentIndex,
                            isPlaying = playerState.isPlaying && index == playerState.currentIndex,
                            onClick = { onSongClick(index) },
                            onRemove = { onRemoveSong(index) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 播放队列项组件
 */
@Composable
private fun QueueItem(
    song: Song,
    index: Int,
    currentIndex: Int,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val isSelected = index == currentIndex

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() }
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.surface
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 序号或播放状态
        Box(
            modifier = Modifier
                .width(32.dp)
                .height(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying) {
                PlayingIndicator(
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 歌曲信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = song.artist ?: "未知歌手",
                style = MaterialTheme.typography.bodySmall,
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 移除按钮
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "移除",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 简单播放队列列表组件
 */
@Composable
fun SimpleQueueList(
    songs: List<Song>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
    onSongClick: (Int) -> Unit = {},
    onRemoveSong: (Int) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth()
    ) {
        itemsIndexed(songs) { index, song ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clickable { onSongClick(index) }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (index == currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(24.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (index == currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { onRemoveSong(index) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "移除",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * 播放队列预览
 */
@Composable
fun QueueDrawerPreview() {
    val sampleSongs = listOf(
        Song(
            id = "1",
            title = "起风了",
            artist = "买辣椒也用券"
        ),
        Song(
            id = "2",
            title = "晴天",
            artist = "周杰伦"
        ),
        Song(
            id = "3",
            title = "稻香",
            artist = "周杰伦"
        )
    )

    var isVisible by remember { mutableStateOf(true) }

    AlgerMusicTheme {
        QueueDrawer(
            playerState = PlayerState(
                playList = sampleSongs,
                currentIndex = 1,
                isPlaying = true,
                currentSong = sampleSongs[1]
            ),
            isVisible = isVisible,
            onDismiss = { isVisible = false }
        )
    }
}