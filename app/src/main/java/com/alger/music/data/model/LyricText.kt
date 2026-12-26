package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌词文本
 */
@Parcelize
data class LyricText(
    val text: String = "",
    val trText: String? = null,
    /** 罗马音/音译文本 */
    val romanizedText: String? = null,
    val words: List<WordData> = emptyList(),
    val startTime: Long = 0,
    val duration: Long = 0,
    val hasWordByWord: Boolean = false
) : Parcelable