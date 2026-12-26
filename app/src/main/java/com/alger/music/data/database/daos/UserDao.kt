package com.alger.music.data.database.daos

import androidx.room.*
import com.alger.music.data.database.entities.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * 用户数据访问对象
 */
@Dao
interface UserDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)
    
    @Update
    suspend fun update(user: UserEntity)
    
    @Delete
    suspend fun delete(user: UserEntity)
    
    @Query("DELETE FROM users WHERE userId = :userId")
    suspend fun deleteById(userId: String)
    
    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getById(userId: String): UserEntity?
    
    @Query("SELECT * FROM users WHERE userId = :userId")
    fun getByIdFlow(userId: String): Flow<UserEntity?>
    
    @Query("SELECT * FROM users ORDER BY loginTime DESC LIMIT 1")
    suspend fun getCurrent(): UserEntity?
    
    @Query("SELECT * FROM users ORDER BY loginTime DESC LIMIT 1")
    fun getCurrentFlow(): Flow<UserEntity?>
    
    @Query("SELECT * FROM users ORDER BY loginTime DESC")
    fun getAll(): Flow<List<UserEntity>>
    
    @Query("DELETE FROM users")
    suspend fun deleteAll()
}