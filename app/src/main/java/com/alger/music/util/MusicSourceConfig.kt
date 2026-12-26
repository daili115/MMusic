package com.alger.music.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.alger.music.data.model.Platform
import com.alger.music.util.musicDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 音源配置管理类
 * 保存歌曲的音源配置、获取已尝试的音源列表、自动/手动音源选择
 */
object MusicSourceConfig {

    // JSON序列化器
    private val json = Json { ignoreUnknownKeys = true }

    // 存储Key前缀
    private const val STORAGE_KEY_PREFIX = "song_source_"
    private const val STORAGE_TYPE_KEY_PREFIX = "song_source_type_"
    private const val TRIED_SOURCES_KEY_PREFIX = "song_tried_sources_"
    private const val TRIED_DIFFS_KEY_PREFIX = "song_tried_diffs_"

    /**
     * 音源配置类型
     */
    @Serializable
    data class SongSourceConfig(
        val sources: List<Platform>,
        val type: ConfigType,
        val updatedAt: Long
    )

    /**
     * 配置类型
     */
    enum class ConfigType {
        MANUAL, // 手动设置
        AUTO    // 自动设置
    }

    /**
     * 音源信息（包含可用性和配置提示）
     */
    data class MusicSourceInfo(
        val key: Platform,
        val icon: String,
        val color: String,
        val group: MusicSourceGroup,
        val available: Boolean,
        val configHint: String? = null
    )

    /**
     * 音源分组
     */
    enum class MusicSourceGroup {
        UNBLOCK,   // 内置解锁音源
        EXTENDED,  // 扩展音源
        PLUGIN     // 插件音源
    }

    /**
     * 音源注册表（静态配置）
     */
    val MUSIC_SOURCE_REGISTRY = listOf(
        // 内置解锁音源
        MusicSourceInfo(Platform.MIGU, "ri-music-2-fill", "#ff6600", MusicSourceGroup.UNBLOCK, true),
        MusicSourceInfo(Platform.KUGOU, "ri-music-fill", "#2979ff", MusicSourceGroup.UNBLOCK, true),
        MusicSourceInfo(Platform.KUWO, "ri-music-fill", "#ff8c00", MusicSourceGroup.UNBLOCK, true),
        MusicSourceInfo(Platform.PYNCMD, "ri-netease-cloud-music-fill", "#ec4141", MusicSourceGroup.UNBLOCK, true),
        // 扩展音源
        MusicSourceInfo(Platform.GDMUSIC, "ri-google-fill", "#4285f4", MusicSourceGroup.EXTENDED, true),
        // 插件音源
        MusicSourceInfo(Platform.LX_MUSIC, "ri-leaf-fill", "#22c55e", MusicSourceGroup.PLUGIN, false, "需要配置脚本"),
        MusicSourceInfo(Platform.CUSTOM, "ri-plug-fill", "#8b5cf6", MusicSourceGroup.PLUGIN, false, "需要导入插件")
    )

    // 内存缓存已尝试的音源
    private val triedSourcesMap = mutableMapOf<String, MutableSet<Platform>>()
    private val triedSourceDiffsMap = mutableMapOf<String, MutableMap<Platform, Long>>()

