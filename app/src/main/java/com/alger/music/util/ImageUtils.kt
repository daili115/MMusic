package com.alger.music.util

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.palette.graphics.Palette
import coil.request.ImageRequest
import kotlin.math.roundToInt

/**
 * 图片工具类
 * 提供图片URL处理、尺寸处理、颜色提取等功能
 */
object ImageUtils {

    /**
     * 图片尺寸参数映射
     */
    private val SIZE_PARAMS = mapOf(
        "100y100" to "?param=100y100",
        "200y200" to "?param=200y200",
        "300y300" to "?param=300y300",
        "500y500" to "?param=500y500",
        "800y800" to "?param=800y800"
    )

    /**
     * 获取带参数的图片URL
     * @param url 原始图片URL
     * @param size 尺寸参数，如 "500y500"
     * @return 处理后的URL
     */
    fun getImgUrl(url: String?, size: String = "500y500"): String {
        if (url.isNullOrEmpty()) return ""
        
        // 处理网易云音乐图片URL
        val sizeParam = SIZE_PARAMS[size] ?: "?param=500y500"
        
        // 如果URL已经包含参数，使用&连接
        return if (url.contains("?")) {
            "$url${sizeParam.replace("?", "&")}"
        } else {
            "$url$sizeParam"
        }
    }

    /**
     * 获取缩略图URL
     * @param url 原始图片URL
     * @return 缩略图URL (200x200)
     */
    fun getThumbnailUrl(url: String?): String {
        return getImgUrl(url, "200y200")
    }

    /**
     * 获取小图URL
     * @param url 原始图片URL
     * @return 小图URL (100x100)
     */
    fun getSmallImageUrl(url: String?): String {
        return getImgUrl(url, "100y100")
    }

    /**
     * 获取高清图片URL
     * @param url 原始图片URL
     * @return 高清图片URL (800x800)
     */
    fun getHighQualityImageUrl(url: String?): String {
        return getImgUrl(url, "800y800")
    }

    /**
     * 从Bitmap提取主要颜色
     * @param bitmap 图片Bitmap
     * @return 主要颜色的RGB值
     */
    fun extractPrimaryColor(bitmap: Bitmap): Int {
        val palette = Palette.from(bitmap).generate()
        return palette.getDominantColor(Color.TRANSPARENT)
    }

    /**
     * 从Bitmap提取鲜艳颜色
     * @param bitmap 图片Bitmap
     * @return 鲜艳颜色的RGB值
     */
    fun extractVibrantColor(bitmap: Bitmap): Int {
        val palette = Palette.from(bitmap).generate()
        return palette.getVibrantColor(Color.TRANSPARENT)
    }

    /**
     * 从Bitmap提取暗色调
     * @param bitmap 图片Bitmap
     * @return 暗色调的RGB值
     */
    fun extractDarkVibrantColor(bitmap: Bitmap): Int {
        val palette = Palette.from(bitmap).generate()
        return palette.getDarkVibrantColor(Color.TRANSPARENT)
    }

    /**
     * 从Bitmap提取亮色调
     * @param bitmap 图片Bitmap
     * @return 亮色调的RGB值
     */
    fun extractLightVibrantColor(bitmap: Bitmap): Int {
        val palette = Palette.from(bitmap).generate()
        return palette.getLightVibrantColor(Color.TRANSPARENT)
    }

    /**
     * 从Bitmap提取柔和颜色
     * @param bitmap 图片Bitmap
     * @return 柔和颜色的RGB值
     */
    fun extractMutedColor(bitmap: Bitmap): Int {
        val palette = Palette.from(bitmap).generate()
        return palette.getMutedColor(Color.TRANSPARENT)
    }

    /**
     * 从Bitmap提取背景色（用于渐变背景）
     * @param bitmap 图片Bitmap
     * @return 背景渐变色字符串
     */
    fun extractBackgroundColor(bitmap: Bitmap): String {
        val palette = Palette.from(bitmap)
            .maximumColorCount(16)
            .generate()
        
        val darkVibrant = palette.getDarkVibrantColor(Color.BLACK)
        val vibrant = palette.getVibrantColor(Color.BLACK)
        val lightVibrant = palette.getLightVibrantColor(Color.WHITE)
        
        // 生成渐变色CSS字符串
        return createGradientString(
            lightVibrant,
            vibrant,
            darkVibrant
        )
    }

    /**
     * 创建渐变色字符串
     * @param lightColor 亮色
     * @param midColor 中间色
     * @param darkColor 暗色
     * @return CSS渐变色字符串
     */
    fun createGradientString(lightColor: Int, midColor: Int, darkColor: Int): String {
        val lightRgb = colorToRgbString(lightColor)
        val midRgb = colorToRgbString(midColor)
        val darkRgb = colorToRgbString(darkColor)
        
        return "linear-gradient(to bottom, $lightRgb 0%, $midRgb 50%, $darkRgb 100%)"
    }

    /**
     * 将颜色值转换为RGB字符串
     * @param color 颜色值
     * @return RGB字符串，如 "rgb(255, 255, 255)"
     */
    fun colorToRgbString(color: Int): String {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        return "rgb($r, $g, $b)"
    }

