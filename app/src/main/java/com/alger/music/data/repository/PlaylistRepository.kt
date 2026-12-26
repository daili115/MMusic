package com.alger.music.data.repository

import com.alger.music.data.database.daos.PlaylistDao
import com.alger.music.data.database.entities.PlaylistEntity
import com.alger.music.data.model.Playlist
import com.alger.music.data.model.PlaylistCategory
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 歌单数据仓库
 * 负责歌单相关数据的获取和管理
 */
@Singleton
class PlaylistRepository @Inject constructor(
    private val apiService: ApiService,
    private val playlistDao: PlaylistDao
) {
    /**
     * 获取歌单分类
     * @return 歌单分类列表
     */
    suspend fun getPlaylistCategories(): Result<List<PlaylistCategory>> {
        return try {
            val response = apiService.getPlaylistCategory()
            if (response.isSuccess) {
                val categories = response.data?.sub?.map { sub ->
                    PlaylistCategory(
                        name = sub.name ?: "",
                        category = sub.category?.toIntOrNull() ?: 0,
                        hot = sub.hot ?: false,
                        activity = sub.activity ?: false
                    )
                } ?: emptyList()
                Result.success(categories)
            } else {
                Result.failure(Exception(response.message ?: "获取歌单分类失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取歌单详情
     * @param playlistId 歌单ID
     * @return 歌单详情
     */
    suspend fun getPlaylistDetail(playlistId: Long): Result<Playlist?> {
        return try {
            val response = apiService.getPlaylistDetail(playlistId)
            if (response.isSuccess) {
                val playlist = response.data?.playlist?.toPlaylist()
                // 缓存歌单到数据库
                playlist?.let { cachePlaylist(it) }
                Result.success(playlist)
            } else {
                Result.failure(Exception(response.message ?: "获取歌单详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取排行榜列表
     * @return 排行榜歌单列表
     */
    suspend fun getTopList(): Result<List<Playlist>> {
        return try {
            val response = apiService.getTopList()
            if (response.isSuccess) {
                val playlists = response.data?.list?.map { item ->
                    Playlist(
                        id = item.id,
                        name = item.name ?: "",
                        coverImgUrl = item.coverImgUrl,
                        description = item.description,
                        playCount = item.playCount ?: 0,
                        updateTime = item.updateTime ?: 0
                    )
                } ?: emptyList()
                Result.success(playlists)
            } else {
                Result.failure(Exception(response.message ?: "获取排行榜失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取热门歌单
     * @param category 分类
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 歌单列表
     */
    suspend fun getTopPlaylists(
        category: String = "全部",
        limit: Int = 50,
        offset: Int = 0
    ): Result<List<Playlist>> {
        return try {
            val response = apiService.getTopPlaylists(category, "hot", limit, offset)
            if (response.isSuccess) {
                val playlists = response.data?.playlists?.map { it.toPlaylist() } ?: emptyList()
                Result.success(playlists)
            } else {
                Result.failure(Exception(response.message ?: "获取热门歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取精品歌单
     * @param category 分类
     * @param limit 返回数量
     * @return 歌单列表
     */
    suspend fun getHighQualityPlaylists(
        category: String = "全部",
        limit: Int = 50
    ): Result<List<Playlist>> {
        return try {
            val response = apiService.getHighQualityPlaylists(category, limit)
            if (response.isSuccess) {
                val playlists = response.data?.playlists?.map { it.toPlaylist() } ?: emptyList()
                Result.success(playlists)
            } else {
                Result.failure(Exception(response.message ?: "获取精品歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 创建歌单
     * @param name 歌单名称
     * @param privacy 是否隐私
     * @return 新创建的歌单ID
     */
    suspend fun createPlaylist(name: String, privacy: Boolean = false): Result<Long?> {
        return try {
            val response = apiService.createPlaylist(name, if (privacy) 10 else 0)
            if (response.isSuccess) {
                val playlistId = response.data?.id
                Result.success(playlistId)
            } else {
                Result.failure(Exception(response.message ?: "创建歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 删除歌单
     * @param playlistId 歌单ID
     * @return 操作结果
     */
    suspend fun deletePlaylist(playlistId: Long): Result<Boolean> {
        return try {
            val response = apiService.deletePlaylist(playlistId)
            if (response.isSuccess) {
                // 删除本地缓存
                playlistDao.deleteById(playlistId.toString())
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "删除歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 收藏歌单
     * @param playlistId 歌单ID
     * @return 操作结果
     */
    suspend fun subscribePlaylist(playlistId: Long): Result<Boolean> {
        return try {
            val response = apiService.subscribePlaylist(1, playlistId)
            if (response.isSuccess) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "收藏歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 取消收藏歌单
     * @param playlistId 歌单ID
     * @return 操作结果
     */
    suspend fun unsubscribePlaylist(playlistId: Long): Result<Boolean> {
        return try {
            val response = apiService.subscribePlaylist(2, playlistId)
            if (response.isSuccess) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "取消收藏歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 添加歌曲到歌单
     * @param playlistId 歌单ID
     * @param songIds 歌曲ID列表
     * @return 操作结果
     */
    suspend fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>): Result<Boolean> {
        return try {
            val tracks = songIds.joinToString(",")
            val response = apiService.updatePlaylistTracks("add", playlistId, tracks)
            if (response.isSuccess) {
                // 更新本地缓存
                updateLocalPlaylistSongs(playlistId, songIds, true)
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "添加歌曲失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 从歌单移除歌曲
     * @param playlistId 歌单ID
     * @param songIds 歌曲ID列表
     * @return 操作结果
     */
    suspend fun removeSongsFromPlaylist(playlistId: Long, songIds: List<Long>): Result<Boolean> {
        return try {
            val tracks = songIds.joinToString(",")
            val response = apiService.updatePlaylistTracks("del", playlistId, tracks)
            if (response.isSuccess) {
                // 更新本地缓存
                updateLocalPlaylistSongs(playlistId, songIds, false)
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "移除歌曲失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 更新歌单信息
     * @param playlistId 歌单ID
     * @param name 歌单名称
     * @param description 歌单描述
     * @param tags 歌单标签
     * @return 操作结果
     */
    suspend fun updatePlaylistInfo(
        playlistId: Long,
        name: String? = null,
        description: String? = null,
        tags: String? = null
    ): Result<Boolean> {
        return try {
            val response = apiService.updatePlaylistInfo(playlistId, name, description, tags)
            if (response.isSuccess) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "更新歌单信息失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取相似歌单
     * @param playlistId 歌单ID
     * @return 相似歌单列表
     */
    suspend fun getSimilarPlaylists(playlistId: Long): Result<List<Playlist>> {
        return try {
            val response = apiService.getSimilarPlaylists(playlistId)
            if (response.isSuccess) {
                val playlists = response.data?.playlists?.map { it.toPlaylist() } ?: emptyList()
                Result.success(playlists)
            } else {
                Result.failure(Exception(response.message ?: "获取相似歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取本地缓存的歌单列表
     * @return 歌单Flow
     */
    fun getLocalPlaylists(): Flow<List<Playlist>> {
        return playlistDao.getAll().map { entities ->
            entities.map { it.toPlaylist() }
        }
    }

    /**
     * 搜索本地歌单
     * @param keyword 关键词
     * @return 歌单Flow
     */
    fun searchLocalPlaylists(keyword: String): Flow<List<Playlist>> {
        return playlistDao.searchByName(keyword).map { entities ->
            entities.map { it.toPlaylist() }
        }
    }

    /**
     * 缓存歌单到数据库
     */
    private suspend fun cachePlaylist(playlist: Playlist) {
        val songIdsJson = playlist.tracks.joinToString(",") { it.id.toString() }
        val entity = PlaylistEntity(
            id = playlist.id.toString(),
            name = playlist.name,
            songIds = songIdsJson,
            createTime = playlist.createTime,
            updateTime = playlist.updateTime
        )
        playlistDao.insert(entity)
    }

    /**
     * 更新本地歌单歌曲列表
     */
    private suspend fun updateLocalPlaylistSongs(
        playlistId: Long,
        songIds: List<Long>,
        isAdd: Boolean
    ) {
        val entity = playlistDao.getById(playlistId.toString())
        if (entity != null) {
            val currentIds = if (entity.songIds.isNotBlank()) {
                entity.songIds.split(",").map { it.toLongOrNull() ?: 0 }.toMutableList()
            } else {
                mutableListOf()
            }
            
            if (isAdd) {
                currentIds.addAll(songIds)
            } else {
                currentIds.removeAll(songIds)
            }
            
            playlistDao.updateSongIds(
                playlistId.toString(),
                currentIds.joinToString(","),
                System.currentTimeMillis()
            )
        }
    }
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
                avatarUrl = it.avatarUrl,
                signature = it.signature
            )
        },
        createTime = this.createTime ?: 0,
        updateTime = this.updateTime ?: 0,
        subscribedCount = this.subscribedCount ?: 0,
        tags = this.tags ?: emptyList(),
        subscribed = this.subscribed ?: false
    )
}

/**
 * API PlaylistDetail转换为应用Playlist
 */
private fun com.alger.music.data.network.PlaylistDetail.toPlaylist(): Playlist {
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
                avatarUrl = it.avatarUrl,
                signature = it.signature
            )
        },
        createTime = this.createTime ?: 0,
        updateTime = this.updateTime ?: 0,
        subscribedCount = this.subscribedCount ?: 0,
        tags = this.tags ?: emptyList(),
        subscribed = this.subscribed ?: false,
        tracks = this.tracks?.map { song ->
            Song(
                id = song.id,
                name = song.name ?: "",
                picUrl = song.al?.picUrl,
                ar = song.ar?.map { artist ->
                    com.alger.music.data.model.Artist(
                        id = artist.id,
                        name = artist.name ?: "",
                        picUrl = artist.picUrl
                    )
                } ?: emptyList(),
                al = song.al?.let { album ->
                    com.alger.music.data.model.Album(
                        id = album.id,
                        name = album.name ?: "",
                        picUrl = album.picUrl
                    )
                },
                duration = song.dt ?: 0
            )
        } ?: emptyList()
    )
}

/**
 * 数据库Entity转换为Playlist
 */
private fun PlaylistEntity.toPlaylist(): Playlist {
    val songIds = if (songIds.isNotBlank()) {
        songIds.split(",").mapNotNull { it.toLongOrNull() }
    } else {
        emptyList()
    }
    
    return Playlist(
        id = id.toLongOrNull() ?: 0,
        name = name,
        createTime = createTime,
        updateTime = updateTime,
        tracks = songIds.map { Song(id = it) }
    )
}