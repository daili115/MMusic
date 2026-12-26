package com.alger.music.util

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.MediaStore.Audio.Media
import com.alger.music.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 本地音乐扫描工具类
 * 提供扫描本地音乐文件、获取音乐元数据、添加到播放列表等功能
 */
object MediaStoreUtils {

    /**
     * 支持的音频格式
     */
    val SUPPORTED_AUDIO_FORMATS = arrayOf(
        ".mp3", ".flac", ".wav", ".ogg", ".m4a", ".aac", ".wma", ".ape"
    )

    /**
     * 本地音乐元数据
     */
    data class LocalMusicMeta(
        val id: Long,
        val title: String,
        val artist: String,
        val album: String,
        val duration: Long,
        val filePath: String,
        val fileSize: Long,
        val albumArtUri: Uri?,
        val mimeType: String?,
        val dateAdded: Long,
        val dateModified: Long
    )

    /**
     * 扫描结果
     */
    data class ScanResult(
        val songs: List<LocalMusicMeta>,
        val totalCount: Int,
        val scanTime: Long,
        val error: String? = null
    )

    /**
     * 扫描本地音乐文件
     * @param context 上下文
     * @param selection 查询条件
     * @param sortOrder 排序方式
     * @return 扫描结果
     */
    suspend fun scanLocalMusic(
        context: Context,
        selection: String? = null,
        sortOrder: String? = null
    ): ScanResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        try {
            val songs = mutableListOf<LocalMusicMeta>()
            val contentResolver = context.contentResolver
            
            // 构建查询
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                Media.EXTERNAL_CONTENT_URI
            }
            
            val projection = arrayOf(
                Media._ID,
                Media.TITLE,
                Media.ARTIST,
                Media.ALBUM,
                Media.DURATION,
                Media.DATA,
                Media.SIZE,
                Media.ALBUM_ID,
                Media.MIME_TYPE,
                Media.DATE_ADDED,
                Media.DATE_MODIFIED
            )
            
            // 默认查询条件：只查询音乐文件
            val defaultSelection = "${Media.IS_MUSIC} = 1"
            val finalSelection = if (selection != null) {
                "$defaultSelection AND $selection"
            } else {
                defaultSelection
            }
            
            // 默认排序：按添加时间降序
            val finalSortOrder = sortOrder ?: "${Media.DATE_ADDED} DESC"
            
            val cursor = contentResolver.query(
                uri,
                projection,
                finalSelection,
                null,
                finalSortOrder
            )
            
            cursor?.use {
                while (it.moveToNext()) {
                    val song = extractMusicMetadata(it)
                    songs.add(song)
                }
            }
            
            val scanTime = System.currentTimeMillis() - startTime
            
