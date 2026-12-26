package com.alger.music.lyric

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌词解析器
 * 支持多种歌词格式：
 * - LRC标准格式
 * - YRC逐字歌词格式（网易云逐字歌词）
 * - KRC酷狗歌词格式
 * - 纯文本格式
 *
 * 自动检测歌词格式并使用相应的解析器进行解析
 */
object LyricParser {

    // 歌词格式类型
    enum class LyricFormat {
        /** LRC标准格式 */
        LRC,
        /** YRC逐字歌词格式（网易云） */
        YRC,
        /** KRC酷狗歌词格式 */
        KRC,
        /** 纯文本格式 */
        PLAIN_TEXT,
        /** 未知格式 */
        UNKNOWN
    }

    // 预编译正则表达式用于格式检测
    private val YRC_LINE_PATTERN = Regex("^\\[\\d+,\\d+\\]")
    private val LRC_TIME_PATTERN = Regex("\\[(\\d{2}):(\\d{2})\\.?(\\d{2,3})?\\]")
    private val KRC_PATTERN = Regex("^krc\\d+")

    /**
     * 解析歌词文本
     * 自动检测歌词格式并使用相应的解析器
     *
     * @param lyricText 歌词文本
     * @param translationText 翻译歌词文本（可选）
     * @param romanizationText 罗马音歌词文本（可选）
     * @return 解析结果
     */
    fun parse(
        lyricText: String,
        translationText: String? = null,
        romanizationText: String? = null
    ): ParseResult {
        if (lyricText.isBlank()) {
            return ParseResult(
                lines = emptyList(),
                format = LyricFormat.PLAIN_TEXT,
                success = true
            )
        }

        // 检测歌词格式
        val format = detectFormat(lyricText)

        // 根据格式选择解析器
        val parseResult = when (format) {
            LyricFormat.YRC -> {
                val yrcResult = YrcParser.parse(lyricText)
                ParsedLines(
                    lines = yrcResult.lines,
                    metadata = yrcResult.metadata.map { it.content },
                    offset = 0
                )
            }
            LyricFormat.LRC -> {
                val lrcResult = LrcParser.parse(lyricText)
                ParsedLines(
                    lines = lrcResult.lines,
                    metadata = lrcResult.metadata.values.toList(),
                    offset = lrcResult.offset
                )
            }
            LyricFormat.KRC -> {
                // KRC格式需要先解密，目前不支持
                // 返回空结果，后续可以添加KRC解析器
                ParsedLines(
                    lines = emptyList(),
                    metadata = emptyList(),
                    offset = 0
                )
            }
            LyricFormat.PLAIN_TEXT -> {
                // 纯文本格式，每行作为一个歌词行
                val lines = lyricText.lines()
                    .filter { it.isNotBlank() }
                    .map { LyricLine.createPlainText(it.trim()) }
                ParsedLines(
                    lines = lines,
                    metadata = emptyList(),
                    offset = 0
                )
            }
            LyricFormat.UNKNOWN -> {
                // 尝试使用LRC解析器（最常见）
                val lrcResult = LrcParser.parse(lyricText)
                if (lrcResult.lines.isNotEmpty()) {
                    ParsedLines(
                        lines = lrcResult.lines,
                        metadata = lrcResult.metadata.values.toList(),
                        offset = lrcResult.offset
                    )
                } else {
                    // 如果LRC解析失败，尝试作为纯文本处理
                    val lines = lyricText.lines()
                        .filter { it.isNotBlank() }
                        .map { LyricLine.createPlainText(it.trim()) }
                    ParsedLines(
                        lines = lines,
                        metadata = emptyList(),
                        offset = 0
                    )
                }
            }
        }

        // 合并翻译歌词
        val mergedLines = if (translationText != null && translationText.isNotBlank()) {
            mergeTranslation(parseResult.lines, translationText)
        } else {
            parseResult.lines
        }

        // 合并罗马音歌词
        val finalLines = if (romanizationText != null && romanizationText.isNotBlank()) {
            mergeRomanization(mergedLines, romanizationText)
        } else {
            mergedLines
        }

        return ParseResult(
            lines = finalLines,
            format = format,
            metadata = parseResult.metadata,
            offset = parseResult.offset,
            success = true
        )
    }

