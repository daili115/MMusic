package com.alger.music.player

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * 音频焦点管理器
 * 负责请求、释放音频焦点，以及处理音频焦点变化
 */
class AudioFocusManager(private val context: Context) {

    private val audioManager: AudioManager by lazy {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    private var audioFocusRequest: AudioFocusRequest? = null
    private var hasFocus: Boolean = false
    private var focusLossType: FocusLossType = FocusLossType.NONE

    /**
     * 音频焦点变化监听器
     */
    var onAudioFocusChangeListener: AudioFocusChangeListener? = null

    /**
     * 音频焦点请求类型
     */
    enum class FocusLossType {
        NONE,           // 未失去焦点
        TRANSIENT,      // 短暂失去焦点（如来电）
        TRANSIENT_CAN_DUCK, // 短暂失去焦点但可以降低音量播放
        PERMANENT       // 永久失去焦点
    }

    /**
     * 音频焦点变化监听器接口
     */
    interface AudioFocusChangeListener {
        /**
         * 获得音频焦点
         */
        fun onAudioFocusGain()

        /**
         * 失去音频焦点
         * @param type 焦点丢失类型
         */
        fun onAudioFocusLoss(type: FocusLossType)
    }

    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasFocus = true
                focusLossType = FocusLossType.NONE
                onAudioFocusChangeListener?.onAudioFocusGain()
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                hasFocus = false
                focusLossType = FocusLossType.PERMANENT
                onAudioFocusChangeListener?.onAudioFocusLoss(FocusLossType.PERMANENT)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                hasFocus = false
                focusLossType = FocusLossType.TRANSIENT
                onAudioFocusChangeListener?.onAudioFocusLoss(FocusLossType.TRANSIENT)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                hasFocus = false
                focusLossType = FocusLossType.TRANSIENT_CAN_DUCK
                onAudioFocusChangeListener?.onAudioFocusLoss(FocusLossType.TRANSIENT_CAN_DUCK)
            }
        }
    }

    /**
     * 请求音频焦点
     * @return 是否成功获得焦点
     */
    fun requestAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            requestAudioFocusForOreo()
        } else {
            requestAudioFocusLegacy()
        }
    }

    /**
     * Android 8.0+ 音频焦点请求
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun requestAudioFocusForOreo(): Boolean {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audioAttributes)
            .setOnAudioFocusChangeListener(audioFocusChangeListener)
            .setWillPauseWhenDucked(false)
            .build()

        val result = audioManager.requestAudioFocus(audioFocusRequest!!)
        hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    /**
     * Android 8.0以下音频焦点请求
     */
    @Suppress("DEPRECATION")
    private fun requestAudioFocusLegacy(): Boolean {
        val result = audioManager.requestAudioFocus(
            audioFocusChangeListener,
            AudioManager.STREAM_MUSIC,
            AudioManager.AUDIOFOCUS_GAIN
        )
        hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    /**
     * 释放音频焦点
     */
    fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let {
                audioManager.abandonAudioFocusRequest(it)
            }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(audioFocusChangeListener)
        }
        hasFocus = false
        focusLossType = FocusLossType.NONE
    }

    /**
     * 是否拥有音频焦点
     */
    fun hasAudioFocus(): Boolean = hasFocus

    /**
     * 获取当前焦点丢失类型
     */
    fun getFocusLossType(): FocusLossType = focusLossType

    /**
     * 请求短暂音频焦点（用于短暂的声音，如通知音）
     * @return 是否成功获得焦点
     */
    fun requestTransientAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(audioAttributes)
                .setOnAudioFocusChangeListener(audioFocusChangeListener)
                .build()

            val result = audioManager.requestAudioFocus(request)
            hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            hasFocus
        } else {
            @Suppress("DEPRECATION")
            val result = audioManager.requestAudioFocus(
                audioFocusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            )
            hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            hasFocus
        }
    }

    /**
     * 请求可降低音量的音频焦点（用于导航等场景）
     * @return 是否成功获得焦点
     */
    fun requestDuckableAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(audioAttributes)
                .setOnAudioFocusChangeListener(audioFocusChangeListener)
                .build()

            val result = audioManager.requestAudioFocus(request)
            hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            hasFocus
        } else {
            @Suppress("DEPRECATION")
            val result = audioManager.requestAudioFocus(
                audioFocusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
            hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            hasFocus
        }
    }
}