    /**
     * 获取歌曲的自定义音源配置
     * @param context 上下文
     * @param songId 歌曲ID
     * @return 音源配置，不存在返回null
     */
    suspend fun getConfig(context: Context, songId: Long): SongSourceConfig? {
        val id = songId.toString()
        val sourcesKey = stringPreferencesKey("${STORAGE_KEY_PREFIX}${id}")
        val typeKey = stringPreferencesKey("${STORAGE_TYPE_KEY_PREFIX}${id}")
        
        val sourcesStr = context.musicDataStore.data.map { preferences ->
            preferences[sourcesKey]
        }.first()
        
        val typeStr = context.musicDataStore.data.map { preferences ->
            preferences[typeKey]
        }.first()
        
        if (sourcesStr.isNullOrEmpty()) return null
        
        try {
            val sources = json.decodeFromString<List<String>>(sourcesStr).map { Platform.fromString(it) }
            if (sources.isEmpty()) return null
            
            val type = if (typeStr == "AUTO") ConfigType.AUTO else ConfigType.MANUAL
            
            return SongSourceConfig(
                sources = sources,
                type = type,
                updatedAt = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            return null
        }
    }

    /**
     * 设置歌曲的自定义音源配置
     * @param context 上下文
     * @param songId 歌曲ID
     * @param sources 音源列表
     * @param type 配置类型
     */
    suspend fun setConfig(
        context: Context,
        songId: Long,
        sources: List<Platform>,
        type: ConfigType = ConfigType.MANUAL
    ) {
        val id = songId.toString()
        
        if (sources.isEmpty()) {
            clearConfig(context, songId)
            return
        }
        
        val sourcesKey = stringPreferencesKey("${STORAGE_KEY_PREFIX}${id}")
        val typeKey = stringPreferencesKey("${STORAGE_TYPE_KEY_PREFIX}${id}")
        
        context.musicDataStore.edit { preferences ->
            preferences[sourcesKey] = json.encodeToString(sources.map { it.name })
            preferences[typeKey] = type.name
        }
    }

    /**
     * 清除歌曲的自定义配置
     * @param context 上下文
     * @param songId 歌曲ID
     */
    suspend fun clearConfig(context: Context, songId: Long) {
        val id = songId.toString()
        val sourcesKey = stringPreferencesKey("${STORAGE_KEY_PREFIX}${id}")
        val typeKey = stringPreferencesKey("${STORAGE_TYPE_KEY_PREFIX}${id}")
        val triedKey = stringPreferencesKey("${TRIED_SOURCES_KEY_PREFIX}${id}")
        val diffsKey = stringPreferencesKey("${TRIED_DIFFS_KEY_PREFIX}${id}")
        
        context.musicDataStore.edit { preferences ->
            preferences.remove(sourcesKey)
            preferences.remove(typeKey)
            preferences.remove(triedKey)
            preferences.remove(diffsKey)
        }
        
        // 清除内存缓存
        clearTriedSources(songId)
    }

    /**
     * 检查歌曲是否有自定义配置
     * @param context 上下文
     * @param songId 歌曲ID
     * @return 是否有配置
     */
    suspend fun hasConfig(context: Context, songId: Long): Boolean {
        return getConfig(context, songId) != null
    }

    /**
     * 检查配置类型是否为手动设置
     * @param context 上下文
     * @param songId 歌曲ID
     * @return 是否为手动设置
     */
    suspend fun isManualConfig(context: Context, songId: Long): Boolean {
        val config = getConfig(context, songId)
        return config?.type == ConfigType.MANUAL
    }

    // ==================== 已尝试音源管理 ====================

    /**
     * 获取歌曲已尝试的音源列表
     * @param songId 歌曲ID
     * @return 已尝试的音源集合
     */
    fun getTriedSources(songId: Long): MutableSet<Platform> {
        val id = songId.toString()
        if (!triedSourcesMap.containsKey(id)) {
            triedSourcesMap[id] = mutableSetOf()
        }
        return triedSourcesMap[id]!!
    }

    /**
     * 添加已尝试的音源
     * @param songId 歌曲ID
     * @param source 音源
     */
    fun addTriedSource(songId: Long, source: Platform) {
        val tried = getTriedSources(songId)
        tried.add(source)
    }

    /**
     * 清除歌曲的已尝试音源
     * @param songId 歌曲ID
     */
    fun clearTriedSources(songId: Long) {
        val id = songId.toString()
        triedSourcesMap.remove(id)
        triedSourceDiffsMap.remove(id)
    }

    /**
     * 获取歌曲已尝试音源的时长差异
     * @param songId 歌曲ID
     * @return 音源时长差异映射
     */
    fun getTriedSourceDiffs(songId: Long): MutableMap<Platform, Long> {
        val id = songId.toString()
        if (!triedSourceDiffsMap.containsKey(id)) {
            triedSourceDiffsMap[id] = mutableMapOf()
        }
        return triedSourceDiffsMap[id]!!
    }

    /**
     * 设置音源的时长差异
     * @param songId 歌曲ID
     * @param source 音源
     * @param diff 时长差异（毫秒）
     */
    fun setTriedSourceDiff(songId: Long, source: Platform, diff: Long) {
        val diffs = getTriedSourceDiffs(songId)
        diffs[source] = diff
    }

    /**
     * 查找最佳匹配的音源（时长差异最小）
     * @param songId 歌曲ID
     * @return 最佳匹配的音源和差异，不存在返回null
     */
    fun findBestMatchingSource(songId: Long): Pair<Platform, Long>? {
        val diffs = getTriedSourceDiffs(songId)
        if (diffs.isEmpty()) return null
        
        var bestSource: Platform? = null
        var minDiff = Long.MAX_VALUE
        
        for ((source, diff) in diffs) {
            if (diff < minDiff) {
                minDiff = diff
                bestSource = source
            }
        }
        
        return if (bestSource != null) Pair(bestSource, minDiff) else null
    }

    /**
     * 清理所有内存缓存
     */
    fun clearAllMemoryCache() {
        triedSourcesMap.clear()
        triedSourceDiffsMap.clear()
    }

    // ==================== 音源选择策略 ====================

    /**
     * 获取下一个可尝试的音源
     * @param songId 歌曲ID
     * @param preferredSources 优先音源列表
     * @param triedSources 已尝试的音源列表
     * @return 下一个音源，不存在返回null
     */
    fun getNextSource(
        songId: Long,
        preferredSources: List<Platform>,
        triedSources: Set<Platform>
    ): Platform? {
        // 从优先音源中选择未尝试的
        for (source in preferredSources) {
            if (!triedSources.contains(source)) {
                return source
            }
        }
        
        // 从注册表中选择未尝试的可用音源
        for (info in MUSIC_SOURCE_REGISTRY) {
            if (info.available && !triedSources.contains(info.key)) {
                return info.key
            }
        }
        
        return null
    }

    /**
     * 获取所有可用音源列表
     * @return 可用音源列表
     */
    fun getAvailableSources(): List<Platform> {
        return MUSIC_SOURCE_REGISTRY.filter { it.available }.map { it.key }
    }

    /**
     * 获取音源信息
     * @param platform 音源平台
     * @return 音源信息
     */
    fun getSourceInfo(platform: Platform): MusicSourceInfo? {
        return MUSIC_SOURCE_REGISTRY.find { it.key == platform }
    }

    /**
     * 获取音源图标
     * @param platform 音源平台
     * @return 图标名称
     */
    fun getSourceIcon(platform: Platform): String {
        return getSourceInfo(platform)?.icon ?: "ri-music-fill"
    }

    /**
     * 获取音源颜色
     * @param platform 音源平台
     * @return 颜色值（十六进制）
     */
    fun getSourceColor(platform: Platform): String {
        return getSourceInfo(platform)?.color ?: "#000000"
    }

    /**
     * 获取音源分组
     * @param platform 音源平台
     * @return 音源分组
     */
    fun getSourceGroup(platform: Platform): MusicSourceGroup {
        return getSourceInfo(platform)?.group ?: MusicSourceGroup.UNBLOCK
    }

    /**
     * 判断音源是否可用
     * @param platform 音源平台
     * @return 是否可用
     */
    fun isSourceAvailable(platform: Platform): Boolean {
        return getSourceInfo(platform)?.available ?: false
    }

    /**
     * 获取音源配置提示
     * @param platform 音源平台
     * @return 配置提示
     */
    fun getSourceConfigHint(platform: Platform): String? {
        return getSourceInfo(platform)?.configHint
    }

    /**
     * 获取音源名称
     * @param platform 音源平台
     * @return 音源名称
     */
    fun getSourceName(platform: Platform): String {
        return when (platform) {
            Platform.QQ -> "QQ音乐"
            Platform.MIGU -> "咪咕音乐"
            Platform.KUGOU -> "酷狗音乐"
            Platform.KUWO -> "酷我音乐"
            Platform.PYNCMD -> "网易云"
            Platform.JOOX -> "JOOX"
            Platform.GDMUSIC -> "GDMusic"
            Platform.LX_MUSIC -> "LX Music"
            Platform.CUSTOM -> "自定义"
            Platform.NETEASE -> "网易云音乐"
        }
    }

    /**
     * 获取音源分组名称
     * @param group 音源分组
     * @return 分组名称
     */
    fun getSourceGroupName(group: MusicSourceGroup): String {
        return when (group) {
            MusicSourceGroup.UNBLOCK -> "内置解锁"
            MusicSourceGroup.EXTENDED -> "扩展音源"
            MusicSourceGroup.PLUGIN -> "插件音源"
        }
    }

    /**
     * 按分组获取音源列表
     * @param group 音源分组
     * @return 音源列表
     */
    fun getSourcesByGroup(group: MusicSourceGroup): List<MusicSourceInfo> {
        return MUSIC_SOURCE_REGISTRY.filter { it.group == group }
    }

    /**
     * 获取默认音源优先级列表
     * @return 默认优先级列表
     */
    fun getDefaultSourcePriority(): List<Platform> {
        return listOf(
            Platform.NETEASE,
            Platform.MIGU,
            Platform.KUGOU,
            Platform.KUWO,
            Platform.PYNCMD,
            Platform.GDMUSIC
        )
    }

    /**
     * 计算音源匹配得分
     * @param expectedDuration 期望时长（毫秒）
     * @param actualDuration 实际时长（毫秒）
     * @return 匹配得分（0-100）
     */
    fun calculateMatchScore(expectedDuration: Long, actualDuration: Long): Int {
        if (expectedDuration <= 0 || actualDuration <= 0) return 0
        
        val diff = Math.abs(expectedDuration - actualDuration)
        val tolerance = expectedDuration * 0.1 // 10%容差
        
        return when {
            diff == 0L -> 100 // 完美匹配
            diff <= tolerance -> 90 // 在容差范围内
            diff <= expectedDuration * 0.2 -> 70 // 20%范围内
            diff <= expectedDuration * 0.3 -> 50 // 30%范围内
            else -> 30 // 其他情况
        }
    }

    /**
     * 判断时长是否匹配
     * @param expectedDuration 期望时长（毫秒）
     * @param actualDuration 实际时长（毫秒）
     * @param tolerancePercent 容差百分比，默认10%
     * @return 是否匹配
     */
    fun isDurationMatch(expectedDuration: Long, actualDuration: Long, tolerancePercent: Double = 0.1): Boolean {
        if (expectedDuration <= 0 || actualDuration <= 0) return false
        
        val diff = Math.abs(expectedDuration - actualDuration)
        return diff <= expectedDuration * tolerancePercent
    }

    /**
     * 获取音源尝试次数
     * @param songId 歌曲ID
     * @return 尝试次数
     */
    fun getTryCount(songId: Long): Int {
        return getTriedSources(songId).size
    }

    /**
     * 判断是否已尝试所有可用音源
     * @param songId 歌曲ID
     * @return 是否已尝试所有音源
     */
    fun hasTriedAllAvailableSources(songId: Long): Boolean {
        val tried = getTriedSources(songId)
        val available = getAvailableSources()
        return tried.containsAll(available)
    }

    /**
     * 获取剩余可尝试的音源数量
     * @param songId 歌曲ID
     * @return 剩余音源数量
     */
    fun getRemainingSourceCount(songId: Long): Int {
        val tried = getTriedSources(songId)
        val available = getAvailableSources()
        return available.filter { !tried.contains(it) }.size
    }

    /**
     * 音源选择结果
     */
    data class SourceSelectionResult(
        val source: Platform?,
        val triedCount: Int,
        val remainingCount: Int,
        val bestMatch: Pair<Platform, Long>?,
        val hasConfig: Boolean,
        val isManual: Boolean
    )

    /**
     * 获取音源选择结果摘要
     * @param context 上下文
     * @param songId 歌曲ID
     * @return 选择结果摘要
     */
    suspend fun getSourceSelectionSummary(context: Context, songId: Long): SourceSelectionResult {
        val config = getConfig(context, songId)
        val tried = getTriedSources(songId)
        val bestMatch = findBestMatchingSource(songId)
        
        return SourceSelectionResult(
            source = getNextSource(songId, config?.sources ?: getDefaultSourcePriority(), tried),
            triedCount = tried.size,
            remainingCount = getRemainingSourceCount(songId),
            bestMatch = bestMatch,
            hasConfig = config != null,
            isManual = config?.type == ConfigType.MANUAL
        )
    }
}