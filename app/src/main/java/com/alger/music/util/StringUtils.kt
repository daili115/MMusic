package com.alger.music.util

import com.alger.music.data.model.Song

/**
 * 字符串工具类
 * 提供歌手名拼接、歌曲名处理、搜索关键词处理等功能
 */
object StringUtils {

    /**
     * 拼接歌手名称
     * @param artists 歌手列表
     * @param separator 分隔符，默认 ", "
     * @return 拼接后的歌手名称字符串
     */
    fun joinArtistNames(artists: List<String>, separator: String = ", "): String {
        return artists.filter { it.isNotEmpty() }.joinToString(separator)
    }

    /**
     * 拼接歌手名称（从Song对象）
     * @param song 歌曲对象
     * @param separator 分隔符，默认 ", "
     * @return 拼接后的歌手名称字符串
     */
    fun joinArtistNames(song: Song, separator: String = ", "): String {
        return song.getArtistName()
    }

    /**
     * 拼接歌手名称（从歌手对象列表）
     * @param artists 歌手对象列表
     * @param separator 分隔符，默认 ", "
     * @return 拼接后的歌手名称字符串
     */
    fun joinArtistObjects(artists: List<com.alger.music.data.model.Artist>, separator: String = ", "): String {
        return artists.map { it.name }.filter { it.isNotEmpty() }.joinToString(separator)
    }

    /**
     * 处理歌曲名称
     * @param songName 歌曲名称
     * @param maxLength 最大长度，超过则截断
     * @return 处理后的歌曲名称
     */
    fun processSongName(songName: String, maxLength: Int = 50): String {
        // 移除多余空格
        var result = songName.trim()
        
        // 截断过长名称
        if (result.length > maxLength) {
            result = result.substring(0, maxLength) + "..."
        }
        
        return result
    }

    /**
     * 清理歌曲名称中的特殊标记
     * @param songName 歌曲名称
     * @return 清理后的歌曲名称
     */
    fun cleanSongName(songName: String): String {
        var result = songName
        
        // 移除括号内的内容（如 "(Live)"、"[MV]" 等）
        val bracketPatterns = listOf(
            Regex("\\s*\\([^)]*\\)"), // 圆括号
            Regex("\\s*\\[[^\\]]*\\]"), // 方括号
            Regex("\\s*【[^】]*】"), // 中文方括号
            Regex("\\s*（[^）]*）") // 中文圆括号
        )
        
        for (pattern in bracketPatterns) {
            result = result.replace(pattern, "")
        }
        
        // 移除常见标记
        val markers = listOf("Live", "MV", "MV版", "现场版", "完整版", "高清", "HD", "Official", "官方")
        for (marker in markers) {
            result = result.replace(marker, "", ignoreCase = true)
        }
        
        return result.trim()
    }

    /**
     * 提取歌曲名称中的括号内容
     * @param songName 歌曲名称
     * @return 括号内容列表
     */
    fun extractBracketContent(songName: String): List<String> {
        val results = mutableListOf<String>()
        
        // 提取圆括号内容
        val roundBracketPattern = Regex("\\(([^)]*)\\)")
        roundBracketPattern.findAll(songName).forEach { match ->
            results.add(match.groupValues[1])
        }
        
        // 提取方括号内容
        val squareBracketPattern = Regex("\\[([^\\]]*)\\]")
        squareBracketPattern.findAll(songName).forEach { match ->
            results.add(match.groupValues[1])
        }
        
        // 提取中文方括号内容
        val chineseSquareBracketPattern = Regex("【([^】]*)】")
        chineseSquareBracketPattern.findAll(songName).forEach { match ->
            results.add(match.groupValues[1])
        }
        
        // 提取中文圆括号内容
        val chineseRoundBracketPattern = Regex("（([^）]*)）")
        chineseRoundBracketPattern.findAll(songName).forEach { match ->
            results.add(match.groupValues[1])
        }
        
        return results
    }

