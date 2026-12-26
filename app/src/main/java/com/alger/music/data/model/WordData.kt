package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 逐字歌词单词数据
 */
@Parcelize
data class WordData(
    val text: String = "",
    val startTime: Long = 0,
    val duration: Long = 0,
    val space: Boolean = false
) : Parcelable