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
import com.alger.music.data.model.Album
import com.alger.music.ui.theme.*

/**
 * 专辑卡片样式
 */
enum class AlbumItemStyle {
    NORMAL,      // 正常样式 - 封面 + 名称 + 歌手
    LARGE,       // 大卡片样式 - 大封面 + 名称 + 歌手 + 描述
    COMPACT,     // 紧凑样式 - 小封面 + 名称 + 歌手
    HORIZONTAL   // 横向样式 - 封面和信息横向排列
}

/**
 * 专辑卡片组件
 *
 * @param album 专辑数据
 * @param style 卡片样式
 * @param showArtist 是否显示歌手
 * @param showPlayCount 是否显示播放次数
 * @param showDescription 是否显示描述
 * @param onClick 点击事件
 * @param onPlayClick 播放点击事件
 */
@Composable
fun AlbumItem(
    album: Album,
    modifier: Modifier = Modifier,
    style: AlbumItemStyle = AlbumItemStyle.NORMAL,
    showArtist: Boolean = true,
    showPlayCount: Boolean = false,
    showDescription: Boolean = false,
    onClick: () -> Unit = {},
    onPlayClick: () -> Unit = {}
) {
    when (style) {
        AlbumItemStyle.NORMAL -> NormalAlbumItem(
            album = album,
            modifier = modifier,
            showArtist = showArtist,
            onClick = onClick,
            onPlayClick = onPlayClick
        )
        AlbumItemStyle.LARGE -> LargeAlbumItem(
            album = album,
            modifier = modifier,
            showArtist = showArtist,
            showDescription = showDescription,
            onClick = onClick,
            onPlayClick = onPlayClick
        )
        AlbumItemStyle.COMPACT -> CompactAlbumItem(
            album = album,
            modifier = modifier,
            showArtist = showArtist,
            onClick = onClick
        )
        AlbumItemStyle.HORIZONTAL -> HorizontalAlbumItem(
            album = album,
            modifier = modifier,
            showArtist = showArtist,
            showDescription = showDescription,
            onClick = onClick,
            onPlayClick = onPlayClick
        )
    }
}

/**
 * 正常样式专辑卡片
 */
@Composable
private fun NormalAlbumItem(
    album: Album,
    modifier: Modifier,
    showArtist: Boolean,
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
                model = album.picUrl,
                contentDescription = "专辑封面",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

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

        // 专辑名称
        Text(
            text = album.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // 歌手名称
        if (showArtist && album.artist != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = album.artist.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 大卡片样式专辑
 */
@Composable
private fun LargeAlbumItem(
    album: Album,
    modifier: Modifier,
    showArtist: Boolean,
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
                model = album.picUrl,
                contentDescription = "专辑封面",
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

        // 专辑名称
        Text(
            text = album.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // 歌手名称
        if (showArtist && album.artist != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = album.artist.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 描述
        if (showDescription && !album.description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = album.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 紧凑样式专辑卡片
 */
@Composable
private fun CompactAlbumItem(
    album: Album,
    modifier: Modifier,
    showArtist: Boolean,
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
            model = album.picUrl,
            contentDescription = "专辑封面",
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 专辑信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = album.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (showArtist && album.artist != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = album.artist.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 横向样式专辑卡片
 */
@Composable
private fun HorizontalAlbumItem(
    album: Album,
    modifier: Modifier,
    showArtist: Boolean,
    showDescription: Boolean,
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
            model = album.picUrl,
            contentDescription = "专辑封面",
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 专辑信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = album.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (showArtist && album.artist != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = album.artist.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showDescription && !album.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = album.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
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
 * 专辑封面组件
 */
@Composable
fun AlbumCover(
    coverUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    cornerRadius: Dp = 8.dp
) {
    AsyncImage(
        model = coverUrl,
        contentDescription = "专辑封面",
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius)),
        contentScale = ContentScale.Crop
    )
}

/**
 * 专辑卡片预览
 */
@Composable
fun AlbumItemPreview() {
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
            AlbumItem(
                album = Album(
                    id = 1,
                    name = "范特西",
                    artist = com.alger.music.data.model.Artist(id = 1, name = "周杰伦"),
                    picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"
                ),
                style = AlbumItemStyle.NORMAL
            )
        }
    }
}