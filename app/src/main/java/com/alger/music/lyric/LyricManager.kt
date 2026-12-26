package com.alger.music.lyric

import com.alger.music.data.database.daos.LyricCacheDao
import com.alger.music.data.database.entities.LyricCacheEntity
import com.alger.music.data.network.ApiService
import com.alger.music.data.network.LyricData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 歌词管理器
 * 负责管理歌词的加载、缓存、同步等功能
 *
 * 功能：
 * - 加载歌词（从网络或缓存）
 * - 缓存歌词到数据库
 * - 获取当前播放位置的歌词行
 * - 计算当前行的高亮进度
 * - 支持歌词偏移调整
 */
@Singleton
class LyricManager @Inject constructor(
    private val apiService: ApiService,
    private val lyricCacheDao: LyricCacheDao
) {

    // ==================== 歌词状态 ====================

    /** 当前歌词数据 */
    private var currentLyric: LyricData? = null

    /** 当前解析后的歌词行列表 */
    private var currentLines: List<LyricLine> = emptyList()

    /** 当前歌曲ID */
    private var currentSongId: Long = 0

    /** 歌词偏移量（毫秒） */
    private var offset: Int = 0

    /** 是否正在加载 */
    private var isLoading: Boolean = false

    /** 加载错误信息 */
    private var error: String? = null

    // ==================== 歌词加载 ====================

    /**
     * 加载歌词
     *
     * @param songId 歌曲ID
     * @return 加载结果
     */
    suspend fun loadLyric(songId: Long): LoadResult = withContext(Dispatchers.IO) {
        if (isLoading) {
            return@withContext LoadResult(
                success = false,
                error = "正在加载中",
                lines = emptyList()
            )
        }

        isLoading = true
        error = null
        currentSongId = songId

        try {
            // 先尝试从缓存加载
            val cachedResult = loadFromCache(songId)
            if (cachedResult != null) {
                currentLines = cachedResult.lines
                currentLyric = cachedResult.lyricData
                isLoading = false
                return@withContext LoadResult(
                    success = true,
                    lines = cachedResult.lines,
                    fromCache = true
                )
            }

            // 从网络加载
            val response = apiService.getMusicLrc(songId)
            if (response.isSuccess && response.data != null) {
                val lyricData = response.data
                currentLyric = lyricData

                // 解析歌词
                val parseResult = parseLyricData(lyricData)
                if (parseResult.success) {
                    currentLines = parseResult.lines

                    // 保存到缓存
                    saveToCache(songId, lyricData)

                    isLoading = false
                    return@withContext LoadResult(
                        success = true,
                        lines = parseResult.lines,
                        fromCache = false,
                        hasWordByWord = LyricParser.hasWordByWord(parseResult.lines),
                        hasTranslation = LyricParser.hasTranslation(parseResult.lines),
                        hasRomanization = LyricParser.hasRomanization(parseResult.lines)
                    )
                } else {
                    error = "歌词解析失败"
                    isLoading = false
                    return@withContext LoadResult(
                        success = false,
                        error = error,
                        lines = emptyList()
                    )
                }
            } else {
                error = response.message ?: "加载歌词失败"
                isLoading = false
                return@withContext LoadResult(
                    success = false,
                    error = error,
                    lines = emptyList()
                )
            }
        } catch (e: Exception) {
            error = e.message ?: "加载歌词失败"
            isLoading = false
            return@withContext LoadResult(
                success = false,
                error = error,
                lines = emptyList()
            )
        }
    }

    /**
     * 从缓存加载歌词
     *
     * @param songId 歌曲ID
     * @return 缓存的歌词数据，null表示没有缓存
     */
    private suspend fun loadFromCache(songId: Long): CachedLyricResult? {
        try {
            val entity = lyricCacheDao.getBySongId(songId.toString())
            if (entity != null) {
                // 解析缓存的歌词
                val parseResult = LyricParser.parse(
                    lyricText = entity.lyricData,
                    translationText = null,
                    romanizationText = null
                )

                if (parseResult.success && parseResult.lines.isNotEmpty()) {
                    // 创建模拟的LyricData对象
                    val lyricData = LyricData(
                        lrc = null,
                        klyric = null,
                        tlyric = null,
                        romalrc = null
                    )

                    return CachedLyricResult(
                        lines = parseResult.lines,
                        lyricData = lyricData
                    )
                }
            }
        } catch (e: Exception) {
            // 缓存加载失败，忽略
        }
        return null
    }

    /**
     * 保存歌词到缓存
     *
     * @param songId 歌曲ID
     * @param lyricData 歌词数据
     */
    private suspend fun saveToCache(songId: Long, lyricData: LyricData?) {
        if (lyricData == null) return

        try {
            val lrcText = lyricData.lrc?.lyric ?: ""
            val tlyricText = lyricData.tlyric?.lyric ?: ""
            val romalrcText = lyricData.romalrc?.lyric ?: ""

            // 将所有歌词数据合并存储
            val combinedData = buildString {
                append("LRC:\n")
                append(lrcText)
                append("\n\nTRANSLATION:\n")
                append(tlyricText)
                append("\n\nROMANIZATION:\n")
                append(romalrcText)
            }

            val entity = LyricCacheEntity(
                songId = songId.toString(),
                lyricData = combinedData,
                createTime = System.currentTimeMillis()
            )

            lyricCacheDao.insert(entity)
        } catch (e: Exception) {
            // 缓存保存失败，忽略
        }
    }

    /**
     * 解析歌词数据
     *
     * @param lyricData 歌词数据
     * @return 解析结果
     */
    private fun parseLyricData(lyricData: LyricData?): ParseResult {
        if (lyricData == null) {
            return ParseResult(
                lines = emptyList(),
                format = LyricParser.LyricFormat.UNKNOWN,
                success = false
            )
        }

        val lrcText = lyricData.lrc?.lyric ?: ""
        val tlyricText = lyricData.tlyric?.lyric
        val romalrcText = lyricData.romalrc?.lyric
        val klyricText = lyricData.klyric?.lyric

        // 如果有逐字歌词（klyric），优先使用
        if (klyricText != null && klyricText.isNotBlank()) {
            val yrcResult = YrcParser.parse(klyricText)
            if (yrcResult.success && yrcResult.lines.isNotEmpty()) {
                // 合并翻译和罗马音
                val mergedLines = mergeTranslationAndRomanization(
                    yrcResult.lines,
                    tlyricText,
                    romalrcText
                )
                return ParseResult(
                    lines = mergedLines,
                    format = LyricParser.LyricFormat.YRC,
                    success = true
                )
            }
        }

        // 使用普通歌词
        if (lrcText.isNotBlank()) {
            return LyricParser.parse(
                lyricText = lrcText,
                translationText = tlyricText,
                romanizationText = romalrcText
            )
        }

        return ParseResult(
            lines = emptyList(),
            format = LyricParser.LyricFormat.UNKNOWN,
            success = false
        )
    }

    /**
     * 合并翻译和罗马音
     *
     * @param lines 歌词行列表
     * @param translationText 翻译文本
     * @param romanizationText 马音文本
     * @return 合并后的歌词行列表
     */
    private fun mergeTranslationAndRomanization(
        lines: List<LyricLine>,
        translationText: String?,
        romanizationText: String?
    ): List<LyricLine> {
        var mergedLines = lines

        // 合并翻译
        if (translationText != null && translationText.isNotBlank()) {
            val translationResult = LrcParser.parse(translationText)
            val translationMap = translationResult.lines
                .filter { !it.isPlainText && it.originalText.isNotBlank() }
                .associate { it.startTime to it.originalText }

            mergedLines = mergedLines.map { line ->
                if (!line.isPlainText) {
                    val translation = translationMap[line.startTime]
                    if (translation != null && translation.isNotBlank()) {
                        line.copy(translatedText = translation)
                    } else {
                        line
                    }
                } else {
                    line
                }
            }
        }

        // 合并罗马音
        if (romanizationText != null && romanizationText.isNotBlank()) {
            val romanizationResult = LrcParser.parse(romanizationText)
            val romanizationMap = romanizationResult.lines
                .filter { !it.isPlainText && it.originalText.isNotBlank() }
                .associate { it.startTime to it.originalText }

            mergedLines = mergedLines.map { line ->
                if (!line.isPlainText) {
                    val romanization = romanizationMap[line.startTime]
                    if (romanization != null && romanization.isNotBlank()) {
                        line.copy(romanizedText = romanization)
                    } else {
                        line
                    }
                } else {
                    line
                }
            }
        }

        return mergedLines
    }

    // ==================== 歌词同步 ====================

    /**
     * 获取当前播放位置的歌词行
     *
     * @param position 当前播放位置（毫秒）
     * @return 当前歌词行，null表示没有歌词
     */
    fun getCurrentLine(position: Long): LyricLine? {
        if (currentLines.isEmpty()) return null

        val index = LyricSyncHelper.getCurrentLineIndex(currentLines, position, offset)
        if (index >= 0 && index < currentLines.size) {
            return currentLines[index]
        }
        return null
    }

    /**
     * 获取当前播放位置的歌词行索引
     *
     * @param position 当前播放位置（毫秒）
     * @return 当前歌词行索引，-1表示没有找到
     */
    fun getCurrentLineIndex(position: Long): Int {
        if (currentLines.isEmpty()) return -1
        return LyricSyncHelper.getCurrentLineIndex(currentLines, position, offset)
    }

    /**
     * 获取当前行的高亮进度
     *
     * @param position 当前播放位置（毫秒）
     * @return 高亮进度（0.0 - 1.0）
     */
    fun getCurrentLineProgress(position: Long): Float {
        val currentLine = getCurrentLine(position)
        if (currentLine == null) return 0f
        return LyricSyncHelper.calculateLineProgress(currentLine, position, offset)
    }

    /**
     * 获取当前行的逐字高亮进度
     *
     * @param position 当前播放位置（毫秒）
     * @return 逐字高亮进度数组
     */
    fun getCurrentWordProgress(position: Long): List<Float> {
        val currentLine = getCurrentLine(position)
        if (currentLine == null) return listOf(0f)
        return LyricSyncHelper.calculateWordProgress(currentLine, position, offset)
    }

    /**
     * 获取当前高亮的单词索引
     *
     * @param position 当前播放位置（毫秒）
     * @return 当前高亮的单词索引，-1表示没有高亮
     */
    fun getCurrentWordIndex(position: Long): Int {
        val currentLine = getCurrentLine(position)
        if (currentLine == null) return -1
        return LyricSyncHelper.getCurrentWordIndex(currentLine, position, offset)
    }

    /**
     * 获取下一行歌词
     *
     * @param position 当前播放位置（毫秒）
     * @return 下一行歌词，null表示没有下一行
     */
    fun getNextLine(position: Long): LyricLine? {
        if (currentLines.isEmpty()) return null

        val currentIndex = getCurrentLineIndex(position)
        val nextIndex = LyricSyncHelper.getNextLineIndex(currentLines, currentIndex)

        if (nextIndex >= 0 && nextIndex < currentLines.size) {
            return currentLines[nextIndex]
        }
        return null
    }

    /**
     * 获取指定索引的歌词行
     *
     * @param index 歌词行索引
     * @return 歌词行，null表示索引无效
     */
    fun getLine(index: Int): LyricLine? {
        if (index < 0 || index >= currentLines.size) return null
        return currentLines[index]
    }

    /**
     * 获取所有歌词行
     *
     * @return 歌词行列表
     */
    fun getAllLines(): List<LyricLine> {
        return currentLines
    }

    /**
     * 获取显示窗口内的歌词行
     *
     * @param position 当前播放位置（毫秒）
     * @param windowSize 显示窗口大小（行数）
     * @return 显示窗口内的歌词行列表
     */
    fun getDisplayWindow(position: Long, windowSize: Int): List<DisplayLine> {
        if (currentLines.isEmpty()) return emptyList()

        val currentIndex = getCurrentLineIndex(position)
        return LyricSyncHelper.getDisplayWindow(currentLines, currentIndex, windowSize)
    }

    // ==================== 歌词偏移 ====================

    /**
     * 设置歌词偏移量
     *
     * @param offset 偏移量（毫秒，正数表示歌词提前显示）
     */
    fun setOffset(offset: Int) {
        this.offset = offset
    }

    /**
     * 获取歌词偏移量
     *
     * @return 偏移量（毫秒）
     */
    fun getOffset(): Int {
        return offset
    }

    /**
     * 增加歌词偏移量
     *
     * @param delta 增量（毫秒）
     */
    fun increaseOffset(delta: Int) {
        offset += delta
    }

    /**
     * 减少歌词偏移量
     *
     * @param delta 减量（毫秒）
     */
    fun decreaseOffset(delta: Int) {
        offset -= delta
    }

    /**
     * 重置歌词偏移量
     */
    fun resetOffset() {
        offset = 0
    }

    // ==================== 歌词信息 ====================

    /**
     * 是否有歌词
     *
     * @return 是否有歌词
     */
    fun hasLyric(): Boolean {
        return currentLines.isNotEmpty()
    }

    /**
     * 是否有逐字歌词
     *
     * @return 是否有逐字歌词
     */
    fun hasWordByWord(): Boolean {
        return LyricParser.hasWordByWord(currentLines)
    }

    /**
     * 是否有翻译
     *
     * @return 是否有翻译
     */
    fun hasTranslation(): Boolean {
        return LyricParser.hasTranslation(currentLines)
    }

    /**
     * 是否有罗马音
     *
     * @return 是否有罗马音
     */
    fun hasRomanization(): Boolean {
        return LyricParser.hasRomanization(currentLines)
    }

    /**
     * 获取歌词总行数
     *
     * @return 歌词总行数
     */
    fun getTotalLines(): Int {
        return currentLines.size
    }

    /**
     * 获取歌词总时长
     *
     * @return 歌词总时长（毫秒）
     */
    fun getTotalDuration(): Long {
        return LyricParser.getTotalDuration(currentLines)
    }

    /**
     * 获取当前歌曲ID
     *
     * @return 当前歌曲ID
     */
    fun getCurrentSongId(): Long {
        return currentSongId
    }

    /**
     * 是否正在加载
     *
     * @return 是否正在加载
     */
    fun isLoading(): Boolean {
        return isLoading
    }

    /**
     * 获取错误信息
     *
     * @return 错误信息，null表示没有错误
     */
    fun getError(): String? {
        return error
    }

    // ==================== 歌词清理 ====================

    /**
     * 清除当前歌词
     */
    fun clearLyric() {
        currentLyric = null
        currentLines = emptyList()
        currentSongId = 0
        offset = 0
        error = null
        isLoading = false
    }

    /**
     * 清除歌词缓存
     *
     * @param songId 歌曲ID，null表示清除所有缓存
     */
    suspend fun clearCache(songId: Long? = null) {
        try {
            if (songId != null) {
                lyricCacheDao.deleteBySongId(songId.toString())
            } else {
                lyricCacheDao.deleteAll()
            }
        } catch (e: Exception) {
            // 清除缓存失败，忽略
        }
    }

    /**
     * 清除过期缓存
     *
     * @param expireDays 过期天数
     */
    suspend fun clearExpiredCache(expireDays: Int = 30) {
        try {
            val expireTime = System.currentTimeMillis() - expireDays * 24 * 60 * 60 * 1000L
            lyricCacheDao.clearExpired(expireTime)
        } catch (e: Exception) {
            // 清除过期缓存失败，忽略
        }
    }
}

/**
 * 歌词加载结果
 */
data class LoadResult(
    /** 是否加载成功 */
    val success: Boolean,
    /** 歌词行列表 */
    val lines: List<LyricLine>,
    /** 是否从缓存加载 */
    val fromCache: Boolean = false,
    /** 是否有逐字歌词 */
    val hasWordByWord: Boolean = false,
    /** 是否有翻译 */
    val hasTranslation: Boolean = false,
    /** 是否有罗马音 */
    val hasRomanization: Boolean = false,
    /** 错误信息 */
    val error: String? = null
)

/**
 * 缓存的歌词结果
 */
private data class CachedLyricResult(
    val lines: List<LyricLine>,
    val lyricData: LyricData?
)