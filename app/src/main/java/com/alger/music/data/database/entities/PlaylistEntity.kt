package com.alger.music.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 播放列表实体
 */
@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val songIds: String, // JSON数组格式存储歌曲ID列表
    val createTime: Long,
    val updateTime: Long
)