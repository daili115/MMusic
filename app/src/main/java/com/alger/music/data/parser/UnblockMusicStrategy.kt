package com.alger.music.data.parser

import android.util.Log
import com.alger.music.data.model.Platform
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService

/**
 * UnblockMusic解析策略
 * 使用内置解锁音源（咪咕、酷狗、酷我、Pyncmd等）进行音乐解析
 */
class UnblockMusicStrategy(
    private val cacheManager: CacheManager,
    private val apiService: ApiService
) : MusicSourceStrategy {
    
    companion object {
        private const val TAG = "UnblockMusicStrategy"
        
        // 内置解锁音源列表
        val UNBLOCK_SOURCES = listOf(
            Platform.MIGU,
            Platform.KUGOU,
            Platform.KUWO,
            Platform.PYNCMD,
            Platform.QQ
        )
    }
    
    override val name: String = "unblockMusic"
    override val priority: Int = 4
    
    override fun canHandle(
        sources: List<Platform>,
        enabledSources: List<Platform>,
        customApiEnabled: Boolean
    ): Boolean {
        // 检查是否有可用的解锁音源（排除custom和gdmusic）
        val unblockSources = sources.filter { source ->
            !source.equals(Platform.CUSTOM) && 
            !source.equals(Platform.GDMUSIC) &&
            !source.equals(Platform.LX_MUSIC)
        }
        return unblockSources.isNotEmpty()
    }
    
    override suspend fun parse(
        id: Long,
        song: Song,
        quality: String,
        sources: List<Platform>
    ): MusicParseResult? {
        // 检查失败缓存
        if (cacheManager.isInFailedCache(id, name)) {
            return null
        }
        
        try {
            // 过滤出可用的解锁音源
            val unblockSources = sources.filter { source ->
                !source.equals(Platform.CUSTOM) &&
                !source.equals(Platform.GDMUSIC) &&
                !source.equals(Platform.LX_MUSIC)
            }

            Log.d(TAG, "尝试使用UnblockMusic解析: ${unblockSources.map { it.name }}")

            // 各内置解锁音源的解析逻辑尚未实现，直接快速失败，
            // 不做带退避的重试（重试只会拖慢后续音源策略的解析）
            val result = parseFromUnblockMusic(id, song, quality, unblockSources)

            if (result != null && result.isSuccess()) {
                Log.d(TAG, "UnblockMusic解析成功")
                return result
            }

            // 解析失败，添加失败缓存
            cacheManager.addFailedCache(id, name)
            return null
        } catch (error: Exception) {
            Log.e(TAG, "UnblockMusic解析失败: ${error.message}")
            cacheManager.addFailedCache(id, name)
            return null
        }
    }
    
    /**
     * 从解锁音源解析音乐URL
     */
    private suspend fun parseFromUnblockMusic(
        id: Long,
        song: Song,
        quality: String,
        sources: List<Platform>
    ): MusicParseResult? {
        try {
            // 按优先级尝试各个音源
            for (source in sources) {
                val result = parseFromSource(id, song, quality, source)
                if (result != null && result.isSuccess()) {
                    Log.d(TAG, "音源 ${source.name} 解析成功")
                    return result
                }
            }
            
            Log.w(TAG, "所有解锁音源都解析失败")
            return null
        } catch (error: Exception) {
            Log.e(TAG, "UnblockMusic请求失败: ${error.message}")
            return null
        }
    }
    
    /**
     * 从指定音源解析音乐URL
     */
    private suspend fun parseFromSource(
        id: Long,
        song: Song,
        quality: String,
        source: Platform
    ): MusicParseResult? {
        try {
            Log.d(TAG, "尝试音源: ${source.name}")
            
            // TODO: 实现各个音源的具体解析逻辑
            // 这里需要根据不同的音源调用不同的API
            
            // 暂时返回null，等待后续实现
            Log.w(TAG, "音源 ${source.name} 解析功能尚未实现")
            return null
        } catch (error: Exception) {
            Log.e(TAG, "音源 ${source.name} 解析失败: ${error.message}")
            return null
        }
    }
}