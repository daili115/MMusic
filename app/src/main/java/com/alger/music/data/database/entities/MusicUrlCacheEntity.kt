package com.alger.music.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.alger.music.data.parser.MusicParseResult

/**
 * 音乐URL缓存实体
 */
@Entity(tableName = "music_url_cache")
data class MusicUrlCacheEntity(
    @PrimaryKey
    val songId: Long,
    val url: String,
    val br: Int = 320000,
    val size: Long = 0,
    val md5: String = "",
    val platform: String = "",
    val gain: Float = 0f,
    val source: String? = null,
    val quality: String? = null,
    val musicSources: String = "", // JSON格式的音源列表
    val createTime: Long = System.currentTimeMillis()
) {
    /**
     * 转换为MusicParseResult
     */
    fun toMusicParseResult(): MusicParseResult {
        return MusicParseResult(
            code = 200,
            message = "from cache",
            data = com.alger.music.data.parser.MusicParseData(
                url = url,
                br = br,
                size = size,
                md5 = md5,
                platform = platform,
                gain = gain,
                source = source,
                quality = quality
            )
        )
    }

    companion object {
        /**
         * 从MusicParseResult创建实体
         */
        fun fromMusicParseResult(
            songId: Long,
            result: MusicParseResult,
            musicSources: String = ""
        ): MusicUrlCacheEntity? {
            val data = result.data ?: return null
            return MusicUrlCacheEntity(
                songId = songId,
                url = data.url,
                br = data.br,
                size = data.size,
                md5 = data.md5,
                platform = data.platform,
                gain = data.gain,
                source = data.source,
                quality = data.quality,
                musicSources = musicSources,
                createTime = System.currentTimeMillis()
            )
        }
    }
}