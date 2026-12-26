package com.alger.music.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.player.PlayerState
import com.alger.music.player.PlayMode
import com.alger.music.ui.theme.*

/**
 * 播放控制栏（迷你播放栏）组件
 *
 * @param playerState 播放器状态
 * @param onPlayPause 播放/暂停点击
 * @param onNext 下一首点击
 * @param onPrevious 上一首点击
 * @param onExpand 展开点击
 * @param onProgressChange 进度变化回调
 */
@Composable
fun PlayBar(
    playerState: PlayerState,
    modifier: Modifier = Modifier,
    onPlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onExpand: () -> Unit = {},
    onProgressChange: (Long) -> Unit = {},
    onFavoriteClick: () -> Unit = {}
) {
    val currentSong = playerState.currentSong

    if (currentSong == null) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onExpand() }
    ) {
        // 进度条
        PlayProgressBar(
            progress = playerState.progress,
            bufferedProgress = playerState.bufferedProgress,
            onProgressChange = onProgressChange,
            modifier = Modifier.fillMaxWidth()
        )

        // 播放栏内容
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面
            AsyncImage(
                model = currentSong.coverUrl,
                contentDescription = "歌曲封面",
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 歌曲信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentSong.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = currentSong.artist ?: "未知歌手",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 收藏按钮
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (currentSong.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (currentSong.isFavorite) "取消收藏" else "收藏",
                    tint = if (currentSong.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 上一首
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.size(40.dp),
                enabled = playerState.hasPrevious
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = "上一首",
                    tint = if (playerState.hasPrevious) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 播放/暂停
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(48.dp)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (playerState.isPlaying) "暂停" else "播放",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // 下一首
            IconButton(
                onClick = onNext,
                modifier = Modifier.size(40.dp),
                enabled = playerState.hasNext
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = "下一首",
                    tint = if (playerState.hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 播放进度条组件
 */
@Composable
fun PlayProgressBar(
    progress: Float,
    bufferedProgress: Float,
    modifier: Modifier = Modifier,
    onProgressChange: (Long) -> Unit = {},
    duration: Long = 0L
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .height(4.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        isDragging = true
                        val newProgress = (offset.x / size.width) * 100f
                        dragProgress = newProgress
                        if (duration > 0) {
                            onProgressChange((newProgress / 100f * duration).toLong())
                        }
                        isDragging = false
                    }
                )
            }
    ) {
        // 背景轨道
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )

        // 缓冲进度
        Box(
            modifier = Modifier
                .fillMaxWidth(bufferedProgress / 100f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
        )

        // 播放进度
        val displayProgress = if (isDragging) dragProgress else progress
        Box(
            modifier = Modifier
                .fillMaxWidth(displayProgress / 100f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

/**
 * 播放控制栏预览
 */
@Composable
fun PlayBarPreview() {
    AlgerMusicTheme {
        PlayBar(
            playerState = PlayerState(
                currentSong = com.alger.music.player.model.Song(
                    id = "1",
                    title = "起风了",
                    artist = "买辣椒也用券",
                    coverUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"
                ),
                isPlaying = true,
                currentPosition = 120000L,
                duration = 325000L,
                bufferedPosition = 180000L
            )
        )
    }
}