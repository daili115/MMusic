package com.alger.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
 * 歌手详情页组件
 *
 * @param artist 歌手数据
 * @param topSongs 热门歌曲
 * @param albums 专辑列表
 * @param isLoading 是否加载中
 * @param onPlayAll 播放全部回调
 * @param onSongClick 歌曲点击回调
 * @param onAlbumClick 专辑点击回调
 * @param onFollowClick 关注点击回调
 */
@Composable
fun ArtistDetailScreen(
    artist: Artist?,
    modifier: Modifier = Modifier,
    topSongs: List<Song> = emptyList(),
    albums: List<Album> = emptyList(),
    isLoading: Boolean = false,
    onPlayAll: () -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onAlbumClick: (Album) -> Unit = {},
    onFollowClick: () -> Unit = {}
) {
    if (artist == null) {
        if (isLoading) {
            FullScreenLoading()
        } else {
            EmptyState(type = EmptyStateType.NO_DATA)
        }
        return
    }

    // 「专辑」区块展开态：点击「更多」在页内展开为三列网格，再次点击「收起」还原横滑列表
    var albumsExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        // 歌手信息头部
        item {
            ArtistHeader(
                artist = artist,
                onPlayAll = onPlayAll,
                onFollowClick = onFollowClick
            )
        }

        // 热门歌曲
        if (topSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "热门歌曲",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                topSongs.take(5).forEach { song ->
                    SongItem(
                        song = song,
                        showAlbum = false,
                        onClick = { onSongClick(song) }
                    )
                }
            }
        }

        // 专辑列表
        if (albums.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "专辑",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    moreText = if (albumsExpanded) "收起" else "更多",
                    moreExpanded = albumsExpanded,
                    onMoreClick = { albumsExpanded = !albumsExpanded }
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (albumsExpanded) {
                    // 展开态：三列网格一次纵览全部专辑（避免横向长列表反复滑动）
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        albums.chunked(3).forEach { rowAlbums ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowAlbums.forEach { album ->
                                    AlbumItem(
                                        album = album,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onAlbumClick(album) }
                                    )
                                }
                                // 末行不足三列时用等宽占位补齐，保证封面尺寸与上一行一致
                                repeat(3 - rowAlbums.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = albums,
                            key = { album -> album.id }
                        ) { album ->
                            AlbumItem(
                                album = album,
                                onClick = { onAlbumClick(album) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 歌手头部组件
 */
@Composable
private fun ArtistHeader(
    artist: Artist,
    modifier: Modifier = Modifier,
    onPlayAll: () -> Unit = {},
    onFollowClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 封面
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            AsyncImage(
                model = artist.picUrl,
                contentDescription = "歌手封面",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 渐变遮罩
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color.Transparent,
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                            )
                        )
                    )
            )

            // 歌手名称
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = artist.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // 统计信息
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (artist.musicSize > 0) {
                        Text(
                            text = "${artist.musicSize}首歌曲",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    if (artist.albumSize > 0) {
                        Text(
                            text = "${artist.albumSize}张专辑",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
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
                Text("播放热门")
            }

            // 关注
            OutlinedButton(
                onClick = onFollowClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = if (artist.followed) Icons.Filled.Check else Icons.Outlined.Add,
                    contentDescription = if (artist.followed) "已关注" else "关注",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (artist.followed) "已关注" else "关注")
            }
        }

        // 简介（可展开收起，避免长简介被截断后无法查看）
        if (!artist.briefDesc.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            ExpandableIntroText(
                text = artist.briefDesc,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
    }
}

/**
 * 可展开收起的简介文本
 * 默认最多显示 [collapsedMaxLines] 行，超出时显示"展开"，点击切换
 */
@Composable
private fun ExpandableIntroText(
    text: String,
    modifier: Modifier = Modifier,
    collapsedMaxLines: Int = 3
) {
    var expanded by remember { mutableStateOf(false) }
    var isTruncated by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
                if (!expanded) {
                    isTruncated = result.hasVisualOverflow
                }
            }
        )
        if (isTruncated || expanded) {
            Text(
                text = if (expanded) "收起" else "展开",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { expanded = !expanded }
            )
        }
    }
}

/**
 * 歌手详情页预览
 */
@Composable
fun ArtistDetailScreenPreview() {
    val sampleArtist = Artist(
        id = 1,
        name = "周杰伦",
        picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
        musicSize = 300,
        albumSize = 30,
        briefDesc = "华语流行男歌手，音乐制作人"
    )

    val sampleSongs = listOf(
        Song(id = 1, name = "晴天", ar = listOf(Artist(id = 1, name = "周杰伦"))),
        Song(id = 2, name = "稻香", ar = listOf(Artist(id = 1, name = "周杰伦")))
    )

    AlgerMusicTheme {
        ArtistDetailScreen(
            artist = sampleArtist,
            topSongs = sampleSongs
        )
    }
}