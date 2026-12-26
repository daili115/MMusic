package com.alger.music.lyric

/**
 * 歌词同步辅助类
 * 提供歌词同步相关的计算功能
 *
 * 功能：
 * - 根据播放位置计算当前行索引
 * - 计算行内高亮进度
 * - 预计算下一行
 * - 支持歌词偏移调整
 */
object LyricSyncHelper {

    /**
     * 根据播放位置计算当前歌词行索引
     *
     * @param lines 歌词行列表
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒，正数表示歌词提前显示）
     * @return 当前歌词行索引，-1表示没有找到
     */
    fun getCurrentLineIndex(
        lines: List<LyricLine>,
        position: Long,
        offset: Int = 0
    ): Int {
        if (lines.isEmpty()) return -1

        // 应用偏移量
        val adjustedPosition = position + offset

        // 过滤掉纯文本行
        val timedLines = lines.filter { !it.isPlainText }
        if (timedLines.isEmpty()) return -1

        // 使用二分查找快速定位
        var left = 0
        var right = timedLines.size - 1
        var result = -1

        while (left <= right) {
            val mid = (left + right) / 2
            val line = timedLines[mid]

            if (adjustedPosition >= line.startTime) {
                result = mid
                left = mid + 1
            } else {
                right = mid - 1
            }
        }

        // 将过滤后的索引转换回原始索引
        if (result >= 0 && result < timedLines.size) {
            val targetLine = timedLines[result]
            return lines.indexOf(targetLine)
        }

        return -1
    }

    /**
     * 根据播放位置精确计算当前歌词行索引
     * 考虑行的结束时间，确保在行范围内
     *
     * @param lines 歌词行列表
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒）
     * @return 当前歌词行索引，-1表示没有找到
     */
    fun getCurrentLineIndexExact(
        lines: List<LyricLine>,
        position: Long,
        offset: Int = 0
    ): Int {
        if (lines.isEmpty()) return -1

        // 应用偏移量
        val adjustedPosition = position + offset

        // 查找当前时间对应的歌词行
        for (i in lines.indices) {
            val line = lines[i]
            if (line.isPlainText) continue

            if (adjustedPosition >= line.startTime && adjustedPosition < line.endTime) {
                return i
            }
        }

        // 如果没有找到精确匹配，使用普通方法
        return getCurrentLineIndex(lines, position, offset)
    }

    /**
     * 计算当前行的高亮进度
     *
     * @param line 当前歌词行
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒）
     * @return 高亮进度（0.0 - 1.0）
     */
    fun calculateLineProgress(
        line: LyricLine,
        position: Long,
        offset: Int = 0
    ): Float {
        if (line.isPlainText || line.duration <= 0) return 0f

        val adjustedPosition = position + offset
        return line.calculateHighlightProgress(adjustedPosition)
    }

    /**
     * 计算当前行的逐字高亮进度
     *
     * @param line 当前歌词行
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒）
     * @return 逐字高亮进度数组
     */
    fun calculateWordProgress(
        line: LyricLine,
        position: Long,
        offset: Int = 0
    ): List<Float> {
        if (!line.hasWordByWord || line.words.isEmpty()) {
            return listOf(calculateLineProgress(line, position, offset))
        }

        val adjustedPosition = position + offset
        return line.calculateWordHighlightProgress(adjustedPosition)
    }

    /**
     * 获取当前高亮的单词索引
     *
     * @param line 当前歌词行
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒）
     * @return 当前高亮的单词索引，-1表示没有高亮
     */
    fun getCurrentWordIndex(
        line: LyricLine,
        position: Long,
        offset: Int = 0
    ): Int {
        if (!line.hasWordByWord || line.words.isEmpty()) return -1

        val adjustedPosition = position + offset
        return line.getCurrentWordIndex(adjustedPosition)
    }

    /**
     * 获取下一行歌词索引
     *
     * @param lines 歌词行列表
     * @param currentIndex 当前行索引
     * @return 下一行索引，-1表示没有下一行
     */
    fun getNextLineIndex(
        lines: List<LyricLine>,
        currentIndex: Int
    ): Int {
        if (lines.isEmpty() || currentIndex < 0) return -1

        // 从当前行的下一行开始查找
        for (i in (currentIndex + 1) until lines.size) {
            if (!lines[i].isPlainText) {
                return i
            }
        }

        return -1
    }

    /**
     * 获取上一行歌词索引
     *
     * @param lines 歌词行列表
     * @param currentIndex 当前行索引
     * @return 上一行索引，-1表示没有上一行
     */
    fun getPreviousLineIndex(
        lines: List<LyricLine>,
        currentIndex: Int
    ): Int {
        if (lines.isEmpty() || currentIndex <= 0) return -1

        // 从当前行的上一行开始查找
        for (i in (currentIndex - 1) downTo 0) {
            if (!lines[i].isPlainText) {
                return i
            }
        }

        return -1
    }

    /**
     * 预计算接下来几行歌词
     *
     * @param lines 歌词行列表
     * @param currentIndex 当前行索引
     * @param count 需要预计算的行数
     * @return 预计算的歌词行列表
     */
    fun getNextLines(
        lines: List<LyricLine>,
        currentIndex: Int,
        count: Int
    ): List<LyricLine> {
        if (lines.isEmpty() || currentIndex < 0 || count <= 0) {
            return emptyList()
        }

        val result = mutableListOf<LyricLine>()
        var foundCount = 0

        for (i in (currentIndex + 1) until lines.size) {
            if (!lines[i].isPlainText) {
                result.add(lines[i])
                foundCount++
                if (foundCount >= count) break
            }
        }

        return result
    }

