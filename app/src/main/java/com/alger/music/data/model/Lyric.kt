package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌词模型
 */
@Parcelize
data class Lyric(
    val lrcTimeArray: List<Long> = emptyList(),
    val lrcArray: List<LyricText> = emptyList(),
    val hasWordByWord: Boolean = false
) : Parcelable