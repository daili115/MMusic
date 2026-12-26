package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 热搜模型
 */
@Parcelize
data class HotSearch(
    val searchWord: String = "",
    val score: Int = 0,
    val content: String? = null,
    val iconType: Int = 0,
    val iconUrl: String? = null,
    val url: String? = null,
    val alg: String? = null,
    val source: Int = 0
) : Parcelable