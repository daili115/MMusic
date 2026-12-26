package com.alger.music.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
 * 歌单分类页组件
 *
 * @param categories 分类列表
 * @param selectedCategory 当前选中分类
 * @param playlists 歌单列表
 * @param isLoading 是否加载中
 * @param onCategoryChange 分类切换回调
 * @param onPlaylistClick 歌单点击回调
 */
@Composable
fun PlaylistCategoryScreen(
    modifier: Modifier = Modifier,
    categories: List<PlaylistCategory> = emptyList(),
    selectedCategory: PlaylistCategory? = null,
    playlists: List<Playlist> = emptyList(),
    isLoading: Boolean = false,
    onCategoryChange: (PlaylistCategory) -> Unit = {},
    onPlaylistClick: (Playlist) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 分类选择器
        if (categories.isNotEmpty()) {
            CategorySelector(
                categories = categories.map { it.name },
                selectedCategory = selectedCategory?.name ?: "",
                style = CategorySelectorStyle.CHIPS,
                onCategorySelected = { name ->
                    categories.find { it.name == name }?.let { onCategoryChange(it) }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // 歌单列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        if (playlists.isEmpty()) {
            EmptyState(type = EmptyStateType.NO_PLAYLIST)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 分组显示歌单
                items(playlists.chunked(2)) { playlistPair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        playlistPair.forEach { playlist ->
                            PlaylistItem(
                                playlist = playlist,
                                modifier = Modifier.weight(1f),
                                onClick = { onPlaylistClick(playlist) }
                            )
                        }
                        // 填充空白
                        if (playlistPair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 歌单分类页预览
 */
@Composable
fun PlaylistCategoryScreenPreview() {
    val sampleCategories = listOf(
        PlaylistCategory(name = "全部", category = 0, hot = true),
        PlaylistCategory(name = "流行", category = 1),
        PlaylistCategory(name = "摇滚", category = 2)
    )

    val samplePlaylists = listOf(
        Playlist(id = 1, name = "华语经典", coverImgUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"),
        Playlist(id = 2, name = "流行热歌", coverImgUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg")
    )

    AlgerMusicTheme {
        PlaylistCategoryScreen(
            categories = sampleCategories,
            playlists = samplePlaylists,
            selectedCategory = sampleCategories[0]
        )
    }
}