package com.alger.music.data.repository

import com.alger.music.data.model.Album
import com.alger.music.data.model.Artist
import com.alger.music.data.model.Banner
import com.alger.music.data.model.Mv
import com.alger.music.data.model.Playlist
import com.alger.music.data.model.Profile
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 首页数据仓库
 * 负责首页推荐内容的获取
 */
@Singleton
class HomeRepository @Inject constructor(
    private val apiService: ApiService
) {
    /**
     * 获取轮播图
     * @param type 类型 (0: pc, 1: android, 2: iphone, 3: ipad)
     * @return 轮播图列表
     */
    suspend fun getBanners(type: Int = 1): Result<List<Banner>> {
        return try {
            val response = apiService.getBanners(type)
            if (response.isSuccess) {
                val banners = response.data?.banners?.map { it.toBanner() } ?: emptyList()
                android.util.Log.i("HomeRepository", "getBanners success size=${banners.size} dataNull=${response.data == null} bannersNull=${response.data?.banners == null}")
                Result.success(banners)
            } else {
                android.util.Log.w("HomeRepository", "getBanners code=${response.code}")
                Result.failure(Exception(response.message ?: "获取轮播图失败"))
            }
        } catch (e: Exception) {
            android.util.Log.w("HomeRepository", "getBanners失败", e)
            Result.failure(e)
        }
    }

    /**
     * 获取推荐歌单
     * @param limit 返回数量
     * @return 推荐歌单列表
     */
    suspend fun getRecommendPlaylists(limit: Int = 20): Result<List<Playlist>> {
        return try {
            val response = apiService.getPersonalizedPlaylist(limit)
            if (response.isSuccess) {
                val playlists = response.data?.recommend?.map { it.toPlaylist() } ?: emptyList()
                android.util.Log.i("HomeRepository", "getRecommendPlaylists success size=${playlists.size} dataNull=${response.data == null}")
                Result.success(playlists)
            } else {
                android.util.Log.w("HomeRepository", "getRecommendPlaylists code=${response.code}")
                Result.failure(Exception(response.message ?: "获取推荐歌单失败"))
            }
        } catch (e: Exception) {
            android.util.Log.w("HomeRepository", "getRecommendPlaylists失败", e)
            Result.failure(e)
        }
    }

    /**
     * 获取推荐歌曲
     * @param limit 返回数量
     * @return 推荐歌曲列表
     */
    suspend fun getRecommendSongs(limit: Int = 20): Result<List<Song>> {
        return try {
            val response = apiService.getRecommendSongs(limit)
            if (response.isSuccess) {
                val songs = response.data?.data?.map { it.toSong() } ?: emptyList()
                Result.success(songs)
            } else {
                Result.failure(Exception(response.message ?: "获取推荐歌曲失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取每日推荐歌曲
     * @return 每日推荐歌曲列表
     */
    suspend fun getDailyRecommend(): Result<List<Song>> {
        return try {
            val response = apiService.getDailyRecommend()
            if (response.isSuccess) {
                val songs = response.data?.data?.map { it.toSong() } ?: emptyList()
                Result.success(songs)
            } else {
                Result.failure(Exception(response.message ?: "获取每日推荐失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取私人FM
     * @return FM歌曲列表
     */
    suspend fun getPersonalFM(): Result<List<Song>> {
        return try {
            val response = apiService.getPersonalFM()
            if (response.isSuccess) {
                val songs = response.data?.data?.map { it.toSong() } ?: emptyList()
                Result.success(songs)
            } else {
                Result.failure(Exception(response.message ?: "获取私人FM失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取独家放送
     * @return 独家放送内容列表
     */
    suspend fun getPrivateContent(): Result<List<PrivateContentItem>> {
        return try {
            val response = apiService.getPrivateContent()
            if (response.isSuccess) {
                val contents = response.data?.result?.map {
                    PrivateContentItem(
                        id = it.id,
                        name = it.name ?: "",
                        picUrl = it.picUrl,
                        url = it.url,
                        type = it.type ?: 0
                    )
                } ?: emptyList()
                Result.success(contents)
            } else {
                Result.failure(Exception(response.message ?: "获取独家放送失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取推荐MV
     * @return 推荐MV列表
     */
    suspend fun getRecommendMvs(): Result<List<Mv>> {
        return try {
            // 通过搜索获取热门MV
            val response = apiService.search("MV", 1004, 10, 0)
            if (response.isSuccess) {
                val mvs = response.data?.result?.mvs?.map { it.toMv() } ?: emptyList()
                Result.success(mvs)
            } else {
                Result.failure(Exception(response.message ?: "获取推荐MV失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * 独家放送内容项
 */
data class PrivateContentItem(
    val id: Long,
    val name: String,
    val picUrl: String?,
    val url: String?,
    val type: Int
)

/**
 * API Banner转换为应用Banner
 */
private fun com.alger.music.data.network.Banner.toBanner(): Banner {
    return Banner(
        id = this.targetId ?: 0,
        imageUrl = this.imageUrl,
        title = this.typeTitle,
        url = this.url,
        targetType = this.targetType ?: 0,
        targetId = this.targetId ?: 0,
        song = this.song?.let {
            Song(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.al?.picUrl,
                duration = it.dt ?: 0
            )
        }
    )
}

/**
 * API Playlist转换为应用Playlist
 */
private fun com.alger.music.data.network.Playlist.toPlaylist(): Playlist {
    return Playlist(
        id = this.id,
        name = this.name ?: "",
        coverImgUrl = this.coverImgUrl ?: this.picUrl,
        description = this.description,
        playCount = this.playCount ?: 0,
        trackCount = this.trackCount ?: 0,
        creator = this.creator?.let {
            Profile(
                userId = it.userId,
                nickname = it.nickname ?: "",
                avatarUrl = it.avatarUrl
            )
        }
    )
}

/**
 * API DailySong转换为应用Song
 */
private fun com.alger.music.data.network.DailySong.toSong(): Song {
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
 * API FMSong转换为应用Song
 */
private fun com.alger.music.data.network.FMSong.toSong(): Song {
    return Song(
        id = this.id,
        name = this.name ?: "",
        picUrl = this.album?.picUrl,
        ar = this.artists?.map {
            Artist(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.picUrl
            )
        } ?: emptyList(),
        al = this.album?.let {
            Album(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.picUrl
            )
        },
        duration = this.duration ?: 0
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