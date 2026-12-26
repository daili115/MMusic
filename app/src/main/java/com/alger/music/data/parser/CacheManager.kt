package com.alger.music.data.parser

import android.util.Log
import com.alger.music.data.database.daos.MusicUrlCacheDao
import com.alger.music.data.database.entities.MusicUrlCacheEntity
import com.alger.music.data.model.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 缓存管理器
 * 负责管理音乐URL的缓存，包括成功缓存和失败缓存
 */
class CacheManager(
    private val musicUrlCacheDao: MusicUrlCacheDao
) {
    companion object {
        private const val TAG = "CacheManager"
        
        // 音乐URL缓存时间：30分钟
        private const val MUSIC_URL_CACHE_TIME = 30 * 60 * 1000L
        
        // 失败缓存时间：1分钟
        private const val FAILED_CACHE_TIME = 1 * 60 * 1000L
    }
    
    // JSON序列化器
    private val json = Json { ignoreUnknownKeys = true }
    
    // 内存失败缓存（应用重启后自动失效）
    private val failedCacheMap = mutableMapOf<String, Long>()
    
    /**
     * 获取缓存的音乐URL
     * @param songId 歌曲ID
     * @param musicSources 当前音源配置
     * @return 缓存的解析结果，不存在或过期返回null
     */
    suspend fun getCachedMusicUrl(
        songId: Long,
        musicSources: List<Platform> = emptyList()
    ): MusicParseResult? {
        return withContext(Dispatchers.IO) {
            try {
                val cached = musicUrlCacheDao.getBySongId(songId)
                
                if (cached != null && isCacheValid(cached, musicSources)) {
                    Log.d(TAG, "使用缓存的音乐URL: $songId")
                    return@withContext cached.toMusicParseResult()
                }
                
                // 清理过期缓存
                if (cached != null) {
                    Log.d(TAG, "缓存已过期，清除歌曲 $songId 的缓存")
                    musicUrlCacheDao.deleteBySongId(songId)
                }
            } catch (error: Exception) {
                Log.w(TAG, "获取缓存失败: ${error.message}")
            }
            
            return@withContext null
        }
    }
    
    /**
     * 检查缓存是否有效
     */
    private fun isCacheValid(cached: MusicUrlCacheEntity, musicSources: List<Platform>): Boolean {
        // 检查缓存时间
        if (System.currentTimeMillis() - cached.createTime >= MUSIC_URL_CACHE_TIME) {
            return false
        }
        
        // 检查音源配置是否一致
        val cachedSources = try {
            if (cached.musicSources.isNotEmpty()) {
                json.decodeFromString<List<String>>(cached.musicSources)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
        
        val currentSources = musicSources.map { it.name }.sorted()
        if (cachedSources.sorted() != currentSources) {
            Log.d(TAG, "音源配置已变更，缓存失效")
            return false
        }
        
        return true
    }
    
    /**
     * 缓存音乐URL
     * @param songId 歌曲ID
     * @param result 解析结果
     * @param musicSources 音源配置
     */
    suspend fun setCachedMusicUrl(
        songId: Long,
        result: MusicParseResult,
        musicSources: List<Platform> = emptyList()
    ) {
        withContext(Dispatchers.IO) {
            try {
                val sourcesJson = json.encodeToString(musicSources.map { it.name })
                val entity = MusicUrlCacheEntity.fromMusicParseResult(
                    songId = songId,
                    result = result,
                    musicSources = sourcesJson
                )
                
                if (entity != null) {
                    musicUrlCacheDao.insert(entity)
                    Log.d(TAG, "缓存音乐URL成功: $songId")
                }
            } catch (error: Exception) {
                Log.e(TAG, "缓存音乐URL失败: ${error.message}")
            }
        }
    }
    
    /**
     * 检查是否在失败缓存期内
     * @param songId 歌曲ID
     * @param strategyName 策略名称
     * @return 是否在失败缓存期内
     */
    fun isInFailedCache(songId: Long, strategyName: String): Boolean {
        val cacheKey = "${songId}_$strategyName"
        val cachedTime = failedCacheMap[cacheKey]
        
        if (cachedTime != null && System.currentTimeMillis() - cachedTime < FAILED_CACHE_TIME) {
            Log.d(TAG, "策略 $strategyName 在失败缓存期内，跳过")
            return true
        }
        
        // 清理过期缓存
        if (cachedTime != null) {
            failedCacheMap.remove(cacheKey)
        }
        
        return false
    }
    
    /**
     * 添加失败缓存
     * @param songId 歌曲ID
     * @param strategyName 策略名称
     */
    fun addFailedCache(songId: Long, strategyName: String) {
        val cacheKey = "${songId}_$strategyName"
        failedCacheMap[cacheKey] = System.currentTimeMillis()
        Log.d(TAG, "添加失败缓存成功: $strategyName (缓存时间: ${FAILED_CACHE_TIME / 1000}秒)")
    }
    
    /**
     * 清除指定歌曲的失败缓存
     * @param songId 歌曲ID
     */
    fun clearFailedCache(songId: Long) {
        val keysToDelete = mutableListOf<String>()
        failedCacheMap.forEach { (key, _) ->
            if (key.startsWith("${songId}_")) {
                keysToDelete.add(key)
            }
        }
        keysToDelete.forEach { failedCacheMap.remove(it) }
        
        if (keysToDelete.isNotEmpty()) {
            Log.d(TAG, "清除歌曲 $songId 的失败缓存: ${keysToDelete.size} 项")
        }
    }
    
    /**
     * 清除指定歌曲的所有缓存
     * @param songId 歌曲ID
     */
    suspend fun clearMusicCache(songId: Long) {
        withContext(Dispatchers.IO) {
            try {
                // 清除URL缓存
                musicUrlCacheDao.deleteBySongId(songId)
                Log.d(TAG, "清除歌曲 $songId 的URL缓存")
                
                // 清除失败缓存
                clearFailedCache(songId)
            } catch (error: Exception) {
                Log.e(TAG, "清除缓存失败: ${error.message}")
            }
        }
    }
    
    /**
     * 清除所有过期缓存
     */
    suspend fun clearExpiredCache() {
        withContext(Dispatchers.IO) {
            try {
                val expireTime = System.currentTimeMillis() - MUSIC_URL_CACHE_TIME
                musicUrlCacheDao.clearExpired(expireTime)
                Log.d(TAG, "清除过期缓存成功")
            } catch (error: Exception) {
                Log.e(TAG, "清除过期缓存失败: ${error.message}")
            }
        }
    }
    
    /**
     * 清除所有缓存
     */
    suspend fun clearAllCache() {
        withContext(Dispatchers.IO) {
            try {
                musicUrlCacheDao.deleteAll()
                failedCacheMap.clear()
                Log.d(TAG, "清除所有缓存成功")
            } catch (error: Exception) {
                Log.e(TAG, "清除所有缓存失败: ${error.message}")
            }
        }
    }
    
    /**
     * 获取缓存统计信息
     */
    suspend fun getCacheStats(): CacheStats {
        return withContext(Dispatchers.IO) {
            try {
                val count = musicUrlCacheDao.getCount()
                val totalSize = musicUrlCacheDao.getTotalSize() ?: 0L
                CacheStats(
                    count = count,
                    totalSize = totalSize,
                    failedCacheCount = failedCacheMap.size
                )
            } catch (error: Exception) {
                Log.e(TAG, "获取缓存统计失败: ${error.message}")
                CacheStats(count = 0, totalSize = 0L, failedCacheCount = 0)
            }
        }
    }
    
    /**
     * 缓存统计信息
     */
    data class CacheStats(
        val count: Int,
        val totalSize: Long,
        val failedCacheCount: Int
    ) {
        /**
         * 获取总大小字符串
         */
        fun getTotalSizeString(): String {
            if (totalSize <= 0) return "0 B"
            
            val mb = totalSize / (1024.0 * 1024.0)
            return when {
                mb >= 1024 -> String.format("%.2f GB", mb / 1024)
                mb >= 1 -> String.format("%.2f MB", mb)
                else -> String.format("%.2f KB", totalSize / 1024.0)
            }
        }
    }
}