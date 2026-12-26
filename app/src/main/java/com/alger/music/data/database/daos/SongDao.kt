package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.SongEntity
import kotlinx.coroutines.flow.Flow

/**
 * 歌曲数据访问对象
 */
@Dao
interface SongDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(song: SongEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(songs: List<SongEntity>)
    
    @Update
    suspend fun update(song: SongEntity)
    
    @Delete
    suspend fun delete(song: SongEntity)
    
    @Query("DELETE FROM songs WHERE id = :songId")
    suspend fun deleteById(songId: String)
    
    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getById(songId: String): SongEntity?
    
    @Query("SELECT * FROM songs WHERE id = :songId")
    fun getByIdFlow(songId: String): Flow<SongEntity?>
    
    @Query("SELECT * FROM songs ORDER BY lastPlayTime DESC")
    fun getAll(): Flow<List<SongEntity>>
    
    @Query("SELECT * FROM songs WHERE isFavorite = 1 ORDER BY lastPlayTime DESC")
    fun getFavorites(): Flow<List<SongEntity>>
    
    @Query("SELECT * FROM songs WHERE lastPlayTime IS NOT NULL ORDER BY lastPlayTime DESC LIMIT :limit")
    fun getHistory(limit: Int = 50): Flow<List<SongEntity>>
    
    @Query("SELECT * FROM songs WHERE source = :source")
    fun getBySource(source: String): Flow<List<SongEntity>>
    
    @Query("UPDATE songs SET isFavorite = :isFavorite WHERE id = :songId")
    suspend fun updateFavoriteStatus(songId: String, isFavorite: Boolean)
    
    @Query("UPDATE songs SET playCount = playCount + 1, lastPlayTime = :lastPlayTime WHERE id = :songId")
    suspend fun incrementPlayCount(songId: String, lastPlayTime: Long)
    
    @Query("DELETE FROM songs")
    suspend fun deleteAll()
}