    /**
     * 处理搜索关键词
     * @param keyword 搜索关键词
     * @return 处理后的关键词
     */
    fun processSearchKeyword(keyword: String): String {
        // 移除多余空格
        var result = keyword.trim()
        
        // 移除特殊字符（保留中文、英文、数字）
        result = result.replace(Regex("[^\\p{L}\\p{N}\\s]"), "")
        
        // 移除多余空格
        result = result.replace(Regex("\\s+"), " ").trim()
        
        return result
    }

    /**
     * 判断是否为空字符串
     * @param str 字符串
     * @return 是否为空
     */
    fun isEmpty(str: String?): Boolean {
        return str.isNullOrEmpty() || str.trim().isEmpty()
    }

    /**
     * 判断是否不为空字符串
     * @param str 字符串
     * @return 是否不为空
     */
    fun isNotEmpty(str: String?): Boolean {
        return !isEmpty(str)
    }

    /**
     * 获取字符串，如果为空则返回默认值
     * @param str 字符串
     * @param defaultValue 默认值
     * @return 字符串或默认值
     */
    fun getOrDefault(str: String?, defaultValue: String): String {
        return if (isEmpty(str)) defaultValue else str!!
    }

    /**
     * 截断字符串
     * @param str 字符串
     * @param maxLength 最大长度
     * @param suffix 后缀，默认 "..."
     * @return 截断后的字符串
     */
    fun truncate(str: String, maxLength: Int, suffix: String = "..."): String {
        return if (str.length <= maxLength) {
            str
        } else {
            str.substring(0, maxLength - suffix.length) + suffix
        }
    }

    /**
     * 判断字符串是否包含关键词（忽略大小写）
     * @param str 字符串
     * @param keyword 关键词
     * @return 是否包含
     */
    fun containsIgnoreCase(str: String, keyword: String): Boolean {
        return str.lowercase().contains(keyword.lowercase())
    }

    /**
     * 判断字符串是否匹配关键词（模糊匹配）
     * @param str 字符串
     * @param keyword 关键词
     * @return 是否匹配
     */
    fun fuzzyMatch(str: String, keyword: String): Boolean {
        if (keyword.isEmpty()) return true
        
        val lowerStr = str.lowercase()
        val lowerKeyword = keyword.lowercase()
        
        // 简单包含匹配
        if (lowerStr.contains(lowerKeyword)) return true
        
        // 分词匹配
        val keywordParts = lowerKeyword.split(" ")
        for (part in keywordParts) {
            if (part.isNotEmpty() && lowerStr.contains(part)) {
                return true
            }
        }
        
        return false
    }

    /**
     * 高亮关键词
     * @param str 字符串
     * @param keyword 关键词
     * @param highlightPrefix 高亮前缀标记
     * @param highlightSuffix 高亮后缀标记
     * @return 高亮后的字符串
     */
    fun highlightKeyword(
        str: String,
        keyword: String,
        highlightPrefix: String = "**",
        highlightSuffix: String = "**"
    ): String {
        if (keyword.isEmpty()) return str
        
        val lowerStr = str.lowercase()
        val lowerKeyword = keyword.lowercase()
        
        val index = lowerStr.indexOf(lowerKeyword)
        if (index == -1) return str
        
        return str.substring(0, index) + 
               highlightPrefix + 
               str.substring(index, index + keyword.length) + 
               highlightSuffix + 
               str.substring(index + keyword.length)
    }

    /**
     * 移除HTML标签
     * @param html HTML字符串
     * @return 纯文本字符串
     */
    fun removeHtmlTags(html: String): String {
        return html.replace(Regex("<[^>]*>"), "")
    }

