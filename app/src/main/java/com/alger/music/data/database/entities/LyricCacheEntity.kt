package com.alger.music.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 歌词缓存实体
 */
@Entity(tableName = "lyric_cache")
data class LyricCacheEntity(
    @PrimaryKey
    val songId: String,
    val lyricData: String, // JSON格式存储歌词数据
    val createTime: Long
)