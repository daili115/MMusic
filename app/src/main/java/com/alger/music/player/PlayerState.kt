package com.alger.music.player

import com.alger.music.player.model.Song

/**
 * 播放器状态数据类
 * 
 * @param currentSong 当前播放的歌曲
 * @param isPlaying 是否正在播放
 * @param currentPosition 当前播放位置（毫秒）
 * @param duration 歌曲总时长（毫秒）
 * @param playbackRate 播放速度（0.5x - 2.0x）
 * @param volume 音量（0.0 - 1.0）
 * @param playMode 播放模式
 * @param playList 播放列表
 * @param currentIndex 当前播放歌曲在列表中的索引
 * @param isLoading 是否正在加载
 * @param error 错误信息
 */
data class PlayerState(
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val playbackRate: Float = 1.0f,
    val volume: Float = 1.0f,
    val playMode: PlayMode = PlayMode.SEQUENCE,
    val playList: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isLoading: Boolean = false,
    val error: String? = null,
    val bufferedPosition: Long = 0L,
    val repeatMode: Int = 0 // 0: 不重复, 1: 重复一首, 2: 重复全部
) {
    /**
     * 播放进度百分比 (0-100)
     */
    val progress: Float
        get() = if (duration > 0) {
            (currentPosition.toFloat() / duration.toFloat()) * 100f
        } else {
            0f
        }

    /**
     * 缓冲进度百分比 (0-100)
     */
    val bufferedProgress: Float
        get() = if (duration > 0) {
            (bufferedPosition.toFloat() / duration.toFloat()) * 100f
        } else {
            0f
        }

    /**
     * 是否有下一首
     */
    val hasNext: Boolean
        get() = when (playMode) {
            PlayMode.SINGLE_LOOP -> true
            PlayMode.LIST_LOOP -> playList.isNotEmpty()
            PlayMode.RANDOM -> playList.isNotEmpty()
            PlayMode.INTELLIGENCE -> true
            PlayMode.SEQUENCE -> currentIndex < playList.size - 1
        }

    /**
     * 是否有上一首
     */
    val hasPrevious: Boolean
        get() = when (playMode) {
            PlayMode.SINGLE_LOOP -> true
            PlayMode.LIST_LOOP -> playList.isNotEmpty()
            PlayMode.RANDOM -> playList.isNotEmpty()
            PlayMode.INTELLIGENCE -> true
            PlayMode.SEQUENCE -> currentIndex > 0
        }

    /**
     * 格式化的当前播放位置 (mm:ss)
     */
    val formattedPosition: String
        get() = formatTime(currentPosition)

    /**
     * 格式化的总时长 (mm:ss)
     */
    val formattedDuration: String
        get() = formatTime(duration)

    private fun formatTime(millis: Long): String {
        if (millis <= 0) return "00:00"
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    /**
     * 创建构建器
     */
    class Builder {
        private var currentSong: Song? = null
        private var isPlaying: Boolean = false
        private var currentPosition: Long = 0L
        private var duration: Long = 0L
        private var playbackRate: Float = 1.0f
        private var volume: Float = 1.0f
        private var playMode: PlayMode = PlayMode.SEQUENCE
        private var playList: List<Song> = emptyList()
        private var currentIndex: Int = -1
        private var isLoading: Boolean = false
        private var error: String? = null
        private var bufferedPosition: Long = 0L
        private var repeatMode: Int = 0

        fun currentSong(song: Song?) = apply { this.currentSong = song }
        fun isPlaying(playing: Boolean) = apply { this.isPlaying = playing }
        fun currentPosition(position: Long) = apply { this.currentPosition = position }
        fun duration(duration: Long) = apply { this.duration = duration }
        fun playbackRate(rate: Float) = apply { this.playbackRate = rate }
        fun volume(volume: Float) = apply { this.volume = volume }
        fun playMode(mode: PlayMode) = apply { this.playMode = mode }
        fun playList(list: List<Song>) = apply { this.playList = list }
        fun currentIndex(index: Int) = apply { this.currentIndex = index }
        fun isLoading(loading: Boolean) = apply { this.isLoading = loading }
        fun error(error: String?) = apply { this.error = error }
        fun bufferedPosition(position: Long) = apply { this.bufferedPosition = position }
        fun repeatMode(mode: Int) = apply { this.repeatMode = mode }

        fun build() = PlayerState(
            currentSong = currentSong,
            isPlaying = isPlaying,
            currentPosition = currentPosition,
            duration = duration,
            playbackRate = playbackRate,
            volume = volume,
            playMode = playMode,
            playList = playList,
            currentIndex = currentIndex,
            isLoading = isLoading,
            error = error,
            bufferedPosition = bufferedPosition,
            repeatMode = repeatMode
        )
    }

    fun toBuilder() = Builder().apply {
        currentSong(this@PlayerState.currentSong)
        isPlaying(this@PlayerState.isPlaying)
        currentPosition(this@PlayerState.currentPosition)
        duration(this@PlayerState.duration)
        playbackRate(this@PlayerState.playbackRate)
        volume(this@PlayerState.volume)
        playMode(this@PlayerState.playMode)
        playList(this@PlayerState.playList)
        currentIndex(this@PlayerState.currentIndex)
        isLoading(this@PlayerState.isLoading)
        error(this@PlayerState.error)
        bufferedPosition(this@PlayerState.bufferedPosition)
        repeatMode(this@PlayerState.repeatMode)
    }
}