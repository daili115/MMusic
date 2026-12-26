package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.SettingsEntity
import kotlinx.coroutines.flow.Flow

/**
 * 设置数据访问对象
 */
@Dao
interface SettingsDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: SettingsEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(settings: List<SettingsEntity>)
    
    @Update
    suspend fun update(setting: SettingsEntity)
    
    @Delete
    suspend fun delete(setting: SettingsEntity)
    
    @Query("DELETE FROM settings WHERE `key` = :key")
    suspend fun deleteByKey(key: String)
    
    @Query("SELECT * FROM settings WHERE `key` = :key")
    suspend fun getByKey(key: String): SettingsEntity?
    
    @Query("SELECT * FROM settings WHERE `key` = :key")
    fun getByKeyFlow(key: String): Flow<SettingsEntity?>
    
    @Query("SELECT value FROM settings WHERE `key` = :key")
    suspend fun getValueByKey(key: String): String?
    
    @Query("SELECT value FROM settings WHERE `key` = :key")
    fun getValueByKeyFlow(key: String): Flow<String?>
    
    @Query("SELECT * FROM settings")
    fun getAll(): Flow<List<SettingsEntity>>
    
    @Query("SELECT * FROM settings")
    suspend fun getAllOnce(): List<SettingsEntity>
    
    @Query("DELETE FROM settings")
    suspend fun deleteAll()
}