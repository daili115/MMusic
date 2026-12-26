package com.alger.music.lyric

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌词行数据类
 * 包含原文文本、翻译文本、开始时间、结束时间和逐字数据
 */
@Parcelize
data class LyricLine(
    /** 行开始时间（毫秒） */
    val startTime: Long,
    /** 行持续时间（毫秒） */
    val duration: Long,
    /** 行结束时间（毫秒） = startTime + duration */
    val endTime: Long = startTime + duration,
    /** 原文文本内容 */
    val originalText: String,
    /** 翻译文本内容（可选） */
    val translatedText: String? = null,
    /** 罗马音文本内容（可选） */
    val romanizedText: String? = null,
    /** 逐字单词数组（用于卡拉OK效果） */
    val words: List<WordData> = emptyList(),
    /** 是否有逐字数据 */
    val hasWordByWord: Boolean = words.isNotEmpty(),
    /** 是否为纯文本行（无时间信息） */
    val isPlainText: Boolean = startTime < 0
) : Parcelable {

    /**
     * 获取显示文本（优先翻译，其次原文）
     */
    fun getDisplayText(showTranslation: Boolean = false): String {
        return if (showTranslation && translatedText != null && translatedText.isNotBlank()) {
            translatedText
        } else {
            originalText
        }
    }

    /**
     * 获取完整显示文本（原文 + 翻译）
     */
    fun getFullDisplayText(showTranslation: Boolean = false): String {
        return if (showTranslation && translatedText != null && translatedText.isNotBlank()) {
            "$originalText\n$translatedText"
        } else {
            originalText
        }
    }

    /**
     * 计算当前播放位置的高亮进度
     * @param currentPosition 当前播放位置（毫秒）
     * @return 高亮进度（0.0 - 1.0）
     */
    fun calculateHighlightProgress(currentPosition: Long): Float {
        if (isPlainText || duration <= 0) return 0f
        
        val adjustedPosition = currentPosition - startTime
        if (adjustedPosition <= 0) return 0f
        if (adjustedPosition >= duration) return 1f
        
        return adjustedPosition.toFloat() / duration.toFloat()
    }

    /**
     * 计算当前播放位置的逐字高亮进度
     * @param currentPosition 当前播放位置（毫秒）
     * @return 逐字高亮进度数组
     */
    fun calculateWordHighlightProgress(currentPosition: Long): List<Float> {
        if (!hasWordByWord || words.isEmpty()) {
            return listOf(calculateHighlightProgress(currentPosition))
        }

        return words.map { word ->
            val wordStartInLine = word.startTime - startTime
            val wordEndInLine = wordStartInLine + word.duration
            val adjustedPosition = currentPosition - startTime

            if (adjustedPosition <= wordStartInLine) {
                0f
            } else if (adjustedPosition >= wordEndInLine) {
                1f
            } else {
                (adjustedPosition - wordStartInLine).toFloat() / word.duration.toFloat()
            }
        }
    }

    /**
     * 获取当前高亮的单词索引
     * @param currentPosition 当前播放位置（毫秒）
     * @return 当前高亮的单词索引，-1表示没有高亮
     */
    fun getCurrentWordIndex(currentPosition: Long): Int {
        if (!hasWordByWord || words.isEmpty()) return -1

        for (i in words.indices) {
            val word = words[i]
            val wordStart = word.startTime
            val wordEnd = wordStart + word.duration

            if (currentPosition >= wordStart && currentPosition < wordEnd) {
                return i
            }
        }

        // 如果已经超过最后一个单词，返回最后一个
        if (currentPosition >= words.last().startTime + words.last().duration) {
            return words.lastIndex
        }

        return -1
    }

    /**
     * 判断当前播放位置是否在此行范围内
     * @param currentPosition 当前播放位置（毫秒）
     * @return 是否在范围内
     */
    fun isInRange(currentPosition: Long): Boolean {
        if (isPlainText) return false
        return currentPosition >= startTime && currentPosition < endTime
    }

    companion object {
        /**
         * 创建纯文本歌词行
         */
        fun createPlainText(text: String): LyricLine {
            return LyricLine(
                startTime = -1,
                duration = 0,
                originalText = text,
                isPlainText = true
            )
        }

        /**
         * 创建空歌词行
         */
        fun createEmpty(startTime: Long, duration: Long = 3000): LyricLine {
            return LyricLine(
                startTime = startTime,
                duration = duration,
                originalText = ""
            )
        }
    }
}