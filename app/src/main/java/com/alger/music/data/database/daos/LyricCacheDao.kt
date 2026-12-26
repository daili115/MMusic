package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.LyricCacheEntity
import kotlinx.coroutines.flow.Flow

/**
 * 歌词缓存数据访问对象
 */
@Dao
interface LyricCacheDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lyricCache: LyricCacheEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lyricCaches: List<LyricCacheEntity>)
    
    @Delete
    suspend fun delete(lyricCache: LyricCacheEntity)
    
    @Query("DELETE FROM lyric_cache WHERE songId = :songId")
    suspend fun deleteBySongId(songId: String)
    
    @Query("SELECT * FROM lyric_cache WHERE songId = :songId")
    suspend fun getBySongId(songId: String): LyricCacheEntity?
    
    @Query("SELECT * FROM lyric_cache WHERE songId = :songId")
    fun getBySongIdFlow(songId: String): Flow<LyricCacheEntity?>
    
    @Query("SELECT * FROM lyric_cache ORDER BY createTime DESC")
    fun getAll(): Flow<List<LyricCacheEntity>>
    
    @Query("DELETE FROM lyric_cache WHERE createTime < :expireTime")
    suspend fun clearExpired(expireTime: Long)
    
    @Query("DELETE FROM lyric_cache")
    suspend fun deleteAll()
}