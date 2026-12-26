package com.alger.music.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.alger.music.BuildConfig
import com.alger.music.data.model.Lyric
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Apple Music 风格全屏歌词页
 *
 * 布局结构（自上而下）：
 * 1. 模糊专辑封面背景 + 暗色渐变（保证白色文字对比度）
 * 2. 顶部信息栏：关闭按钮 + 歌名/歌手 + 收藏红心
 * 3. 歌词区域：LyricView 自动滚动跟随，内容区预留顶部/底部安全边距
 * 4. 底部控制区：音量条 + 播放控制（上一首/播放暂停/下一首）+ 样式切换胶囊
 *
 * @param lyric 歌词数据
 * @param currentPosition 当前播放位置
 * @param duration 歌曲总时长（用于底部进度条）
 * @param songTitle 歌曲标题
 * @param artistName 歌手名称
 * @param coverUrl 专辑封面地址（用于模糊背景）
 * @param isFavorite 当前歌曲是否已收藏
 * @param onFavoriteClick 收藏点击回调
 * @param isPlaying 是否正在播放
 * @param onPlayPause 播放/暂停点击
 * @param onNext 下一首点击
 * @param onPrevious 上一首点击
 * @param volume 当前音量（0.0 - 1.0）
 * @param onVolumeChange 音量变化回调
 * @param onSeek 进度拖动回调（毫秒）
 * @param onDismiss 关闭回调
 * @param onLyricClick 歌词点击回调
 * @param onStyleChange 样式切换回调
 */
