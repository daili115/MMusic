package com.alger.music.lyric

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * YRC逐字歌词解析器
 * 支持网易云音乐逐字歌词格式（YRC格式）
 *
 * YRC格式示例:
 * [92260,4740]我(92260,400,0)是(92660,400,0)一(93060,400,0)个(93460,400,0)...
 *
 * 格式说明:
 * - 行时间标签: [startTime,duration]
 * - 单词标签: (startTime,duration,flag)wordText
 * - startTime: 单词开始时间（相对于歌曲开始）
 * - duration: 单词持续时间（毫秒）
 * - flag: 标志位（通常为0）
 * - wordText: 单词文本
 */
object YrcParser {

    // 预编译正则表达式以提高性能
    // 行时间格式: [92260,4740]
    private val LINE_TIME_PATTERN = Regex("^\\[(\\d+),(\\d+)\\]")

    // 单词格式: (92260,400,0)wordText
    private val WORD_PATTERN = Regex("\\((\\d+),(\\d+),\\d+\\)([^\\(]*?)(?=\\(|$)")

    // 元数据格式: {"t":123,"c":[{"tx":"内容"}]}
    private val METADATA_PATTERN = Regex("^\\{\"t\":|\"c\":")

    /**
     * 解析YRC格式歌词
     * @param yrcText YRC歌词文本
     * @return 解析结果，包含歌词行列表和元数据
     */
    fun parse(yrcText: String): YrcParseResult {
        if (yrcText.isBlank()) {
            return YrcParseResult(
                lines = emptyList(),
                metadata = emptyList(),
                success = true
            )
        }

        val lines = mutableListOf<LyricLine>()
        val metadata = mutableListOf<MetaData>()
        val errors = mutableListOf<String>()

        // 按行分割
        val rawLines = yrcText.lines()

        for (rawLine in rawLines) {
            val trimmedLine = rawLine.trim()
            if (trimmedLine.isBlank()) continue

            // 检查是否是元数据行
            if (METADATA_PATTERN.containsMatchIn(trimmedLine)) {
                val metaDataResult = parseMetadata(trimmedLine)
                if (metaDataResult != null) {
                    metadata.add(metaDataResult)
                }
                continue
            }

            // 检查是否是YRC格式行
            val lineTimeMatch = LINE_TIME_PATTERN.find(trimmedLine)
            if (lineTimeMatch != null) {
                val lineParseResult = parseYrcLine(trimmedLine)
                if (lineParseResult != null) {
                    lines.add(lineParseResult)
                } else {
                    errors.add("解析行失败: $trimmedLine")
                }
                continue
            }

            // 尝试解析为纯文本行
            if (trimmedLine.isNotBlank()) {
                lines.add(LyricLine.createPlainText(trimmedLine))
            }
        }

        // 按时间排序（将没有时间信息的行放在最前面）
        lines.sortWith(compareBy { line ->
            if (line.isPlainText) -1 else line.startTime
        })

        // 如果错误太多，可能整个文件格式有问题
        val success = errors.size <= rawLines.size * 0.5

        return YrcParseResult(
            lines = lines,
            metadata = metadata,
            success = success,
            errors = if (errors.isNotEmpty()) errors else null
        )
    }

