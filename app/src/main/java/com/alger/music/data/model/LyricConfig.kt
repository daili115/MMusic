package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 歌词主题
 */
@Serializable
enum class LyricTheme {
    DEFAULT,
    LIGHT,
    DARK
}

/**
 * 移动端布局模式
 */
@Serializable
enum class MobileLayout {
    DEFAULT,
    IOS,
    ANDROID
}

/**
 * 移动端封面样式
 */
@Serializable
enum class MobileCoverStyle {
    RECORD,
    SQUARE,
    FULL
}

/**
 * 背景模式
 */
@Serializable
enum class BackgroundMode {
    SOLID,
    GRADIENT,
    IMAGE,
    CSS
}

/**
 * 翻译引擎
 */
@Serializable
enum class TranslationEngine {
    NONE,
    OPENCC
}

/**
 * 渐变颜色配置
 */
@Parcelize
@Serializable
data class GradientColors(
    val colors: List<String> = listOf("#1a1a1a", "#000000"),
    val direction: String = "to bottom"
) : Parcelable

/**
 * 歌词配置
 */
@Parcelize
@Serializable
data class LyricConfig(
    val hideCover: Boolean = false,
    val centerLyrics: Boolean = false,
    val fontSize: Int = 22,
    val letterSpacing: Float = 0f,
    val fontWeight: Int = 500,
    val lineHeight: Float = 2f,
    val showTranslation: Boolean = true,
    val theme: LyricTheme = LyricTheme.DEFAULT,
    val hidePlayBar: Boolean = true,
    val hideMiniPlayBar: Boolean = false,
    val hideLyrics: Boolean = false,
    val pureModeEnabled: Boolean = false,
    val contentWidth: Int = 75,
    val mobileLayout: MobileLayout = MobileLayout.IOS,
    val mobileCoverStyle: MobileCoverStyle = MobileCoverStyle.FULL,
    val mobileShowLyricLines: Int = 3,
    val translationEngine: TranslationEngine = TranslationEngine.NONE,
    val useCustomBackground: Boolean = false,
    val backgroundMode: BackgroundMode = BackgroundMode.SOLID,
    val solidColor: String = "#1a1a1a",
    val gradientColors: GradientColors = GradientColors(),
    val backgroundImage: String? = null,
    val imageBlur: Int = 0,
    val imageBrightness: Int = 100,
    val customCss: String? = null
) : Parcelable {

    companion object {
        /**
         * 默认歌词配置
         */
        val DEFAULT = LyricConfig()
    }
}