package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * MV模型
 */
@Parcelize
data class Mv(
    val id: Long = 0,
    val name: String = "",
    val cover: String? = null,
    val artistName: String? = null,
    val artistId: Long = 0,
    val playCount: Long = 0,
    val duration: Long = 0,
    val url: String? = null,
    val mark: Int = 0,
    val briefDesc: String? = null,
    val desc: String? = null,
    val score: Int = 0,
    val subed: Boolean = false,
    val artists: List<Artist> = emptyList(),
    val transNames: List<String> = emptyList(),
    val alias: List<String> = emptyList(),
    val lastRank: Int = 0,
    val width: Int = 0,
    val height: Int = 0,
    val size: Long = 0,
    val br: Int = 0,
    val md5: String? = null
) : Parcelable {

    /**
     * 获取格式化的时长字符串 (mm:ss)
     */
    fun getFormattedDuration(): String {
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    /**
     * 获取格式化的播放次数
     */
    fun getFormattedPlayCount(): String {
        return when {
            playCount >= 100000000 -> String.format("%.1f亿", playCount / 100000000.0)
            playCount >= 10000 -> String.format("%.1f万", playCount / 10000.0)
            else -> playCount.toString()
        }
    }
}