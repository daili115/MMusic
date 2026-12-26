package com.alger.music.util

import android.content.Context
import android.os.Environment
import java.io.File
import java.text.DecimalFormat

/**
 * 文件工具类
 * 提供文件目录管理、文件名生成、文件大小格式化、缓存清理等功能
 */
object FileUtils {

    /**
     * 获取音乐保存目录
     * @param context 上下文
     * @return 音乐保存目录路径
     */
    fun getMusicSaveDirectory(context: Context): String {
        // 优先使用外部存储的Music目录
        val externalMusicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        val appMusicDir = File(externalMusicDir, "AlgerMusic")
        
        if (!appMusicDir.exists()) {
            appMusicDir.mkdirs()
        }
        
        return appMusicDir.absolutePath
    }

    /**
     * 获取应用私有音乐目录
     * @param context 上下文
     * @return 应用私有音乐目录路径
     */
    fun getAppPrivateMusicDirectory(context: Context): String {
        val musicDir = File(context.filesDir, "music")
        
        if (!musicDir.exists()) {
            musicDir.mkdirs()
        }
        
        return musicDir.absolutePath
    }

    /**
     * 获取下载目录
     * @param context 上下文
     * @return 下载目录路径
     */
    fun getDownloadDirectory(context: Context): String {
        val downloadDir = File(getMusicSaveDirectory(context), "downloads")
        
        if (!downloadDir.exists()) {
            downloadDir.mkdirs()
        }
        
        return downloadDir.absolutePath
    }

    /**
     * 获取缓存目录
     * @param context 上下文
     * @return 缓存目录路径
     */
    fun getCacheDirectory(context: Context): String {
        return context.cacheDir.absolutePath
    }

    /**
     * 获取歌词缓存目录
     * @param context 上下文
     * @return 歌词缓存目录路径
     */
    fun getLyricCacheDirectory(context: Context): String {
        val lyricCacheDir = File(getCacheDirectory(context), "lyrics")
        
        if (!lyricCacheDir.exists()) {
            lyricCacheDir.mkdirs()
        }
        
        return lyricCacheDir.absolutePath
    }

    /**
     * 获取图片缓存目录
     * @param context 上下文
     * @return 图片缓存目录路径
     */
    fun getImageCacheDirectory(context: Context): String {
        val imageCacheDir = File(getCacheDirectory(context), "images")
        
        if (!imageCacheDir.exists()) {
            imageCacheDir.mkdirs()
        }
        
        return imageCacheDir.absolutePath
    }

    /**
     * 获取临时文件目录
     * @param context 上下文
     * @return 临时文件目录路径
     */
    fun getTempDirectory(context: Context): String {
        val tempDir = File(getCacheDirectory(context), "temp")
        
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }
        
