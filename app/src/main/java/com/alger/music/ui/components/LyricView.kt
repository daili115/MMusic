package com.alger.music.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alger.music.data.model.Lyric
import com.alger.music.data.model.LyricText
import com.alger.music.ui.theme.*

/**
 * 歌词显示样式
 */
enum class LyricViewStyle {
    NORMAL,      // 正常样式 - 居中显示
    LEFT,        // 左对齐样式（Apple Music 默认）
    KARAOKE,     // 卡拉OK样式 - 逐字高亮
    TRANSLATION  // 翻译样式 - 显示原文和翻译
}

/**
 * Apple Music 风格歌词显示组件
 *
 * 视觉规范（参考 Apple HIG / Apple Music 歌词页）：
 * - 当前播放行：大号粗体、完全不透明
 * - 未播放/已播放行：同字号粗体、半透明，形成景深
 * - 当前行自动滚动至视口约 38% 高度处（略高于中心）
 * - 支持 KARAOKE 逐字渐变高亮（词级）
 * - 行可点击跳转播放进度
 *
 * @param lyric 歌词数据
 * @param currentPosition 当前播放位置（毫秒）
 * @param style 显示样式
 * @param activeColor 当前行文字颜色
 * @param inactiveColor 未播放行文字颜色
 * @param dimColor 已播放行文字颜色
 * @param onLyricClick 歌词点击回调（携带行索引）
 * @param tvMode 电视模式：强制左对齐、当前行放大/其他行缩小（Apple Music TV 风格）、翻译常显
 * @param landscapeMode 横屏沉浸模式：强制左对齐、大字号深色文字、紧凑留白、翻译仅当前行显示
 */
@Composable
fun LyricView(
    lyric: Lyric?,
    currentPosition: Long,
    modifier: Modifier = Modifier,
    style: LyricViewStyle = LyricViewStyle.NORMAL,
    activeColor: Color = Color.White,
    inactiveColor: Color = Color.White.copy(alpha = 0.4f),
    dimColor: Color = Color.White.copy(alpha = 0.25f),
    onLyricClick: (Int) -> Unit = {},
    tvMode: Boolean = false,
    landscapeMode: Boolean = false
) {
    if (lyric == null || lyric.lrcArray.isEmpty()) {
        // 无歌词状态
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "暂无歌词",
                style = MaterialTheme.typography.bodyLarge,
                color = inactiveColor,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    // 计算当前歌词索引
    val currentLyricIndex = remember(lyric, currentPosition) {
        findCurrentLyricIndex(lyric, currentPosition)
    }

    val listState = rememberLazyListState()

    // 自动滚动：当前行跟随到视口上方约 38% 处；用户手动滚动时不打断
    LaunchedEffect(currentLyricIndex) {
        if (currentLyricIndex >= 0 && !listState.isScrollInProgress) {
            listState.animateScrollToItem(index = currentLyricIndex)
        }
    }

    val effectiveInactiveColor = if (tvMode) Color.White.copy(alpha = 0.52f) else inactiveColor
    val effectiveDimColor = if (tvMode) Color.White.copy(alpha = 0.16f) else dimColor

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val topPad = when {
            tvMode -> 48.dp
            // 横屏：当前行落在歌词区约 1/5 处，上方留出上一行淡出，贴合参考图构图
            landscapeMode -> maxHeight * 0.20f
            else -> maxHeight * 0.38f
        }
        val bottomPadFraction = when {
            tvMode -> 0.34f
            landscapeMode -> 0.10f
            else -> 0.28f
        }
        val bottomPad = maxHeight * bottomPadFraction

        // 上下边缘羽化：TV / 横屏沉浸 / 手机竖屏统一开启，让歌词在容器上下边界柔和淡出而不是硬裁切
        val listModifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (tvMode || landscapeMode) 0.dp else 28.dp)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val h = size.height
                if (h > 0f) {
                    val topStopPx = when {
                        tvMode -> 36.dp
                        landscapeMode -> 20.dp
                        else -> 30.dp
                    }.toPx()
                    val bottomFadePx = when {
                        tvMode -> 56.dp
                        landscapeMode -> 44.dp
                        else -> 72.dp
                    }.toPx()
                    val topStop = (topStopPx / h).coerceIn(0.02f, 0.22f)
                    val bottomStop = (1f - bottomFadePx / h).coerceIn(0.72f, 0.98f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Transparent,
                            topStop to Color.Black,
                            bottomStop to Color.Black,
                            1f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
            }

        LazyColumn(
            modifier = listModifier,
            state = listState,
            horizontalAlignment = when {
                tvMode || landscapeMode -> Alignment.Start
                style == LyricViewStyle.LEFT || style == LyricViewStyle.KARAOKE -> Alignment.Start
                else -> Alignment.CenterHorizontally
            },
            verticalArrangement = Arrangement.spacedBy(if (tvMode || landscapeMode) 24.dp else 20.dp),
            contentPadding = PaddingValues(top = topPad, bottom = bottomPad)
        ) {
            itemsIndexed(lyric.lrcArray) { index, lyricText ->
                AppleMusicLyricItem(
                    lyricText = lyricText,
                    isActive = index == currentLyricIndex,
                    isPast = index < currentLyricIndex,
                    style = style,
                    currentPosition = currentPosition,
                    activeColor = activeColor,
                    inactiveColor = effectiveInactiveColor,
                    dimColor = effectiveDimColor,
                    tvMode = tvMode,
                    landscapeMode = landscapeMode,
                    onClick = { onLyricClick(index) }
                )
            }
        }
    }
}

