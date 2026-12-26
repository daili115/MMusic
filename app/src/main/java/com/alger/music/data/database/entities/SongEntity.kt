package com.alger.music.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 歌曲实体
 * 用于播放历史、收藏等功能
 */
@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val picUrl: String?,
    val artistNames: String?,
    val albumName: String?,
    val source: String,
    val playMusicUrl: String?,
    val duration: Long?,
    val playCount: Int = 0,
    val lastPlayTime: Long?,
    val isFavorite: Boolean = false
)