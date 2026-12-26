package com.alger.music.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.view.KeyEvent
import androidx.media3.common.util.UnstableApi
import com.alger.music.player.MusicPlayer

/**
 * 媒体按钮接收器
 * 处理蓝牙耳机、有线耳机等媒体按钮事件
 */
@UnstableApi
class MediaButtonReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MEDIA_BUTTON) {
            return
        }
        
        // 获取按键事件
        val keyEvent = intent.getParcelableExtra<KeyEvent>(Intent.EXTRA_KEY_EVENT)
        if (keyEvent == null || keyEvent.action != KeyEvent.ACTION_DOWN) {
            return
        }
        
        // 获取播放器实例
        val musicPlayer = MusicPlayer.getInstance(context)
        
        // 处理按键事件
        handleKeyEvent(keyEvent, musicPlayer)
    }

    /**
     * 处理按键事件
     */
    private fun handleKeyEvent(keyEvent: KeyEvent, musicPlayer: MusicPlayer) {
        when (keyEvent.keyCode) {
            // 播放/暂停
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                if (musicPlayer.isPlaying()) {
                    musicPlayer.pause()
                } else {
                    musicPlayer.resume()
                }
            }
            
            // 播放
            KeyEvent.KEYCODE_MEDIA_PLAY -> {
                musicPlayer.resume()
            }
            
            // 暂停
            KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                musicPlayer.pause()
            }
            
            // 下一首
            KeyEvent.KEYCODE_MEDIA_NEXT -> {
                musicPlayer.playNext()
            }
            
            // 上一首
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                musicPlayer.playPrevious()
            }
            
            // 停止
            KeyEvent.KEYCODE_MEDIA_STOP -> {
                musicPlayer.stop()
            }
            
            // 快进
            KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                val currentPosition = musicPlayer.getCurrentPosition()
                musicPlayer.seekTo(currentPosition + 10000) // 快进10秒
            }
            
            // 快退
            KeyEvent.KEYCODE_MEDIA_REWIND -> {
                val currentPosition = musicPlayer.getCurrentPosition()
                musicPlayer.seekTo(currentPosition - 10000) // 快退10秒
            }
        }
    }
}