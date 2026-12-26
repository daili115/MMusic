package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌单分类
 */
@Parcelize
data class PlaylistCategory(
    val name: String = "",
    val category: Int = 0,
    val hot: Boolean = false,
    val resourceCount: Int = 0,
    val imgId: Long = 0,
    val imgUrl: String? = null,
    val type: Int = 0,
    val resourceType: Int = 0,
    val activity: Boolean = false
) : Parcelable