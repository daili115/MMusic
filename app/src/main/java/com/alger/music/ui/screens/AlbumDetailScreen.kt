package com.alger.music.ui.screens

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 专辑详情页组件
 *
 * @param album 专辑数据
 * @param isLoading 是否加载中
 * @param onPlayAll 播放全部回调
 * @param onSongClick 歌曲点击回调
 * @param onFavoriteClick 收藏点击回调
 */
@Composable
fun AlbumDetailScreen(
    album: Album?,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onPlayAll: () -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onShareClick: () -> Unit = {}
) {
    if (album == null) {
        if (isLoading) {
            FullScreenLoading()
        } else {
            EmptyState(type = EmptyStateType.NO_DATA)
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        // 专辑信息头部
        item {
            AlbumHeader(
                album = album,
                onPlayAll = onPlayAll,
                onFavoriteClick = onFavoriteClick,
                onShareClick = onShareClick
            )
        }

        // 歌曲列表
        if (isLoading) {
            item {
                ListLoadingIndicator()
            }
        } else if (album.songs.isNullOrEmpty()) {
            item {
                EmptyState(
                    type = EmptyStateType.NO_SONGS,
                    modifier = Modifier.height(200.dp)
                )
            }
        } else {
            itemsIndexed(
                items = album.songs,
                key = { _, song -> song.id }
            ) { index, song ->
                SongItem(
                    song = song,
                    showIndex = true,
                    index = index,
                    showAlbum = false,
                    onClick = { onSongClick(song) }
                )
            }
        }
    }
}

/**
 * 专辑头部组件
 */
@Composable
private fun AlbumHeader(
    album: Album,
    modifier: Modifier = Modifier,
    onPlayAll: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onShareClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 封面和信息
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面
            AsyncImage(
                model = album.picUrl,
                contentDescription = "专辑封面",
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // 信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = album.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // 歌手
                if (album.artist != null) {
                    Text(
                        text = album.artist.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                // 发行时间
                if (album.publishTime > 0) {
                    Text(
                        text = formatPublishTime(album.publishTime),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // 歌曲数量
                if (album.size > 0) {
                    Text(
                        text = "${album.size}首歌曲",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 描述
        if (!album.description.isNullOrBlank()) {
            Text(
                text = album.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 操作按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 播放全部
            Button(
                onClick = onPlayAll,
                modifier = Modifier.weight(1f),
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

            // 收藏
            OutlinedButton(
                onClick = onFavoriteClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.FavoriteBorder,
                    contentDescription = "收藏",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("收藏")
            }

            // 分享
            IconButton(onClick = onShareClick) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "分享",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
    }
}

/**
 * 格式化发行时间
 */
private fun formatPublishTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

/**
 * 专辑详情页预览
 */
@Composable
fun AlbumDetailScreenPreview() {
    val sampleAlbum = Album(
        id = 1,
        name = "范特西",
        artist = Artist(id = 1, name = "周杰伦"),
        picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
        description = "周杰伦经典专辑",
        publishTime = 1000000000000L,
        size = 10,
        songs = listOf(
            Song(id = 1, name = "爱在西元前", ar = listOf(Artist(id = 1, name = "周杰伦"))),
            Song(id = 2, name = "简单爱", ar = listOf(Artist(id = 2, name = "周杰伦")))
        )
    )

    AlgerMusicTheme {
        AlbumDetailScreen(
            album = sampleAlbum
        )
    }
}