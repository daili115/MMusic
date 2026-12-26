package com.alger.music.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * 时间工具类
 * 提供播放时间格式化、日期格式化、时间戳转换等功能
 */
object TimeUtils {

    /**
     * 格式化播放时间
     * @param milliseconds 毫秒数
     * @return 格式化的时间字符串 (mm:ss)
     */
    fun formatPlayTime(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    /**
     * 格式化播放时间（带小时）
     * @param milliseconds 毫秒数
     * @return 格式化的时间字符串 (HH:mm:ss 或 mm:ss)
     */
    fun formatPlayTimeWithHours(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    /**
     * 将时间字符串转换为毫秒数
     * @param timeString 时间字符串 (mm:ss 或 HH:mm:ss)
     * @return 毫秒数
     */
    fun parsePlayTimeToMillis(timeString: String): Long {
        val parts = timeString.split(":")
        
        return when (parts.size) {
            2 -> {
                // mm:ss 格式
                val minutes = parts[0].toIntOrNull() ?: 0
                val seconds = parts[1].toIntOrNull() ?: 0
                (minutes * 60 + seconds) * 1000L
            }
            3 -> {
                // HH:mm:ss 格式
                val hours = parts[0].toIntOrNull() ?: 0
                val minutes = parts[1].toIntOrNull() ?: 0
                val seconds = parts[2].toIntOrNull() ?: 0
                (hours * 3600 + minutes * 60 + seconds) * 1000L
            }
            else -> 0L
        }
    }

    /**
     * 格式化日期
     * @param timestamp 时间戳（毫秒）
     * @param pattern 格式模式，默认 "yyyy-MM-dd"
     * @return 格式化的日期字符串
     */
    fun formatDate(timestamp: Long, pattern: String = "yyyy-MM-dd"): String {
        val date = Date(timestamp)
        val format = SimpleDateFormat(pattern, Locale.getDefault())
        return format.format(date)
    }

    /**
     * 格式化日期和时间
     * @param timestamp 时间戳（毫秒）
     * @param pattern 格式模式，默认 "yyyy-MM-dd HH:mm:ss"
     * @return 格式化的日期时间字符串
     */
    fun formatDateTime(timestamp: Long, pattern: String = "yyyy-MM-dd HH:mm:ss"): String {
        return formatDate(timestamp, pattern)
    }

    /**
     * 格式化相对时间
     * @param timestamp 时间戳（毫秒）
     * @return 相对时间字符串，如 "刚刚"、"5分钟前"、"昨天"
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24
        
        return when {
            seconds < 60 -> "刚刚"
            minutes < 60 -> "${minutes}分钟前"
            hours < 24 -> "${hours}小时前"
            days == 1L -> "昨天"
            days < 7 -> "${days}天前"
            days < 30 -> "${days / 7}周前"
            days < 365 -> "${days / 30}个月前"
            else -> "${days / 365}年前"
        }
    }

    /**
     * 格式化友好日期
     * @param timestamp 时间戳（毫秒）
     * @return 友好日期字符串
     */
    fun formatFriendlyDate(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        
        val nowCalendar = Calendar.getInstance()
        
        val yearDiff = nowCalendar.get(Calendar.YEAR) - calendar.get(Calendar.YEAR)
        val monthDiff = nowCalendar.get(Calendar.MONTH) - calendar.get(Calendar.MONTH)
        val dayDiff = nowCalendar.get(Calendar.DAY_OF_MONTH) - calendar.get(Calendar.DAY_OF_MONTH)
        
        return when {
            yearDiff > 0 -> formatDate(timestamp, "yyyy年MM月dd日")
            monthDiff > 0 -> formatDate(timestamp, "MM月dd日")
            dayDiff == 0 -> "今天"
            dayDiff == 1 -> "昨天"
            dayDiff == 2 -> "前天"
            else -> formatDate(timestamp, "MM月dd日")
        }
    }

    /**
     * 获取当前时间戳（毫秒）
     * @return 当前时间戳
     */
    fun getCurrentTimestamp(): Long {
        return System.currentTimeMillis()
    }

    /**
     * 获取当前时间戳（秒）
     * @return 当前时间戳（秒）
     */
    fun getCurrentTimestampSeconds(): Long {
        return System.currentTimeMillis() / 1000
    }

    /**
     * 将秒转换为毫秒
     * @param seconds 秒数
     * @return 毫秒数
     */
    fun secondsToMillis(seconds: Long): Long {
        return seconds * 1000
    }

    /**
     * 将毫秒转换为秒
     * @param milliseconds 毫秒数
     * @return 秒数
     */
    fun millisToSeconds(milliseconds: Long): Long {
        return milliseconds / 1000
    }

    /**
     * 获取今日开始时间戳
     * @return 今日开始时间戳（00:00:00）
     */
    fun getTodayStartTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * 获取今日结束时间戳
     * @return 今日结束时间戳（23:59:59）
     */
    fun getTodayEndTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    /**
     * 获取本周开始时间戳
     * @return 本周开始时间戳（周一 00:00:00）
     */
    fun getWeekStartTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * 获取本月开始时间戳
     * @return 本月开始时间戳（1号 00:00:00）
     */
    fun getMonthStartTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * 判断是否为今天
     * @param timestamp 时间戳（毫秒）
     * @return 是否为今天
     */
    fun isToday(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        
        val nowCalendar = Calendar.getInstance()
        
        return calendar.get(Calendar.YEAR) == nowCalendar.get(Calendar.YEAR) &&
               calendar.get(Calendar.MONTH) == nowCalendar.get(Calendar.MONTH) &&
               calendar.get(Calendar.DAY_OF_MONTH) == nowCalendar.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * 判断是否为昨天
     * @param timestamp 时间戳（毫秒）
     * @return 是否为昨天
     */
    fun isYesterday(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        
        val yesterdayCalendar = Calendar.getInstance()
        yesterdayCalendar.add(Calendar.DAY_OF_MONTH, -1)
        
        return calendar.get(Calendar.YEAR) == yesterdayCalendar.get(Calendar.YEAR) &&
               calendar.get(Calendar.MONTH) == yesterdayCalendar.get(Calendar.MONTH) &&
               calendar.get(Calendar.DAY_OF_MONTH) == yesterdayCalendar.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * 判断是否为本周
     * @param timestamp 时间戳（毫秒）
     * @return 是否为本周
     */
    fun isThisWeek(timestamp: Long): Boolean {
        val weekStart = getWeekStartTimestamp()
        val weekEnd = weekStart + 7 * 24 * 60 * 60 * 1000
        return timestamp >= weekStart && timestamp < weekEnd
    }

    /**
     * 判断是否为本月
     * @param timestamp 时间戳（毫秒）
     * @return 是否为本月
     */
    fun isThisMonth(timestamp: Long): Boolean {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        
        val nowCalendar = Calendar.getInstance()
        
        return calendar.get(Calendar.YEAR) == nowCalendar.get(Calendar.YEAR) &&
               calendar.get(Calendar.MONTH) == nowCalendar.get(Calendar.MONTH)
    }

    /**
     * 格式化时长（用于下载进度等）
     * @param seconds 秒数
     * @return 格式化的时长字符串
     */
    fun formatDuration(seconds: Int): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        
        return when {
            hours > 0 -> String.format("%d小时%d分钟", hours, minutes)
            minutes > 0 -> String.format("%d分钟%d秒", minutes, secs)
            else -> String.format("%d秒", secs)
        }
    }

    /**
     * 格式化睡眠定时器时间
     * @param minutes 分钟数
     * @return 格式化的时间字符串
     */
    fun formatSleepTimerTime(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        
        return when {
            hours > 0 && mins > 0 -> "${hours}小时${mins}分钟"
            hours > 0 -> "${hours}小时"
            mins > 0 -> "${mins}分钟"
            else -> "已关闭"
        }
    }

    /**
     * 将日期字符串转换为时间戳
     * @param dateString 日期字符串
     * @param pattern 格式模式
     * @return 时间戳（毫秒），解析失败返回0
     */
    fun parseDateToTimestamp(dateString: String, pattern: String = "yyyy-MM-dd"): Long {
        return try {
            val format = SimpleDateFormat(pattern, Locale.getDefault())
            format.parse(dateString)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    /**
     * 获取年份
     * @param timestamp 时间戳（毫秒）
     * @return 年份
     */
    fun getYear(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.YEAR)
    }

    /**
     * 获取月份
     * @param timestamp 时间戳（毫秒）
     * @return 月份 (1-12)
     */
    fun getMonth(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.MONTH) + 1
    }

    /**
     * 获取日期
     * @param timestamp 时间戳（毫秒）
     * @return 日期 (1-31)
     */
    fun getDay(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * 获取小时
     * @param timestamp 时间戳（毫秒）
     * @return 小时 (0-23)
     */
    fun getHour(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.HOUR_OF_DAY)
    }

    /**
     * 获取分钟
     * @param timestamp 时间戳（毫秒）
     * @return 分钟 (0-59)
     */
    fun getMinute(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.MINUTE)
    }

    /**
     * 获取秒
     * @param timestamp 时间戳（毫秒）
     * @return 秒 (0-59)
     */
    fun getSecond(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.SECOND)
    }

    /**
     * 格式化发布时间（用于专辑、歌曲发布时间）
     * @param timestamp 时间戳（毫秒）
     * @return 格式化的发布时间字符串
     */
    fun formatPublishTime(timestamp: Long): String {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        return "${year}-${String.format("%02d", month)}-${String.format("%02d", day)}"
    }

    /**
     * 计算两个时间戳之间的天数差
     * @param timestamp1 时间戳1
     * @param timestamp2 时间戳2
     * @return 天数差
     */
    fun getDaysBetween(timestamp1: Long, timestamp2: Long): Int {
        val days1 = timestamp1 / (24 * 60 * 60 * 1000)
        val days2 = timestamp2 / (24 * 60 * 60 * 1000)
        return Math.abs((days2 - days1).toInt())
    }

    /**
     * 计算两个时间戳之间的毫秒差
     * @param timestamp1 时间戳1
     * @param timestamp2 时间戳2
     * @return 毫秒差
     */
    fun getMillisBetween(timestamp1: Long, timestamp2: Long): Long {
        return Math.abs(timestamp2 - timestamp1)
    }

    /**
     * 检查时间戳是否过期
     * @param expiredAt 过期时间戳
     * @return 是否已过期
     */
    fun isExpired(expiredAt: Long): Boolean {
        return System.currentTimeMillis() > expiredAt
    }

    /**
     * 检查URL是否即将过期（提前5分钟判断）
     * @param expiredAt 过期时间戳
     * @return 是否即将过期
     */
    fun isAboutToExpire(expiredAt: Long): Boolean {
        val fiveMinutesInMillis = 5 * 60 * 1000
        return System.currentTimeMillis() + fiveMinutesInMillis > expiredAt
    }
}