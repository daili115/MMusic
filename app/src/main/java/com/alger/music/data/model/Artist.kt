package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌手模型
 */
@Parcelize
data class Artist(
    val id: Long = 0,
    val name: String = "",
    val picUrl: String? = null,
    val albumSize: Int = 0,
    val alias: List<String> = emptyList(),
    val trans: String? = null,
    val picId: Long = 0,
    val img1v1Id: Long = 0,
    val briefDesc: String? = null,
    val img1v1Url: String? = null,
    val musicSize: Int = 0,
    val topicPerson: Int = 0,
    val mvSize: Int = 0,
    val followed: Boolean = false
) : Parcelable