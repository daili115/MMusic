package com.alger.music.data.parser

import android.util.Log
import com.alger.music.data.model.Platform
import com.alger.music.data.model.Song

/**
 * LX Music解析策略
 * 使用LX Music脚本进行音乐解析
 */
class LxMusicStrategy(
    private val cacheManager: CacheManager
) : MusicSourceStrategy {
    
    companion object {
        private const val TAG = "LxMusicStrategy"
    }
    
    override val name: String = "lx_music"
    override val priority: Int = 0 // 最高优先级
    
    override fun canHandle(
        sources: List<Platform>,
        enabledSources: List<Platform>,
        customApiEnabled: Boolean
    ): Boolean {
        // 检查是否启用LX Music音源
        return sources.contains(Platform.LX_MUSIC) && 
               enabledSources.contains(Platform.LX_MUSIC)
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
            Log.d(TAG, "尝试使用LX Music解析...")

            // LX Music 依赖脚本引擎，当前尚未实现，直接快速失败，
            // 不做带退避的重试（重试只会拖慢后续音源策略的解析）
            val result = parseFromLxMusic(id, song, quality)

            if (result != null && result.isSuccess()) {
                Log.d(TAG, "LX Music解析成功")
                return result
            }

            // 解析失败，添加失败缓存
            cacheManager.addFailedCache(id, name)
            return null
        } catch (error: Exception) {
            Log.e(TAG, "LX Music解析失败: ${error.message}")
            cacheManager.addFailedCache(id, name)
            return null
        }
    }
    
    /**
     * 从LX Music解析音乐URL
     * TODO: 实现具体的LX Music解析逻辑
     */
    private suspend fun parseFromLxMusic(
        id: Long,
        song: Song,
        quality: String
    ): MusicParseResult? {
        // 这里需要实现LX Music脚本引擎的调用
        // 暂时返回null，等待后续实现
        Log.w(TAG, "LX Music解析功能尚未实现")
        return null
    }
}