    /**
     * 检测歌词格式
     * @param lyricText 歌词文本
     * @return 歌词格式类型
     */
    fun detectFormat(lyricText: String): LyricFormat {
        if (lyricText.isBlank()) return LyricFormat.PLAIN_TEXT

        val firstLine = lyricText.lines().firstOrNull()?.trim() ?: ""

        // 检查是否是KRC格式（酷狗加密格式）
        if (KRC_PATTERN.containsMatchIn(firstLine)) {
            return LyricFormat.KRC
        }

        // 检查是否是YRC格式（逐字歌词）
        // YRC格式特征：行时间标签为 [startTime,duration]
        if (YRC_LINE_PATTERN.containsMatchIn(firstLine)) {
            return LyricFormat.YRC
        }

        // 检查是否是LRC格式
        // LRC格式特征：时间标签为 [mm:ss.xx]
        if (LRC_TIME_PATTERN.containsMatchIn(lyricText)) {
            return LyricFormat.LRC
        }

        // 检查是否有任何时间标签特征
        val hasTimeTag = lyricText.lines().any { line ->
            YRC_LINE_PATTERN.containsMatchIn(line) || LRC_TIME_PATTERN.containsMatchIn(line)
        }

        if (hasTimeTag) {
            // 有时间标签但不确定具体格式，尝试YRC
            if (YRC_LINE_PATTERN.containsMatchIn(lyricText)) {
                return LyricFormat.YRC
            }
            return LyricFormat.LRC
        }

        // 没有时间标签，认为是纯文本
        return LyricFormat.PLAIN_TEXT
    }

    /**
     * 合并翻译歌词
     * @param originalLines 原文歌词行
     * @param translationText 翻译歌词文本
     * @return 合并后的歌词行
     */
    private fun mergeTranslation(
        originalLines: List<LyricLine>,
        translationText: String
    ): List<LyricLine> {
        if (translationText.isBlank()) return originalLines

        // 解析翻译歌词（使用LRC格式）
        val translationResult = LrcParser.parse(translationText)
        val translationLines = translationResult.lines

        if (translationLines.isEmpty()) return originalLines

        // 创建时间到翻译的映射
        val translationMap = mutableMapOf<Long, String>()
        for (line in translationLines) {
            if (!line.isPlainText && line.originalText.isNotBlank()) {
                translationMap[line.startTime] = line.originalText
            }
        }

        // 合并翻译到原文歌词行
        return originalLines.map { line ->
            if (line.isPlainText) {
                line
            } else {
                val translation = translationMap[line.startTime]
                if (translation != null && translation.isNotBlank()) {
                    line.copy(translatedText = translation)
                } else {
                    line
                }
            }
        }
    }

    /**
     * 合并罗马音歌词
     * @param originalLines 原文歌词行
     * @param romanizationText 罗马音歌词文本
     * @return 合并后的歌词行
     */
    private fun mergeRomanization(
        originalLines: List<LyricLine>,
        romanizationText: String
    ): List<LyricLine> {
        if (romanizationText.isBlank()) return originalLines

        // 解析罗马音歌词（使用LRC格式）
        val romanizationResult = LrcParser.parse(romanizationText)
        val romanizationLines = romanizationResult.lines

        if (romanizationLines.isEmpty()) return originalLines

        // 创建时间到罗马音的映射
        val romanizationMap = mutableMapOf<Long, String>()
        for (line in romanizationLines) {
            if (!line.isPlainText && line.originalText.isNotBlank()) {
                romanizationMap[line.startTime] = line.originalText
            }
        }

        // 合并罗马音到原文歌词行
        return originalLines.map { line ->
            if (line.isPlainText) {
                line
            } else {
                val romanization = romanizationMap[line.startTime]
                if (romanization != null && romanization.isNotBlank()) {
                    line.copy(romanizedText = romanization)
                } else {
                    line
                }
            }
        }
    }

