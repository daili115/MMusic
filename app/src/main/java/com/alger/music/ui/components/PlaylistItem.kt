package com.alger.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.data.model.Playlist
import com.alger.music.ui.theme.*

/**
 * 歌单卡片样式
 */
enum class PlaylistItemStyle {
    NORMAL,      // 正常样式 - 封面 + 名称 + 播放数
    LARGE,       // 大卡片样式 - 大封面 + 名称 + 描述
    COMPACT,     // 紧凑样式 - 小封面 + 名称
    HORIZONTAL,  // 横向样式 - 封面和信息横向排列
    CARD         // 卡片样式 - 带阴影的卡片
}

/**
 * 歌单卡片组件
 *
 * @param playlist 歌单数据
 * @param style 卡片样式
 * @param showCreator 是否显示创建者
 * @param showPlayCount 是否显示播放次数
 * @param showTrackCount 是否显示歌曲数量
 * @param showDescription 是否显示描述
 * @param onClick 点击事件
 * @param onPlayClick 播放点击事件
 */
@Composable
fun PlaylistItem(
    playlist: Playlist,
    modifier: Modifier = Modifier,
    style: PlaylistItemStyle = PlaylistItemStyle.NORMAL,
    showCreator: Boolean = false,
    showPlayCount: Boolean = true,
    showTrackCount: Boolean = false,
    showDescription: Boolean = false,
    onClick: () -> Unit = {},
    onPlayClick: () -> Unit = {}
) {
    when (style) {
        PlaylistItemStyle.NORMAL -> NormalPlaylistItem(
            playlist = playlist,
            modifier = modifier,
            showPlayCount = showPlayCount,
            onClick = onClick,
            onPlayClick = onPlayClick
        )
        PlaylistItemStyle.LARGE -> LargePlaylistItem(
            playlist = playlist,
            modifier = modifier,
            showCreator = showCreator,
            showDescription = showDescription,
            onClick = onClick,
            onPlayClick = onPlayClick
        )
        PlaylistItemStyle.COMPACT -> CompactPlaylistItem(
            playlist = playlist,
            modifier = modifier,
            showTrackCount = showTrackCount,
            onClick = onClick
        )
        PlaylistItemStyle.HORIZONTAL -> HorizontalPlaylistItem(
            playlist = playlist,
            modifier = modifier,
            showCreator = showCreator,
            showPlayCount = showPlayCount,
            showTrackCount = showTrackCount,
            onClick = onClick,
            onPlayClick = onPlayClick
        )
        PlaylistItemStyle.CARD -> CardPlaylistItem(
            playlist = playlist,
            modifier = modifier,
            showPlayCount = showPlayCount,
            showTrackCount = showTrackCount,
            onClick = onClick,
            onPlayClick = onPlayClick
        )
    }
}

/**
 * 正常样式歌单卡片
 */
@Composable
private fun NormalPlaylistItem(
    playlist: Playlist,
    modifier: Modifier,
    showPlayCount: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Column(
        modifier = modifier
            .width(140.dp)
            .pressScale()
            .clickable { onClick() }
    ) {
        // 封面
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            AsyncImage(
                model = playlist.coverImgUrl,
                contentDescription = "歌单封面",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            // 播放次数
            if (showPlayCount && playlist.playCount > 0) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = formatPlayCount(playlist.playCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            // 播放按钮
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "播放",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 歌单名称
        Text(
            text = playlist.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 大卡片样式歌单
 */
@Composable
private fun LargePlaylistItem(
    playlist: Playlist,
    modifier: Modifier,
    showCreator: Boolean,
    showDescription: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressScale()
            .clickable { onClick() }
    ) {
        // 封面
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            AsyncImage(
                model = playlist.coverImgUrl,
                contentDescription = "歌单封面",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            // 渐变遮罩
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.5f)
                            ),
                            startY = 0.5f
                        )
                    )
            )

            // 播放次数
            if (playlist.playCount > 0) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatPlayCount(playlist.playCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            // 播放按钮
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .size(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "播放",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 歌单名称
        Text(
            text = playlist.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // 创建者
        if (showCreator && playlist.creator != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = playlist.creator.avatarUrl,
                    contentDescription = "创建者头像",
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = playlist.creator.nickname,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 描述
        if (showDescription && !playlist.description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = playlist.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 紧凑样式歌单卡片
 */
@Composable
private fun CompactPlaylistItem(
    playlist: Playlist,
    modifier: Modifier,
    showTrackCount: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale()
            .clickable { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 封面
        AsyncImage(
            model = playlist.coverImgUrl,
            contentDescription = "歌单封面",
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 歌单信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (showTrackCount && playlist.trackCount > 0) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${playlist.trackCount}首歌曲",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 横向样式歌单卡片
 */
@Composable
private fun HorizontalPlaylistItem(
    playlist: Playlist,
    modifier: Modifier,
    showCreator: Boolean,
    showPlayCount: Boolean,
    showTrackCount: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale()
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 封面
        AsyncImage(
            model = playlist.coverImgUrl,
            contentDescription = "歌单封面",
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (showCreator && playlist.creator != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = playlist.creator.nickname,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showPlayCount || showTrackCount) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showPlayCount && playlist.playCount > 0) {
                        Text(
                            text = formatPlayCount(playlist.playCount) + "播放",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (showTrackCount && playlist.trackCount > 0) {
                        if (showPlayCount && playlist.playCount > 0) {
                            Text(
                                text = " · ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${playlist.trackCount}首",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 播放按钮
        IconButton(
            onClick = onPlayClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "播放",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * 卡片样式歌单
 */
@Composable
private fun CardPlaylistItem(
    playlist: Playlist,
    modifier: Modifier,
    showPlayCount: Boolean,
    showTrackCount: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Card(
        modifier = modifier
            .width(160.dp)
            .pressScale()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // 封面
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                AsyncImage(
                    model = playlist.coverImgUrl,
                    contentDescription = "歌单封面",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // 播放次数
                if (showPlayCount && playlist.playCount > 0) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(
                                Color.Black.copy(alpha = 0.5f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = formatPlayCount(playlist.playCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                // 播放按钮
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "播放",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 歌单信息
            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (showTrackCount && playlist.trackCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${playlist.trackCount}首歌曲",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 歌单封面组件
 */
@Composable
fun PlaylistCover(
    coverUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    cornerRadius: Dp = 8.dp
) {
    AsyncImage(
        model = coverUrl,
        contentDescription = "歌单封面",
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius)),
        contentScale = ContentScale.Crop
    )
}

/**
 * 格式化播放次数
 */
fun formatPlayCount(count: Long): String {
    return when {
        count >= 100000000 -> String.format("%.1f亿", count / 100000000.0)
        count >= 10000 -> String.format("%.1f万", count / 10000.0)
        else -> count.toString()
    }
}

/**
 * 歌单卡片预览
 */
@Composable
fun PlaylistItemPreview() {
    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text(
                text = "正常样式",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            PlaylistItem(
                playlist = Playlist(
                    id = 1,
                    name = "华语经典老歌，回忆满满",
                    coverImgUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
                    playCount = 12345678,
                    trackCount = 100
                ),
                style = PlaylistItemStyle.NORMAL
            )
        }
    }
}