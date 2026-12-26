package com.alger.music.lyric

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 逐字歌词单词数据
 * 用于卡拉OK效果的逐字显示
 */
@Parcelize
data class WordData(
    /** 单词文本内容 */
    val text: String = "",
    /** 开始时间（毫秒） */
    val startTime: Long = 0,
    /** 持续时间（毫秒） */
    val duration: Long = 0,
    /** 该单词后是否有空格 */
    val space: Boolean = false
) : Parcelable {

    /**
     * 获取结束时间
     * @return 结束时间（毫秒） = startTime + duration
     */
    val endTime: Long = startTime + duration

    /**
     * 计算当前播放位置的高亮进度
     * @param currentPosition 当前播放位置（毫秒）
     * @return 高亮进度（0.0 - 1.0）
     */
    fun calculateHighlightProgress(currentPosition: Long): Float {
        if (duration <= 0) return 0f
        
        val adjustedPosition = currentPosition - startTime
        if (adjustedPosition <= 0) return 0f
        if (adjustedPosition >= duration) return 1f
        
        return adjustedPosition.toFloat() / duration.toFloat()
    }

    /**
     * 判断当前播放位置是否在此单词范围内
     * @param currentPosition 当前播放位置（毫秒）
     * @return 是否在范围内
     */
    fun isInRange(currentPosition: Long): Boolean {
        return currentPosition >= startTime && currentPosition < endTime
    }

    /**
     * 获取显示文本（包含空格）
     * @return 显示文本
     */
    fun getDisplayText(): String {
        return if (space) "$text " else text
    }

    companion object {
        /**
         * 创建空单词数据
         */
        fun empty(): WordData {
            return WordData()
        }

        /**
         * 创建单词数据
         * @param text 文本
         * @param startTime 开始时间
         * @param duration 持续时间
         * @param space 是否有空格
         */
        fun create(
            text: String,
            startTime: Long,
            duration: Long,
            space: Boolean = false
        ): WordData {
            return WordData(
                text = text,
                startTime = startTime,
                duration = duration,
                space = space
            )
        }
    }
}