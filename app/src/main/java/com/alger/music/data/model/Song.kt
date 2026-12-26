package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌曲模型
 */
@Parcelize
data class Song(
    val id: Long = 0,
    val name: String = "",
    val picUrl: String? = null,
    val ar: List<Artist> = emptyList(),
    val al: Album? = null,
    val lyric: Lyric? = null,
    val playMusicUrl: String? = null,
    val source: Platform? = null,
    val duration: Long = 0,
    val backgroundColor: String? = null,
    val primaryColor: String? = null,
    val expiredAt: Long = 0,
    val createdAt: Long = 0,
    val isFirstPlay: Boolean = false,
    val isPodcast: Boolean = false,
    val playCount: Long = 0,
    val alias: List<String> = emptyList(),
    val status: Int = 0,
    val fee: Int = 0,
    val copyrightId: Long = 0,
    val disc: String? = null,
    val no: Int = 0,
    val starred: Boolean = false,
    val popularity: Int = 0,
    val score: Int = 0,
    val starredNum: Int = 0,
    val playedNum: Int = 0,
    val dayPlays: Int = 0,
    val hearTime: Long = 0,
    val ringtone: String? = null,
    val copyFrom: String? = null,
    val commentThreadId: String? = null,
    val copyright: Int = 0,
    val mvid: Long = 0,
    val exclusive: Boolean = false,
    val position: Int = 0
) : Parcelable {

    /**
     * 获取歌手名称字符串
     */
    fun getArtistName(): String {
        return when (ar.size) {
            0 -> ""
            1 -> ar[0].name
            else -> buildString {
                ar.forEachIndexed { index, artist ->
                    if (index > 0) append(", ")
                    append(artist.name)
                }
            }
        }
    }

    /**
     * 获取专辑名称
     */
    fun getAlbumName(): String {
        return al?.name ?: ""
    }

    /**
     * 获取格式化的时长字符串 (mm:ss)
     *
     * 列表项会频繁调用，使用字符串拼接代替 String.format，避免滚动时的格式化开销。
     */
    fun getFormattedDuration(): String {
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return buildString {
            if (minutes < 10) append('0')
            append(minutes)
            append(':')
            if (seconds < 10) append('0')
            append(seconds)
        }
    }
}