        return tempDir.absolutePath
    }

    /**
     * 生成音乐文件名
     * @param songName 歌曲名
     * @param artistName 歌手名
     * @param format 文件格式，默认 ".mp3"
     * @return 文件名
     */
    fun generateMusicFileName(songName: String, artistName: String, format: String = ".mp3"): String {
        // 清理非法字符
        val cleanSongName = sanitizeFileName(songName)
        val cleanArtistName = sanitizeFileName(artistName)
        
        return if (cleanArtistName.isNotEmpty()) {
            "${cleanArtistName} - ${cleanSongName}${format}"
        } else {
            "${cleanSongName}${format}"
        }
    }

    /**
     * 清理文件名中的非法字符
     * @param fileName 文件名
     * @return 清理后的文件名
     */
    fun sanitizeFileName(fileName: String): String {
        // Windows文件名非法字符: \ / : * ? " < > |
        val illegalChars = arrayOf("\\", "/", ":", "*", "?", "\"", "<", ">", "|")
        var result = fileName
        
        for (char in illegalChars) {
            result = result.replace(char, "_")
        }
        
        // 移除前后空格
        result = result.trim()
        
        // 限制文件名长度（Windows最大255字符）
        if (result.length > 200) {
            result = result.substring(0, 200)
        }
        
        return result
    }

    /**
     * 格式化文件大小
     * @param bytes 文件大小（字节）
     * @return 格式化的文件大小字符串
     */
    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        
        return DecimalFormat("#,##0.#").format(bytes / Math.pow(1024.0, digitGroups.toDouble())) + " " + units[digitGroups]
    }

    /**
     * 格式化文件大小（简洁格式）
     * @param bytes 文件大小（字节）
     * @return 格式化的文件大小字符串
     */
    fun formatFileSizeSimple(bytes: Long): String {
        if (bytes < 1024) {
            return "$bytes B"
        } else if (bytes < 1024 * 1024) {
            val kb = bytes / 1024
            return "$kb KB"
        } else if (bytes < 1024 * 1024 * 1024) {
            val mb = bytes / (1024 * 1024)
            return "$mb MB"
        } else {
            val gb = bytes / (1024 * 1024 * 1024)
            return "$gb GB"
        }
    }

    /**
     * 获取文件大小
     * @param filePath 文件路径
     * @return 文件大小（字节），文件不存在返回0
     */
    fun getFileSize(filePath: String): Long {
        val file = File(filePath)
        return if (file.exists()) file.length() else 0L
    }

    /**
     * 获取目录大小
     * @param directoryPath 目录路径
     * @return 目录大小（字节）
     */
    fun getDirectorySize(directoryPath: String): Long {
        val directory = File(directoryPath)
        return getDirectorySize(directory)
    }

    /**
     * 获取目录大小
     * @param directory 目录
     * @return 目录大小（字节）
     */
    fun getDirectorySize(directory: File): Long {
        if (!directory.exists() || !directory.isDirectory) {
            return 0L
        }
        
        var size = 0L
        val files = directory.listFiles()
        
        if (files != null) {
            for (file in files) {
                size += if (file.isDirectory) {
                    getDirectorySize(file)
                } else {
                    file.length()
                }
            }
        }
        
        return size
    }

    /**
     * 清理缓存
     * @param context 上下文
     * @return 清理的缓存大小（字节）
     */
    fun clearCache(context: Context): Long {
        val cacheDir = context.cacheDir
        return deleteDirectoryContents(cacheDir)
    }

    /**
     * 清理歌词缓存
     * @param context 上下文
     * @return 清理的缓存大小（字节）
     */
    fun clearLyricCache(context: Context): Long {
        val lyricCacheDir = File(getLyricCacheDirectory(context))
        return deleteDirectoryContents(lyricCacheDir)
    }

    /**
     * 清理图片缓存
     * @param context 上下文
     * @return 清理的缓存大小（字节）
     */
    fun clearImageCache(context: Context): Long {
        val imageCacheDir = File(getImageCacheDirectory(context))
        return deleteDirectoryContents(imageCacheDir)
    }

    /**
     * 清理临时文件
     * @param context 上下文
     * @return 清理的文件大小（字节）
     */
    fun clearTempFiles(context: Context): Long {
        val tempDir = File(getTempDirectory(context))
        return deleteDirectoryContents(tempDir)
    }

    /**
     * 删除目录内容（保留目录本身）
     * @param directory 目录
     * @return 删除的文件大小（字节）
     */
    fun deleteDirectoryContents(directory: File): Long {
        if (!directory.exists() || !directory.isDirectory) {
            return 0L
        }
        
        var deletedSize = 0L
        val files = directory.listFiles()
        
        if (files != null) {
            for (file in files) {
                deletedSize += if (file.isDirectory) {
                    val size = getDirectorySize(file)
                    file.deleteRecursively()
                    size
                } else {
                    val size = file.length()
                    file.delete()
                    size
                }
            }
        }
        
        return deletedSize
    }

    /**
     * 删除文件
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    fun deleteFile(filePath: String): Boolean {
        val file = File(filePath)
        return if (file.exists()) file.delete() else false
    }

    /**
     * 删除目录
     * @param directoryPath 目录路径
     * @return 是否删除成功
     */
    fun deleteDirectory(directoryPath: String): Boolean {
        val directory = File(directoryPath)
        return if (directory.exists() && directory.isDirectory) {
            directory.deleteRecursively()
        } else {
            false
        }
    }

    /**
     * 检查文件是否存在
     * @param filePath 文件路径
     * @return 是否存在
     */
    fun fileExists(filePath: String): Boolean {
        return File(filePath).exists()
    }

    /**
     * 检查目录是否存在
     * @param directoryPath 目录路径
     * @return 是否存在
     */
    fun directoryExists(directoryPath: String): Boolean {
        val file = File(directoryPath)
        return file.exists() && file.isDirectory
    }

    /**
     * 创建目录
     * @param directoryPath 目录路径
     * @return 是否创建成功
     */
    fun createDirectory(directoryPath: String): Boolean {
        val directory = File(directoryPath)
        return if (!directory.exists()) {
            directory.mkdirs()
        } else {
            true
        }
    }

    /**
     * 创建文件
     * @param filePath 文件路径
     * @return 是否创建成功
     */
    fun createFile(filePath: String): Boolean {
        val file = File(filePath)
        return if (!file.exists()) {
            // 确保父目录存在
            file.parentFile?.mkdirs()
            file.createNewFile()
        } else {
            true
        }
    }

    /**
     * 获取文件扩展名
     * @param filePath 文件路径
     * @return 扩展名（不含点号）
     */
    fun getFileExtension(filePath: String): String {
        val lastDotIndex = filePath.lastIndexOf('.')
        return if (lastDotIndex > 0 && lastDotIndex < filePath.length - 1) {
            filePath.substring(lastDotIndex + 1).lowercase()
        } else {
            ""
        }
    }

    /**
     * 获取文件名（不含扩展名）
     * @param filePath 文件路径
     * @return 文件名
     */
    fun getFileNameWithoutExtension(filePath: String): String {
        val fileName = File(filePath).name
        val lastDotIndex = fileName.lastIndexOf('.')
        return if (lastDotIndex > 0) {
            fileName.substring(0, lastDotIndex)
        } else {
            fileName
        }
    }

    /**
     * 获取文件名（含扩展名）
     * @param filePath 文件路径
     * @return 文件名
     */
    fun getFileName(filePath: String): String {
        return File(filePath).name
    }

    /**
     * 重命名文件
     * @param oldPath 旧文件路径
     * @param newPath 新文件路径
     * @return 是否重命名成功
     */
    fun renameFile(oldPath: String, newPath: String): Boolean {
        val oldFile = File(oldPath)
        val newFile = File(newPath)
        
        return if (oldFile.exists()) {
            oldFile.renameTo(newFile)
        } else {
            false
        }
    }

    /**
     * 复制文件
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @return 是否复制成功
     */
    fun copyFile(sourcePath: String, targetPath: String): Boolean {
        try {
            val sourceFile = File(sourcePath)
            val targetFile = File(targetPath)
            
            if (!sourceFile.exists()) return false
            
            // 确保目标目录存在
            targetFile.parentFile?.mkdirs()
            
            sourceFile.copyTo(targetFile, overwrite = true)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    /**
     * 移动文件
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @return 是否移动成功
     */
    fun moveFile(sourcePath: String, targetPath: String): Boolean {
        return if (copyFile(sourcePath, targetPath)) {
            deleteFile(sourcePath)
        } else {
            false
        }
    }

    /**
     * 获取文件修改时间
     * @param filePath 文件路径
     * @return 修改时间（毫秒），文件不存在返回0
     */
    fun getFileModifiedTime(filePath: String): Long {
        val file = File(filePath)
        return if (file.exists()) file.lastModified() else 0L
    }

    /**
     * 判断是否为音频文件
     * @param filePath 文件路径
     * @return 是否为音频文件
     */
    fun isAudioFile(filePath: String): Boolean {
        val extension = getFileExtension(filePath)
        val audioExtensions = arrayOf("mp3", "flac", "wav", "ogg", "m4a", "aac", "wma", "ape")
        return audioExtensions.contains(extension)
    }

    /**
     * 判断是否为歌词文件
     * @param filePath 文件路径
     * @return 是否为歌词文件
     */
    fun isLyricFile(filePath: String): Boolean {
        val extension = getFileExtension(filePath)
        val lyricExtensions = arrayOf("lrc", "krc", "qrc")
        return lyricExtensions.contains(extension)
    }

    /**
     * 获取可用的存储空间
     * @param path 路径
     * @return 可用空间（字节）
     */
    fun getAvailableStorageSpace(path: String): Long {
        val file = File(path)
        return if (file.exists()) {
            file.freeSpace
        } else {
            0L
        }
    }

    /**
     * 获取总存储空间
     * @param path 路径
     * @return 总空间（字节）
     */
    fun getTotalStorageSpace(path: String): Long {
        val file = File(path)
        return if (file.exists()) {
            file.totalSpace
        } else {
            0L
        }
    }

    /**
     * 检查是否有足够的存储空间
     * @param path 路径
     * @param requiredSize 需要的空间大小（字节）
     * @return 是否有足够空间
     */
    fun hasEnoughStorageSpace(path: String, requiredSize: Long): Boolean {
        val availableSpace = getAvailableStorageSpace(path)
        // 预留100MB空间
        val bufferSpace = 100 * 1024 * 1024L
        return availableSpace > requiredSize + bufferSpace
    }

    /**
     * 获取缓存大小
     * @param context 上下文
     * @return 缓存大小（字节）
     */
    fun getCacheSize(context: Context): Long {
        return getDirectorySize(context.cacheDir)
    }

    /**
     * 获取外部缓存大小
     * @param context 上下文
     * @return 外部缓存大小（字节），不存在返回0
     */
    fun getExternalCacheSize(context: Context): Long {
        val externalCacheDir = context.externalCacheDir
        return if (externalCacheDir != null) {
            getDirectorySize(externalCacheDir)
        } else {
            0L
        }
    }

    /**
     * 获取所有缓存大小（内部 + 外部）
     * @param context 上下文
     * @return 所有缓存大小（字节）
     */
    fun getTotalCacheSize(context: Context): Long {
        return getCacheSize(context) + getExternalCacheSize(context)
    }

    /**
     * 清理所有缓存（内部 + 外部）
     * @param context 上下文
     * @return 清理的缓存大小（字节）
     */
    fun clearAllCache(context: Context): Long {
        var clearedSize = clearCache(context)
        
        // 清理外部缓存
        val externalCacheDir = context.externalCacheDir
        if (externalCacheDir != null) {
            clearedSize += deleteDirectoryContents(externalCacheDir)
        }
        
        return clearedSize
    }
}