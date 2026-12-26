package com.alger.music.lyric

/**
 * LRC格式歌词解析器
 * 支持标准LRC格式和增强LRC格式
 *
 * 标准格式: [mm:ss.xx]歌词内容
 * 增强格式: [mm:ss.xxx]歌词内容
 * 多时间标签: [mm:ss.xx][mm:ss.xx]歌词内容
 */
object LrcParser {

    // 预编译正则表达式以提高性能
    // 标准LRC时间格式: [00:25.47] 或 [00:25.470]
    private val LRC_TIME_PATTERN = Regex("\\[(\\d{2}):(\\d{2})\\.?(\\d{2,3})?\\]")

    // 元数据标签格式: [ti:标题], [ar:歌手], [al:专辑], [by:制作], [offset:偏移]
    private val METADATA_PATTERN = Regex("\\[(\\w+):(.+?)\\]")

    // 片头制作信息行（Apple Music 风格不将其显示为歌词）
    private val CREDIT_LINE_PATTERN = Regex(
        "^(作词|作曲|编曲|填词|监制|制作人|配唱|录音|混音|母带|和声|吉他|贝斯|鼓|键盘|弦乐|提琴|管乐|发行|出品|出版|宣传|统筹|OP\\s*[:：]|SP\\s*[:：]|EO\\s*[:：]|ISRC|UPC|ISWC|MCN|SPC|词\\s*[:：]|曲\\s*[:：])",
        RegexOption.IGNORE_CASE
    )

    /**
     * 解析LRC格式歌词
     * @param lrcText LRC歌词文本
     * @return 解析结果，包含歌词行列表和元数据
     */
    fun parse(lrcText: String): LrcParseResult {
        if (lrcText.isBlank()) {
            return LrcParseResult(
                lines = emptyList(),
                metadata = emptyMap(),
                offset = 0,
                success = true
            )
        }

        val lines = mutableListOf<LyricLine>()
        val metadata = mutableMapOf<String, String>()
        var offset = 0

        // 按行分割
        val rawLines = lrcText.lines()

        for (rawLine in rawLines) {
            val trimmedLine = rawLine.trim()
            if (trimmedLine.isBlank()) continue

            // 先检查是否是元数据行
            val metadataMatch = METADATA_PATTERN.find(trimmedLine)
            if (metadataMatch != null && !trimmedLine.contains(LRC_TIME_PATTERN)) {
                val (key, value) = metadataMatch.destructured
                metadata[key] = value

                // 解析偏移量
                if (key == "offset") {
                    offset = value.toIntOrNull() ?: 0
                }
                continue
            }

            // 解析歌词时间标签
            val timeMatches = LRC_TIME_PATTERN.findAll(trimmedLine).toList()
            if (timeMatches.isEmpty()) {
                // 没有时间标签，可能是纯文本行
                if (trimmedLine.isNotBlank() && !CREDIT_LINE_PATTERN.containsMatchIn(trimmedLine)) {
                    lines.add(LyricLine.createPlainText(trimmedLine))
                }
                continue
            }

            // 提取歌词文本（去掉所有时间标签）
            val textStartIndex = timeMatches.last().range.last + 1
            val text = if (textStartIndex < trimmedLine.length) {
                trimmedLine.substring(textStartIndex).trim()
            } else {
                ""
            }

            // 跳过空文本行
            if (text.isBlank()) continue

            // 解析首个时间，用于片头制作信息过滤
            val firstTimeMatch = timeMatches.first()
            val (fMin, fSec, fMs) = firstTimeMatch.destructured
            val firstStartTime = (fMin.toIntOrNull() ?: 0) * 60 * 1000L +
                (fSec.toIntOrNull() ?: 0) * 1000L +
                (fMs?.padEnd(3, '0')?.toIntOrNull() ?: 0)

            // Apple Music 风格：跳过片头（15秒内）的制作信息行
            if (firstStartTime < 15_000L && CREDIT_LINE_PATTERN.containsMatchIn(text)) continue

            // 处理多时间标签（同一行歌词可能有多个时间点）
            for (timeMatch in timeMatches) {
                val (minutes, seconds, milliseconds) = timeMatch.destructured

                // 解析时间
                val minutesValue = minutes.toIntOrNull() ?: 0
                val secondsValue = seconds.toIntOrNull() ?: 0
                val millisecondsValue = milliseconds?.padEnd(3, '0')?.toIntOrNull() ?: 0

                // 验证时间值
                if (minutesValue < 0 || secondsValue < 0 || secondsValue >= 60 || millisecondsValue < 0) {
                    continue
                }

                // 计算总时间（毫秒）
                val startTime = minutesValue * 60 * 1000L + secondsValue * 1000L + millisecondsValue

                lines.add(LyricLine(
                    startTime = startTime,
                    duration = 0, // LRC格式没有持续时间，后续计算
                    originalText = text,
                    words = emptyList(),
                    hasWordByWord = false
                ))
            }
        }

        // 按时间排序（将没有时间信息的行放在最前面）
        lines.sortWith(compareBy { line ->
            if (line.isPlainText) -1 else line.startTime
        })

        // 计算每行的持续时间
        calculateDurations(lines)

        return LrcParseResult(
            lines = lines,
            metadata = metadata,
            offset = offset,
            success = true
        )
    }

