package com.alger.music.data.repository

import com.alger.music.data.database.daos.SearchHistoryDao
import com.alger.music.data.database.daos.SongDao
import com.alger.music.data.database.entities.SearchHistoryEntity
import com.alger.music.data.model.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 历史数据仓库
 * 负责播放历史和搜索历史的管理
 */
@Singleton
class HistoryRepository @Inject constructor(
    private val songDao: SongDao,
    private val searchHistoryDao: SearchHistoryDao
) {
    /**
     * 获取播放历史
     * @param limit 返回数量
     * @return 播放历史歌曲Flow
     */
    fun getPlayHistory(limit: Int = 50): Flow<List<Song>> {
        return songDao.getHistory(limit).map { entities ->
            entities.map { it.toSong() }
        }
    }

    /**
     * 获取全部播放历史
     * @return 播放历史歌曲Flow
     */
    fun getAllPlayHistory(): Flow<List<Song>> {
        return songDao.getAll().map { entities ->
            entities.filter { it.lastPlayTime != null }
                .sortedByDescending { it.lastPlayTime }
                .map { it.toSong() }
        }
    }

    /**
     * 添加播放历史
     * 首次播放的歌曲先落库（否则 UPDATE 0 行，历史永远为空），已有记录则累加播放次数
     * @param song 歌曲
     */
    suspend fun addPlayHistory(song: Song) {
        val songId = song.id.toString()
        val existing = songDao.getById(songId)
        if (existing == null) {
            songDao.insert(
                com.alger.music.data.database.entities.SongEntity(
                    id = songId,
                    name = song.name,
                    picUrl = song.picUrl,
                    artistNames = song.getArtistName().takeIf { it.isNotBlank() },
                    albumName = song.getAlbumName().takeIf { it.isNotBlank() },
                    source = song.source?.name ?: "NETEASE",
                    // 仅保留本地歌曲路径；在线歌曲的播放链接有时效性，
                    // 不落库，播放时经 urlResolver 重新解析
                    playMusicUrl = song.playMusicUrl?.takeIf { it.startsWith("local://") },
                    duration = song.duration.takeIf { it > 0 },
                    playCount = 1,
                    lastPlayTime = System.currentTimeMillis()
                )
            )
        } else {
            songDao.incrementPlayCount(songId, System.currentTimeMillis())
        }
    }

    /**
     * 清除播放历史
     */
    suspend fun clearPlayHistory() {
        // 清除所有歌曲的播放时间记录
        val songs = songDao.getAll().first()
        songs.forEach { song ->
            songDao.update(song.copy(lastPlayTime = null, playCount = 0))
        }
    }

    /**
     * 移除单条播放历史
     * 仅清除该歌曲的播放时间记录（不删除库中记录，避免连带丢收藏）
     * @param song 歌曲
     */
    suspend fun removePlayHistory(song: Song) {
        val existing = songDao.getById(song.id.toString()) ?: return
        songDao.update(existing.copy(lastPlayTime = null, playCount = 0))
    }

    /**
     * 获取最近播放的歌曲数量
     * @return 播放歌曲数量
     */
    suspend fun getPlayHistoryCount(): Int {
        return songDao.getHistory(1000).first().size
    }

    /**
     * 获取搜索历史
     * @param limit 返回数量
     * @return 搜索历史关键词Flow
     */
    fun getSearchHistory(limit: Int = 20): Flow<List<String>> {
        return searchHistoryDao.getRecent(limit).map { entities ->
            entities.map { it.keyword }
        }
    }

    /**
     * 获取全部搜索历史
     * @return 搜索历史关键词Flow
     */
    fun getAllSearchHistory(): Flow<List<String>> {
        return searchHistoryDao.getAll().map { entities ->
            entities.map { it.keyword }
        }
    }

    /**
     * 添加搜索历史
     * @param keyword 搜索关键词
     */
    suspend fun addSearchHistory(keyword: String) {
        if (keyword.isBlank()) return
        
        val entity = SearchHistoryEntity(
            keyword = keyword,
            searchTime = System.currentTimeMillis()
        )
        searchHistoryDao.insert(entity)
    }

    /**
     * 删除单条搜索历史
     * @param keyword 搜索关键词
     */
    suspend fun deleteSearchHistory(keyword: String) {
        searchHistoryDao.deleteByKeyword(keyword)
    }

    /**
     * 清除搜索历史
     */
    suspend fun clearSearchHistory() {
        searchHistoryDao.clearAll()
    }

    /**
     * 获取搜索历史数量
     * @return 搜索历史数量
     */
    suspend fun getSearchHistoryCount(): Int {
        return searchHistoryDao.getAll().first().size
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

    /**
     * 清除所有历史（播放历史和搜索历史）
     */
    suspend fun clearAllHistory() {
        clearPlayHistory()
        clearSearchHistory()
    }
}

/**
 * 数据库Entity转换为Song
 */
private fun com.alger.music.data.database.entities.SongEntity.toSong(): Song {
    val artists = this.artistNames?.takeIf { it.isNotBlank() }?.let {
        listOf(com.alger.music.data.model.Artist(id = 0, name = it))
    } ?: emptyList()
    val album = this.albumName?.takeIf { it.isNotBlank() }?.let {
        com.alger.music.data.model.Album(id = 0, name = it)
    }
    return Song(
        id = this.id.toLongOrNull() ?: 0,
        name = this.name,
        picUrl = this.picUrl,
        ar = artists,
        al = album,
        source = com.alger.music.data.model.Platform.fromString(this.source),
        playMusicUrl = this.playMusicUrl,
        duration = this.duration ?: 0,
        playCount = this.playCount.toLong()
    )
}

