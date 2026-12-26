package com.alger.music.data.parser

import android.content.Context
import android.util.Log
import com.alger.music.data.model.Platform
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import com.alger.music.util.MusicSourceConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 音乐解析器主类
 * 负责协调各个音源策略进行音乐URL解析
 */
class MusicParser(
    private val cacheManager: CacheManager,
    private val strategyFactory: MusicSourceStrategyFactory,
    private val apiService: ApiService,
    private val context: Context
) {
    companion object {
        private const val TAG = "MusicParser"
    }
    
    /**
     * 解析音乐URL
     * @param songId 歌曲ID
     * @param song 歌曲信息
     * @return 解析结果
     */
    suspend fun parseMusic(
        songId: Long,
        song: Song,
        level: String = "exhigh",
        sources: List<String> = emptyList()
    ): MusicParseResult {
        val startTime = System.currentTimeMillis()

        // 音质与音源配置提前确定（getMusicConfig 内部自带异常兜底，不会抛出），
        // 保证后续任何分支都能拿到 quality 用于后备方案
        val (musicSources, configuredQuality) = getMusicConfig(songId)
        val quality = level.ifBlank { configuredQuality }

        try {
            // 检查缓存（传入音源配置用于验证缓存有效性）
            Log.d(TAG, "检查歌曲 $songId 的缓存...")
            val cachedResult = cacheManager.getCachedMusicUrl(songId, musicSources)
            if (cachedResult != null) {
                val endTime = System.currentTimeMillis()
                Log.d(TAG, "✅ 命中缓存，歌曲 $songId，耗时: ${endTime - startTime}ms")
                return cachedResult
            }
            Log.d(TAG, "❌ 未命中缓存，歌曲 $songId，开始解析...")

            // 检查音乐解析功能是否启用
            val enableMusicUnblock = isMusicUnblockEnabled()
            if (!enableMusicUnblock) {
                Log.d(TAG, "音乐解析功能已禁用")
                return MusicParseResult.notFound("音乐解析功能已禁用")
            }

            if (musicSources.isEmpty()) {
                Log.w(TAG, "没有配置可用的音源，使用后备方案")
                return fallbackParse(songId, quality)
            }

            // 获取可用的解析策略
            val enabledSources = getEnabledSources()
            val customApiEnabled = isCustomApiEnabled()
            val availableStrategies = strategyFactory.getAvailableStrategies(
                musicSources,
                enabledSources,
                customApiEnabled
            )

            if (availableStrategies.isEmpty()) {
                Log.w(TAG, "没有可用的解析策略，使用后备方案")
                return fallbackParse(songId, quality)
            }

            // 若调用方指定了音源，则只使用指定音源对应的策略
            val targetStrategies = if (sources.isNotEmpty()) {
                val wanted = sources.map { it.lowercase() }.toSet()
                availableStrategies.filter { it.name.lowercase() in wanted }
                    .ifEmpty { availableStrategies }
            } else {
                availableStrategies
            }

            Log.d(TAG, "开始解析歌曲 $songId，可用策略: ${targetStrategies.map { it.name }}")

            // 按优先级依次尝试解析策略；单个策略最多等待 8 秒，
            // 避免某个音源卡死拖慢整条解析链路导致"点击后迟迟不播放"
            for (strategy in targetStrategies) {
                try {
                    val result = kotlinx.coroutines.withTimeout(8000L) {
                        strategy.parse(songId, song, quality, musicSources)
                    }
                    if (result != null && result.isSuccess()) {
                        val endTime = System.currentTimeMillis()
                        Log.d(TAG, "解析成功，使用策略: ${strategy.name}，耗时: ${endTime - startTime}ms")

                        // 缓存成功结果（包含音源配置）
                        cacheManager.setCachedMusicUrl(songId, result, musicSources)

                        return result
                    }
                    Log.d(TAG, "策略 ${strategy.name} 解析失败，继续尝试下一个策略")
                } catch (e: kotlinx.coroutines.CancellationException) {
                    // 上层已拿到可用音源并取消本次解析，直接透传，不再走后备方案
                    throw e
                } catch (error: Exception) {
                    Log.e(TAG, "策略 ${strategy.name} 解析异常: ${error.message}")
                    // 继续尝试下一个策略
                }
            }

            Log.w(TAG, "所有解析策略都失败了，使用后备方案")
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (error: Exception) {
            Log.e(TAG, "MusicParser.parseMusic 执行异常: ${error.message}")
        }

        // 后备方案：使用网易云原生接口
        return fallbackParse(songId, quality)
    }

    /**
     * 后备方案：直接请求网易云原生接口换取播放地址。
     * 多音源策略全部失败时的最后兜底——即使只拿到 30 秒试听片段，
     * 有声也优于直接报"无法获取播放链接"。
     */
    private suspend fun fallbackParse(songId: Long, level: String): MusicParseResult {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "使用后备方案：网易云原生接口")

                val response = apiService.getMusicUrl(songId, level)
                val data = response.data
                val url = data?.url

                if (response.isSuccess && !url.isNullOrBlank()) {
                    val trial = if (data.freeTrialInfo != null) "（试听片段）" else ""
                    Log.i(TAG, "后备方案成功$trial: songId=$songId")
                    MusicParseResult.success(
                        MusicParseData(
                            url = url,
                            br = 320000,
                            size = data.size ?: 0L,
                            platform = "netease",
                            source = "netease",
                            quality = level
                        )
                    )
                } else {
                    Log.w(TAG, "后备方案未拿到有效链接: songId=$songId")
                    MusicParseResult.serverError("所有解析方式都失败了")
                }
            } catch (error: Exception) {
                Log.e(TAG, "API请求失败: ${error.message}")
                MusicParseResult.serverError("所有解析方式都失败了")
            }
        }
    }
    
    /**
     * 获取音源配置
     * @param songId 歌曲ID
     * @return 音源列表和音质设置
     */
    private suspend fun getMusicConfig(songId: Long): Pair<List<Platform>, String> {
        var musicSources: List<Platform> = emptyList()
        var quality = "higher"
        
        try {
            // 尝试获取歌曲自定义音源
            val songConfig = MusicSourceConfig.getConfig(context, songId)
            if (songConfig != null && songConfig.sources.isNotEmpty()) {
                musicSources = songConfig.sources
                Log.d(TAG, "使用歌曲 $songId 自定义音源: ${musicSources.map { it.name }}")
            }
            
            // 如果没有自定义音源，使用全局设置
            if (musicSources.isEmpty()) {
                musicSources = getGlobalMusicSources()
                Log.d(TAG, "使用全局音源设置: ${musicSources.map { it.name }}")
            }
            
            quality = getMusicQuality()
        } catch (error: Exception) {
            Log.e(TAG, "读取音源配置失败，使用默认配置: ${error.message}")
            musicSources = MusicSourceConfig.getDefaultSourcePriority()
            quality = "higher"
        }
        
        return Pair(musicSources, quality)
    }
    
    /**
     * 获取全局音源设置
     */
    private suspend fun getGlobalMusicSources(): List<Platform> {
        // TODO: 从设置中获取全局音源配置
        // 暂时返回默认音源列表
        return MusicSourceConfig.getDefaultSourcePriority()
    }
    
    /**
     * 获取音质设置
     */
    private suspend fun getMusicQuality(): String {
        // TODO: 从设置中获取音质配置
        // 暂时返回默认音质
        return "higher"
    }
    
    /**
     * 判断音乐解析功能是否启用
     */
    private suspend fun isMusicUnblockEnabled(): Boolean {
        // TODO: 从设置中获取音乐解析功能启用状态
        // 暂时返回true
        return true
    }
    
    /**
     * 获取已启用的音源列表
     */
    private suspend fun getEnabledSources(): List<Platform> {
        // TODO: 从设置中获取已启用的音源列表
        // 暂时返回所有可用音源
        return MusicSourceConfig.getAvailableSources()
    }
    
    /**
     * 判断自定义API是否启用
     */
    private suspend fun isCustomApiEnabled(): Boolean {
        // TODO: 从设置中获取自定义API启用状态
        // 暂时返回false
        return false
    }
    
    /**
     * 清除指定歌曲的缓存
     */
    suspend fun clearCache(songId: Long) {
        cacheManager.clearMusicCache(songId)
    }
    
    /**
     * 清除所有缓存
     */
    suspend fun clearAllCache() {
        cacheManager.clearAllCache()
    }
    
    /**
     * 清除过期缓存
     */
    suspend fun clearExpiredCache() {
        cacheManager.clearExpiredCache()
    }
    
    /**
     * 获取缓存统计信息
     */
    suspend fun getCacheStats(): CacheManager.CacheStats {
        return cacheManager.getCacheStats()
    }
}