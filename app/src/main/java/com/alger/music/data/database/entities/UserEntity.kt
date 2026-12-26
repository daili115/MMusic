package com.alger.music.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 用户信息实体
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val nickname: String?,
    val avatarUrl: String?,
    val cookie: String?,
    val token: String?,
    val loginTime: Long
)