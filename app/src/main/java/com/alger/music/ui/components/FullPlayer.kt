package com.alger.music.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alger.music.BuildConfig
import com.alger.music.data.model.Lyric
import com.alger.music.player.PlayerState
import com.alger.music.player.PlayMode
import com.alger.music.ui.theme.*
import com.alger.music.ui.tv.tvVerticalDpadFocus
import com.alger.music.ui.tv.tvVerticalDpadFocusIfTv

/**
 * 全屏播放器（Apple Music 风格）
 *
 * 布局结构（自上而下，对齐 Apple Music 播放页）：
 * 1. 模糊专辑封面背景 + 暗色渐变（保证白色文字对比度）
 * 2. 顶部栏：关闭按钮 + 歌词入口 + 更多
 * 3. 上半屏：大幅专辑封面（铺满上半屏可用空间，切歌带缩放淡入动画）
 * 4. 中部：歌名 + 歌手（左对齐大标题，切歌带上滑动画），右侧收藏红心
 * 5. 下部：进度条 + 播放控制（上一首/白色圆播放暂停/下一首）+ 音量 + 三功能按钮
 */
@Composable
fun FullPlayer(
    playerState: PlayerState,
    modifier: Modifier = Modifier,
    lyric: Lyric? = null,
    volume: Float = 1f,
    onDismiss: () -> Unit = {},
    onPlayPause: () -> Unit = {},
    onNext: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onProgressChange: (Long) -> Unit = {},
    onPlayModeChange: (PlayMode) -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onLyricClick: () -> Unit = {},
    onArtistClick: (String) -> Unit = {},
    onQueueClick: () -> Unit = {},
    onVolumeChange: (Float) -> Unit = {},
    onShareClick: () -> Unit = {},
    onMoreClick: () -> Unit = {}
) {
    val currentSong = playerState.currentSong

    if (currentSong == null) return

    // 电视版：进度条/音量条会吞掉上下方向键，这里放行给焦点系统
    val focusManager = LocalFocusManager.current
    val tvVerticalModifier = if (BuildConfig.IS_TV) {
        Modifier.tvVerticalDpadFocus(focusManager)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 模糊专辑封面背景（Apple Music 液态玻璃质感）
        if (!currentSong.coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = currentSong.coverUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .scale(1.6f)
                    .blur(48.dp)
            )
        }

        // 暗色渐变遮罩：上深下浅，保证顶部栏与底部控件可读
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Black.copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.42f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            // ==================== 顶部栏 ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "关闭",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // 歌词入口
                IconButton(
                    onClick = onLyricClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lyrics,
                        contentDescription = "歌词",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // 更多
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "更多",
                        tint = Color.White
                    )
                }
            }

            // ==================== 上半屏：专辑封面 ====================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                // 切歌时封面缩放淡入（Apple Music 式 crossfade）
                AnimatedContent(
                    targetState = currentSong.coverUrl,
                    transitionSpec = {
                        (scaleIn(
                            initialScale = 0.92f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(300))) togetherWith
                                (scaleOut(targetScale = 1.04f, animationSpec = tween(300)) + fadeOut(tween(220)))
                    },
                    label = "coverCrossfade",
                    modifier = Modifier.fillMaxSize()
                ) { coverUrl ->
                    var coverPressed by remember { mutableStateOf(false) }
                    val coverScale by animateFloatAsState(
                        targetValue = if (coverPressed) 0.97f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "coverPressScale"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 28.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    scaleX = coverScale
                                    scaleY = coverScale
                                    shadowElevation = 32f
                                    shape = RoundedCornerShape(14.dp)
                                    clip = true
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            coverPressed = true
                                            tryAwaitRelease()
                                            coverPressed = false
                                        },
                                        onTap = { onLyricClick() }
                                    )
                                }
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
                                        .background(Color.White.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.size(64.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ==================== 中部：歌名 / 歌手 / 收藏 ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // 切歌时歌名上滑淡入
                    AnimatedContent(
                        targetState = currentSong.id,
                        transitionSpec = {
                            (slideInVertically(
                                initialOffsetY = { it / 2 },
                                animationSpec = tween(280)
                            ) + fadeIn(tween(280))) togetherWith
                                    (slideOutVertically(targetOffsetY = { -it / 2 }, animationSpec = tween(200)) + fadeOut(tween(160)))
                        },
                        label = "titleSlide"
                    ) { songId ->
                        // key 使用 songId，切歌时触发动画
                        Column(modifier = Modifier.animateContentSize()) {
                            Text(
                                text = currentSong.title,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val artistId = currentSong.artistId
                            Text(
                                text = currentSong.artist ?: "未知歌手",
                                fontSize = 17.sp,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                // 有歌手 ID 时可点击进入歌手页
                                modifier = artistId?.let {
                                    Modifier.clickable { onArtistClick(it) }
                                } ?: Modifier
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // 收藏红心（Apple Music 红）
                IconButton(onClick = onFavoriteClick, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = if (currentSong.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (currentSong.isFavorite) "取消收藏" else "收藏",
                        tint = if (currentSong.isFavorite) FavoriteRed else Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ==================== 下部：进度 + 控制 + 音量 + 功能 ====================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 10.dp)
            ) {
                // 进度条（白色细轨道）
                AppleProgressBar(
                    currentPosition = playerState.currentPosition,
                    duration = playerState.duration,
                    onProgressChange = onProgressChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(tvVerticalModifier)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 播放控制（上一首 / 白色圆形播放暂停 / 下一首）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // 上一首
                    IconButton(
                        onClick = onPrevious,
                        modifier = Modifier.size(56.dp),
                        enabled = playerState.hasPrevious
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "上一首",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    // 播放/暂停（白色圆形主按钮，图标切换带缩放动画）
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(76.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (playerState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(30.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color.Black
                                )
                            } else {
                                val interaction = remember { MutableInteractionSource() }
                                val pressed by interaction.collectIsPressedAsState()
                                val btnScale by animateFloatAsState(
                                    targetValue = if (pressed) 0.88f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "playBtnScale"
                                )
                                IconButton(
                                    onClick = onPlayPause,
                                    interactionSource = interaction,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .scale(btnScale)
                                ) {
                                    AnimatedContent(
                                        targetState = playerState.isPlaying,
                                        transitionSpec = {
                                            (scaleIn(initialScale = 0.6f, animationSpec = tween(180)) + fadeIn(tween(140))) togetherWith
                                                    (scaleOut(targetScale = 0.6f, animationSpec = tween(140)) + fadeOut(tween(100)))
                                        },
                                        label = "playIconMorph"
                                    ) { playing ->
                                        Icon(
                                            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = if (playing) "暂停" else "播放",
                                            tint = Color.Black,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 下一首
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.size(56.dp),
                        enabled = playerState.hasNext
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "下一首",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 音量条
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolumeDown,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                    Slider(
                        value = volume.coerceIn(0f, 1f),
                        onValueChange = onVolumeChange,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .height(32.dp)
                            .then(tvVerticalModifier),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White,
                            inactiveTrackColor = Color.White.copy(alpha = 0.30f)
                        )
                    )
                    Icon(
                        imageVector = Icons.Filled.VolumeUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 三功能按钮（M3 Expressive 连体按钮组）：播放模式 / 分享 / 播放队列
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ExpressiveButtonGroup(
                        containerColor = Color.White.copy(alpha = 0.14f),
                        buttons = listOf(
                            {
                                IconButton(
                                    onClick = { onPlayModeChange(playerState.playMode) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = getPlayModeIcon(playerState.playMode),
                                        contentDescription = playerState.playMode.displayName,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            },
                            {
                                IconButton(
                                    onClick = onShareClick,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "分享",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            {
                                IconButton(
                                    onClick = onQueueClick,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.QueueMusic,
                                        contentDescription = "播放队列",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        )
                    )
                }
            }
        }
    }
}

/**
 * Apple Music 风格白色细进度条（播放页与全屏歌词页共用）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppleProgressBar(
    currentPosition: Long,
    duration: Long,
    modifier: Modifier = Modifier,
    onProgressChange: (Long) -> Unit = {}
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragPosition by remember { mutableLongStateOf(0L) }

    val progress = if (duration > 0) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val displayProgress = if (isDragging && duration > 0) {
        (dragPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        progress
    }

    Column(modifier = modifier) {
        Slider(
            value = displayProgress,
            onValueChange = { newValue ->
                isDragging = true
                dragPosition = (newValue * duration).toLong()
            },
            onValueChangeFinished = {
                isDragging = false
                // 时长未就绪时不提交 seek，避免跳动到 0
                if (duration > 0) onProgressChange(dragPosition)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .tvVerticalDpadFocusIfTv(),
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.30f)
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            },
            track = { _ ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(Color.White.copy(alpha = 0.30f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(displayProgress)
                        .height(3.dp)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(Color.White)
                )
            }
        )

        // 时间显示
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(if (isDragging) dragPosition else currentPosition),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                text = formatTime(duration),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * 格式化时间
 */
private fun formatTime(millis: Long): String {
    if (millis <= 0) return "00:00"
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

/**
 * 获取播放模式图标
 */
private fun getPlayModeIcon(playMode: PlayMode): androidx.compose.ui.graphics.vector.ImageVector {
    return when (playMode) {
        PlayMode.SEQUENCE -> Icons.Outlined.Repeat
        PlayMode.SINGLE_LOOP -> Icons.Filled.RepeatOne
        PlayMode.LIST_LOOP -> Icons.Filled.Repeat
        PlayMode.RANDOM -> Icons.Outlined.Shuffle
        PlayMode.INTELLIGENCE -> Icons.Outlined.AutoAwesome
    }
}

/**
 * 播放模式显示名称
 */
private val PlayMode.displayName: String
    get() = when (this) {
        PlayMode.SEQUENCE -> "顺序播放"
        PlayMode.SINGLE_LOOP -> "单曲循环"
        PlayMode.LIST_LOOP -> "列表循环"
        PlayMode.RANDOM -> "随机播放"
        PlayMode.INTELLIGENCE -> "心动模式"
    }

/**
 * 收藏红心颜色（Apple Music 红，与歌词页一致）
 */
private val FavoriteRed = Color(0xFFFA2D48)

/**
 * 全屏播放器预览
 */
@Composable
fun FullPlayerPreview() {
    AlgerMusicTheme {
        FullPlayer(
            playerState = PlayerState(
                currentSong = com.alger.music.player.model.Song(
                    id = "1",
                    title = "起风了",
                    artist = "买辣椒也用券",
                    coverUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"
                ),
                isPlaying = true,
                currentPosition = 120000L,
                duration = 325000L,
                bufferedPosition = 180000L,
                playMode = PlayMode.LIST_LOOP
            )
        )
    }
}
