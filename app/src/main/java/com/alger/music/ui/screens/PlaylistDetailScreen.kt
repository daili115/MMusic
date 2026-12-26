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
 * 歌单详情页组件
 *
 * @param playlist 歌单数据
 * @param isLoading 是否加载中
 * @param onPlayAll 播放全部回调
 * @param onSongClick 歌曲点击回调
 * @param onFavoriteClick 收藏点击回调
 * @param onShareClick 分享点击回调
 */
@Composable
fun PlaylistDetailScreen(
    playlist: Playlist?,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onPlayAll: () -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onMoreClick: () -> Unit = {}
) {
    if (playlist == null) {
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
        // 歌单信息头部
        item {
            PlaylistHeader(
                playlist = playlist,
                onPlayAll = onPlayAll,
                onFavoriteClick = onFavoriteClick,
                onShareClick = onShareClick,
                onMoreClick = onMoreClick
            )
        }

        // 歌曲列表
        if (isLoading) {
            item {
                ListLoadingIndicator()
            }
        } else if (playlist.tracks.isEmpty()) {
            item {
                EmptyState(
                    type = EmptyStateType.NO_SONGS,
                    modifier = Modifier.height(200.dp)
                )
            }
        } else {
            itemsIndexed(
                items = playlist.tracks,
                key = { _, song -> song.id }
            ) { index, song ->
                SongItem(
                    song = song,
                    showIndex = true,
                    index = index,
                    onClick = { onSongClick(song) }
                )
            }
        }
    }
}

/**
 * 歌单头部组件
 */
@Composable
private fun PlaylistHeader(
    playlist: Playlist,
    modifier: Modifier = Modifier,
    onPlayAll: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onMoreClick: () -> Unit = {}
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
                model = playlist.coverImgUrl,
                contentDescription = "歌单封面",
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
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // 创建者
                if (playlist.creator != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = playlist.creator.avatarUrl,
                            contentDescription = "创建者头像",
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = playlist.creator.nickname,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // 统计信息
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${playlist.trackCount}首",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "播放${formatPlayCount(playlist.playCount)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 描述
        if (!playlist.description.isNullOrBlank()) {
            Text(
                text = playlist.description,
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
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 更多操作
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 分享
            IconButton(onClick = onShareClick) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "分享",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 更多
            IconButton(onClick = onMoreClick) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "更多",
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
 * 歌单详情页预览
 */
@Composable
fun PlaylistDetailScreenPreview() {
    val samplePlaylist = Playlist(
        id = 1,
        name = "华语经典老歌，回忆满满",
        coverImgUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
        description = "精选华语经典老歌，带你重温那些美好的回忆",
        playCount = 12345678,
        trackCount = 100,
        creator = Profile(userId = 1, nickname = "音乐达人"),
        tracks = listOf(
            Song(id = 1, name = "起风了", ar = listOf(Artist(id = 1, name = "买辣椒也用券"))),
            Song(id = 2, name = "晴天", ar = listOf(Artist(id = 2, name = "周杰伦")))
        )
    )

    AlgerMusicTheme {
        PlaylistDetailScreen(
            playlist = samplePlaylist
        )
    }
}