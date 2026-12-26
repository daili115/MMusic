package com.alger.music.receiver

import android.bluetooth.BluetoothHeadset
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.media3.common.util.UnstableApi
import com.alger.music.player.MusicPlayer

/**
 * 系统事件接收器
 * 处理系统事件（网络变化、蓝牙连接等）
 */
@UnstableApi
class SystemEventReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            // 网络状态变化
            ConnectivityManager.CONNECTIVITY_ACTION -> {
                handleNetworkChange(context)
            }
            
            // 系统关机
            Intent.ACTION_SHUTDOWN -> {
                handleShutdown(context)
            }
            
            // 蓝牙连接变化
            "android.bluetooth.device.action.AUDIO_STATE_CHANGED" -> {
                handleBluetoothChange(context, intent)
            }
            
            // 音频设备连接变化
            AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED -> {
                handleAudioDeviceChange(context, intent)
            }
        }
    }

    /**
     * 处理网络变化
     */
    private fun handleNetworkChange(context: Context) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        // 检查网络是否可用
        val isNetworkAvailable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } else {
            @Suppress("DEPRECATION")
            connectivityManager.activeNetworkInfo?.isConnected == true
        }
        
        if (!isNetworkAvailable) {
            // 网络不可用时暂停播放
            val musicPlayer = MusicPlayer.getInstance(context)
            if (musicPlayer.isPlaying()) {
                musicPlayer.pause()
            }
        }
    }

    /**
     * 处理系统关机
     */
    private fun handleShutdown(context: Context) {
        // 保存播放状态
        val musicPlayer = MusicPlayer.getInstance(context)
        
        // 保存当前播放状态到数据库或DataStore
        // TODO: 实现保存播放状态的逻辑
        
        // 停止播放
        musicPlayer.stop()
    }

    /**
     * 处理蓝牙连接变化
     */
    private fun handleBluetoothChange(context: Context, intent: Intent) {
        // 获取蓝牙音频状态
        val state = intent.getIntExtra("android.bluetooth.device.extra.AUDIO_STATE", -1)
        
        when (state) {
            BluetoothHeadset.STATE_AUDIO_CONNECTED -> {
                // 蓝牙音频设备已连接
                // 可以恢复播放
            }
            BluetoothHeadset.STATE_AUDIO_DISCONNECTED -> {
                // 蓝牙音频设备已断开
                // 可以暂停播放
                val musicPlayer = MusicPlayer.getInstance(context)
                if (musicPlayer.isPlaying()) {
                    musicPlayer.pause()
                }
            }
        }
    }

    /**
     * 处理音频设备连接变化
     */
    private fun handleAudioDeviceChange(context: Context, intent: Intent) {
        // 获取SCO音频状态
        val state = intent.getIntExtra(AudioManager.EXTRA_SCO_AUDIO_STATE, -1)
        
        when (state) {
            AudioManager.SCO_AUDIO_STATE_CONNECTED -> {
                // SCO音频已连接
            }
            AudioManager.SCO_AUDIO_STATE_DISCONNECTED -> {
                // SCO音频已断开
                val musicPlayer = MusicPlayer.getInstance(context)
                if (musicPlayer.isPlaying()) {
                    musicPlayer.pause()
                }
            }
        }
    }
}