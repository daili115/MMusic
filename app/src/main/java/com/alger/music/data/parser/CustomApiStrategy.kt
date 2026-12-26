package com.alger.music.data.parser

import android.util.Log
import com.alger.music.data.model.Platform
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import kotlinx.serialization.json.Json

/**
 * 自定义API解析策略
 * 使用用户配置的自定义API进行音乐解析
 */
class CustomApiStrategy(
    private val cacheManager: CacheManager,
    private val apiService: ApiService
) : MusicSourceStrategy {
    
    companion object {
        private const val TAG = "CustomApiStrategy"
    }
    
    // JSON序列化器
    private val json = Json { ignoreUnknownKeys = true }
    
    override val name: String = "custom"
    override val priority: Int = 1
    
    override fun canHandle(
        sources: List<Platform>,
        enabledSources: List<Platform>,
        customApiEnabled: Boolean
    ): Boolean {
        // 检查是否启用自定义API音源且配置了自定义API
        return sources.contains(Platform.CUSTOM) && 
               enabledSources.contains(Platform.CUSTOM) && 
               customApiEnabled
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
            Log.d(TAG, "尝试使用自定义API解析...")

            // 自定义API解析逻辑尚未实现，直接快速失败，
            // 不做带退避的重试（重试只会拖慢后续音源策略的解析）
            val result = parseFromCustomApi(id, song, quality)

            if (result != null && result.isSuccess()) {
                Log.d(TAG, "自定义API解析成功")
                return result
            }

            // 解析失败，添加失败缓存
            cacheManager.addFailedCache(id, name)
            return null
        } catch (error: Exception) {
            Log.e(TAG, "自定义API解析失败: ${error.message}")
            cacheManager.addFailedCache(id, name)
            return null
        }
    }
    
    /**
     * 从自定义API解析音乐URL
     */
    private suspend fun parseFromCustomApi(
        id: Long,
        song: Song,
        quality: String
    ): MusicParseResult? {
        try {
            // TODO: 实现自定义API解析逻辑
            // 这里需要从设置中获取自定义API配置
            // 并调用自定义API进行解析
            
            // 暂时返回null，等待后续实现
            Log.w(TAG, "自定义API解析功能尚未实现")
            return null
        } catch (error: Exception) {
            Log.e(TAG, "自定义API请求失败: ${error.message}")
            return null
        }
    }
}