@Composable
fun LyricFullScreen(
    modifier: Modifier = Modifier,
    lyric: Lyric?,
    currentPosition: Long,
    duration: Long = 0L,
    songTitle: String = "",
    artistName: String = "",
    artistId: String? = null,
    style: LyricViewStyle = LyricViewStyle.NORMAL,
    coverUrl: String? = null,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    onArtistClick: () -> Unit = {},
    isPlaying: Boolean = false,
    onPlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onPrevious: () -> Unit = {},
    volume: Float = 1f,
    onVolumeChange: (Float) -> Unit = {},
    onSeek: (Long) -> Unit = {},
    onDismiss: () -> Unit = {},
    onLyricClick: (Int) -> Unit = {},
    onStyleChange: (LyricViewStyle) -> Unit = {}
) {
    // TV：默认纯享沉浸展示（无遮挡），任意遥控器非返回键或点击唤起底部控制条，5 秒无操作自动隐藏
    var controlsVisible by remember { mutableStateOf(!BuildConfig.IS_TV) }
    var interactionTick by remember { mutableIntStateOf(0) }
    val rootFocusRequester = remember { FocusRequester() }
    val playButtonFocusRequester = remember { FocusRequester() }

    // 控制条显示/隐藏时切换焦点锚点：显示→聚焦播放按钮（遥控器可直接操作），
    // 隐藏→收回根容器（防焦点悬空按键失灵）。按键续期不会重复抢焦点，不打断按钮间移动。
    LaunchedEffect(controlsVisible) {
        if (BuildConfig.IS_TV) {
            if (controlsVisible) {
                // 等 AnimatedVisibility enter 动画完成后按钮才 attach 到焦点树，立即 request 会静默失败
                delay(280)
                runCatching { playButtonFocusRequester.requestFocus() }
            } else {
                runCatching { rootFocusRequester.requestFocus() }
            }
        }
    }
    LaunchedEffect(controlsVisible, interactionTick) {
        if (BuildConfig.IS_TV && controlsVisible) {
            delay(5000)
            // 隐藏前先把焦点收回根容器，避免焦点悬空导致按键失灵
            runCatching { rootFocusRequester.requestFocus() }
            controlsVisible = false
        }
    }

    // TV 根容器持有焦点：非返回按键先经过这里点亮控制条
    val tvKeyModifier = if (BuildConfig.IS_TV) {
        Modifier
            .focusRequester(rootFocusRequester)
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures {
                    controlsVisible = !controlsVisible
                    if (controlsVisible) interactionTick++
                }
            }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    if (event.key == Key.Back || event.key == Key.Escape) {
                        return@onPreviewKeyEvent false
                    }
                    val wasVisible = controlsVisible
                    controlsVisible = true
                    interactionTick++
                    // 隐藏状态首次唤醒时吞掉导航/确认键，避免控制条出现瞬间误触发点击
                    if (!wasVisible && (
                            event.key == Key.DirectionCenter ||
                            event.key == Key.Enter ||
                            event.key == Key.NumPadEnter ||
                            event.key == Key.DirectionUp ||
                            event.key == Key.DirectionDown ||
                            event.key == Key.DirectionLeft ||
                            event.key == Key.DirectionRight
                        )
                    ) {
                        return@onPreviewKeyEvent true
                    }
                }
                false
            }
    } else {
        Modifier
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .then(tvKeyModifier)
    ) {
        // 手机横屏时切换 Apple Music 横屏沉浸式播放页（浅色氛围背景 + 黑胶封面 + 悬浮控制）
        val isLandscape = !BuildConfig.IS_TV && maxWidth > maxHeight
        // K2 下嵌套 lambda 内无法隐式访问 BoxWithConstraints 的 maxWidth/maxHeight，提取局部变量
        val screenWidth = maxWidth
        val screenHeight = maxHeight

        // 横屏沉浸模式背景为浅色，状态栏图标切换为深色；退出横屏时恢复原状
        val view = LocalView.current
        val context = LocalContext.current
        DisposableEffect(isLandscape) {
            val window = (context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val previousLightStatusBars = controller?.isAppearanceLightStatusBars
            if (controller != null && isLandscape) {
                controller.isAppearanceLightStatusBars = true
            }
            onDispose {
                if (controller != null && isLandscape) {
                    controller.isAppearanceLightStatusBars = previousLightStatusBars ?: false
                }
            }
        }

        if (isLandscape) {
            // 浅色底色：模糊封面的边缘羽化直接融入浅色背景，避免透出黑色底产生硬边
            Box(modifier = Modifier.matchParentSize().background(Color(0xFFF7F5FA)))
        }

        if (isLandscape) {
            // 浅色氛围背景：模糊封面外扩铺满（模糊层边界大于屏幕，羽化带落在屏幕外，不露硬边）
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clipToBounds()
            ) {
                if (!coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .layout { measurable, constraints ->
                                val w = (constraints.maxWidth * 1.4f).toInt()
                                val h = (constraints.maxHeight * 1.4f).toInt()
                                val placeable = measurable.measure(Constraints.fixed(w, h))
                                layout(w, h) {
                                    placeable.place(
                                        -(w - constraints.maxWidth) / 2,
                                        -(h - constraints.maxHeight) / 2
                                    )
                                }
                            }
                            .blur(46.dp)
                    )
                }
            }
            // 白色雾化：保留封面淡彩（左紫右白），同时保证深色歌词的对比度
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.52f),
                                Color.White.copy(alpha = 0.64f),
                                Color.White.copy(alpha = 0.74f)
                            ),
                            startY = 0f,
                            endY = Float.POSITIVE_INFINITY
                        )
                    )
            )
            // 右侧歌词区再提亮一层：参考图里歌词区几乎纯白，文字更"浮"出背景
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                Color.White.copy(alpha = 0.30f),
                                Color.White.copy(alpha = 0.46f)
                            )
                        )
                    )
            )
        } else {
            // 模糊专辑封面背景（Apple Music 液态玻璃质感）
            if (!coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .scale(if (BuildConfig.IS_TV) 1.8f else 1.6f)
                        .blur(if (BuildConfig.IS_TV) 56.dp else 48.dp)
                )
            }

            // 暗色渐变遮罩：TV 版兼顾氛围色彩透出与右侧亮色封面下的白色歌词对比度
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (BuildConfig.IS_TV) {
                                listOf(
                                    Color.Black.copy(alpha = 0.34f),
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Black.copy(alpha = 0.32f),
                                    Color.Black.copy(alpha = 0.46f)
                                )
                            } else {
                                listOf(
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Black.copy(alpha = 0.62f)
                                )
                            },
                            startY = 0f,
                            endY = Float.POSITIVE_INFINITY
                        )
                    )
            )

            // 手机竖屏：四周轻暗角，压住模糊封面边缘的高频细节，把视线收拢到中部歌词
            if (!BuildConfig.IS_TV) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.30f)
                                )
                            )
                        )
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 顶部信息栏：关闭 + 歌名/歌手 + 收藏（TV 不显示：歌名/歌手移入右侧栏，退出走遥控器 BACK；横屏沉浸式同样隐藏）
            if (!BuildConfig.IS_TV && !isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "关闭",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = songTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (artistName.isNotBlank()) {
                            Text(
                                text = artistName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                // 有歌手 ID 时可点击进入歌手页
                                modifier = if (artistId != null) {
                                    Modifier.clickable { onArtistClick() }
                                } else {
                                    Modifier
                                }
                            )
                        }
                    }

                    // 收藏红心
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "取消收藏" else "收藏",
                            tint = if (isFavorite) FavoriteRed else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // 歌词区域（占满剩余空间，顶部/底部无遮罩硬边，靠全局渐变融合）
            if (BuildConfig.IS_TV) {
                // 电视版：Apple Music TV 风格——左侧全高无边框封面（右缘渐变羽化融入背景），右侧歌名/歌手 + 歌词
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val coverWidth = minOf(maxWidth * 0.56f, maxHeight * 1.05f)

                    // 左侧：贴合左/上/下边缘的全面屏专辑封面，右缘通过 DstIn 渐变平滑消隐融入右侧氛围背景
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(coverWidth)
                            .fillMaxHeight()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        0.0f to Color.Black,
                                        0.56f to Color.Black,
                                        0.72f to Color.Black.copy(alpha = 0.68f),
                                        0.85f to Color.Black.copy(alpha = 0.28f),
                                        0.95f to Color.Black.copy(alpha = 0.04f),
                                        0.99f to Color.Transparent,
                                        1.0f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                    ) {
                        if (!coverUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = coverUrl,
                                contentDescription = "专辑封面",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(1.02f)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.4f),
                                    modifier = Modifier.size(88.dp)
                                )
                            }
                        }
                    }

                    // 右侧：歌名/歌手 + 歌词（从屏幕约 54% 处起始，避开封面羽化尾端）
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = maxWidth * 0.54f, end = 56.dp)
                    ) {
                        Spacer(modifier = Modifier.height(64.dp))

                        Text(
                            text = songTitle,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.94f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (artistName.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = artistName,
                                fontSize = 17.sp,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(modifier = Modifier.weight(1f)) {
                            LyricView(
                                lyric = lyric,
                                currentPosition = currentPosition,
                                style = style,
                                onLyricClick = onLyricClick,
                                tvMode = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            } else if (isLandscape) {
                // 手机横屏沉浸式播放页（参考图 / Apple Music 横屏风格）：
                // 左侧大圆形黑胶封面（左缘探出屏幕），右侧歌名/歌手 + 大字号歌词，右下白色圆形播放/暂停按钮，左上返回
                val coverSize = screenHeight * 0.94f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // 黑胶封面：圆形 + 轻投影（无描边），圆心位于屏幕宽度约 21% 处，左缘刚好探出屏幕
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(coverSize)
                            .graphicsLayer {
                                translationX = screenWidth.toPx() * 0.21f - coverSize.toPx() / 2f
                            }
                            .shadow(elevation = 16.dp, shape = CircleShape, clip = true)
                    ) {
                        if (!coverUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = coverUrl,
                                contentDescription = "专辑封面",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFE3E1E8)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = Color.Black.copy(alpha = 0.3f),
                                    modifier = Modifier.size(72.dp)
                                )
                            }
                        }

                        // 唱片轴心小黑点
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(10.dp)
                                .background(Color.Black.copy(alpha = 0.82f), CircleShape)
                        )
                    }

                    // 右侧信息 + 歌词：起点跟随圆形封面右缘（不同宽高比下都不会与封面重叠）
                    val lyricsStart = screenWidth * 0.21f + coverSize / 2 + 24.dp
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(start = lyricsStart, end = 24.dp)
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // 标题行：歌名粗体深色 + 歌手灰色（单行，与 Apple Music 横屏一致；右侧仅留收藏按钮空间）
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 56.dp)
                        ) {
                            Text(
                                text = songTitle,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ImmersiveTitleDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )

                            if (artistName.isNotBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "-  $artistName",
                                    fontSize = 15.sp,
                                    color = ImmersiveTitleDark.copy(alpha = 0.55f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = if (artistId != null) {
                                        Modifier.clickable { onArtistClick() }
                                    } else {
                                        Modifier
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(modifier = Modifier.weight(1f)) {
                            LyricView(
                                lyric = lyric,
                                currentPosition = currentPosition,
                                style = style,
                                onLyricClick = onLyricClick,
                                activeColor = ImmersiveLyricActive,
                                inactiveColor = ImmersiveLyricInactive,
                                dimColor = ImmersiveLyricDim,
                                landscapeMode = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // 左上角返回（无底、无描边，低存在感深色图标）
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 6.dp)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = ImmersiveTitleDark.copy(alpha = 0.62f),
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    // 右上角收藏（保留功能入口，低存在感）
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(end = 12.dp)
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "取消收藏" else "收藏",
                            tint = if (isFavorite) FavoriteRed else ImmersiveTitleDark.copy(alpha = 0.5f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // 右下角白色圆形播放/暂停按钮（无描边，轻投影）
                    val playInteraction = remember { MutableInteractionSource() }
                    val playPressed by playInteraction.collectIsPressedAsState()
                    val playScale by animateFloatAsState(
                        targetValue = if (playPressed) 0.90f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "landscapePlayScale"
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.96f),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 32.dp, bottom = 22.dp)
                            .size(64.dp)
                    ) {
                        IconButton(
                            onClick = onPlayPause,
                            interactionSource = playInteraction,
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(playScale)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "暂停" else "播放",
                                tint = ImmersiveTitleDark,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            } else {
                // 手机版：歌词占满
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LyricView(
                        lyric = lyric,
                        currentPosition = currentPosition,
                        style = style,
                        onLyricClick = onLyricClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 底部控制区：进度条 + 样式切换 + 播放控制（TV 用下方自动隐藏 overlay，横屏沉浸式仅右下悬浮胶囊）
            if (!BuildConfig.IS_TV && !isLandscape) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        // 底部渐变遮罩：歌词滑到底部时柔和过渡到控制区，避免硬裁切
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.40f),
                                    Color.Black.copy(alpha = 0.74f)
                                )
                            )
                        )
                        .padding(start = 24.dp, end = 24.dp, top = 34.dp, bottom = 10.dp)
                ) {
                    // 播放进度：可拖动定位，两端显示已播放/总时长（时长未知时不占位）
                    if (duration > 0L) {
                        AppleProgressBar(
                            currentPosition = currentPosition,
                            duration = duration,
                            onProgressChange = onSeek
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // 样式切换（玻璃质感胶囊，独立一行）
                    val hasTranslation = lyric?.lrcArray?.any {
                        !it.trText.isNullOrBlank() || !it.romanizedText.isNullOrBlank()
                    } == true
                    val styles = LyricViewStyle.entries.filter {
                        it != LyricViewStyle.TRANSLATION || hasTranslation
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        styles.forEach { lyricStyle ->
                            GlassStyleChip(
                                label = lyricStyle.displayName,
                                selected = lyricStyle == style,
                                onClick = { onStyleChange(lyricStyle) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 播放控制（上一首/播放暂停/下一首）
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 上一首
                        IconButton(
                            onClick = onPrevious,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SkipPrevious,
                                contentDescription = "上一首",
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(30.dp))

                        // 播放/暂停（白色圆形主按钮：按压缩放 + 图标缩放切换）
                        val playInteraction = remember { MutableInteractionSource() }
                        val playPressed by playInteraction.collectIsPressedAsState()
                        val playScale by animateFloatAsState(
                            targetValue = if (playPressed) 0.90f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "lyricPlayScale"
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 12.dp,
                            modifier = Modifier.size(64.dp)
                        ) {
                            IconButton(
                                onClick = onPlayPause,
                                interactionSource = playInteraction,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(playScale)
                            ) {
                                AnimatedContent(
                                    targetState = isPlaying,
                                    transitionSpec = {
                                        (scaleIn(initialScale = 0.6f, animationSpec = tween(180)) + fadeIn(tween(140))) togetherWith
                                                (scaleOut(targetScale = 0.6f, animationSpec = tween(140)) + fadeOut(tween(100)))
                                    },
                                    label = "lyricPlayIcon"
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (playing) "暂停" else "播放",
                                        tint = Color.Black,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(30.dp))

                        // 下一首
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SkipNext,
                                contentDescription = "下一首",
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // TV 底部控制条 overlay：按键唤起，5 秒无操作自动隐藏
        if (BuildConfig.IS_TV) {
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(animationSpec = tween(200)) + slideInVertically(
                    animationSpec = tween(250),
                    initialOffsetY = { it / 2 }
                ),
                exit = fadeOut(animationSpec = tween(250)) + slideOutVertically(
                    animationSpec = tween(250),
                    targetOffsetY = { it / 2 }
                ),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    // 样式切换（玻璃质感胶囊：TV 版仅提供双语标准与卡拉OK逐字两种有效模式）
                    val tvStyles = listOf(LyricViewStyle.LEFT, LyricViewStyle.KARAOKE)
                    val selectedTvStyle = if (style == LyricViewStyle.KARAOKE) {
                        LyricViewStyle.KARAOKE
                    } else {
                        LyricViewStyle.LEFT
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                    ) {
                        tvStyles.forEach { lyricStyle ->
                            val chipLabel = if (lyricStyle == LyricViewStyle.LEFT) "双语" else lyricStyle.displayName
                            GlassStyleChip(
                                label = chipLabel,
                                selected = lyricStyle == selectedTvStyle,
                                onClick = { onStyleChange(lyricStyle) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 播放控制 + 收藏（尺寸放大并带遥控器焦点高对比度描边）
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TvLyricActionButton(
                            onClick = onPrevious,
                            contentDescription = "上一首",
                            icon = Icons.Filled.SkipPrevious
                        )

                        val playInteraction = remember { MutableInteractionSource() }
                        val playFocused by playInteraction.collectIsFocusedAsState()
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.94f),
                            border = if (playFocused) {
                                BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .scale(if (playFocused) 1.08f else 1f)
                        ) {
                            IconButton(
                                onClick = onPlayPause,
                                interactionSource = playInteraction,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .focusRequester(playButtonFocusRequester)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "暂停" else "播放",
                                    tint = Color.Black,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        TvLyricActionButton(
                            onClick = onNext,
                            contentDescription = "下一首",
                            icon = Icons.Filled.SkipNext
                        )

                        TvLyricActionButton(
                            onClick = onFavoriteClick,
                            contentDescription = if (isFavorite) "取消收藏" else "收藏",
                            icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            tint = if (isFavorite) FavoriteRed else Color.White,
                            iconSize = 28.dp
                        )
                    }
                }
            }
        }
    }
}

/**
 * TV 遥控器操作按钮（带聚焦描边与轻缩放）
 */
@Composable
private fun TvLyricActionButton(
    onClick: () -> Unit,
    contentDescription: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color = Color.White,
    iconSize: androidx.compose.ui.unit.Dp = 32.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .size(52.dp)
            .scale(if (focused) 1.12f else 1f)
            .then(
                if (focused) {
                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                } else {
                    Modifier
                }
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * 玻璃质感样式切换胶囊按钮
 * 选中态白色高亮 + 内容反色，切换时颜色与缩放平滑过渡（TV 聚焦额外加主题色描边）
 */
@Composable
private fun GlassStyleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val containerColor by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = 0.94f) else Color.White.copy(alpha = 0.14f),
        animationSpec = tween(220),
        label = "chipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.Black else Color.White.copy(alpha = 0.86f),
        animationSpec = tween(220),
        label = "chipContent"
    )
    val chipScale by animateFloatAsState(
        targetValue = if (selected || (BuildConfig.IS_TV && focused)) 1.05f else 1f,
        animationSpec = ExpressiveSprings.bouncy(),
        label = "chipScale"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = if (BuildConfig.IS_TV && focused) {
            // 遥控器聚焦时才需要高对比描边；手机端保持无描边的纯净胶囊
            BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        modifier = Modifier.scale(chipScale)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor
        )
    }
}

/**
 * 收藏红心颜色（Apple Music 红）
 */
private val FavoriteRed = Color(0xFFFA2D48)

/**
 * 横屏沉浸式播放页深色文字（Apple Music 浅色背景下的标题/歌词用色）
 */
private val ImmersiveTitleDark = Color(0xFF1D1D1F)
private val ImmersiveLyricActive = Color(0xFF1D1D1F)
private val ImmersiveLyricInactive = Color(0xFF1D1D1F).copy(alpha = 0.42f)
private val ImmersiveLyricDim = Color(0xFF1D1D1F).copy(alpha = 0.26f)

/**
 * 扩展 LyricViewStyle 显示名称
 */
private val LyricViewStyle.displayName: String
    get() = when (this) {
        LyricViewStyle.NORMAL -> "居中"
        LyricViewStyle.LEFT -> "左对齐"
        LyricViewStyle.KARAOKE -> "卡拉OK"
        LyricViewStyle.TRANSLATION -> "翻译"
    }

/**
 * 全屏歌词页预览
 */
@Composable
fun LyricFullScreenPreview() {
    val sampleLyric = Lyric(
        lrcTimeArray = listOf(0L, 5000L, 10000L, 15000L, 20000L),
        lrcArray = listOf(
            com.alger.music.data.model.LyricText(text = "这一路上走走停停", startTime = 0L, duration = 5000L),
            com.alger.music.data.model.LyricText(text = "顺着少年漂流的痕迹", startTime = 5000L, duration = 5000L),
            com.alger.music.data.model.LyricText(text = "迈出车站的前一刻", startTime = 10000L, duration = 5000L),
            com.alger.music.data.model.LyricText(text = "竟有些犹豫", startTime = 15000L, duration = 5000L),
            com.alger.music.data.model.LyricText(text = "不禁笑这近乡情怯", startTime = 20000L, duration = 5000L)
        )
    )

    LyricFullScreen(
        lyric = sampleLyric,
        currentPosition = 12000L,
        songTitle = "起风了",
        artistName = "买辣椒也用券"
    )
}
