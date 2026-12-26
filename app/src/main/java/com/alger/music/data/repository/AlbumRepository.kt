package com.alger.music.data.repository

import com.alger.music.data.model.Album
import com.alger.music.data.model.Artist
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 专辑数据仓库
 * 负责专辑相关数据的获取
 */
@Singleton
class AlbumRepository @Inject constructor(
    private val apiService: ApiService
) {
    /**
     * 获取新专辑
     * @param limit 返回数量
     * @param offset 偏移量
     * @param area 地区 (ALL: 全部, ZH: 华语, EA: 欧美, KR: 韩国, JP: 日本)
     * @return 专辑列表
     */
    suspend fun getNewAlbums(
        limit: Int = 30,
        offset: Int = 0,
        area: String = "ALL"
    ): Result<List<Album>> {
        return try {
            val response = apiService.getNewAlbums(limit, offset, area)
            if (response.isSuccess) {
                val albums = response.data?.albums?.map { it.toAlbum() } ?: emptyList()
                Result.success(albums)
            } else {
                Result.failure(Exception(response.message ?: "获取新专辑失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取专辑详情
     * @param albumId 专辑ID
     * @return 专辑详情（包含歌曲列表）
     */
    suspend fun getAlbumDetail(albumId: Long): Result<Pair<Album, List<Song>>> {
        return try {
            val response = apiService.getAlbumDetail(albumId)
            if (response.isSuccess) {
                val album = response.data?.album?.toAlbum() ?: Album()
                val songs = response.data?.songs?.map { it.toSong() } ?: emptyList()
                Result.success(Pair(album, songs))
            } else {
                Result.failure(Exception(response.message ?: "获取专辑详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取数字专辑详情
     * @param albumId 专辑ID
     * @return 专辑详情
     */
    suspend fun getDigitalAlbumDetail(albumId: Long): Result<Album?> {
        return try {
            val response = apiService.getDigitalAlbumDetail(albumId)
            if (response.isSuccess) {
                val album = response.data?.products?.firstOrNull()?.let {
                    Album(
                        id = it.id,
                        name = it.name ?: "",
                        picUrl = it.coverUrl,
                        description = it.description,
                        artist = Artist(name = it.artistName ?: ""),
                        publishTime = it.publishTime ?: 0
                    )
                }
                Result.success(album)
            } else {
                Result.failure(Exception(response.message ?: "获取数字专辑详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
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
                picUrl = it.picUrl,
                albumSize = it.albumSize ?: 0
            )
        },
        size = this.size ?: 0,
        description = this.description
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