    /**
     * 解析单行YRC歌词
     * @param line YRC歌词行
     * @return 解析后的歌词行，null表示解析失败
     */
    private fun parseYrcLine(line: String): LyricLine? {
        // 匹配行时间标签
        val lineTimeMatch = LINE_TIME_PATTERN.find(line)
        if (lineTimeMatch == null) return null

        val startTime = lineTimeMatch.groupValues[1].toLongOrNull() ?: return null
        val duration = lineTimeMatch.groupValues[2].toLongOrNull() ?: return null

        // 验证时间值
        if (startTime < 0 || duration < 0) return null

        // 提取内容部分（去掉行时间标签）
        val contentStartIndex = lineTimeMatch.range.last + 1
        val content = if (contentStartIndex < line.length) {
            line.substring(contentStartIndex)
        } else {
            ""
        }

        // 解析单词
        val words = mutableListOf<WordData>()
        val rawTextParts = mutableListOf<String>()
        val tempWords = mutableListOf<TempWord>()

        // 查找所有单词匹配
        WORD_PATTERN.findAll(content).forEach { match ->
            val wordStartTime = match.groupValues[1].toLongOrNull()
            val wordDuration = match.groupValues[2].toLongOrNull()
            val rawWordText = match.groupValues[3] // 保留原始文本（可能包含空格）
            val wordText = rawWordText.trim() // 去除首尾空格的文本

            // 验证单词数据
            if (wordStartTime == null || wordDuration == null || wordText.isBlank()) {
                return@forEach // 跳过无效的单词数据
            }

            tempWords.add(TempWord(
                text = wordText,
                startTime = wordStartTime,
                duration = wordDuration
            ))
            rawTextParts.add(rawWordText) // 保留原始格式用于分析空格
        }

        // 构建完整的文本（保留原始空格）
        val fullText = rawTextParts.joinToString("").trim()

        // 第二遍：检查每个单词在完整文本中是否后面有空格
        var currentPos = 0
        for (tempWord in tempWords) {
            // 在完整文本中查找当前单词的位置
            val wordIndex = fullText.indexOf(tempWord.text, currentPos)
            if (wordIndex == -1) {
                // 如果找不到，直接添加不带空格标记的单词
                words.add(WordData(
                    text = tempWord.text,
                    startTime = tempWord.startTime,
                    duration = tempWord.duration,
                    space = false
                ))
                continue
            }

            // 计算单词结束位置
            val wordEndPos = wordIndex + tempWord.text.length
            // 检查单词后面是否有空格
            val hasSpace = wordEndPos < fullText.length && fullText[wordEndPos] == ' '

            words.add(WordData(
                text = tempWord.text,
                startTime = tempWord.startTime,
                duration = tempWord.duration,
                space = hasSpace
            ))

            // 更新搜索位置
            currentPos = wordEndPos
        }

        return LyricLine(
            startTime = startTime,
            duration = duration,
            endTime = startTime + duration,
            originalText = fullText,
            words = words,
            hasWordByWord = words.isNotEmpty()
        )
    }

    /**
     * 解析元数据行
     * @param line 元数据行（JSON格式）
     * @return 解析后的元数据，null表示解析失败
     */
    private fun parseMetadata(line: String): MetaData? {
        try {
            // 简单的JSON解析
            // 格式: {"t":123,"c":[{"tx":"内容"}]}
            val json = line.trim()

            // 提取时间（可选）
            val timeMatch = Regex("\"t\":(\\d+)").find(json)
            val time = timeMatch?.groupValues[1]?.toLongOrNull()

            // 提取内容
            val contentMatch = Regex("\"c\":\\[.*?\\]").find(json)
            if (contentMatch == null) return null

            // 提取所有tx字段
            val txPattern = Regex("\"tx\":\"([^\"]*?)\"")
            val content = txPattern.findAll(contentMatch.value)
                .map { it.groupValues[1] }
                .joinToString("")

            return MetaData(
                time = time,
                content = content
            )
        } catch (e: Exception) {
            return null
        }
    }

    /**
     * 格式化时间为YRC格式
     * @param timeMs 时间（毫秒）
     * @return 格式化的时间字符串 [startTime,duration]
     */
    fun formatLineTime(startTime: Long, duration: Long): String {
        return "[$startTime,$duration]"
    }

    /**
     * 格式化单词时间为YRC格式
     * @param startTime 开始时间（毫秒）
     * @param duration 持续时间（毫秒）
     * @param flag 标志位
     * @return 格式化的单词时间字符串 (startTime,duration,flag)
     */
    fun formatWordTime(startTime: Long, duration: Long, flag: Int = 0): String {
        return "($startTime,$duration,$flag)"
    }

    /**
     * 将歌词行转换为YRC格式文本
     * @param lines 歌词行列表
     * @return YRC格式文本
     */
    fun toYrcText(lines: List<LyricLine>): String {
        val builder = StringBuilder()

        for (line in lines) {
            if (line.isPlainText) {
                builder.append(line.originalText).append("\n")
                continue
            }

            // 写入行时间标签
            builder.append(formatLineTime(line.startTime, line.duration))

            // 写入单词
            for (word in line.words) {
                builder.append(formatWordTime(word.startTime, word.duration))
                builder.append(word.text)
                if (word.space) {
                    builder.append(" ")
                }
            }

            builder.append("\n")
        }

        return builder.toString()
    }

    /**
     * 临时单词数据（用于解析过程中的中间处理）
     */
    private data class TempWord(
        val text: String,
        val startTime: Long,
        val duration: Long
    )
}

/**
 * YRC解析结果
 */
data class YrcParseResult(
    /** 歌词行列表 */
    val lines: List<LyricLine>,
    /** 元数据列表 */
    val metadata: List<MetaData>,
    /** 是否解析成功 */
    val success: Boolean,
    /** 错误信息列表（可选） */
    val errors: List<String>? = null
)

/**
 * 元数据
 */
@Parcelize
data class MetaData(
    /** 时间戳（可选，不带时间的元数据为 null） */
    val time: Long? = null,
    /** 内容 */
    val content: String
) : Parcelable