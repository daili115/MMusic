package com.alger.music.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 设置实体
 */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey
    val key: String,
    val value: String
)