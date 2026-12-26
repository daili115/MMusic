package com.alger.music.player.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 歌曲数据模型
 * 
 * @param id 歌曲唯一标识
 * @param title 歌曲标题
 * @param artist 艺术家
 * @param album 专辑名称
 * @param duration 时长（毫秒）
 * @param url 播放地址
 * @param coverUrl 封面图片地址
 * @param lyricUrl 歌词地址
 * @param source 来源平台
 * @param sourceId 来源平台歌曲ID
 * @param quality 音质
 * @param size 文件大小（字节）
 * @param format 格式
 * @param addedTime 添加时间
 * @param playCount 播放次数
 * @param isFavorite 是否收藏
 * @param isLocal 是否本地歌曲
 * @param localPath 本地路径
 */
@Parcelize
data class Song(
    val id: String,
    val title: String,
    val artist: String? = null,
    val artistId: String? = null,
    val album: String? = null,
    val duration: Long = 0L,
    val url: String? = null,
    val coverUrl: String? = null,
    val lyricUrl: String? = null,
    val source: String? = null,
    val sourceId: String? = null,
    val quality: String? = null,
    val size: Long = 0L,
    val format: String? = null,
    val addedTime: Long = System.currentTimeMillis(),
    val playCount: Int = 0,
    val isFavorite: Boolean = false,
    val isLocal: Boolean = false,
    val localPath: String? = null
) : Parcelable {

    /**
     * 格式化的时长 (mm:ss)
     */
    val formattedDuration: String
        get() {
            val totalSeconds = duration / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return String.format("%02d:%02d", minutes, seconds)
        }

    /**
     * 格式化的文件大小
     */
    val formattedSize: String
        get() {
            return when {
                size < 1024 -> "${size}B"
                size < 1024 * 1024 -> String.format("%.1fKB", size / 1024.0)
                size < 1024 * 1024 * 1024 -> String.format("%.1fMB", size / (1024.0 * 1024))
                else -> String.format("%.1fGB", size / (1024.0 * 1024 * 1024))
            }
        }

    /**
     * 显示名称（优先显示标题，其次显示文件名）
     */
    val displayName: String
        get() = if (title.isNotEmpty()) {
            title
        } else {
            localPath?.substringAfterLast('/') ?: "未知歌曲"
        }

    /**
     * 艺术家和专辑信息
     */
    val artistAlbum: String
        get() = buildString {
            if (!artist.isNullOrBlank()) {
                append(artist)
            }
            if (!album.isNullOrBlank()) {
                if (isNotEmpty()) append(" - ")
                append(album)
            }
        }

    /**
     * 增加播放次数
     */
    fun incrementPlayCount(): Song {
        return copy(playCount = playCount + 1)
    }

    /**
     * 切换收藏状态
     */
    fun toggleFavorite(): Song {
        return copy(isFavorite = !isFavorite)
    }

    /**
     * Builder模式
     */
    class Builder {
        private var id: String = ""
        private var title: String = ""
        private var artist: String? = null
        private var artistId: String? = null
        private var album: String? = null
        private var duration: Long = 0L
        private var url: String? = null
        private var coverUrl: String? = null
        private var lyricUrl: String? = null
        private var source: String? = null
        private var sourceId: String? = null
        private var quality: String? = null
        private var size: Long = 0L
        private var format: String? = null
        private var addedTime: Long = System.currentTimeMillis()
        private var playCount: Int = 0
        private var isFavorite: Boolean = false
        private var isLocal: Boolean = false
        private var localPath: String? = null

        fun id(id: String) = apply { this.id = id }
        fun title(title: String) = apply { this.title = title }
        fun artist(artist: String?) = apply { this.artist = artist }
        fun artistId(artistId: String?) = apply { this.artistId = artistId }
        fun album(album: String?) = apply { this.album = album }
        fun duration(duration: Long) = apply { this.duration = duration }
        fun url(url: String?) = apply { this.url = url }
        fun coverUrl(coverUrl: String?) = apply { this.coverUrl = coverUrl }
        fun lyricUrl(lyricUrl: String?) = apply { this.lyricUrl = lyricUrl }
        fun source(source: String?) = apply { this.source = source }
        fun sourceId(sourceId: String?) = apply { this.sourceId = sourceId }
        fun quality(quality: String?) = apply { this.quality = quality }
        fun size(size: Long) = apply { this.size = size }
        fun format(format: String?) = apply { this.format = format }
        fun addedTime(addedTime: Long) = apply { this.addedTime = addedTime }
        fun playCount(playCount: Int) = apply { this.playCount = playCount }
        fun isFavorite(isFavorite: Boolean) = apply { this.isFavorite = isFavorite }
        fun isLocal(isLocal: Boolean) = apply { this.isLocal = isLocal }
        fun localPath(localPath: String?) = apply { this.localPath = localPath }

        fun build() = Song(
            id = id,
            title = title,
            artist = artist,
            artistId = artistId,
            album = album,
            duration = duration,
            url = url,
            coverUrl = coverUrl,
            lyricUrl = lyricUrl,
            source = source,
            sourceId = sourceId,
            quality = quality,
            size = size,
            format = format,
            addedTime = addedTime,
            playCount = playCount,
            isFavorite = isFavorite,
            isLocal = isLocal,
            localPath = localPath
        )
    }
}