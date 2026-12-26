package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.DownloadEntity
import kotlinx.coroutines.flow.Flow

/**
 * 下载数据访问对象
 */
@Dao
interface DownloadDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(downloads: List<DownloadEntity>)
    
    @Update
    suspend fun update(download: DownloadEntity)
    
    @Delete
    suspend fun delete(download: DownloadEntity)
    
    @Query("DELETE FROM downloads WHERE id = :downloadId")
    suspend fun deleteById(downloadId: String)
    
    @Query("DELETE FROM downloads WHERE songId = :songId")
    suspend fun deleteBySongId(songId: String)
    
    @Query("SELECT * FROM downloads WHERE id = :downloadId")
    suspend fun getById(downloadId: String): DownloadEntity?
    
    @Query("SELECT * FROM downloads WHERE id = :downloadId")
    fun getByIdFlow(downloadId: String): Flow<DownloadEntity?>
    
    @Query("SELECT * FROM downloads WHERE songId = :songId")
    suspend fun getBySongId(songId: String): DownloadEntity?
    
    @Query("SELECT * FROM downloads ORDER BY downloadTime DESC")
    fun getAll(): Flow<List<DownloadEntity>>
    
    @Query("SELECT * FROM downloads WHERE status = :status ORDER BY downloadTime DESC")
    fun getByStatus(status: Int): Flow<List<DownloadEntity>>
    
    @Query("SELECT * FROM downloads WHERE status IN (:statuses) ORDER BY downloadTime DESC")
    fun getByStatuses(statuses: List<Int>): Flow<List<DownloadEntity>>
    
    @Query("UPDATE downloads SET status = :status WHERE id = :downloadId")
    suspend fun updateStatus(downloadId: String, status: Int)
    
    @Query("DELETE FROM downloads")
    suspend fun deleteAll()
}