package com.alger.music.service

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.alger.music.MainActivity
import com.alger.music.MusicApplication
import com.alger.music.R
import com.google.common.collect.ImmutableList
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 音乐播放服务
 * 使用Media3 MediaSessionService实现后台播放
 */
@AndroidEntryPoint
@UnstableApi
class MusicPlaybackService : MediaSessionService() {

    companion object {
        private const val NOTIFICATION_ID = 1001
    }

    private var mediaSession: MediaSession? = null

    @Inject
    lateinit var exoPlayer: ExoPlayer

    override fun onCreate() {
        super.onCreate()
        
        // 创建MediaSession
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setCallback(MediaSessionCallback())
            .build()
        
        // 设置通知
        setMediaNotificationProvider(MediaNotificationProvider())
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        // 释放MediaSession
        mediaSession?.release()
        mediaSession = null
        
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    /**
     * MediaSession回调
     */
    private inner class MediaSessionCallback : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            // 允许所有连接
            return super.onConnect(session, controller)
        }
    }

    /**
     * 媒体通知提供器
     */
    private inner class MediaNotificationProvider : MediaNotification.Provider {
        override fun createNotification(
            mediaSession: MediaSession,
            customLayout: ImmutableList<CommandButton>,
            actionFactory: MediaNotification.ActionFactory,
            onNotificationChangedCallback: MediaNotification.Provider.Callback
        ): MediaNotification {
            // 创建通知
            val notification = createPlaybackNotification(mediaSession.player)
            
            return MediaNotification(
                NOTIFICATION_ID,
                notification
            )
        }

        override fun handleCustomCommand(
            session: MediaSession,
            action: String,
            extras: Bundle
        ): Boolean {
            return false
        }

        /**
         * 创建播放通知
         */
        private fun createPlaybackNotification(player: Player): Notification {
            // 创建点击Intent
            val intent = Intent(this@MusicPlaybackService, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                this@MusicPlaybackService,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // 构建通知
            return NotificationCompat.Builder(
                this@MusicPlaybackService,
                MusicApplication.CHANNEL_PLAYBACK
            )
                .setSmallIcon(R.drawable.ic_music)
                .setContentTitle(getString(R.string.notification_playing, "歌曲"))
                .setContentText("歌手")
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()
        }
    }
}