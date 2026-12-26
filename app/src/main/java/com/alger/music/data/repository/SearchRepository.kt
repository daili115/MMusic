package com.alger.music.data.repository

import com.alger.music.data.database.daos.SearchHistoryDao
import com.alger.music.data.database.entities.SearchHistoryEntity
import com.alger.music.data.model.Album
import com.alger.music.data.model.Artist
import com.alger.music.data.model.HotSearch
import com.alger.music.data.model.Playlist
import com.alger.music.data.model.SearchResult
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import com.alger.music.data.network.SearchSuggest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 搜索类型枚举
 */
enum class SearchType(val value: Int) {
    SONG(1),          // 单曲
    ALBUM(10),        // 专辑
    ARTIST(100),      // 歌手
    PLAYLIST(1000),   // 歌单
    USER(1002),       // 用户
    MV(1004),         // MV
    LYRIC(1006),      // 歌词
    PODCAST(1009),    // 电台
    VIDEO(1014)       // 视频
}

/**
 * 搜索数据仓库
 * 负责搜索相关功能
 */
@Singleton
class SearchRepository @Inject constructor(
    private val apiService: ApiService,
    private val searchHistoryDao: SearchHistoryDao
) {
    /**
     * 搜索歌曲
     * @param keywords 搜索关键词
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 搜索结果
     */
    suspend fun searchSongs(
        keywords: String,
        limit: Int = 30,
        offset: Int = 0
    ): Result<SearchResult> {
        return search(keywords, SearchType.SONG, limit, offset)
    }

    /**
     * 搜索歌手
     * @param keywords 搜索关键词
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 搜索结果
     */
    suspend fun searchArtists(
        keywords: String,
        limit: Int = 30,
        offset: Int = 0
    ): Result<SearchResult> {
        return search(keywords, SearchType.ARTIST, limit, offset)
    }

    /**
     * 搜索专辑
     * @param keywords 搜索关键词
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 搜索结果
     */
    suspend fun searchAlbums(
        keywords: String,
        limit: Int = 30,
        offset: Int = 0
    ): Result<SearchResult> {
        return search(keywords, SearchType.ALBUM, limit, offset)
    }

    /**
     * 搜索歌单
     * @param keywords 搜索关键词
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 搜索结果
     */
    suspend fun searchPlaylists(
        keywords: String,
        limit: Int = 30,
        offset: Int = 0
    ): Result<SearchResult> {
        return search(keywords, SearchType.PLAYLIST, limit, offset)
    }

    /**
     * 搜索MV
     * @param keywords 搜索关键词
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 搜索结果
     */
    suspend fun searchMvs(
        keywords: String,
        limit: Int = 30,
        offset: Int = 0
    ): Result<SearchResult> {
        return search(keywords, SearchType.MV, limit, offset)
    }

    /**
     * 综合搜索
     * @param keywords 搜索关键词
     * @param type 搜索类型
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 搜索结果
     */
    suspend fun search(
        keywords: String,
        type: SearchType = SearchType.SONG,
        limit: Int = 30,
        offset: Int = 0
    ): Result<SearchResult> {
        return try {
            // 保存搜索历史
            saveSearchHistory(keywords)
            
            val response = apiService.search(keywords, type.value, limit, offset)
            if (response.isSuccess) {
                val result = response.data?.result
                val searchResult = SearchResult(
                    songs = result?.songs?.map { it.toSong() } ?: emptyList(),
                    artists = result?.artists?.map { it.toArtist() } ?: emptyList(),
                    albums = result?.albums?.map { it.toAlbum() } ?: emptyList(),
                    playlists = result?.playlists?.map { it.toPlaylist() } ?: emptyList(),
                    hasMore = (result?.songCount ?: 0) > offset + limit,
                    songCount = result?.songCount ?: 0,
                    artistCount = result?.artistCount ?: 0,
                    albumCount = result?.albumCount ?: 0,
                    playlistCount = result?.playlistCount ?: 0
                )
                Result.success(searchResult)
            } else {
                Result.failure(Exception(response.message ?: "搜索失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取搜索建议
     * @param keywords 搜索关键词
     * @return 搜索建议结果
     */
    suspend fun getSearchSuggestions(keywords: String): Result<SearchResult> {
        return try {
            val response = apiService.getSearchSuggestions(keywords, "mobile")
            if (response.isSuccess) {
                val suggest = response.data?.result
                val searchResult = SearchResult(
                    songs = suggest?.songs?.map { it.toSong() } ?: emptyList(),
                    artists = suggest?.artists?.map { it.toArtist() } ?: emptyList(),
                    albums = suggest?.albums?.map { it.toAlbum() } ?: emptyList(),
                    playlists = suggest?.playlists?.map { it.toPlaylist() } ?: emptyList()
                )
                Result.success(searchResult)
            } else {
                Result.failure(Exception(response.message ?: "获取搜索建议失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取热搜列表
     * @return 热搜列表
     */
    suspend fun getHotSearchList(): Result<List<HotSearch>> {
        return try {
            val response = apiService.getHotSearch()
            if (response.isSuccess) {
                val hotSearches = response.data?.data?.map { item ->
                    HotSearch(
                        searchWord = item.searchWord ?: "",
                        score = item.score ?: 0,
                        content = item.content,
                        iconType = item.iconType ?: 0,
                        iconUrl = item.iconUrl,
                        url = item.url
                    )
                } ?: emptyList()
                Result.success(hotSearches)
            } else {
                Result.failure(Exception(response.message ?: "获取热搜列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取搜索历史（从本地数据库）
     * @param limit 返回数量
     * @return 搜索历史Flow
     */
    fun getSearchHistory(limit: Int = 20): Flow<List<String>> {
        return searchHistoryDao.getRecent(limit).map { entities ->
            entities.map { it.keyword }
        }
    }

    /**
     * 获取全部搜索历史
     * @return 搜索历史Flow
     */
    fun getAllSearchHistory(): Flow<List<String>> {
        return searchHistoryDao.getAll().map { entities ->
            entities.map { it.keyword }
        }
    }

    /**
     * 保存搜索历史
     * @param keyword 搜索关键词
     */
    private suspend fun saveSearchHistory(keyword: String) {
        if (keyword.isBlank()) return
        
        // 检查是否已存在相同关键词
        val existing = searchHistoryDao.getAll().map { entities ->
            entities.any { it.keyword == keyword }
        }.first()
        
        if (!existing) {
            val entity = SearchHistoryEntity(
                keyword = keyword,
                searchTime = System.currentTimeMillis()
            )
            searchHistoryDao.insert(entity)
        }
    }

    /**
     * 删除单条搜索历史
     * @param keyword 搜索关键词
     */
    suspend fun deleteSearchHistory(keyword: String) {
        searchHistoryDao.deleteByKeyword(keyword)
    }

    /**
     * 清除所有搜索历史
     */
    suspend fun clearSearchHistory() {
        searchHistoryDao.clearAll()
    }

    /**
     * 搜索历史关键词匹配
     * @param keyword 关键词
     * @return 匹配的历史列表Flow
     */
    fun searchHistoryByKeyword(keyword: String): Flow<List<String>> {
        return searchHistoryDao.searchByKeyword(keyword).map { entities ->
            entities.map { it.keyword }
        }
    }
}

/**
 * API Song转换为应用Song
 */
private fun com.alger.music.data.network.Song.toSong(): Song {
    return Song(
        id = this.id,
        name = this.name ?: "",
        picUrl = this.al?.picUrl,
        ar = this.ar?.map {
            Artist(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.picUrl
            )
        } ?: emptyList(),
        al = this.al?.let {
            Album(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.picUrl
            )
        },
        duration = this.dt ?: 0
    )
}

/**
 * API Artist转换为应用Artist
 */
private fun com.alger.music.data.network.Artist.toArtist(): Artist {
    return Artist(
        id = this.id,
        name = this.name ?: "",
        picUrl = this.picUrl,
        alias = this.alias ?: emptyList(),
        albumSize = this.albumSize ?: 0
    )
}

/**
 * API Album转换为应用Album
 */
private fun com.alger.music.data.network.Album.toAlbum(): Album {
    return Album(
        id = this.id,
        name = this.name ?: "",
        picUrl = this.picUrl,
        publishTime = this.publishTime ?: 0,
        artist = this.artist?.let {
            Artist(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.picUrl
            )
        },
        size = this.size ?: 0
    )
}

/**
 * API Playlist转换为应用Playlist
 */
private fun com.alger.music.data.network.Playlist.toPlaylist(): Playlist {
    return Playlist(
        id = this.id,
        name = this.name ?: "",
        coverImgUrl = this.coverImgUrl,
        description = this.description,
        playCount = this.playCount ?: 0,
        trackCount = this.trackCount ?: 0,
        creator = this.creator?.let {
            com.alger.music.data.model.Profile(
                userId = it.userId,
                nickname = it.nickname ?: "",
                avatarUrl = it.avatarUrl
            )
        }
    )
}

