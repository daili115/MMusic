package com.alger.music.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 下载记录实体
 */
@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey
    val id: String,
    val songId: String,
    val songName: String,
    val artistName: String?,
    val filePath: String,
    val fileSize: Long,
    val downloadTime: Long,
    val status: Int // 0: 下载中, 1: 已完成, 2: 失败, 3: 已暂停
)