    /**
     * 预计算之前几行歌词
     *
     * @param lines 歌词行列表
     * @param currentIndex 当前行索引
     * @param count 需要预计算的行数
     * @return 预计算的歌词行列表（按时间顺序）
     */
    fun getPreviousLines(
        lines: List<LyricLine>,
        currentIndex: Int,
        count: Int
    ): List<LyricLine> {
        if (lines.isEmpty() || currentIndex <= 0 || count <= 0) {
            return emptyList()
        }

        val result = mutableListOf<LyricLine>()
        var foundCount = 0

        for (i in (currentIndex - 1) downTo 0) {
            if (!lines[i].isPlainText) {
                result.add(0, lines[i]) // 添加到开头以保持时间顺序
                foundCount++
                if (foundCount >= count) break
            }
        }

        return result
    }

    /**
     * 获取指定时间范围内的歌词行
     *
     * @param lines 歌词行列表
     * @param startTime 开始时间（毫秒）
     * @param endTime 结束时间（毫秒）
     * @return 时间范围内的歌词行列表
     */
    fun getLinesInRange(
        lines: List<LyricLine>,
        startTime: Long,
        endTime: Long
    ): List<LyricLine> {
        if (lines.isEmpty() || startTime >= endTime) {
            return emptyList()
        }

        return lines.filter { line ->
            !line.isPlainText &&
            line.startTime >= startTime &&
            line.endTime <= endTime
        }
    }

    /**
     * 计算歌词行的剩余时间
     *
     * @param line 当前歌词行
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒）
     * @return 剩余时间（毫秒），负数表示已经结束
     */
    fun getRemainingTime(
        line: LyricLine,
        position: Long,
        offset: Int = 0
    ): Long {
        if (line.isPlainText) return 0

        val adjustedPosition = position + offset
        return line.endTime - adjustedPosition
    }

    /**
     * 计算到下一行的时间
     *
     * @param lines 歌词行列表
     * @param currentIndex 当前行索引
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒）
     * @return 到下一行的时间（毫秒），-1表示没有下一行
     */
    fun getTimeToNextLine(
        lines: List<LyricLine>,
        currentIndex: Int,
        position: Long,
        offset: Int = 0
    ): Long {
        val nextIndex = getNextLineIndex(lines, currentIndex)
        if (nextIndex < 0) return -1

        val nextLine = lines[nextIndex]
        val adjustedPosition = position + offset
        return nextLine.startTime - adjustedPosition
    }

    /**
     * 判断是否需要切换到下一行
     *
     * @param lines 歌词行列表
     * @param currentIndex 当前行索引
     * @param position 当前播放位置（毫秒）
     * @param offset 歌词偏移量（毫秒）
     * @return 是否需要切换
     */
    fun shouldSwitchToNextLine(
        lines: List<LyricLine>,
        currentIndex: Int,
        position: Long,
        offset: Int = 0
    ): Boolean {
        if (currentIndex < 0 || currentIndex >= lines.size) return false

        val currentLine = lines[currentIndex]
        if (currentLine.isPlainText) return false

        val adjustedPosition = position + offset
        val nextIndex = getNextLineIndex(lines, currentIndex)

        // 如果已经超过当前行的结束时间，或者到达下一行的开始时间
        return adjustedPosition >= currentLine.endTime ||
               (nextIndex >= 0 && adjustedPosition >= lines[nextIndex].startTime)
    }

    /**
     * 获取当前显示窗口内的歌词行
     * 用于歌词滚动显示
     *
     * @param lines 歌词行列表
     * @param currentIndex 当前行索引
     * @param windowSize 显示窗口大小（行数）
     * @return 显示窗口内的歌词行列表（包含索引信息）
     */
    fun getDisplayWindow(
        lines: List<LyricLine>,
        currentIndex: Int,
        windowSize: Int
    ): List<DisplayLine> {
        if (lines.isEmpty() || currentIndex < 0 || windowSize <= 0) {
            return emptyList()
        }

        val result = mutableListOf<DisplayLine>()

        // 计算窗口的上下边界
        val halfWindow = windowSize / 2
        val startIndex = maxOf(0, currentIndex - halfWindow)
        val endIndex = minOf(lines.size - 1, startIndex + windowSize - 1)

        for (i in startIndex..endIndex) {
            result.add(DisplayLine(
                index = i,
                line = lines[i],
                isCurrent = i == currentIndex,
                isPrevious = i < currentIndex,
                isNext = i > currentIndex
            ))
        }

        return result
    }

    /**
     * 计算歌词滚动位置
     * 用于歌词列表的滚动定位
     *
     * @param currentIndex 当前行索引
     * @param totalLines 总行数
     * @param visibleLines 可见行数
     * @return 滚动位置（0.0 - 1.0）
     */
    fun calculateScrollPosition(
        currentIndex: Int,
        totalLines: Int,
        visibleLines: Int
    ): Float {
        if (totalLines <= 0 || currentIndex < 0) return 0f

        if (totalLines <= visibleLines) {
            // 如果总行数小于可见行数，不需要滚动
            return 0f
        }

        // 计算目标滚动位置，使当前行居中
        val targetPosition = currentIndex - visibleLines / 2
        val maxScroll = totalLines - visibleLines

        return when {
            targetPosition <= 0 -> 0f
            targetPosition >= maxScroll -> 1f
            else -> targetPosition.toFloat() / maxScroll.toFloat()
        }
    }
}

/**
 * 显示行信息
 */
data class DisplayLine(
    /** 行索引 */
    val index: Int,
    /** 歌词行 */
    val line: LyricLine,
    /** 是否是当前行 */
    val isCurrent: Boolean,
    /** 是否是之前的行 */
    val isPrevious: Boolean,
    /** 是否是之后的行 */
    val isNext: Boolean
)