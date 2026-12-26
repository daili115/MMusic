package com.alger.music.data.repository

import com.alger.music.data.model.Album
import com.alger.music.data.model.Artist
import com.alger.music.data.model.Mv
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 歌手数据仓库
 * 负责歌手相关数据的获取
 */
@Singleton
class ArtistRepository @Inject constructor(
    private val apiService: ApiService
) {
    /**
     * 获取热门歌手
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 歌手列表
     */
    suspend fun getHotArtists(limit: Int = 30, offset: Int = 0): Result<List<Artist>> {
        return try {
            val response = apiService.getHotSingers(limit, offset)
            if (response.isSuccess) {
                val artists = response.data?.artists?.map { it.toArtist() } ?: emptyList()
                android.util.Log.i("ArtistRepository", "getHotArtists success size=${artists.size} dataNull=${response.data == null}")
                Result.success(artists)
            } else {
                android.util.Log.w("ArtistRepository", "getHotArtists code=${response.code}")
                Result.failure(Exception(response.message ?: "获取热门歌手失败"))
            }
        } catch (e: Exception) {
            android.util.Log.w("ArtistRepository", "getHotArtists失败", e)
            Result.failure(e)
        }
    }

    /**
     * 获取歌手详情
     * @param artistId 歌手ID
     * @return 歌手详情（包含热门歌曲）
     */
    suspend fun getArtistDetail(artistId: Long): Result<Pair<Artist, List<Song>>> {
        // 主接口：/weapi/v1/artist/{id}，同时返回 artist 与 hotSongs
        var artist: Artist? = null
        var hotSongs: List<Song> = emptyList()
        var lastError: Exception? = null

        try {
            val response = apiService.getArtistDetail(artistId)
            if (response.isSuccess) {
                artist = response.data?.artist?.toArtist()
                hotSongs = response.data?.hotSongs?.map { it.toSong() } ?: emptyList()
            } else {
                lastError = Exception(response.message ?: "获取歌手详情失败")
            }
        } catch (e: Exception) {
            lastError = e
            android.util.Log.w("ArtistRepository", "artist/detail 失败，尝试兜底", e)
        }

        // 兜底 1：头部资料接口，补全名称/封面/简介等头部信息
        if (artist == null || artist.name.isBlank() || artist.picUrl.isNullOrBlank()) {
            try {
                val head = apiService.getArtistHead(artistId)
                if (head.isSuccess) {
                    val headArtist = head.data?.artist?.toArtist()
                    if (headArtist != null) artist = mergeArtist(artist, headArtist)
                }
            } catch (e: Exception) {
                android.util.Log.w("ArtistRepository", "artist/head 兜底失败", e)
            }
        }

        // 兜底 2：热门歌曲接口，补齐热门歌曲（头部接口不含 hotSongs）
        if (hotSongs.isEmpty()) {
            val songs = getArtistSongs(artistId, limit = 50, offset = 0, order = "hot").getOrNull()
                ?: emptyList()
            hotSongs = songs
            if (artist == null || artist.name.isBlank()) {
                val matched = songs.firstNotNullOfOrNull { song ->
                    song.ar.firstOrNull { it.id == artistId } ?: song.ar.firstOrNull()
                }
                if (matched != null) {
                    artist = mergeArtist(artist, matched)
                }
            }
        }

        // 兜底 3：简介接口
        if (artist != null && artist.briefDesc.isNullOrBlank()) {
            val desc = getArtistDesc(artistId).getOrNull()
            if (!desc.isNullOrBlank()) {
                artist = artist.copy(briefDesc = desc)
            }
        }

        val resultArtist = artist
        return if (resultArtist != null) {
            Result.success(Pair(resultArtist, hotSongs))
        } else {
            Result.failure(lastError ?: Exception("获取歌手详情失败"))
        }
    }

    /**
     * 关注/取消关注歌手
     * @param artistId 歌手ID
     * @param follow true 关注，false 取消关注
     */
    suspend fun setArtistFollowed(artistId: Long, follow: Boolean): Result<Boolean> {
        return try {
            val response = if (follow) {
                apiService.subscribeArtist(artistId, 1)
            } else {
                apiService.unsubscribeArtist(artistId)
            }
            if (response.isSuccess) {
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "操作失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 以新数据补全旧数据，避免兜底接口把已有字段覆盖成空值 */
    private fun mergeArtist(base: Artist?, extra: Artist): Artist {
        if (base == null) return extra
        return base.copy(
            name = base.name.ifBlank { extra.name },
            picUrl = base.picUrl ?: extra.picUrl,
            alias = base.alias.ifEmpty { extra.alias },
            briefDesc = base.briefDesc ?: extra.briefDesc,
            albumSize = if (base.albumSize > 0) base.albumSize else extra.albumSize,
            musicSize = if (base.musicSize > 0) base.musicSize else extra.musicSize,
            mvSize = if (base.mvSize > 0) base.mvSize else extra.mvSize,
            followed = base.followed || extra.followed
        )
    }

    /**
     * 获取歌手描述
     * @param artistId 歌手ID
     * @return 歌手描述信息
     */
    suspend fun getArtistDesc(artistId: Long): Result<String> {
        return try {
            val response = apiService.getArtistDesc(artistId)
            if (response.isSuccess) {
                val briefDesc = response.data?.briefDesc ?: ""
                Result.success(briefDesc)
            } else {
                Result.failure(Exception(response.message ?: "获取歌手描述失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取歌手歌曲
     * @param artistId 歌手ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @param order 排序方式 (hot: 热门, time: 时间)
     * @return 歌曲列表
     */
    suspend fun getArtistSongs(
        artistId: Long,
        limit: Int = 50,
        offset: Int = 0,
        order: String = "hot"
    ): Result<List<Song>> {
        return try {
            val response = apiService.getArtistSongs(artistId, limit, offset, order)
            if (response.isSuccess) {
                val songs = response.data?.songs?.map { it.toSong() } ?: emptyList()
                Result.success(songs)
            } else {
                Result.failure(Exception(response.message ?: "获取歌手歌曲失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取歌手专辑
     * @param artistId 歌手ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 专辑列表
     */
    suspend fun getArtistAlbums(
        artistId: Long,
        limit: Int = 30,
        offset: Int = 0
    ): Result<List<Album>> {
        return try {
            val response = apiService.getArtistAlbums(artistId, limit, offset)
            if (response.isSuccess) {
                val albums = response.data?.hotAlbums?.map { it.toAlbum() } ?: emptyList()
                Result.success(albums)
            } else {
                Result.failure(Exception(response.message ?: "获取歌手专辑失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取歌手MV
     * @param artistId 歌手ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @return MV列表
     */
    suspend fun getArtistMvs(
        artistId: Long,
        limit: Int = 20,
        offset: Int = 0
    ): Result<List<Mv>> {
        return try {
            val response = apiService.getArtistMvs(artistId, limit, offset)
            if (response.isSuccess) {
                val mvs = response.data?.mvs?.map { it.toMv() } ?: emptyList()
                Result.success(mvs)
            } else {
                Result.failure(Exception(response.message ?: "获取歌手MV失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取相似歌手
     * @param artistId 歌手ID
     * @return 相似歌手列表
     */
    suspend fun getSimilarArtists(artistId: Long): Result<List<Artist>> {
        return try {
            val response = apiService.getSimilarArtists(artistId)
            if (response.isSuccess) {
                val artists = response.data?.artists?.map { it.toArtist() } ?: emptyList()
                Result.success(artists)
            } else {
                Result.failure(Exception(response.message ?: "获取相似歌手失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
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
        briefDesc = this.briefDesc,
        albumSize = this.albumSize ?: 0,
        musicSize = this.musicSize ?: 0,
        mvSize = this.mvSize ?: 0,
        followed = this.followed ?: false
    )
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
                picUrl = it.picUrl,
                publishTime = it.publishTime ?: 0
            )
        },
        duration = this.dt ?: 0,
        mvid = this.mv ?: 0,
        fee = this.fee ?: 0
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
        size = this.size ?: 0,
        description = this.description
    )
}

/**
 * API Mv转换为应用Mv
 */
private fun com.alger.music.data.network.Mv.toMv(): Mv {
    return Mv(
        id = this.id,
        name = this.name ?: "",
        cover = this.cover,
        artistName = this.artistName,
        artistId = this.artistId ?: 0,
        playCount = this.playCount ?: 0,
        duration = this.duration ?: 0
    )
}