    /**
     * 转义HTML特殊字符
     * @param str 字符串
     * @return 转义后的字符串
     */
    fun escapeHtml(str: String): String {
        return str
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    /**
     * 反转义HTML特殊字符
     * @param str 字符串
     * @return 反转义后的字符串
     */
    fun unescapeHtml(str: String): String {
        return str
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
    }

    /**
     * 格式化歌词显示（歌曲名 - 歌手名）
     * @param songName 歌曲名
     * @param artistName 歌手名
     * @return 格式化的字符串
     */
    fun formatSongDisplay(songName: String, artistName: String): String {
        val cleanName = processSongName(songName)
        val cleanArtist = artistName.trim()
        
        return if (cleanArtist.isNotEmpty()) {
            "$cleanName - $cleanArtist"
        } else {
            cleanName
        }
    }

    /**
     * 格式化歌词显示（从Song对象）
     * @param song 歌曲对象
     * @return 格式化的字符串
     */
    fun formatSongDisplay(song: Song): String {
        return formatSongDisplay(song.name, song.getArtistName())
    }

    /**
     * 格式化专辑信息（专辑名 - 歌手名）
     * @param albumName 专辑名
     * @param artistName 歌手名
     * @return 格式化的字符串
     */
    fun formatAlbumDisplay(albumName: String, artistName: String): String {
        val cleanAlbum = albumName.trim()
        val cleanArtist = artistName.trim()
        
        return if (cleanArtist.isNotEmpty()) {
            "$cleanAlbum - $cleanArtist"
        } else {
            cleanAlbum
        }
    }

    /**
     * 格式化播放列表显示
     * @param playlistName 播放列表名
     * @param songCount 歌曲数量
     * @return 格式化的字符串
     */
    fun formatPlaylistDisplay(playlistName: String, songCount: Int): String {
        return "$playlistName (${songCount}首)"
    }

    /**
     * 格式化下载状态
     * @param downloadedSize 已下载大小
     * @param totalSize 总大小
     * @return 格式化的字符串
     */
    fun formatDownloadProgress(downloadedSize: Long, totalSize: Long): String {
        val downloadedStr = FileUtils.formatFileSizeSimple(downloadedSize)
        val totalStr = FileUtils.formatFileSizeSimple(totalSize)
        val percentage = if (totalSize > 0) {
            (downloadedSize * 100 / totalSize)
        } else {
            0
        }
        return "$downloadedStr / $totalStr ($percentage%)"
    }

    /**
     * 验证URL格式
     * @param url URL字符串
     * @return 是否为有效URL
     */
    fun isValidUrl(url: String?): Boolean {
        if (url.isNullOrEmpty()) return false
        
        val urlPattern = Regex("^(https?|ftp|file)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]")
        return urlPattern.matches(url)
    }

    /**
     * 验证邮箱格式
     * @param email 邮箱字符串
     * @return 是否为有效邮箱
     */
    fun isValidEmail(email: String?): Boolean {
        if (email.isNullOrEmpty()) return false
        
        val emailPattern = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
        return emailPattern.matches(email)
    }

    /**
     * 验证手机号格式（中国）
     * @param phone 手机号字符串
     * @return 是否为有效手机号
     */
    fun isValidPhone(phone: String?): Boolean {
        if (phone.isNullOrEmpty()) return false
        
        val phonePattern = Regex("^1[3-9]\\d{9}$")
        return phonePattern.matches(phone)
    }

    /**
     * 生成唯一ID
     * @return 唯一ID字符串
     */
    fun generateUniqueId(): String {
        return System.currentTimeMillis().toString() + "_" + (Math.random() * 10000).toInt()
    }

    /**
     * 生成歌曲唯一ID（基于歌曲名和歌手名）
     * @param songName 歌曲名
     * @param artistName 歌手名
     * @return 唯一ID字符串
     */
    fun generateSongId(songName: String, artistName: String): String {
        val combined = "${songName}_${artistName}"
        return combined.hashCode().toString()
    }

    /**
     * 首字母大写
     * @param str 字符串
     * @return 首字母大写的字符串
     */
    fun capitalize(str: String): String {
        if (str.isEmpty()) return str
        
        return str[0].uppercase() + str.substring(1)
    }

    /**
     * 首字母小写
     * @param str 字符串
     * @return 首字母小写的字符串
     */
    fun decapitalize(str: String): String {
        if (str.isEmpty()) return str
        
        return str[0].lowercase() + str.substring(1)
    }

    /**
     * 计算字符串相似度（Levenshtein距离）
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 相似度 (0-1)
     */
    fun calculateSimilarity(str1: String, str2: String): Double {
        if (str1 == str2) return 1.0
        if (str1.isEmpty() || str2.isEmpty()) return 0.0
        
        val matrix = Array(str1.length + 1) { IntArray(str2.length + 1) }
        
        for (i in 0..str1.length) matrix[i][0] = i
        for (j in 0..str2.length) matrix[0][j] = j
        
        for (i in 1..str1.length) {
            for (j in 1..str2.length) {
                val cost = if (str1[i - 1] == str2[j - 1]) 0 else 1
                matrix[i][j] = minOf(
                    matrix[i - 1][j] + 1,
                    matrix[i][j - 1] + 1,
                    matrix[i - 1][j - 1] + cost
                )
            }
        }
        
        val maxLength = maxOf(str1.length, str2.length)
        return 1.0 - matrix[str1.length][str2.length] / maxLength.toDouble()
    }

    /**
     * 判断字符串是否为数字
     * @param str 字符串
     * @return 是否为数字
     */
    fun isNumeric(str: String): Boolean {
        return str.matches(Regex("-?\\d+(\\.\\d+)?"))
    }

    /**
     * 判断字符串是否为整数
     * @param str 字符串
     * @return 是否为整数
     */
    fun isInteger(str: String): Boolean {
        return str.matches(Regex("-?\\d+"))
    }

    /**
     * 将字符串转换为整数，失败返回默认值
     * @param str 字符串
     * @param defaultValue 默认值
     * @return 整数值
     */
    fun toInt(str: String?, defaultValue: Int = 0): Int {
        return try {
            str?.toInt() ?: defaultValue
        } catch (e: NumberFormatException) {
            defaultValue
        }
    }

    /**
     * 将字符串转换为长整数，失败返回默认值
     * @param str 字符串
     * @param defaultValue 默认值
     * @return 长整数值
     */
    fun toLong(str: String?, defaultValue: Long = 0L): Long {
        return try {
            str?.toLong() ?: defaultValue
        } catch (e: NumberFormatException) {
            defaultValue
        }
    }

    /**
     * 将字符串转换为浮点数，失败返回默认值
     * @param str 字符串
     * @param defaultValue 默认值
     * @return 浮点数值
     */
    fun toFloat(str: String?, defaultValue: Float = 0f): Float {
        return try {
            str?.toFloat() ?: defaultValue
        } catch (e: NumberFormatException) {
            defaultValue
        }
    }

    /**
     * 将字符串转换为双精度浮点数，失败返回默认值
     * @param str 字符串
     * @param defaultValue 默认值
     * @return 双精度浮点数值
     */
    fun toDouble(str: String?, defaultValue: Double = 0.0): Double {
        return try {
            str?.toDouble() ?: defaultValue
        } catch (e: NumberFormatException) {
            defaultValue
        }
    }

    /**
     * 格式化数字（添加千分位）
     * @param number 数字
     * @return 格式化的字符串
     */
    fun formatNumber(number: Long): String {
        return String.format("%,d", number)
    }

    /**
     * 格式化数字（添加千分位）
     * @param number 数字
     * @return 格式化的字符串
     */
    fun formatNumber(number: Int): String {
        return String.format("%,d", number)
    }

    /**
     * 格式化播放次数
     * @param count 播放次数
     * @return 格式化的字符串
     */
    fun formatPlayCount(count: Int): String {
        return when {
            count < 1000 -> count.toString()
            count < 10000 -> "${count / 1000}千"
            count < 100000000 -> "${count / 10000}万"
            else -> "${count / 100000000}亿"
        }
    }

    /**
     * 格式化播放次数
     * @param count 播放次数
     * @return 格式化的字符串
     */
    fun formatPlayCount(count: Long): String {
        return when {
            count < 1000 -> count.toString()
            count < 10000 -> "${count / 1000}千"
            count < 100000000 -> "${count / 10000}万"
            else -> "${count / 100000000}亿"
        }
    }
}