/**
 * Apple Music 风格单行歌词
 *
 * TV 模式：当前行 30sp（翻译 23sp）/ 其他行 20sp（翻译 16sp），字号带动画过渡；手机模式恒定 26sp
 * 横屏沉浸模式：恒定 30sp 大字，靠透明度区分进度，翻译 19/17sp
 */
@Composable
private fun AppleMusicLyricItem(
    lyricText: LyricText,
    isActive: Boolean,
    isPast: Boolean,
    style: LyricViewStyle,
    currentPosition: Long,
    activeColor: Color,
    inactiveColor: Color,
    dimColor: Color,
    tvMode: Boolean,
    landscapeMode: Boolean,
    onClick: () -> Unit
) {
    // 行内对齐：TV/横屏/左对齐/卡拉OK靠左，居中/翻译居中
    val alignStart = tvMode || landscapeMode || style == LyricViewStyle.LEFT || style == LyricViewStyle.KARAOKE

    // Apple Music TV：当前行放大高亮、其他行缩小弱化；横屏沉浸模式保持恒定大字号；
    // 手机竖屏：当前行略放大（26→28sp）并加投影，强化"正在唱"的这一行
    val targetFontSize = when {
        tvMode -> if (isActive) 30f else 20f
        landscapeMode -> 30f
        isActive -> 28f
        else -> 26f
    }
    val fontSize by animateFloatAsState(
        targetValue = targetFontSize,
        animationSpec = tween(durationMillis = 280),
        label = "lyricFontSize"
    )
    val targetTrFontSize = when {
        tvMode -> if (isActive) 23f else 16f
        landscapeMode -> if (isActive) 19f else 17f
        else -> 17f
    }
    val trFontSize by animateFloatAsState(
        targetValue = targetTrFontSize,
        animationSpec = tween(durationMillis = 280),
        label = "lyricTrFontSize"
    )

    val color by animateColorAsState(
        targetValue = when {
            isActive -> activeColor
            isPast -> dimColor
            else -> inactiveColor
        },
        animationSpec = tween(durationMillis = 250),
        label = "lyricColor"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = if (alignStart) Alignment.Start else Alignment.CenterHorizontally
    ) {
        val baseTextStyle = MaterialTheme.typography.titleLarge.copy(
            fontSize = fontSize.sp,
            fontWeight = when {
                isActive -> FontWeight.Bold
                tvMode -> FontWeight.SemiBold
                else -> FontWeight.Bold
            },
            color = color,
            lineHeight = (fontSize * if (tvMode) 1.26f else 1.3f).sp,
            textAlign = if (alignStart) TextAlign.Start else TextAlign.Center,
            // 当前行加投影：在模糊封面背景上拉开层级，避免亮色区域文字发虚
            shadow = if (isActive) {
                Shadow(color = Color.Black.copy(alpha = 0.32f), blurRadius = 14f)
            } else {
                null
            }
        )

        // 卡拉OK逐字高亮（仅当前行且有词级数据）
        if (style == LyricViewStyle.KARAOKE && isActive && lyricText.hasWordByWord && lyricText.words.isNotEmpty()) {
            Text(
                text = buildKaraokeAnnotated(
                    lyricText = lyricText,
                    currentPosition = currentPosition,
                    baseColor = inactiveColor,
                    highlightColor = activeColor
                ),
                style = baseTextStyle.copy(
                    color = Color.Unspecified,
                    textAlign = TextAlign.Start
                ),
                maxLines = if (tvMode) 4 else 3,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                text = lyricText.text,
                style = baseTextStyle,
                maxLines = if (tvMode) 4 else 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 翻译歌词：TV 全部行常显（远距离阅读）；横屏沉浸模式只在当前行下方显示，避免歌词区过于拥挤
        val trText = lyricText.trText
        val showTranslation = !trText.isNullOrBlank() && when {
            tvMode -> true
            landscapeMode -> isActive
            style == LyricViewStyle.TRANSLATION -> true
            else -> false
        }
        if (showTranslation) {
            Spacer(modifier = Modifier.height(if (tvMode) 5.dp else 4.dp))
            Text(
                text = trText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = trFontSize.sp,
                    fontWeight = if (tvMode && isActive) FontWeight.SemiBold else FontWeight.Medium,
                    color = color.copy(
                        alpha = if (tvMode) {
                            if (isActive) color.alpha * 0.94f else color.alpha * 0.88f
                        } else {
                            color.alpha * 0.75f
                        }
                    ),
                    lineHeight = (trFontSize * 1.28f).sp,
                    textAlign = if (alignStart) TextAlign.Start else TextAlign.Center
                ),
                maxLines = if (tvMode) 3 else 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 罗马音/音译歌词（TV 模式仅在无翻译时展示，避免行块过高；横屏与手机翻译样式一致展示）
        val romanizedText = lyricText.romanizedText
        val shouldShowRomanized = when {
            tvMode -> !showTranslation
            landscapeMode -> style == LyricViewStyle.TRANSLATION
            else -> style == LyricViewStyle.TRANSLATION
        }
        if (shouldShowRomanized && !romanizedText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = romanizedText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = if (tvMode) 15.sp else 15.sp,
                    color = color.copy(alpha = color.alpha * 0.65f),
                    lineHeight = 20.sp,
                    textAlign = if (alignStart) TextAlign.Start else TextAlign.Center
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 构建逐字卡拉OK文本：按词级时间轴对每个词做透明度渐变
 */
private fun buildKaraokeAnnotated(
    lyricText: LyricText,
    currentPosition: Long,
    baseColor: Color,
    highlightColor: Color
): AnnotatedString = buildAnnotatedString {
    lyricText.words.forEach { word ->
        val progress = when {
            word.duration <= 0 -> if (currentPosition >= word.startTime) 1f else 0f
            currentPosition <= word.startTime -> 0f
            currentPosition >= word.startTime + word.duration -> 1f
            else -> (currentPosition - word.startTime).toFloat() / word.duration.toFloat()
        }
        withStyle(SpanStyle(color = colorLerp(baseColor, highlightColor, progress))) {
            append(word.text)
        }
    }
}

/**
 * 查找当前歌词索引
 */
private fun findCurrentLyricIndex(lyric: Lyric, currentPosition: Long): Int {
    val timeArray = lyric.lrcTimeArray
    if (timeArray.isEmpty()) return -1

    // 找到第一个时间大于当前位置的歌词，然后返回前一个
    for (i in timeArray.indices) {
        if (timeArray[i] > currentPosition) {
            return i - 1
        }
    }

    // 如果当前位置大于所有歌词时间，返回最后一个
    return timeArray.size - 1
}

/**
 * 歌词预览
 */
@Composable
fun LyricViewPreview() {
    val sampleLyric = Lyric(
        lrcTimeArray = listOf(0L, 5000L, 10000L, 15000L, 20000L),
        lrcArray = listOf(
            LyricText(text = "这一路上走走停停", startTime = 0L, duration = 5000L),
            LyricText(text = "顺着少年漂流的痕迹", startTime = 5000L, duration = 5000L),
            LyricText(text = "迈出车站的前一刻", startTime = 10000L, duration = 5000L),
            LyricText(text = "竟有些犹豫", startTime = 15000L, duration = 5000L),
            LyricText(text = "不禁笑这近乡情怯", startTime = 20000L, duration = 5000L)
        )
    )

    var currentPosition by remember { mutableLongStateOf(12000L) }

    LyricView(
        lyric = sampleLyric,
        currentPosition = currentPosition,
        style = LyricViewStyle.NORMAL,
        modifier = Modifier.fillMaxSize()
    )
}
