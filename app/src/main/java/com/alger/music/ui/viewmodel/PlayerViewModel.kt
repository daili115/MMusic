package com.alger.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.alger.music.player.PlaybackController
import com.alger.music.player.PlayerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * 播放器页 ViewModel
 * 封装播放控制中枢的通用操作，供播放器页、歌词页等使用
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController
) : ViewModel() {

    val playerState: StateFlow<PlayerState> = playbackController.playerState

    fun togglePlayPause() = playbackController.togglePlayPause()

    fun playNext() = playbackController.playNext()

    fun playPrevious() = playbackController.playPrevious()

    fun seekTo(position: Long) = playbackController.seekTo(position)

    fun setVolume(volume: Float) = playbackController.setVolume(volume)

    fun cyclePlayMode() = playbackController.cyclePlayMode()

    fun playAtIndex(index: Int) = playbackController.playAtIndex(index)

    fun removeFromQueue(index: Int) = playbackController.removeFromQueue(index)

    fun clearQueue() = playbackController.clearQueue()

    fun toggleFavorite(songId: Long) = playbackController.toggleFavorite(songId)

    fun setSleepTimer(minutes: Int) = playbackController.setSleepTimer(minutes)

    fun cancelSleepTimer() = playbackController.cancelSleepTimer()

    fun hasSleepTimer(): Boolean = playbackController.hasSleepTimer()
}