    /**
     * 将颜色值转换为十六进制字符串
     * @param color 颜色值
     * @return 十六进制字符串，如 "#FFFFFF"
     */
    fun colorToHexString(color: Int): String {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        return String.format("#%02X%02X%02X", r, g, b)
    }

    /**
     * 计算颜色的亮度
     * @param color 颜色值
     * @return 亮度值 (0-255)
     */
    fun getColorBrightness(color: Int): Int {
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        // 使用标准亮度计算公式
        return (0.299 * r + 0.587 * g + 0.114 * b).roundToInt()
    }

    /**
     * 判断颜色是否为暗色
     * @param color 颜色值
     * @param threshold 阈值，默认128
     * @return 是否为暗色
     */
    fun isDarkColor(color: Int, threshold: Int = 128): Boolean {
        return getColorBrightness(color) < threshold
    }

    /**
     * 根据背景色获取合适的文字颜色
     * @param backgroundColor 背景颜色
     * @return 文字颜色（黑色或白色）
     */
    fun getTextColorForBackground(backgroundColor: Int): Int {
        return if (isDarkColor(backgroundColor)) {
            Color.WHITE
        } else {
            Color.BLACK
        }
    }

    /**
     * 获取背景色和主题色
     * @param bitmap 图片Bitmap
     * @return 包含背景色和主题色的Pair
     */
    fun extractImageColors(bitmap: Bitmap): Pair<String, String> {
        val backgroundColor = extractBackgroundColor(bitmap)
        val primaryColor = colorToHexString(extractPrimaryColor(bitmap))
        return Pair(backgroundColor, primaryColor)
    }

    /**
     * 调整颜色亮度
     * @param color 原始颜色
     * @param factor 亮度调整因子 (0-2)
     * @return 调整后的颜色
     */
    fun adjustBrightness(color: Int, factor: Float): Int {
        val r = (Color.red(color) * factor).roundToInt().coerceIn(0, 255)
        val g = (Color.green(color) * factor).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(color) * factor).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    /**
     * 混合两个颜色
     * @param color1 第一个颜色
     * @param color2 第二个颜色
     * @param ratio 混合比例 (0-1)
     * @return 混合后的颜色
     */
    fun blendColors(color1: Int, color2: Int, ratio: Float): Int {
        val inverseRatio = 1 - ratio
        val r = (Color.red(color1) * ratio + Color.red(color2) * inverseRatio).roundToInt()
        val g = (Color.green(color1) * ratio + Color.green(color2) * inverseRatio).roundToInt()
        val b = (Color.blue(color1) * ratio + Color.blue(color2) * inverseRatio).roundToInt()
        return Color.rgb(r, g, b)
    }

    /**
     * 预设歌词主题色配置
     */
    data class LyricThemeColor(
        val id: String,
        val name: String,
        val lightColor: Int,
        val darkColor: Int
    )

    /**
     * 预设歌词主题色列表
     */
    val PRESET_LYRIC_COLORS = listOf(
        LyricThemeColor("spotify-green", "Spotify Green", Color.parseColor("#1db954"), Color.parseColor("#1ed760")),
        LyricThemeColor("apple-blue", "Apple Blue", Color.parseColor("#007aff"), Color.parseColor("#0a84ff")),
        LyricThemeColor("youtube-red", "YouTube Red", Color.parseColor("#ff0000"), Color.parseColor("#ff4444")),
        LyricThemeColor("orange", "Vibrant Orange", Color.parseColor("#ff6b35"), Color.parseColor("#ff8c42")),
        LyricThemeColor("purple", "Mystic Purple", Color.parseColor("#8b5cf6"), Color.parseColor("#a78bfa")),
        LyricThemeColor("pink", "Cherry Pink", Color.parseColor("#ec4899"), Color.parseColor("#f472b6"))
    )

    /**
     * 获取默认高亮颜色
     * @param isDark 是否为暗色主题
     * @return 默认高亮颜色
     */
    fun getDefaultHighlightColor(isDark: Boolean = true): Int {
        val defaultColor = PRESET_LYRIC_COLORS[0]
        return if (isDark) defaultColor.darkColor else defaultColor.lightColor
    }

    /**
     * 根据ID获取预设颜色
     * @param colorId 颜色ID
     * @param isDark 是否为暗色主题
     * @return 颜色值
     */
    fun getPresetColorValue(colorId: String, isDark: Boolean = true): Int {
        val color = PRESET_LYRIC_COLORS.find { it.id == colorId }
        return if (color != null) {
            if (isDark) color.darkColor else color.lightColor
        } else {
            getDefaultHighlightColor(isDark)
        }
    }

    /**
     * 为特定主题优化颜色
     * @param color 原始颜色
     * @param isDark 是否为暗色主题
     * @return 优化后的颜色
     */
    fun optimizeColorForTheme(color: Int, isDark: Boolean): Int {
        val brightness = getColorBrightness(color)
        
        if (isDark) {
            // 暗色主题：增加亮度
            return if (brightness < 100) {
                adjustBrightness(color, 1.5f)
            } else {
                color
            }
        } else {
            // 亮色主题：适当降低亮度
            return if (brightness > 200) {
                adjustBrightness(color, 0.8f)
            } else {
                color
            }
        }
    }
}