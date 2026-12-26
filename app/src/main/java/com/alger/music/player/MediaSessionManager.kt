package com.alger.music.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat as MediaNotificationCompat
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.alger.music.player.model.Song
import kotlinx.coroutines.*

/**
 * MediaSession管理器
 * 负责系统媒体控制、通知栏媒体控制、锁屏媒体控制
 */
class MediaSessionManager(
    private val context: Context,
    private val player: ExoPlayer
) {

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "music_player_channel"
        private const val NOTIFICATION_ID = 1001
        private const val MEDIA_SESSION_TAG = "MusicPlayerSession"

        const val ACTION_PLAY = "com.alger.music.player.ACTION_PLAY"
        const val ACTION_PAUSE = "com.alger.music.player.ACTION_PAUSE"
        const val ACTION_NEXT = "com.alger.music.player.ACTION_NEXT"
        const val ACTION_PREVIOUS = "com.alger.music.player.ACTION_PREVIOUS"
        const val ACTION_STOP = "com.alger.music.player.ACTION_STOP"
    }

    private val notificationManager: NotificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    private var mediaSession: MediaSessionCompat? = null
    private var currentSong: Song? = null
    private var artworkBitmap: Bitmap? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    /**
     * 媒体控制回调接口
     */
    interface MediaControlCallback {
        fun onPlay()
        fun onPause()
        fun onSkipToNext()
        fun onSkipToPrevious()
        fun onStop()
        fun onSeekTo(position: Long)
        fun onSetRepeatMode(repeatMode: Int)
        fun onSetShuffleMode(enabled: Boolean)
    }

    var mediaControlCallback: MediaControlCallback? = null

    /**
     * 初始化MediaSession
     */
    fun initialize() {
        createNotificationChannel()
        
        mediaSession = MediaSessionCompat(context, MEDIA_SESSION_TAG).apply {
            setFlags(
                MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or
                MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS
            )
            
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() {
                    mediaControlCallback?.onPlay()
                }

                override fun onPause() {
                    mediaControlCallback?.onPause()
                }

                override fun onSkipToNext() {
                    mediaControlCallback?.onSkipToNext()
                }

                override fun onSkipToPrevious() {
                    mediaControlCallback?.onSkipToPrevious()
                }

                override fun onStop() {
                    mediaControlCallback?.onStop()
                }

                override fun onSeekTo(pos: Long) {
                    mediaControlCallback?.onSeekTo(pos)
                }

                override fun onSetRepeatMode(repeatMode: Int) {
                    mediaControlCallback?.onSetRepeatMode(repeatMode)
                }

                override fun onSetShuffleMode(shuffleMode: Int) {
                    mediaControlCallback?.onSetShuffleMode(shuffleMode == PlaybackStateCompat.SHUFFLE_MODE_ALL)
                }
            })

            setActive(true)
        }

        // 设置初始状态
        updatePlaybackState()
    }

    /**
     * 创建通知渠道
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "音乐播放器",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "音乐播放控制通知"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * 更新媒体元数据
     * @param song 当前歌曲
     * @param artwork 专辑封面
     */
    fun updateMetadata(song: Song?, artwork: Bitmap? = null) {
        currentSong = song
        artworkBitmap = artwork
        
        val metadata = MediaMetadataCompat.Builder().apply {
            putString(MediaMetadataCompat.METADATA_KEY_TITLE, song?.title ?: "未知歌曲")
            putString(MediaMetadataCompat.METADATA_KEY_ARTIST, song?.artist ?: "未知艺术家")
            putString(MediaMetadataCompat.METADATA_KEY_ALBUM, song?.album ?: "")
            putLong(MediaMetadataCompat.METADATA_KEY_DURATION, song?.duration ?: 0L)

            // 注意：不把专辑封面写入 MediaSession 元数据。
            // 部分国产 ROM（华为/荣耀等）会根据媒体元数据中的封面给状态栏染色，
            // 导致播放页/歌词页顶部出现一条与封面同色的状态栏"分界线"。

            song?.let {
                putString(MediaMetadataCompat.METADATA_KEY_MEDIA_ID, it.id)
            }
        }.build()

        mediaSession?.setMetadata(metadata)
        updateNotification()
    }

    /**
     * 更新播放状态
     */
    fun updatePlaybackState() {
        val stateBuilder = PlaybackStateCompat.Builder().apply {
            setActions(
                PlaybackStateCompat.ACTION_PLAY or
                PlaybackStateCompat.ACTION_PAUSE or
                PlaybackStateCompat.ACTION_PLAY_PAUSE or
                PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
                PlaybackStateCompat.ACTION_STOP or
                PlaybackStateCompat.ACTION_SEEK_TO or
                PlaybackStateCompat.ACTION_SET_REPEAT_MODE or
                PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE
            )

            val state = when {
                player.isPlaying -> PlaybackStateCompat.STATE_PLAYING
                player.playbackState == Player.STATE_BUFFERING -> PlaybackStateCompat.STATE_BUFFERING
                player.playbackState == Player.STATE_ENDED -> PlaybackStateCompat.STATE_STOPPED
                else -> PlaybackStateCompat.STATE_PAUSED
            }

            setState(
                state,
                player.currentPosition,
                player.playbackParameters.speed
            )
        }

        mediaSession?.setPlaybackState(stateBuilder.build())
        updateNotification()
    }

    /**
     * 更新通知
     */
    private fun updateNotification() {
        val notification = createNotification()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    /**
     * 创建通知
     */
    private fun createNotification(): Notification {
        val playPauseIntent = createPlayPauseIntent()
        val nextIntent = createNextIntent()
        val previousIntent = createPreviousIntent()
        val stopIntent = createStopIntent()

        val style = MediaNotificationCompat.MediaStyle()
            .setMediaSession(mediaSession?.sessionToken)
            .setShowActionsInCompactView(0, 1, 2)

        return NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(currentSong?.title ?: "未知歌曲")
            .setContentText(currentSong?.artist ?: "未知艺术家")
            .setStyle(style)
            .addAction(
                NotificationCompat.Action(
                    android.R.drawable.ic_media_previous,
                    "上一首",
                    previousIntent
                )
            )
            .addAction(
                NotificationCompat.Action(
                    if (player.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                    if (player.isPlaying) "暂停" else "播放",
                    playPauseIntent
                )
            )
            .addAction(
                NotificationCompat.Action(
                    android.R.drawable.ic_media_next,
                    "下一首",
                    nextIntent
                )
            )
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(player.isPlaying)
            .setDeleteIntent(stopIntent)
            .build()
    }

    /**
     * 创建播放/暂停Intent
     */
    private fun createPlayPauseIntent(): PendingIntent {
        val intent = Intent(context, MediaButtonReceiver::class.java).apply {
            action = if (player.isPlaying) ACTION_PAUSE else ACTION_PLAY
        }
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * 创建下一首Intent
     */
    private fun createNextIntent(): PendingIntent {
        val intent = Intent(context, MediaButtonReceiver::class.java).apply {
            action = ACTION_NEXT
        }
        return PendingIntent.getBroadcast(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * 创建上一首Intent
     */
    private fun createPreviousIntent(): PendingIntent {
        val intent = Intent(context, MediaButtonReceiver::class.java).apply {
            action = ACTION_PREVIOUS
        }
        return PendingIntent.getBroadcast(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * 创建停止Intent
     */
    private fun createStopIntent(): PendingIntent {
        val intent = Intent(context, MediaButtonReceiver::class.java).apply {
            action = ACTION_STOP
        }
        return PendingIntent.getBroadcast(
            context,
            3,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * 显示通知
     */
    fun showNotification() {
        val notification = createNotification()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    /**
     * 隐藏通知
     */
    fun hideNotification() {
        notificationManager.cancel(NOTIFICATION_ID)
    }

    /**
     * 获取MediaSession Token
     */
    fun getSessionToken(): MediaSessionCompat.Token? = mediaSession?.sessionToken

    /**
     * 释放资源
     */
    fun release() {
        scope.cancel()
        hideNotification()
        mediaSession?.setActive(false)
        mediaSession?.release()
        mediaSession = null
    }

    /**
     * 媒体按钮接收器
     */
    class MediaButtonReceiver : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            // 这个接收器需要在AndroidManifest中注册
            // 实际的媒体控制逻辑由MusicPlayer处理
        }
    }
}