            ScanResult(
                songs = songs,
                totalCount = songs.size,
                scanTime = scanTime
            )
        } catch (e: Exception) {
            val scanTime = System.currentTimeMillis() - startTime
            ScanResult(
                songs = emptyList(),
                totalCount = 0,
                scanTime = scanTime,
                error = e.message ?: "扫描失败"
            )
        }
    }

    /**
     * 从Cursor提取音乐元数据
     * @param cursor Cursor
     * @return 音乐元数据
     */
    private fun extractMusicMetadata(cursor: Cursor): LocalMusicMeta {
        val idColumn = cursor.getColumnIndexOrThrow(Media._ID)
        val titleColumn = cursor.getColumnIndexOrThrow(Media.TITLE)
        val artistColumn = cursor.getColumnIndexOrThrow(Media.ARTIST)
        val albumColumn = cursor.getColumnIndexOrThrow(Media.ALBUM)
        val durationColumn = cursor.getColumnIndexOrThrow(Media.DURATION)
        val dataColumn = cursor.getColumnIndexOrThrow(Media.DATA)
        val sizeColumn = cursor.getColumnIndexOrThrow(Media.SIZE)
        val albumIdColumn = cursor.getColumnIndexOrThrow(Media.ALBUM_ID)
        val mimeTypeColumn = cursor.getColumnIndexOrThrow(Media.MIME_TYPE)
        val dateAddedColumn = cursor.getColumnIndexOrThrow(Media.DATE_ADDED)
        val dateModifiedColumn = cursor.getColumnIndexOrThrow(Media.DATE_MODIFIED)
        
        val id = cursor.getLong(idColumn)
        val title = cursor.getString(titleColumn) ?: "未知歌曲"
        val artist = cursor.getString(artistColumn) ?: "未知艺术家"
        val album = cursor.getString(albumColumn) ?: "未知专辑"
        val duration = cursor.getLong(durationColumn)
        val filePath = cursor.getString(dataColumn) ?: ""
        val fileSize = cursor.getLong(sizeColumn)
        val albumId = cursor.getLong(albumIdColumn)
        val mimeType = cursor.getString(mimeTypeColumn)
        val dateAdded = cursor.getLong(dateAddedColumn) * 1000 // 转换为毫秒
        val dateModified = cursor.getLong(dateModifiedColumn) * 1000 // 转换为毫秒
        
        // 构建专辑封面URI
        val albumArtUri = ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            albumId
        )
        
        return LocalMusicMeta(
            id = id,
            title = title,
            artist = artist,
            album = album,
            duration = duration,
            filePath = filePath,
            fileSize = fileSize,
            albumArtUri = albumArtUri,
            mimeType = mimeType,
            dateAdded = dateAdded,
            dateModified = dateModified
        )
    }

    /**
     * 将LocalMusicMeta转换为Song对象
     * @param meta 本地音乐元数据
     * @return Song对象
     */
    fun toSong(meta: LocalMusicMeta): Song {
        return Song(
            id = meta.id,
            name = meta.title,
            picUrl = meta.albumArtUri?.toString(),
            ar = listOf(
                com.alger.music.data.model.Artist(
                    name = meta.artist,
                    id = 0,
                    picId = 0,
                    img1v1Id = 0,
                    briefDesc = "",
                    picUrl = "",
                    img1v1Url = "",
                    albumSize = 0,
                    alias = emptyList(),
                    trans = "",
                    musicSize = 0,
                    topicPerson = 0
                )
            ),
            al = com.alger.music.data.model.Album(
                name = meta.album,
                id = 0,
                type = "",
                size = 0,
                picId = 0,
                blurPicUrl = "",
                companyId = 0,
                pic = 0,
                picUrl = meta.albumArtUri?.toString() ?: "",
                publishTime = 0,
                description = "",
                tags = "",
                company = "",
                briefDesc = "",
                artist = com.alger.music.data.model.Artist(
                    name = meta.artist,
                    id = 0,
                    picId = 0,
                    img1v1Id = 0,
                    briefDesc = "",
                    picUrl = "",
                    img1v1Url = "",
                    albumSize = 0,
                    alias = emptyList(),
                    trans = "",
                    musicSize = 0,
                    topicPerson = 0
                ),
                songs = emptyList(),
                alias = emptyList(),
                status = 0,
                copyrightId = 0,
                commentThreadId = "",
                artists = emptyList(),
                onSale = false
            ),
            playMusicUrl = "local://${meta.filePath}",
            duration = meta.duration,
            source = com.alger.music.data.model.Platform.NETEASE,
            createdAt = System.currentTimeMillis(),
            expiredAt = System.currentTimeMillis() + 365 * 24 * 60 * 60 * 1000 // 本地音乐URL不会过期
        )
    }

    /**
     * 批量转换为Song对象列表
     * @param metas 本地音乐元数据列表
     * @return Song对象列表
     */
    fun toSongList(metas: List<LocalMusicMeta>): List<Song> {
        return metas.map { toSong(it) }
    }

    /**
     * 根据ID获取单个音乐文件
     * @param context 上下文
     * @param songId 音乐ID
     * @return 音乐元数据，不存在返回null
     */
    suspend fun getMusicById(context: Context, songId: Long): LocalMusicMeta? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                Media.EXTERNAL_CONTENT_URI
            }
            
            val projection = arrayOf(
                Media._ID,
                Media.TITLE,
                Media.ARTIST,
                Media.ALBUM,
                Media.DURATION,
                Media.DATA,
                Media.SIZE,
                Media.ALBUM_ID,
                Media.MIME_TYPE,
                Media.DATE_ADDED,
                Media.DATE_MODIFIED
            )
            
            val selection = "${Media._ID} = ?"
            val selectionArgs = arrayOf(songId.toString())
            
            val cursor = contentResolver.query(
                uri,
                projection,
                selection,
                selectionArgs,
                null
            )
            
            cursor?.use {
                if (it.moveToFirst()) {
                    return@withContext extractMusicMetadata(it)
                }
            }
            
            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 根据路径获取音乐文件
     * @param context 上下文
     * @param filePath 文件路径
     * @return 音乐元数据，不存在返回null
     */
    suspend fun getMusicByPath(context: Context, filePath: String): LocalMusicMeta? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                Media.EXTERNAL_CONTENT_URI
            }
            
            val projection = arrayOf(
                Media._ID,
                Media.TITLE,
                Media.ARTIST,
                Media.ALBUM,
                Media.DURATION,
                Media.DATA,
                Media.SIZE,
                Media.ALBUM_ID,
                Media.MIME_TYPE,
                Media.DATE_ADDED,
                Media.DATE_MODIFIED
            )
            
            val selection = "${Media.DATA} = ?"
            val selectionArgs = arrayOf(filePath)
            
            val cursor = contentResolver.query(
                uri,
                projection,
                selection,
                selectionArgs,
                null
            )
            
            cursor?.use {
                if (it.moveToFirst()) {
                    return@withContext extractMusicMetadata(it)
                }
            }
            
            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 搜索本地音乐
     * @param context 上下文
     * @param keyword 搜索关键词
     * @return 搜索结果
     */
    suspend fun searchLocalMusic(context: Context, keyword: String): ScanResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        try {
            val songs = mutableListOf<LocalMusicMeta>()
            val contentResolver = context.contentResolver
            
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                Media.EXTERNAL_CONTENT_URI
            }
            
            val projection = arrayOf(
                Media._ID,
                Media.TITLE,
                Media.ARTIST,
                Media.ALBUM,
                Media.DURATION,
                Media.DATA,
                Media.SIZE,
                Media.ALBUM_ID,
                Media.MIME_TYPE,
                Media.DATE_ADDED,
                Media.DATE_MODIFIED
            )
            
            val selection = "${Media.IS_MUSIC} = 1 AND (${Media.TITLE} LIKE ? OR ${Media.ARTIST} LIKE ? OR ${Media.ALBUM} LIKE ?)"
            val selectionArgs = arrayOf("%$keyword%", "%$keyword%", "%$keyword%")
            val sortOrder = "${Media.DATE_ADDED} DESC"
            
            val cursor = contentResolver.query(
                uri,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )
            
            cursor?.use {
                while (it.moveToNext()) {
                    val song = extractMusicMetadata(it)
                    songs.add(song)
                }
            }
            
            val scanTime = System.currentTimeMillis() - startTime
            
            ScanResult(
                songs = songs,
                totalCount = songs.size,
                scanTime = scanTime
            )
        } catch (e: Exception) {
            val scanTime = System.currentTimeMillis() - startTime
            ScanResult(
                songs = emptyList(),
                totalCount = 0,
                scanTime = scanTime,
                error = e.message ?: "搜索失败"
            )
        }
    }

    /**
     * 按艺术家分组扫描
     * @param context 上下文
     * @return 艺术家分组结果
     */
    suspend fun scanByArtist(context: Context): Map<String, List<LocalMusicMeta>> = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        
        result.songs.groupBy { it.artist }
    }

    /**
     * 按专辑分组扫描
     * @param context 上下文
     * @return 专辑分组结果
     */
    suspend fun scanByAlbum(context: Context): Map<String, List<LocalMusicMeta>> = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        
        result.songs.groupBy { it.album }
    }

    /**
     * 获取所有艺术家列表
     * @param context 上下文
     * @return 艺术家列表
     */
    suspend fun getAllArtists(context: Context): List<String> = withContext(Dispatchers.IO) {
        val grouped = scanByArtist(context)
        grouped.keys.toList().sorted()
    }

    /**
     * 获取所有专辑列表
     * @param context 上下文
     * @return 专辑列表
     */
    suspend fun getAllAlbums(context: Context): List<String> = withContext(Dispatchers.IO) {
        val grouped = scanByAlbum(context)
        grouped.keys.toList().sorted()
    }

    /**
     * 获取指定艺术家的音乐列表
     * @param context 上下文
     * @param artist 艺术家名称
     * @return 音乐列表
     */
    suspend fun getMusicByArtist(context: Context, artist: String): List<LocalMusicMeta> = withContext(Dispatchers.IO) {
        val grouped = scanByArtist(context)
        grouped[artist] ?: emptyList()
    }

    /**
     * 获取指定专辑的音乐列表
     * @param context 上下文
     * @param album 专辑名称
     * @return 音乐列表
     */
    suspend fun getMusicByAlbum(context: Context, album: String): List<LocalMusicMeta> = withContext(Dispatchers.IO) {
        val grouped = scanByAlbum(context)
        grouped[album] ?: emptyList()
    }

    /**
     * 获取最近添加的音乐
     * @param context 上下文
     * @param limit 数量限制
     * @return 最近添加的音乐列表
     */
    suspend fun getRecentlyAddedMusic(context: Context, limit: Int = 50): List<LocalMusicMeta> = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(
            context,
            null,
            "${Media.DATE_ADDED} DESC LIMIT $limit"
        )
        
        result.songs
    }

    /**
     * 获取最近播放的音乐（按修改时间）
     * @param context 上下文
     * @param limit 数量限制
     * @return 最近播放的音乐列表
     */
    suspend fun getRecentlyPlayedMusic(context: Context, limit: Int = 50): List<LocalMusicMeta> = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(
            context,
            null,
            "${Media.DATE_MODIFIED} DESC LIMIT $limit"
        )
        
        result.songs
    }

    /**
     * 获取音乐总数
     * @param context 上下文
     * @return 音乐总数
     */
    suspend fun getMusicCount(context: Context): Int = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        result.totalCount
    }

    /**
     * 获取音乐总时长
     * @param context 上下文
     * @return 音乐总时长（毫秒）
     */
    suspend fun getTotalDuration(context: Context): Long = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        result.songs.sumOf { it.duration }
    }

    /**
     * 获取音乐总大小
     * @param context 上下文
     * @return 音乐总大小（字节）
     */
    suspend fun getTotalSize(context: Context): Long = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        result.songs.sumOf { it.fileSize }
    }

    /**
     * 获取音乐统计信息
     * @param context 上下文
     * @return 统计信息
     */
    suspend fun getMusicStatistics(context: Context): MusicStatistics = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        
        val totalDuration = result.songs.sumOf { it.duration }
        val totalSize = result.songs.sumOf { it.fileSize }
        val artistCount = result.songs.map { it.artist }.distinct().size
        val albumCount = result.songs.map { it.album }.distinct().size
        
        MusicStatistics(
            totalSongs = result.totalCount,
            totalDuration = totalDuration,
            totalSize = totalSize,
            artistCount = artistCount,
            albumCount = albumCount,
            averageDuration = if (result.totalCount > 0) totalDuration / result.totalCount else 0,
            averageSize = if (result.totalCount > 0) totalSize / result.totalCount else 0
        )
    }

    /**
     * 音乐统计信息
     */
    data class MusicStatistics(
        val totalSongs: Int,
        val totalDuration: Long,
        val totalSize: Long,
        val artistCount: Int,
        val albumCount: Int,
        val averageDuration: Long,
        val averageSize: Long
    )

    /**
     * 判断文件是否为支持的音频格式
     * @param filePath 文件路径
     * @return 是否为支持的格式
     */
    fun isSupportedAudioFormat(filePath: String): Boolean {
        val extension = filePath.substring(filePath.lastIndexOf('.')).lowercase()
        return SUPPORTED_AUDIO_FORMATS.contains(extension)
    }

    /**
     * 从文件名提取歌曲标题
     * @param filePath 文件路径
     * @return 歌曲标题
     */
    fun extractTitleFromFilename(filePath: String): String {
        val filename = filePath.substring(filePath.lastIndexOf('/') + 1)
        val dotIndex = filename.lastIndexOf('.')
        
        return if (dotIndex > 0) {
            filename.substring(0, dotIndex)
        } else {
            filename
        }
    }

    /**
     * 构建默认的本地音乐元数据
     * @param filePath 文件路径
     * @return 默认元数据
     */
    fun buildFallbackMeta(filePath: String): LocalMusicMeta {
        return LocalMusicMeta(
            id = System.currentTimeMillis(),
            title = extractTitleFromFilename(filePath),
            artist = "未知艺术家",
            album = "未知专辑",
            duration = 0,
            filePath = filePath,
            fileSize = FileUtils.getFileSize(filePath),
            albumArtUri = null,
            mimeType = null,
            dateAdded = System.currentTimeMillis(),
            dateModified = FileUtils.getFileModifiedTime(filePath)
        )
    }

    /**
     * 获取专辑封面URI
     * @param albumId 专辑ID
     * @return 专辑封面URI
     */
    fun getAlbumArtUri(albumId: Long): Uri {
        return ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            albumId
        )
    }

    /**
     * 获取音乐文件URI
     * @param songId 音乐ID
     * @return 音乐文件URI
     */
    fun getMusicUri(songId: Long): Uri {
        return ContentUris.withAppendedId(
            Media.EXTERNAL_CONTENT_URI,
            songId
        )
    }

    /**
     * 删除音乐文件（从MediaStore中移除）
     * @param context 上下文
     * @param songId 音乐ID
     * @return 是否删除成功
     */
    suspend fun deleteMusic(context: Context, songId: Long): Boolean = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val uri = getMusicUri(songId)
            
            val deletedRows = contentResolver.delete(uri, null, null)
            deletedRows > 0
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 批量删除音乐文件
     * @param context 上下文
     * @param songIds 音乐ID列表
     * @return 删除成功的数量
     */
    suspend fun deleteMusicBatch(context: Context, songIds: List<Long>): Int = withContext(Dispatchers.IO) {
        var deletedCount = 0
        
        for (songId in songIds) {
            if (deleteMusic(context, songId)) {
                deletedCount++
            }
        }
        
        deletedCount
    }

    /**
     * 检查音乐文件是否存在
     * @param context 上下文
     * @param songId 音乐ID
     * @return 是否存在
     */
    suspend fun musicExists(context: Context, songId: Long): Boolean = withContext(Dispatchers.IO) {
        getMusicById(context, songId) != null
    }

    /**
     * 检查音乐文件路径是否存在
     * @param filePath 文件路径
     * @return 是否存在
     */
    fun musicPathExists(filePath: String): Boolean {
        return FileUtils.fileExists(filePath)
    }

    /**
     * 获取音乐文件的MIME类型
     * @param filePath 文件路径
     * @return MIME类型
     */
    fun getMimeType(filePath: String): String {
        val extension = filePath.substring(filePath.lastIndexOf('.')).lowercase()
        
        return when (extension) {
            ".mp3" -> "audio/mpeg"
            ".flac" -> "audio/flac"
            ".wav" -> "audio/wav"
            ".ogg" -> "audio/ogg"
            ".m4a" -> "audio/mp4"
            ".aac" -> "audio/aac"
            ".wma" -> "audio/x-ms-wma"
            ".ape" -> "audio/x-ape"
            else -> "audio/*"
        }
    }

    /**
     * 扫描指定目录的音乐文件
     * @param context 上下文
     * @param directoryPath 目录路径
     * @return 扫描结果
     */
    suspend fun scanMusicInDirectory(context: Context, directoryPath: String): ScanResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        try {
            val songs = mutableListOf<LocalMusicMeta>()
            val contentResolver = context.contentResolver
            
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                Media.EXTERNAL_CONTENT_URI
            }
            
            val projection = arrayOf(
                Media._ID,
                Media.TITLE,
                Media.ARTIST,
                Media.ALBUM,
                Media.DURATION,
                Media.DATA,
                Media.SIZE,
                Media.ALBUM_ID,
                Media.MIME_TYPE,
                Media.DATE_ADDED,
                Media.DATE_MODIFIED
            )
            
            val selection = "${Media.IS_MUSIC} = 1 AND ${Media.DATA} LIKE ?"
            val selectionArgs = arrayOf("$directoryPath%")
            val sortOrder = "${Media.DATE_ADDED} DESC"
            
            val cursor = contentResolver.query(
                uri,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )
            
            cursor?.use {
                while (it.moveToNext()) {
                    val song = extractMusicMetadata(it)
                    songs.add(song)
                }
            }
            
            val scanTime = System.currentTimeMillis() - startTime
            
            ScanResult(
                songs = songs,
                totalCount = songs.size,
                scanTime = scanTime
            )
        } catch (e: Exception) {
            val scanTime = System.currentTimeMillis() - startTime
            ScanResult(
                songs = emptyList(),
                totalCount = 0,
                scanTime = scanTime,
                error = e.message ?: "扫描失败"
            )
        }
    }

    /**
     * 获取音乐文件格式统计
     * @param context 上下文
     * @return 格式统计
     */
    suspend fun getFormatStatistics(context: Context): Map<String, Int> = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        
        val formatCount = mutableMapOf<String, Int>()
        
        for (song in result.songs) {
            val extension = song.filePath.substring(song.filePath.lastIndexOf('.')).lowercase()
            val count = formatCount[extension] ?: 0
            formatCount[extension] = count + 1
        }
        
        formatCount
    }

    /**
     * 获取时长分布统计
     * @param context 上下文
     * @return 时长分布
     */
    suspend fun getDurationDistribution(context: Context): Map<String, Int> = withContext(Dispatchers.IO) {
        val result = scanLocalMusic(context)
        
        val distribution = mutableMapOf<String, Int>()
        
        for (song in result.songs) {
            val durationCategory = when {
                song.duration < 60 * 1000 -> "小于1分钟"
                song.duration < 3 * 60 * 1000 -> "1-3分钟"
                song.duration < 5 * 60 * 1000 -> "3-5分钟"
                song.duration < 10 * 60 * 1000 -> "5-10分钟"
                else -> "大于10分钟"
            }
            
            val count = distribution[durationCategory] ?: 0
            distribution[durationCategory] = count + 1
        }
        
        distribution
    }

    /**
     * 增量扫描（对比上次扫描结果）
     * @param context 上下文
     * @param lastScanTime 上次扫描时间
     * @return 新增的音乐列表
     */
    suspend fun incrementalScan(context: Context, lastScanTime: Long): List<LocalMusicMeta> = withContext(Dispatchers.IO) {
        val contentResolver = context.contentResolver
        
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            Media.EXTERNAL_CONTENT_URI
        }
        
        val projection = arrayOf(
            Media._ID,
            Media.TITLE,
            Media.ARTIST,
            Media.ALBUM,
            Media.DURATION,
            Media.DATA,
            Media.SIZE,
            Media.ALBUM_ID,
            Media.MIME_TYPE,
            Media.DATE_ADDED,
            Media.DATE_MODIFIED
        )
        
        val selection = "${Media.IS_MUSIC} = 1 AND ${Media.DATE_ADDED} > ?"
        val selectionArgs = arrayOf((lastScanTime / 1000).toString())
        val sortOrder = "${Media.DATE_ADDED} DESC"
        
        val cursor = contentResolver.query(
            uri,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )
        
        val newSongs = mutableListOf<LocalMusicMeta>()
        
        cursor?.use {
            while (it.moveToNext()) {
                val song = extractMusicMetadata(it)
                newSongs.add(song)
            }
        }
        
        newSongs
    }

    /**
     * 检查MediaStore是否有音乐数据
     * @param context 上下文
     * @return 是否有音乐数据
     */
    suspend fun hasMusicData(context: Context): Boolean = withContext(Dispatchers.IO) {
        val count = getMusicCount(context)
        count > 0
    }

    /**
     * 获取音乐扫描进度（用于大量音乐扫描）
     * @param context 上下文
     * @param totalEstimate 预估总数
     * @return 扫描进度回调
     */
    suspend fun scanWithProgress(
        context: Context,
        onProgress: (Int, Int) -> Unit
    ): ScanResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        
        try {
            val songs = mutableListOf<LocalMusicMeta>()
            val contentResolver = context.contentResolver
            
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                Media.EXTERNAL_CONTENT_URI
            }
            
            val projection = arrayOf(
                Media._ID,
                Media.TITLE,
                Media.ARTIST,
                Media.ALBUM,
                Media.DURATION,
                Media.DATA,
                Media.SIZE,
                Media.ALBUM_ID,
                Media.MIME_TYPE,
                Media.DATE_ADDED,
                Media.DATE_MODIFIED
            )
            
            val selection = "${Media.IS_MUSIC} = 1"
            val sortOrder = "${Media.DATE_ADDED} DESC"
            
            val cursor = contentResolver.query(
                uri,
                projection,
                selection,
                null,
                sortOrder
            )
            
            var count = 0
            
            cursor?.use {
                while (it.moveToNext()) {
                    val song = extractMusicMetadata(it)
                    songs.add(song)
                    count++
                    
                    // 每100首更新一次进度
                    if (count % 100 == 0) {
                        onProgress(count, -1) // -1表示总数未知
                    }
                }
            }
            
            // 最终进度
            onProgress(count, count)
            
            val scanTime = System.currentTimeMillis() - startTime
            
            ScanResult(
                songs = songs,
                totalCount = songs.size,
                scanTime = scanTime
            )
        } catch (e: Exception) {
            val scanTime = System.currentTimeMillis() - startTime
            ScanResult(
                songs = emptyList(),
                totalCount = 0,
                scanTime = scanTime,
                error = e.message ?: "扫描失败"
            )
        }
    }
}