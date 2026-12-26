package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.MusicUrlCacheEntity
import kotlinx.coroutines.flow.Flow

/**
 * 音乐URL缓存数据访问对象
 */
@Dao
interface MusicUrlCacheDao {
    
    /**
     * 插入或更新缓存
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: MusicUrlCacheEntity)
    
    /**
     * 批量插入或更新缓存
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(caches: List<MusicUrlCacheEntity>)
    
    /**
     * 删除缓存
     */
    @Delete
    suspend fun delete(cache: MusicUrlCacheEntity)
    
    /**
     * 根据歌曲ID删除缓存
     */
    @Query("DELETE FROM music_url_cache WHERE songId = :songId")
    suspend fun deleteBySongId(songId: Long)
    
    /**
     * 根据歌曲ID获取缓存
     */
    @Query("SELECT * FROM music_url_cache WHERE songId = :songId")
    suspend fun getBySongId(songId: Long): MusicUrlCacheEntity?
    
    /**
     * 根据歌曲ID获取缓存（Flow）
     */
    @Query("SELECT * FROM music_url_cache WHERE songId = :songId")
    fun getBySongIdFlow(songId: Long): Flow<MusicUrlCacheEntity?>
    
    /**
     * 获取所有缓存
     */
    @Query("SELECT * FROM music_url_cache ORDER BY createTime DESC")
    fun getAll(): Flow<List<MusicUrlCacheEntity>>
    
    /**
     * 清除过期缓存
     */
    @Query("DELETE FROM music_url_cache WHERE createTime < :expireTime")
    suspend fun clearExpired(expireTime: Long)
    
    /**
     * 清除所有缓存
     */
    @Query("DELETE FROM music_url_cache")
    suspend fun deleteAll()
    
    /**
     * 获取缓存数量
     */
    @Query("SELECT COUNT(*) FROM music_url_cache")
    suspend fun getCount(): Int
    
    /**
     * 获取缓存总大小
     */
    @Query("SELECT SUM(size) FROM music_url_cache")
    suspend fun getTotalSize(): Long?
}