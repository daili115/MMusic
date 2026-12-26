package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 搜索结果包装类
 */
@Parcelize
data class SearchResult(
    val songs: List<Song> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val albums: List<Album> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val hasMore: Boolean = false,
    val songCount: Int = 0,
    val artistCount: Int = 0,
    val albumCount: Int = 0,
    val playlistCount: Int = 0
) : Parcelable