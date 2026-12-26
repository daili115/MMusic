package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 专辑模型
 */
@Parcelize
data class Album(
    val id: Long = 0,
    val name: String = "",
    val picUrl: String? = null,
    val publishTime: Long = 0,
    val artist: Artist? = null,
    val songs: List<Song>? = null,
    val description: String? = null,
    val size: Int = 0,
    val type: String? = null,
    val picId: Long = 0,
    val blurPicUrl: String? = null,
    val companyId: Int = 0,
    val pic: Long = 0,
    val tags: String? = null,
    val company: String? = null,
    val briefDesc: String? = null,
    val alias: List<String> = emptyList(),
    val status: Int = 0,
    val copyrightId: Long = 0,
    val commentThreadId: String? = null,
    val artists: List<Artist> = emptyList(),
    val paid: Boolean = false,
    val onSale: Boolean = false
) : Parcelable