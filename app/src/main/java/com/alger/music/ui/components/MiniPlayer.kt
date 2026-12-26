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
 * 迷你播放器组件：独立悬浮药丸（悬浮于页面内容之上，两端全圆 + 柔和投影，无描边）
 *
 * @param playerState 播放器状态
 * @param onPlayPause 播放/暂停点击
 * @param onNext 下一首点击
 * @param onExpand 展开点击
 */
@Composable
fun MiniPlayer(
    playerState: PlayerState,
    modifier: Modifier = Modifier,
    onPlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onExpand: () -> Unit = {},
    backgroundColor: Color? = null
) {
    val currentSong = playerState.currentSong

    if (currentSong == null) return

    // 使用歌曲封面提取的颜色作为背景（如果提供）
    val bgColor = backgroundColor ?: MaterialTheme.colorScheme.surface

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .pressExpress(
                pressedScale = 0.965f,
                baseCorner = 28.dp,
                pressedCorner = 18.dp
            ),
        color = bgColor,
        tonalElevation = 3.dp,
        shadowElevation = 14.dp,
        shape = RoundedCornerShape(28.dp)
    ) {
        // 播放器内容
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onExpand() }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面（圆形，与药丸两端呼应）
            AsyncImage(
                model = currentSong.coverUrl,
                contentDescription = "歌曲封面",
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(50)),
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
                Text(
                    text = currentSong.artist ?: "未知歌手",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 播放/暂停（加载中显示液态加载指示器；图标切换带缩放变形动画）
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(40.dp)
            ) {
                if (playerState.isLoading) {
                    ContainedLoadingIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    AnimatedContent(
                        targetState = playerState.isPlaying,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.6f, animationSpec = spring(stiffness = 800f)) + fadeIn(tween(140))) togetherWith
                                    (scaleOut(targetScale = 0.6f, animationSpec = tween(140)) + fadeOut(tween(100)))
                        },
                        label = "miniPlayIconMorph"
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (playing) "暂停" else "播放",
                            tint = MaterialTheme.colorScheme.onSurface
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
 * 悬浮迷你播放器组件
 */
@Composable
fun FloatingMiniPlayer(
    playerState: PlayerState,
    modifier: Modifier = Modifier,
    onPlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onExpand: () -> Unit = {},
    onProgressChange: (Long) -> Unit = {}
) {
    val currentSong = playerState.currentSong

    if (currentSong == null) return

    Surface(
        modifier = modifier
            .width(280.dp)
            .height(64.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面
            AsyncImage(
                model = currentSong.coverUrl,
                contentDescription = "歌曲封面",
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(24.dp)),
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
                Text(
                    text = currentSong.artist ?: "未知歌手",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 播放/暂停
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "暂停" else "播放",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * 迷你播放器预览
 */
@Composable
fun MiniPlayerPreview() {
    AlgerMusicTheme {
        MiniPlayer(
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