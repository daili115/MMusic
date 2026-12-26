package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 搜索历史数据访问对象
 */
@Dao
interface SearchHistoryDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(searchHistory: SearchHistoryEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(searchHistories: List<SearchHistoryEntity>)
    
    @Delete
    suspend fun delete(searchHistory: SearchHistoryEntity)
    
    @Query("DELETE FROM search_history WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    @Query("DELETE FROM search_history WHERE keyword = :keyword")
    suspend fun deleteByKeyword(keyword: String)
    
    @Query("SELECT * FROM search_history ORDER BY searchTime DESC")
    fun getAll(): Flow<List<SearchHistoryEntity>>
    
    @Query("SELECT * FROM search_history ORDER BY searchTime DESC LIMIT :limit")
    fun getRecent(limit: Int = 20): Flow<List<SearchHistoryEntity>>
    
    @Query("SELECT * FROM search_history WHERE keyword LIKE '%' || :keyword || '%' ORDER BY searchTime DESC")
    fun searchByKeyword(keyword: String): Flow<List<SearchHistoryEntity>>
    
    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}