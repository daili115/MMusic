package com.alger.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 首页组件
 *
 * @param banners 轮播图列表
 * @param playlists 推荐歌单列表
 * @param newSongs 新歌列表
 * @param hotArtists 热门歌手列表
 * @param onBannerClick 轮播图点击回调
 * @param onPlaylistClick 歌单点击回调
 * @param onSongClick 歌曲点击回调
 * @param onArtistClick 歌手点击回调
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    banners: List<Banner> = emptyList(),
    playlists: List<Playlist> = emptyList(),
    newSongs: List<Song> = emptyList(),
    hotArtists: List<Artist> = emptyList(),
    isLoading: Boolean = false,
    onBannerClick: (Banner) -> Unit = {},
    onPlaylistClick: (Playlist) -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onArtistClick: (Artist) -> Unit = {},
    onRefresh: () -> Unit = {},
    onNavigateToDailyRecommend: () -> Unit = {},
    onNavigateToTopList: () -> Unit = {},
    onNavigateToPersonalFm: () -> Unit = {},
    onNavigateToSearch: () -> Unit = {}
) {
    if (isLoading) {
        FullScreenLoading(message = "加载中...")
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 轮播图
        if (banners.isNotEmpty()) {
            item {
                BannerCarousel(
                    banners = banners,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = onBannerClick
                )
            }
        }

        // 快捷入口
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickEntryCard(
                        title = "每日推荐",
                        icon = Icons.Filled.CalendarMonth,
                        onClick = onNavigateToDailyRecommend,
                        modifier = Modifier.weight(1f)
                    )
                    QuickEntryCard(
                        title = "排行榜",
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onNavigateToTopList,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickEntryCard(
                        title = "私人FM",
                        icon = Icons.Filled.Radio,
                        onClick = onNavigateToPersonalFm,
                        modifier = Modifier.weight(1f)
                    )
                    QuickEntryCard(
                        title = "在线搜索",
                        icon = Icons.Filled.Search,
                        onClick = onNavigateToSearch,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 推荐歌单
        if (playlists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "推荐歌单",
                    showMore = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = playlists,
                        key = { playlist -> playlist.id }
                    ) { playlist ->
                        PlaylistItem(
                            playlist = playlist,
                            onClick = { onPlaylistClick(playlist) },
                            onPlayClick = {}
                        )
                    }
                }
            }
        }

        // 新歌推荐
        if (newSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "新歌推荐",
                    showMore = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = newSongs,
                        key = { song -> song.id }
                    ) { song ->
                        NewSongCard(
                            song = song,
                            onClick = { onSongClick(song) }
                        )
                    }
                }
            }
        }

        // 热门歌手
        if (hotArtists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "热门歌手",
                    showMore = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = hotArtists,
                        key = { artist -> artist.id }
                    ) { artist ->
                        ArtistItem(
                            artist = artist,
                            showAlbumCount = true,
                            onClick = { onArtistClick(artist) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 区块标题组件
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    showMore: Boolean = true,
    moreText: String = "更多",
    moreExpanded: Boolean = false,
    onMoreClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (showMore) {
            TextButton(onClick = onMoreClick) {
                Text(
                    text = moreText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = moreText,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(16.dp)
                        // 展开态箭头指向上方（收起），折叠态指向右侧（更多）
                        .rotate(if (moreExpanded) -90f else 0f)
                )
            }
        }
    }
}

/**
 * 新歌卡片组件
 */
@Composable
private fun NewSongCard(
    song: Song,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .width(140.dp)
            .pressScale()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // 封面
            SongCover(
                coverUrl = song.picUrl,
                size = 140.dp,
                cornerRadius = 14.dp
            )

            // 信息
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    text = song.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = song.getArtistName(),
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
 * 首页预览
 */
@Composable
fun HomeScreenPreview() {
    val sampleBanners = listOf(
        Banner(id = 1, imageUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"),
        Banner(id = 2, imageUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg")
    )

    val samplePlaylists = listOf(
        Playlist(id = 1, name = "华语经典", coverImgUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg", playCount = 100000),
        Playlist(id = 2, name = "流行热歌", coverImgUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg", playCount = 50000)
    )

    AlgerMusicTheme {
        HomeScreen(
            banners = sampleBanners,
            playlists = samplePlaylists
        )
    }
}

/**
 * 首页快捷入口卡片
 */
@Composable
private fun QuickEntryCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.pressScale().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}