package com.alger.music.player

import com.alger.music.data.model.Song
import com.alger.music.data.repository.HistoryRepository
import com.alger.music.data.repository.MusicRepository
import com.alger.music.util.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 播放控制中枢（单例）
 * 负责将 UI 层的歌曲模型（data.model.Song）转换为播放器模型并驱动播放，
 * 统一处理播放链接解析、播放历史记录和播放模式切换。
 */
@Singleton
class PlaybackController @Inject constructor(
    private val musicPlayer: MusicPlayer,
    private val musicRepository: MusicRepository,
    private val historyRepository: HistoryRepository,
    private val settingsManager: SettingsManager
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    /** 原始数据层播放队列，用于记录历史与外部查询 */
    private var currentQueue: List<Song> = emptyList()

    val playerState: StateFlow<PlayerState> = musicPlayer.playerState

    init {
        // 注入按需解析播放链接的解析器
        musicPlayer.urlResolver = { playerSong ->
            val songId = playerSong.sourceId?.toLongOrNull() ?: playerSong.id.toLongOrNull()
            android.util.Log.i("PlaybackController", "urlResolver songId=$songId")
            if (songId != null && songId > 0) {
                val quality = settingsManager.settingsFlow.first().musicQuality
                // 使用带音源解析的完整链路，避免网易云对 VIP 歌曲只返回 30 秒试听片段
                val dataSong = currentQueue.firstOrNull { it.id == songId }
                    ?: Song(
                        id = songId,
                        name = playerSong.title,
                        duration = playerSong.duration
                    )
                val resolved = musicRepository.getMusicUrl(dataSong, songId, quality).getOrNull()
                android.util.Log.i("PlaybackController", "urlResolver resolved=${resolved?.take(60)}")
                resolved
            } else {
                null
            }
        }

        // 歌曲切换时记录播放历史，并同步收藏状态（红心显示）
        musicPlayer.addListener(object : SimplePlayerListener() {
            override fun onSongChanged(song: com.alger.music.player.model.Song?, index: Int) {
                if (song == null) return
                val songId = song.sourceId?.toLongOrNull() ?: song.id.toLongOrNull() ?: return
                val dataSong = currentQueue.firstOrNull { it.id == songId }
                if (dataSong != null) {
                    scope.launch {
                        historyRepository.addPlayHistory(dataSong)
                        musicPlayer.updateFavoriteState(songId.toString(), musicRepository.isFavorite(songId))
                    }
                }
            }
        })
    }

    /**
     * 播放指定歌曲（可选携带整个队列）
     */
    fun playSong(song: Song, queue: List<Song>? = null) {
        val list = queue ?: listOf(song)
        currentQueue = list
        val index = list.indexOfFirst { it.id == song.id }.takeIf { it >= 0 } ?: 0
        val playerQueue = list.map { toPlayerSong(it) }
        musicPlayer.play(toPlayerSong(song), playerQueue, index)
    }

    /**
     * 播放整个队列
     */
    fun playAll(queue: List<Song>, startIndex: Int = 0) {
        if (queue.isEmpty()) return
        playSong(queue[startIndex.coerceIn(0, queue.lastIndex)], queue)
    }

    fun togglePlayPause() {
        if (musicPlayer.isPlaying()) {
            musicPlayer.pause()
        } else {
            musicPlayer.resume()
        }
    }

    fun playNext() = musicPlayer.playNext()

    fun playPrevious() = musicPlayer.playPrevious()

    fun seekTo(position: Long) = musicPlayer.seekTo(position)

    fun setVolume(volume: Float) = musicPlayer.setVolume(volume)

    /**
     * 循环切换播放模式：顺序 -> 列表循环 -> 单曲循环 -> 随机
     */
    fun cyclePlayMode() {
        val next = when (musicPlayer.playerState.value.playMode) {
            PlayMode.SEQUENCE -> PlayMode.LIST_LOOP
            PlayMode.LIST_LOOP -> PlayMode.SINGLE_LOOP
            PlayMode.SINGLE_LOOP -> PlayMode.RANDOM
            else -> PlayMode.SEQUENCE
        }
        setPlayMode(next)
    }

    fun setPlayMode(mode: PlayMode) = musicPlayer.setPlayMode(mode)

    fun playAtIndex(index: Int) = musicPlayer.playAtIndex(index)

    /** 睡眠定时器（分钟，<=0 关闭） */
    fun setSleepTimer(minutes: Int) = musicPlayer.setSleepTimer(minutes)
    fun cancelSleepTimer() = musicPlayer.cancelSleepTimer()
    fun hasSleepTimer(): Boolean = musicPlayer.hasSleepTimer()

    fun removeFromQueue(index: Int) = musicPlayer.removeFromPlayList(index)

    fun clearQueue() = musicPlayer.clearPlayList()

    /**
     * 下一首播放：插到当前歌曲之后，不打断当前播放
     */
    fun addToQueue(song: Song) {
        musicPlayer.insertAsPlayNext(toPlayerSong(song))
    }

    /**
     * 切换收藏状态：读取当前收藏状态取反，成功后同步红心显示
     */
    fun toggleFavorite(songId: Long) {
        scope.launch {
            val songIdStr = songId.toString()
            val current = playerState.value.currentSong?.takeIf { it.id == songIdStr }?.isFavorite
                ?: musicRepository.isFavorite(songId)
            val target = !current
            val dataSong = currentQueue.firstOrNull { it.id == songId }
                ?: Song(id = songId, name = "")
            musicRepository.likeSong(dataSong, target)
            musicPlayer.updateFavoriteState(songIdStr, target)
        }
    }

    /**
     * data 层歌曲 -> 播放器歌曲模型
     */
    private fun toPlayerSong(song: Song): com.alger.music.player.model.Song {
        val localPath = song.playMusicUrl
            ?.takeIf { it.startsWith("local://") }
            ?.removePrefix("local://")
        return com.alger.music.player.model.Song(
            id = song.id.toString(),
            title = song.name,
            artist = song.getArtistName().ifBlank { "未知歌手" },
            artistId = song.ar.firstOrNull { it.id > 0 }?.id?.toString(),
            album = song.getAlbumName(),
            duration = song.duration,
            url = if (localPath == null) song.playMusicUrl else null,
            coverUrl = song.picUrl,
            sourceId = song.id.toString(),
            source = song.source?.name,
            localPath = localPath,
            isLocal = localPath != null
        )
    }
}
