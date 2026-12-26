package com.alger.music.data.repository

import com.alger.music.data.database.daos.LyricCacheDao
import com.alger.music.data.database.daos.SongDao
import com.alger.music.data.database.entities.LyricCacheEntity
import com.alger.music.data.database.entities.SongEntity
import com.alger.music.data.model.Lyric
import com.alger.music.data.model.LyricText
import com.alger.music.data.model.Platform
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import com.alger.music.data.parser.GDStudioResolver
import com.alger.music.data.parser.MusicParser
import com.alger.music.data.parser.MusicParseResult
import com.alger.music.lyric.LrcParser
import com.alger.music.lyric.YrcParser
import com.alger.music.util.SettingsManager
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 音乐数据仓库
 * 负责音乐相关数据的获取和缓存
 * 
 * 集成多音源解析系统：
 * - LX Music（落雪音乐）
 * - GD Music（GD音乐台）
 * - Custom API（自定义API）
 * - Unblock Music（咪咕、酷狗、酷我等）
 * - 网易云原生API（后备）
 */
@Singleton
class MusicRepository @Inject constructor(
    private val apiService: ApiService,
    private val songDao: SongDao,
    private val lyricCacheDao: LyricCacheDao,
    private val musicParser: MusicParser,
    private val settingsManager: SettingsManager,
    private val gdStudioResolver: GDStudioResolver
) {
    /**
     * 获取歌曲播放URL（支持多音源解析）
     * 
     * 解析流程：
     * 1. 检查缓存（30分钟有效期）
     * 2. 检查音乐解锁功能是否启用
     * 3. 按优先级依次尝试音源策略
     * 4. 所有策略失败后使用网易云API后备方案
     * 
     * @param song 歌曲信息（用于多音源搜索）
     * @param songId 歌曲ID
     * @param level 音质等级 (standard, higher, exhigh, lossless, hires)
     * @return 播放URL，失败返回null
     */
    suspend fun getMusicUrl(song: Song, songId: Long = song.id, level: String = "exhigh"): Result<String?> {
        return try {
            val url = resolvePlayableUrl(song, songId, level)
            if (url != null) {
                Result.success(url)
            } else {
                Result.failure(Exception("无法获取完整播放地址"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 完整播放地址解析链路：
     * 1. 多音源解析（GD 音乐台可绕过网易云 30 秒试听）
     * 2. 网易云原生接口，仅接受非 freeTrialInfo 的完整音轨
     * 3. 网易云只给试听片段时，直接用 GD 音乐台按歌曲 ID 换完整音源
     */
    private suspend fun resolvePlayableUrl(song: Song, songId: Long, level: String): String? {
        val settings = settingsManager.getSettings()
        val useParser = settings.enableMusicUnblock && settings.enabledMusicSources.isNotEmpty()

        return coroutineScope {
            // 网易云接口与多音源解析并行发起，谁先拿到可用音源就用谁
            val neteaseDeferred = async<String?> {
                try {
                    val response = apiService.getMusicUrl(songId, level)
                    val data = response.data
                    // 只接受完整音轨：网易云对未登录/非 VIP 用户的会员歌曲
                    // 只返回 30~45 秒试听片段（freeTrialInfo 非空），直接丢弃
                    if (response.isSuccess && !data?.url.isNullOrBlank() && data?.freeTrialInfo == null) {
                        data?.url
                    } else {
                        null
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            }

            val parserDeferred = if (useParser) {
                async<String?> {
                    try {
                        val parseResult = musicParser.parseMusic(songId, song, level, settings.enabledMusicSources)
                        if (parseResult.isSuccess() && parseResult.data?.url != null) {
                            parseResult.data.url
                        } else {
                            null
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        null
                    }
                }
            } else {
                null
            }

            // 网易云完整音轨通常 0.2s 即就绪：直接采用并取消多音源解析，
            // 避免 GD 音乐台偶发不可用时拖慢出声时间。
            // 网易云只给试听片段/失败时，才等待多音源完整音轨（最长 8s）。
            val neteaseUrl = neteaseDeferred.await()
            if (!neteaseUrl.isNullOrBlank()) {
                parserDeferred?.cancel()
                return@coroutineScope neteaseUrl
            }

            val parserUrl = parserDeferred?.await()
            if (!parserUrl.isNullOrBlank()) {
                return@coroutineScope parserUrl
            }

            // 两个来源都没拿到完整音轨，最后用 GD 音乐台按歌曲 ID 换完整音源
            val fullAudio = gdStudioResolver.resolve(songId, level)
            if (fullAudio != null) {
                android.util.Log.i("MusicRepository", "GD音乐台完整音源解析成功: songId=$songId")
                fullAudio.url
            } else {
                null
            }
        }
    }

    /**
     * 获取歌曲播放URL（简化版本，复用完整解析链路）
     * @param songId 歌曲ID
     * @param level 音质等级
     * @return 播放URL
     */
    suspend fun getMusicUrlSimple(songId: Long, level: String = "exhigh"): Result<String?> {
        return getMusicUrl(Song(id = songId), songId, level)
    }
    
    /**
     * 使用指定音源重新解析歌曲
     * @param songId 歌曲ID
     * @param song 歌曲信息
     * @param platform 指定音源平台
     * @param level 音质等级
     * @return 播放URL
     */
    suspend fun reparseWithSource(songId: Long, song: Song, platform: Platform, level: String = "exhigh"): Result<String?> {
        return try {
            val sourceName = platform.name.lowercase()
            val parseResult = musicParser.parseMusic(songId, song, level, listOf(sourceName))
            
            if (parseResult.isSuccess() && parseResult.data?.url != null) {
                Result.success(parseResult.data.url)
            } else {
                Result.failure(Exception("使用音源 ${platform.name} 解析失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 批量获取歌曲播放URL
     * @param songIds 歌曲ID列表
     * @param level 音质等级
     * @return URL映射表 (songId -> url)
     */
    suspend fun getMusicUrls(songIds: List<Long>, level: String = "exhigh"): Result<Map<Long, String>> {
        return try {
            val urlMap = mutableMapOf<Long, String>()
            // 逐个走完整解析链路，避免网易云对 VIP 歌曲只给 30 秒试听片段
            songIds.forEach { songId ->
                runCatching { resolvePlayableUrl(Song(id = songId), songId, level) }
                    .getOrNull()
                    ?.let { urlMap[songId] = it }
            }
            Result.success(urlMap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取歌曲详情
     * @param songIds 歌曲ID列表
     * @return 歌曲列表
     */
    suspend fun getMusicDetail(songIds: List<Long>): Result<List<Song>> {
        return try {
            if (songIds.isEmpty()) {
                return Result.success(emptyList())
            }
            val ids = songIds.joinToString(",")
            val response = apiService.getMusicDetail(ids)
            if (response.isSuccess) {
                val songs = response.data?.songs?.map { it.toSong() } ?: emptyList()
                // 缓存歌曲到数据库
                songs.forEach { song ->
                    songDao.insert(song.toEntity())
                }
                Result.success(songs)
            } else {
                Result.failure(Exception(response.message ?: "获取歌曲详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取单个歌曲详情
     * @param songId 歌曲ID
     * @return 歌曲信息
     */
    suspend fun getMusicDetail(songId: Long): Result<Song?> {
        return try {
            val response = apiService.getMusicDetail(songId.toString())
            if (response.isSuccess) {
                val song = response.data?.songs?.firstOrNull()?.toSong()
                song?.let { songDao.insert(it.toEntity()) }
                Result.success(song)
            } else {
                Result.failure(Exception(response.message ?: "获取歌曲详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取歌词
     * @param songId 歌曲ID
     * @param useCache 是否使用缓存
     * @return 歌词对象
     */
    suspend fun getLyric(songId: Long, useCache: Boolean = true): Result<Lyric?> {
        return try {
            // 1. 缓存：只有解析出有效时间轴歌词才算命中，空歌词不能当成成功
            if (useCache) {
                val cachedLyric = lyricCacheDao.getBySongId(songId.toString())
                if (cachedLyric != null) {
                    parseLyricFromCache(cachedLyric.lyricData)?.let {
                        return Result.success(it)
                    }
                }
            }

            // 2. 旧接口 /lyric（含 klyric 逐字歌词），失败自动重试
            val legacy = fetchLyric(songId, useNewApi = false)
            // 3. 旧接口为空时回退 /lyric/new（yrc 逐字 + 翻译 + 罗马音）
            val fetched = legacy ?: fetchLyric(songId, useNewApi = true)

            if (fetched != null) {
                lyricCacheDao.insert(
                    LyricCacheEntity(
                        songId = songId.toString(),
                        lyricData = fetched.cacheData,
                        createTime = System.currentTimeMillis()
                    )
                )
                Result.success(fetched.lyric)
            } else {
                Result.failure(Exception("暂无歌词"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 一次成功抓取的歌词及其可缓存的原始文本 */
    private data class FetchedLyric(
        val lyric: Lyric,
        val cacheData: String
    )

    /**
     * 请求歌词接口，网络异常或接口失败时重试。
     * 返回 null 表示没有歌词（或最终失败），由上层决定是否回退到 /lyric/new。
     */
    private suspend fun fetchLyric(songId: Long, useNewApi: Boolean): FetchedLyric? {
        val maxAttempts = 3
        for (attempt in 0 until maxAttempts) {
            try {
                val response = if (useNewApi) {
                    apiService.getMusicLrcNew(songId)
                } else {
                    apiService.getMusicLrc(songId)
                }
                if (response.isSuccess) {
                    return buildFetchedLyric(response.data)
                }
                android.util.Log.w(
                    "MusicRepository",
                    "歌词接口失败(${if (useNewApi) "lyric/new" else "lyric"}) code=${response.code}"
                )
            } catch (e: Exception) {
                android.util.Log.w("MusicRepository", "歌词请求异常(第${attempt + 1}次)", e)
            }
            if (attempt < maxAttempts - 1) {
                kotlinx.coroutines.delay(500L * (attempt + 1))
            }
        }
        return null
    }

    private fun buildFetchedLyric(data: com.alger.music.data.network.LyricData?): FetchedLyric? {
        if (data == null) return null
        val lrcText = data.lrc?.lyric
        val yrcText = data.yrc?.lyric?.takeIf { it.isNotBlank() }
            ?: data.klyric?.lyric?.takeIf { it.isNotBlank() }
        if (lrcText.isNullOrBlank() && yrcText == null) return null

        val translationText = data.ytlrc?.lyric?.takeIf { it.isNotBlank() }
            ?: data.tlyric?.lyric
        val romanizationText = data.yromalrc?.lyric?.takeIf { it.isNotBlank() }
            ?: data.romalrc?.lyric

        val lyric = buildLyric(
            lrcText = lrcText,
            yrcText = yrcText,
            translationText = translationText,
            romanizationText = romanizationText
        ) ?: return null

        val cacheData = buildString {
            if (!yrcText.isNullOrBlank()) append("YRC:\n").append(yrcText).append("\n\n")
            if (!lrcText.isNullOrBlank()) append("LRC:\n").append(lrcText).append("\n\n")
            if (!translationText.isNullOrBlank()) append("TRANSLATION:\n").append(translationText).append("\n\n")
            if (!romanizationText.isNullOrBlank()) append("ROMANIZATION:\n").append(romanizationText)
        }.trim()

        return FetchedLyric(lyric, cacheData)
    }

    /**
     * 获取歌曲评论
     * @param songId 歌曲ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    suspend fun getMusicComments(
        songId: Long,
        limit: Int = 30,
        offset: Int = 0
    ): Result<com.alger.music.data.network.CommentData> {
        return try {
            val response = apiService.getMusicComments(songId, limit, offset)
            if (response.isSuccess) {
                Result.success(
                    response.data ?: com.alger.music.data.network.CommentData(
                        comments = emptyList(),
                        hotComments = emptyList(),
                        topComments = emptyList(),
                        total = 0,
                        more = false
                    )
                )
            } else {
                Result.failure(Exception(response.message ?: "获取评论失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 收藏歌曲
     * 本地收藏状态立即生效（红心即时反馈），网络收藏接口尽力调用，
     * 即使未登录或网络失败也不影响本地收藏
     * @param song 歌曲（用于歌曲不在库时落库保存元数据）
     * @param like true为收藏，false为取消收藏
     * @return 操作结果
     */
    suspend fun likeSong(song: Song, like: Boolean = true): Result<Boolean> {
        val songIdStr = song.id.toString()
        val existing = songDao.getById(songIdStr)
        if (existing != null) {
            songDao.updateFavoriteStatus(songIdStr, like)
        } else {
            songDao.insert(
                SongEntity(
                    id = songIdStr,
                    name = song.name,
                    picUrl = song.picUrl,
                    artistNames = song.getArtistName(),
                    albumName = song.getAlbumName(),
                    source = song.source?.name ?: "",
                    playMusicUrl = song.playMusicUrl,
                    duration = song.duration,
                    playCount = 0,
                    lastPlayTime = null,
                    isFavorite = like
                )
            )
        }
        return try {
            apiService.likeSong(song.id, like)
            Result.success(true)
        } catch (e: Exception) {
            // 本地已生效，网络失败不视为错误
            Result.success(true)
        }
    }

    /**
     * 获取收藏列表ID
     * @return 收藏的歌曲ID列表
     */
    suspend fun getLikelist(): Result<List<Long>> {
        return try {
            val response = apiService.getLikelist()
            if (response.isSuccess) {
                Result.success(response.data?.ids ?: emptyList())
            } else {
                Result.failure(Exception(response.message ?: "获取收藏列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取收藏歌曲列表（从本地数据库）
     * @return 收藏歌曲Flow
     */
    fun getFavoriteSongs(): Flow<List<Song>> {
        return songDao.getFavorites().map { entities ->
            entities.map { it.toSong() }
        }
    }

    /**
     * 检查歌曲是否已收藏
     * @param songId 歌曲ID
     * @return 是否收藏
     */
    suspend fun isFavorite(songId: Long): Boolean {
        val song = songDao.getById(songId.toString())
        return song?.isFavorite ?: false
    }

    /**
     * 获取心动模式歌曲
     * @param songId 歌曲ID
     * @param playlistId 歌单ID
     * @return 心动模式歌曲列表
     */
    suspend fun getIntelligenceList(songId: Long, playlistId: Long): Result<List<Song>> {
        return try {
            val response = apiService.getIntelligenceList(songId, playlistId)
            if (response.isSuccess) {
                val songs = response.data?.data?.map { intelligenceSong ->
                    Song(
                        id = intelligenceSong.id,
                        name = intelligenceSong.name ?: "",
                        ar = intelligenceSong.ar?.map { 
                            com.alger.music.data.model.Artist(
                                id = it.id,
                                name = it.name ?: "",
                                picUrl = it.picUrl
                            )
                        } ?: emptyList(),
                        al = intelligenceSong.al?.let {
                            com.alger.music.data.model.Album(
                                id = it.id,
                                name = it.name ?: "",
                                picUrl = it.picUrl
                            )
                        },
                        duration = intelligenceSong.dt ?: 0
                    )
                } ?: emptyList()
                Result.success(songs)
            } else {
                Result.failure(Exception(response.message ?: "获取心动模式失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取相似歌曲
     * @param songId 歌曲ID
     * @return 相似歌曲列表
     */
    suspend fun getSimilarSongs(songId: Long): Result<List<Song>> {
        return try {
            val response = apiService.getSimilarSongs(songId)
            if (response.isSuccess) {
                val songs = response.data?.songs?.map { it.toSong() } ?: emptyList()
                Result.success(songs)
            } else {
                Result.failure(Exception(response.message ?: "获取相似歌曲失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 检查音乐是否可用
     * @param songId 歌曲ID
     * @return 是否可用
     */
    suspend fun checkMusicAvailable(songId: Long): Result<Boolean> {
        return try {
            val response = apiService.checkMusicAvailable(songId)
            if (response.isSuccess) {
                Result.success(response.data?.success ?: false)
            } else {
                Result.success(false)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 更新歌曲播放次数
     * @param songId 歌曲ID
     */
    suspend fun updatePlayCount(songId: Long) {
        songDao.incrementPlayCount(songId.toString(), System.currentTimeMillis())
    }

    /**
     * 从缓存数据解析歌词
     *
     * 缓存内容可能是纯 LRC 文本，也可能是带有 YRC/LRC/TRANSLATION/ROMANIZATION
     * 分段的合并文本。无法解析出有效歌词时返回 null，以便调用方回退到网络请求，
     * 而不是把空歌词当成命中缓存。
     */
    private fun parseLyricFromCache(cacheData: String): Lyric? {
        if (cacheData.isBlank()) return null

        val sections = parseCacheSections(cacheData)
        if (sections.isNotEmpty()) {
            return buildLyric(
                lrcText = sections["LRC"],
                yrcText = sections["YRC"],
                translationText = sections["TRANSLATION"],
                romanizationText = sections["ROMANIZATION"]
            )
        }
        // 兼容旧缓存：纯 LRC 文本
        return buildLyric(lrcText = cacheData)
    }

    /**
     * 拆分缓存中的分段文本（YRC/LRC/TRANSLATION/ROMANIZATION）
     * 若缓存不是分段格式，则返回空 Map
     */
    private fun parseCacheSections(cacheData: String): Map<String, String> {
        val sections = mutableMapOf<String, String>()
        var currentKey: String? = null
        val buffer = StringBuilder()

        cacheData.lines().forEach { line ->
            val key = when (line.trim()) {
                "YRC:" -> "YRC"
                "LRC:" -> "LRC"
                "TRANSLATION:" -> "TRANSLATION"
                "ROMANIZATION:" -> "ROMANIZATION"
                else -> null
            }
            if (key != null) {
                currentKey?.let { sections[it] = buffer.toString().trim() }
                currentKey = key
                buffer.clear()
            } else if (currentKey != null) {
                buffer.append(line).append('\n')
            }
        }
        currentKey?.let { sections[it] = buffer.toString().trim() }

        return sections
    }

    /**
     * 构建歌词模型：优先逐字歌词（YRC/klyric），否则回退普通 LRC。
     *
     * @return 歌词模型；无法解析出带时间轴的歌词行时返回 null（空歌词不算成功）
     */
    private fun buildLyric(
        lrcText: String?,
        yrcText: String? = null,
        translationText: String? = null,
        romanizationText: String? = null
    ): Lyric? {
        val translationMap = translationText?.takeIf { it.isNotBlank() }
            ?.let { parseTimedText(it) } ?: emptyMap()
        val romanizationMap = romanizationText?.takeIf { it.isNotBlank() }
            ?.let { parseTimedText(it) } ?: emptyMap()

        // 1. 逐字歌词优先
        if (!yrcText.isNullOrBlank()) {
            val yrcLines = YrcParser.parse(yrcText).lines
                .filter { !it.isPlainText && it.originalText.isNotBlank() }
            if (yrcLines.isNotEmpty()) {
                val lyricTexts = yrcLines.map { line ->
                    LyricText(
                        text = line.originalText,
                        trText = translationMap[line.startTime],
                        romanizedText = romanizationMap[line.startTime],
                        words = line.words.map { word ->
                            com.alger.music.data.model.WordData(
                                text = word.text,
                                startTime = word.startTime,
                                duration = word.duration,
                                space = word.space
                            )
                        },
                        startTime = line.startTime,
                        duration = line.duration,
                        hasWordByWord = line.hasWordByWord
                    )
                }
                return Lyric(
                    lrcTimeArray = lyricTexts.map { it.startTime },
                    lrcArray = lyricTexts,
                    hasWordByWord = lyricTexts.any { it.hasWordByWord }
                )
            }
        }

        // 2. 普通 LRC
        if (lrcText.isNullOrBlank()) return null

        val timedLines = LrcParser.parse(lrcText).lines
            .filter { !it.isPlainText && it.originalText.isNotBlank() }
        if (timedLines.isEmpty()) return null

        val lyricTexts = timedLines.map { line ->
            LyricText(
                text = line.originalText,
                trText = translationMap[line.startTime],
                romanizedText = romanizationMap[line.startTime],
                words = emptyList(),
                startTime = line.startTime,
                duration = line.duration,
                hasWordByWord = false
            )
        }

        return Lyric(
            lrcTimeArray = timedLines.map { it.startTime },
            lrcArray = lyricTexts,
            hasWordByWord = false
        )
    }

    /** 解析带时间戳的歌词副文本（翻译/罗马音），key 为毫秒时间。
     *  同时兼容 LRC 的 [mm:ss.xx] 与逐字歌词的 [startTime,duration]。 */
    private fun parseTimedText(text: String): Map<Long, String> {
        val map = mutableMapOf<Long, String>()
        val lrcPattern = Regex("\\[(\\d{1,2}):(\\d{1,2})(?:\\.(\\d{1,3}))?\\]")
        val yrcPattern = Regex("^\\[(\\d+),(\\d+)\\]")
        val wordTagPattern = Regex("\\(\\d+,\\d+,-?\\d+\\)")

        text.lines().forEach { raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEach

            val yrcMatch = yrcPattern.find(line)
            if (yrcMatch != null) {
                val start = yrcMatch.groupValues[1].toLongOrNull() ?: return@forEach
                val content = wordTagPattern.replace(
                    line.substring(yrcMatch.range.last + 1), ""
                ).trim()
                if (content.isNotEmpty()) map[start] = content
                return@forEach
            }

            val match = lrcPattern.find(line) ?: return@forEach
            val (mm, ss, frac) = match.destructured
            val millis = mm.toLong() * 60000 + ss.toLong() * 1000 +
                (frac.takeIf { it.isNotEmpty() }?.padEnd(3, '0')?.toLong() ?: 0)
            map[millis] = line.substring(match.range.last + 1).trim()
        }
        return map
    }
}

/**
 * API Song模型转换为应用Song模型
 */
private fun com.alger.music.data.network.Song.toSong(): Song {
    return Song(
        id = this.id,
        name = this.name ?: "",
        picUrl = this.al?.picUrl,
        ar = this.ar?.map { 
            com.alger.music.data.model.Artist(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.picUrl,
                alias = it.alias ?: emptyList()
            )
        } ?: emptyList(),
        al = this.al?.let {
            com.alger.music.data.model.Album(
                id = it.id,
                name = it.name ?: "",
                picUrl = it.picUrl,
                publishTime = it.publishTime ?: 0,
                size = it.size ?: 0
            )
        },
        duration = this.dt ?: 0,
        mvid = this.mv ?: 0,
        fee = this.fee ?: 0
    )
}

/**
 * 应用Song模型转换为数据库Entity
 */
private fun Song.toEntity(): SongEntity {
    return SongEntity(
        id = this.id.toString(),
        name = this.name,
        picUrl = this.picUrl,
        artistNames = this.getArtistName(),
        albumName = this.al?.name,
        source = this.source?.name ?: "netease",
        playMusicUrl = this.playMusicUrl,
        duration = this.duration,
        playCount = this.playCount.toInt(),
        lastPlayTime = System.currentTimeMillis(),
        isFavorite = false
    )
}

/**
 * 数据库Entity转换为应用Song模型
 */
private fun SongEntity.toSong(): Song {
    return Song(
        id = this.id.toLongOrNull() ?: 0,
        name = this.name,
        picUrl = this.picUrl,
        playMusicUrl = this.playMusicUrl,
        source = Platform.fromString(this.source),
        duration = this.duration ?: 0,
        playCount = this.playCount.toLong()
    )
}