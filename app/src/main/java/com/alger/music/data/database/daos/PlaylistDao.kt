package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.PlaylistEntity
import kotlinx.coroutines.flow.Flow

/**
 * 播放列表数据访问对象
 */
@Dao
interface PlaylistDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: PlaylistEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(playlists: List<PlaylistEntity>)
    
    @Update
    suspend fun update(playlist: PlaylistEntity)
    
    @Delete
    suspend fun delete(playlist: PlaylistEntity)
    
    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deleteById(playlistId: String)
    
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    suspend fun getById(playlistId: String): PlaylistEntity?
    
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    fun getByIdFlow(playlistId: String): Flow<PlaylistEntity?>
    
    @Query("SELECT * FROM playlists ORDER BY updateTime DESC")
    fun getAll(): Flow<List<PlaylistEntity>>
    
    @Query("SELECT * FROM playlists WHERE name LIKE '%' || :keyword || '%' ORDER BY updateTime DESC")
    fun searchByName(keyword: String): Flow<List<PlaylistEntity>>
    
    @Query("UPDATE playlists SET songIds = :songIds, updateTime = :updateTime WHERE id = :playlistId")
    suspend fun updateSongIds(playlistId: String, songIds: String, updateTime: Long)
    
    @Query("DELETE FROM playlists")
    suspend fun deleteAll()
}