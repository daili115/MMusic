package com.alger.music.player

import com.alger.music.player.model.Song

/**
 * 播放事件监听器接口
 * 用于监听播放器的各种状态变化
 */
interface PlayerListener {

    /**
     * 播放状态变化回调
     * @param isPlaying 是否正在播放
     */
    fun onPlayStateChanged(isPlaying: Boolean)

    /**
     * 当前歌曲变化回调
     * @param song 新的歌曲，可能为null表示没有歌曲播放
     * @param index 歌曲在播放列表中的索引，-1表示无效索引
     */
    fun onSongChanged(song: Song?, index: Int)

    /**
     * 播放位置变化回调
     * @param position 当前播放位置（毫秒）
     * @param duration 歌曲总时长（毫秒）
     */
    fun onPositionChanged(position: Long, duration: Long)

    /**
     * 错误回调
     * @param error 错误信息
     * @param song 出错的歌曲，可能为null
     */
    fun onError(error: String, song: Song?)

    /**
     * 播放模式变化回调
     * @param mode 新的播放模式
     */
    fun onModeChanged(mode: PlayMode)

    /**
     * 播放队列变化回调
     * @param playList 新的播放列表
     * @param currentIndex 当前播放歌曲的索引
     */
    fun onQueueChanged(playList: List<Song>, currentIndex: Int)

    /**
     * 加载状态变化回调
     * @param isLoading 是否正在加载
     */
    fun onLoadingChanged(isLoading: Boolean)

    /**
     * 缓冲状态变化回调
     * @param bufferedPosition 缓冲位置（毫秒）
     */
    fun onBufferingChanged(bufferedPosition: Long)

    /**
     * 播放速度变化回调
     * @param rate 播放速度
     */
    fun onPlaybackRateChanged(rate: Float)

    /**
     * 音量变化回调
     * @param volume 音量（0.0-1.0）
     */
    fun onVolumeChanged(volume: Float)

    /**
     * 播放完成回调
     * 当一首歌曲播放完成时触发
     */
    fun onPlaybackCompleted()

    /**
     * 播放列表播放完成回调
     * 当播放列表中所有歌曲都播放完成时触发（非循环模式）
     */
    fun onQueueCompleted()
}

/**
 * 播放事件监听器的简单实现
 * 可以继承此类并只重写需要的方法
 */
open class SimplePlayerListener : PlayerListener {
    override fun onPlayStateChanged(isPlaying: Boolean) {}
    override fun onSongChanged(song: Song?, index: Int) {}
    override fun onPositionChanged(position: Long, duration: Long) {}
    override fun onError(error: String, song: Song?) {}
    override fun onModeChanged(mode: PlayMode) {}
    override fun onQueueChanged(playList: List<Song>, currentIndex: Int) {}
    override fun onLoadingChanged(isLoading: Boolean) {}
    override fun onBufferingChanged(bufferedPosition: Long) {}
    override fun onPlaybackRateChanged(rate: Float) {}
    override fun onVolumeChanged(volume: Float) {}
    override fun onPlaybackCompleted() {}
    override fun onQueueCompleted() {}
}