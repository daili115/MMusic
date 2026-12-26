package com.alger.music.ui.screens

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
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 搜索结果类型
 */
enum class SearchResultType {
    SONGS,
    ARTISTS,
    ALBUMS,
    PLAYLISTS
}

/**
 * 搜索结果页组件
 *
 * @param searchResult 搜索结果
 * @param currentType 当前搜索类型
 * @param isLoading 是否加载中
 * @param onTypeChange 类型切换回调
 * @param onSongClick 歌曲点击回调
 * @param onArtistClick 歌手点击回调
 * @param onAlbumClick 专辑点击回调
 * @param onPlaylistClick 歌单点击回调
 */
@Composable
fun SearchResultScreen(
    searchResult: SearchResult,
    modifier: Modifier = Modifier,
    currentType: SearchResultType = SearchResultType.SONGS,
    isLoading: Boolean = false,
    onTypeChange: (SearchResultType) -> Unit = {},
    onSongClick: (Song) -> Unit = {},
    onArtistClick: (Artist) -> Unit = {},
    onAlbumClick: (Album) -> Unit = {},
    onPlaylistClick: (Playlist) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 类型选择器
        SearchResultTypeSelector(
            currentType = currentType,
            counts = listOf(
                searchResult.songCount,
                searchResult.artistCount,
                searchResult.albumCount,
                searchResult.playlistCount
            ),
            onTypeChange = onTypeChange
        )

        // 搜索结果列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        when (currentType) {
            SearchResultType.SONGS -> {
                if (searchResult.songs.isEmpty()) {
                    EmptyState(type = EmptyStateType.NO_RESULTS)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(
                            items = searchResult.songs,
                            key = { song -> song.id }
                        ) { song ->
                            SongItem(
                                song = song,
                                onClick = { onSongClick(song) }
                            )
                        }
                    }
                }
            }
            SearchResultType.ARTISTS -> {
                if (searchResult.artists.isEmpty()) {
                    EmptyState(type = EmptyStateType.NO_RESULTS)
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = searchResult.artists,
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
            SearchResultType.ALBUMS -> {
                if (searchResult.albums.isEmpty()) {
                    EmptyState(type = EmptyStateType.NO_RESULTS)
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = searchResult.albums,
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
            SearchResultType.PLAYLISTS -> {
                if (searchResult.playlists.isEmpty()) {
                    EmptyState(type = EmptyStateType.NO_RESULTS)
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = searchResult.playlists,
                            key = { playlist -> playlist.id }
                        ) { playlist ->
                            PlaylistItem(
                                playlist = playlist,
                                onClick = { onPlaylistClick(playlist) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 搜索结果类型选择器
 */
@Composable
private fun SearchResultTypeSelector(
    currentType: SearchResultType,
    counts: List<Int>,
    modifier: Modifier = Modifier,
    onTypeChange: (SearchResultType) -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SearchResultType.entries.forEachIndexed { index, type ->
            FilterChip(
                selected = type == currentType,
                onClick = { onTypeChange(type) },
                label = {
                    Text(
                        text = "${type.displayName}(${counts[index]})",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}

/**
 * 扩展 SearchResultType 显示名称
 */
private val SearchResultType.displayName: String
    get() = when (this) {
        SearchResultType.SONGS -> "歌曲"
        SearchResultType.ARTISTS -> "歌手"
        SearchResultType.ALBUMS -> "专辑"
        SearchResultType.PLAYLISTS -> "歌单"
    }

/**
 * 搜索结果页预览
 */
@Composable
fun SearchResultScreenPreview() {
    val sampleResult = SearchResult(
        songs = listOf(
            Song(id = 1, name = "起风了", ar = listOf(Artist(id = 1, name = "买辣椒也用券")))
        ),
        artists = listOf(
            Artist(id = 1, name = "周杰伦")
        ),
        songCount = 100,
        artistCount = 10
    )

    AlgerMusicTheme {
        SearchResultScreen(
            searchResult = sampleResult,
            currentType = SearchResultType.SONGS
        )
    }
}