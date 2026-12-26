package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌单模型
 */
@Parcelize
data class Playlist(
    val id: Long = 0,
    val name: String = "",
    val coverImgUrl: String? = null,
    val description: String? = null,
    val playCount: Long = 0,
    val trackCount: Int = 0,
    val creator: Profile? = null,
    val tracks: List<Song> = emptyList(),
    val createTime: Long = 0,
    val updateTime: Long = 0,
    val subscribedCount: Long = 0,
    val cloudTrackCount: Int = 0,
    val coverImgId: Long = 0,
    val tags: List<String> = emptyList(),
    val trackUpdateTime: Long = 0,
    val specialType: Int = 0,
    val totalDuration: Long = 0,
    val subscribers: List<Profile> = emptyList(),
    val subscribed: Boolean = false,
    val commentThreadId: String? = null,
    val newImported: Boolean = false,
    val adType: Int = 0,
    val highQuality: Boolean = false,
    val privacy: Int = 0,
    val ordered: Boolean = false,
    val anonimous: Boolean = false,
    val coverStatus: Int = 0,
    val shareCount: Int = 0,
    val commentCount: Int = 0,
    val copywriter: String? = null,
    val tag: String? = null,
    val userId: Long = 0,
    val status: Int = 0,
    val trackNumberUpdateTime: Long = 0
) : Parcelable