    /**
     * 解析LRC格式歌词
     * @param lrcText LRC歌词文本
     * @return 解析结果
     */
    fun parseLrc(lrcText: String): ParseResult {
        val result = LrcParser.parse(lrcText)
        return ParseResult(
            lines = result.lines,
            format = LyricFormat.LRC,
            metadata = result.metadata.values.toList(),
            offset = result.offset,
            success = result.success
        )
    }

    /**
     * 解析YRC格式歌词
     * @param yrcText YRC歌词文本
     * @return 解析结果
     */
    fun parseYrc(yrcText: String): ParseResult {
        val result = YrcParser.parse(yrcText)
        return ParseResult(
            lines = result.lines,
            format = LyricFormat.YRC,
            metadata = result.metadata.map { it.content },
            offset = 0,
            success = result.success,
            errors = result.errors
        )
    }

    /**
     * 解析纯文本歌词
     * @param text 纯文本歌词
     * @return 解析结果
     */
    fun parsePlainText(text: String): ParseResult {
        val lines = text.lines()
            .filter { it.isNotBlank() }
            .map { LyricLine.createPlainText(it.trim()) }
        return ParseResult(
            lines = lines,
            format = LyricFormat.PLAIN_TEXT,
            success = true
        )
    }

    /**
     * 将歌词转换为LRC格式文本
     * @param lines 歌词行列表
     * @param metadata 元数据
     * @param offset 偏移量
     * @return LRC格式文本
     */
    fun toLrcText(
        lines: List<LyricLine>,
        metadata: Map<String, String> = emptyMap(),
        offset: Int = 0
    ): String {
        return LrcParser.toLrcText(lines, metadata, offset)
    }

    /**
     * 将歌词转换为YRC格式文本
     * @param lines 歌词行列表
     * @return YRC格式文本
     */
    fun toYrcText(lines: List<LyricLine>): String {
        return YrcParser.toYrcText(lines)
    }

    /**
     * 判断歌词是否有逐字数据
     * @param lines 歌词行列表
     * @return 是否有逐字数据
     */
    fun hasWordByWord(lines: List<LyricLine>): Boolean {
        return lines.any { it.hasWordByWord }
    }

    /**
     * 判断歌词是否有翻译
     * @param lines 歌词行列表
     * @return 是否有翻译
     */
    fun hasTranslation(lines: List<LyricLine>): Boolean {
        return lines.any { it.translatedText != null && it.translatedText.isNotBlank() }
    }

    /**
     * 判断歌词是否有罗马音
     * @param lines 歌词行列表
     * @return 是否有罗马音
     */
    fun hasRomanization(lines: List<LyricLine>): Boolean {
        return lines.any { it.romanizedText != null && it.romanizedText.isNotBlank() }
    }

    /**
     * 获取歌词总时长（最后一行的结束时间）
     * @param lines 歌词行列表
     * @return 总时长（毫秒）
     */
    fun getTotalDuration(lines: List<LyricLine>): Long {
        if (lines.isEmpty()) return 0
        val lastLine = lines.last()
        return if (lastLine.isPlainText) {
            // 纯文本没有时间信息，返回0
            0
        } else {
            lastLine.endTime
        }
    }
}

/**
 * 解析结果
 */
@Parcelize
data class ParseResult(
    /** 歌词行列表 */
    val lines: List<LyricLine>,
    /** 歌词格式 */
    val format: LyricParser.LyricFormat,
    /** 元数据列表 */
    val metadata: List<String> = emptyList(),
    /** 时间偏移量（毫秒） */
    val offset: Int = 0,
    /** 是否解析成功 */
    val success: Boolean,
    /** 错误信息列表（可选） */
    val errors: List<String>? = null
) : Parcelable

/**
 * 解析后的歌词行（内部使用）
 */
private data class ParsedLines(
    val lines: List<LyricLine>,
    val metadata: List<String>,
    val offset: Int
)