    /**
     * 计算LRC格式歌词的持续时间
     * 使用下一行的开始时间减去当前行的开始时间
     */
    private fun calculateDurations(lines: MutableList<LyricLine>) {
        if (lines.isEmpty()) return

        for (i in lines.indices) {
            val currentLine = lines[i]

            // 跳过纯文本行
            if (currentLine.isPlainText) continue

            // 计算持续时间
            val duration = if (i < lines.size - 1) {
                val nextLine = lines[i + 1]
                if (nextLine.isPlainText) {
                    // 下一行是纯文本，使用默认持续时间
                    DEFAULT_DURATION
                } else {
                    // 使用下一行的开始时间减去当前行的开始时间
                    maxOf(0, nextLine.startTime - currentLine.startTime)
                }
            } else {
                // 最后一行，使用默认持续时间
                DEFAULT_DURATION
            }

            // 更新行的持续时间
            lines[i] = currentLine.copy(
                duration = duration,
                endTime = currentLine.startTime + duration
            )
        }
    }

    /**
     * 解析单行LRC歌词
     * @param line LRC歌词行
     * @return 解析结果，包含时间和文本
     */
    fun parseLine(line: String): LrcLineParseResult? {
        val trimmedLine = line.trim()
        if (trimmedLine.isBlank()) return null

        val timeMatch = LRC_TIME_PATTERN.find(trimmedLine)
        if (timeMatch == null) return null

        val (minutes, seconds, milliseconds) = timeMatch.destructured
        val minutesValue = minutes.toIntOrNull() ?: 0
        val secondsValue = seconds.toIntOrNull() ?: 0
        val millisecondsValue = milliseconds?.padEnd(3, '0')?.toIntOrNull() ?: 0

        if (minutesValue < 0 || secondsValue < 0 || secondsValue >= 60 || millisecondsValue < 0) {
            return null
        }

        val startTime = minutesValue * 60 * 1000L + secondsValue * 1000L + millisecondsValue
        val text = trimmedLine.substring(timeMatch.range.last + 1).trim()

        return LrcLineParseResult(
            startTime = startTime,
            text = text
        )
    }

    /**
     * 格式化时间为LRC格式
     * @param timeMs 时间（毫秒）
     * @return 格式化的时间字符串 [mm:ss.xx]
     */
    fun formatTime(timeMs: Long): String {
        val minutes = (timeMs / 60000).toInt()
        val seconds = ((timeMs % 60000) / 1000).toInt()
        val milliseconds = (timeMs % 1000).toInt()

        return "[%02d:%02d.%03d]".format(minutes, seconds, milliseconds)
    }

    /**
     * 将歌词行转换为LRC格式文本
     * @param lines 歌词行列表
     * @param metadata 元数据
     * @param offset 偏移量
     * @return LRC格式文本
     */
    fun toLrcText(lines: List<LyricLine>, metadata: Map<String, String> = emptyMap(), offset: Int = 0): String {
        val builder = StringBuilder()

        // 写入元数据
        for ((key, value) in metadata) {
            builder.append("[$key:$value]\n")
        }

        // 写入偏移量
        if (offset != 0) {
            builder.append("[offset:$offset]\n")
        }

        // 写入歌词行
        for (line in lines) {
            if (line.isPlainText) {
                builder.append(line.originalText).append("\n")
            } else {
                builder.append(formatTime(line.startTime))
                builder.append(line.originalText).append("\n")
            }
        }

        return builder.toString()
    }

    /**
     * 默认持续时间（毫秒）
     */
    const val DEFAULT_DURATION = 3000L
}

/**
 * LRC解析结果
 */
data class LrcParseResult(
    /** 歌词行列表 */
    val lines: List<LyricLine>,
    /** 元数据（标题、歌手、专辑等） */
    val metadata: Map<String, String>,
    /** 时间偏移量（毫秒） */
    val offset: Int,
    /** 是否解析成功 */
    val success: Boolean
)

/**
 * 单行LRC解析结果
 */
data class LrcLineParseResult(
    /** 开始时间（毫秒） */
    val startTime: Long,
    /** 歌词文本 */
    val text: String
)