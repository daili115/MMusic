package com.alger.music.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.*
import kotlin.math.sin

/**
 * 加载指示器样式
 */
enum class LoadingIndicatorStyle {
    CIRCULAR,      // 圆形旋转指示器
    LINEAR,        // 线性进度指示器
    DOTS,          // 点状指示器
    PULSE,         // 脉冲指示器
    MUSIC          // 音乐波形指示器
}

/**
 * 加载指示器组件
 *
 * @param style 指示器样式
 * @param size 指示器大小
 * @param color 指示器颜色
 * @param isLoading 是否正在加载
 */
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    style: LoadingIndicatorStyle = LoadingIndicatorStyle.CIRCULAR,
    size: Int = 48,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
    isLoading: Boolean = true
) {
    if (!isLoading) return

    when (style) {
        LoadingIndicatorStyle.CIRCULAR -> CircularLoadingIndicator(
            modifier = modifier,
            size = size,
            color = color
        )
        LoadingIndicatorStyle.LINEAR -> LinearLoadingIndicator(
            modifier = modifier,
            color = color
        )
        LoadingIndicatorStyle.DOTS -> DotsLoadingIndicator(
            modifier = modifier,
            color = color
        )
        LoadingIndicatorStyle.PULSE -> PulseLoadingIndicator(
            modifier = modifier,
            size = size,
            color = color
        )
        LoadingIndicatorStyle.MUSIC -> MusicLoadingIndicator(
            modifier = modifier,
            color = color
        )
    }
}

/**
 * 圆形加载指示器（MD3 Expressive 液态圆斑）
 */
@Composable
private fun CircularLoadingIndicator(
    modifier: Modifier,
    size: Int,
    color: androidx.compose.ui.graphics.Color
) {
    ContainedLoadingIndicator(
        modifier = modifier,
        size = (size * 0.92).dp,
        color = color
    )
}

/**
 * 线性进度加载指示器（MD3 Expressive 不确定形态波浪）
 */
@Composable
private fun LinearLoadingIndicator(
    modifier: Modifier,
    color: androidx.compose.ui.graphics.Color
) {
    WavyProgressIndicator(
        progress = null,
        strokeWidth = 3.dp,
        amplitude = 2.5.dp,
        activeColor = color,
        modifier = modifier
    )
}

/**
 * 点状加载指示器
 */
@Composable
private fun DotsLoadingIndicator(
    modifier: Modifier,
    color: androidx.compose.ui.graphics.Color
) {
    val transition = rememberInfiniteTransition(label = "dots")
    
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val scale by transition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = index * 200),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )
            
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .scale(scale)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(8.dp),
                    shape = MaterialTheme.shapes.small,
                    color = color
                ) {}
            }
        }
    }
}

/**
 * 脉冲加载指示器
 */
@Composable
private fun PulseLoadingIndicator(
    modifier: Modifier,
    size: Int,
    color: androidx.compose.ui.graphics.Color
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    
    val scale by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    
    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size((size * 0.6).dp)
                .scale(scale),
            shape = MaterialTheme.shapes.extraLarge,
            color = color.copy(alpha = alpha)
        ) {}
    }
}

/**
 * 音乐波形加载指示器
 */
@Composable
private fun MusicLoadingIndicator(
    modifier: Modifier,
    color: androidx.compose.ui.graphics.Color
) {
    val transition = rememberInfiniteTransition(label = "music")
    
    Row(
        modifier = modifier.height(24.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            val height by transition.animateFloat(
                initialValue = 4f,
                targetValue = 24f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, delayMillis = index * 100),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$index"
            )
            
            Surface(
                modifier = Modifier
                    .width(4.dp)
                    .height(height.dp),
                shape = MaterialTheme.shapes.small,
                color = color
            ) {}
        }
    }
}

/**
 * 全屏加载指示器（MD3 Expressive 风格波浪进度条）
 */
@Composable
fun FullScreenLoading(
    modifier: Modifier = Modifier,
    message: String? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ContainedLoadingIndicator(
                modifier = Modifier.size(56.dp),
                color = MaterialTheme.colorScheme.primary
            )

            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 列表加载指示器（MD3 Expressive 风格波浪进度条）
 */
@Composable
fun ListLoadingIndicator(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        LinearLoadingIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * 加载更多指示器（MD3 Expressive 风格波浪进度条）
 */
@Composable
fun LoadMoreIndicator(
    modifier: Modifier = Modifier,
    isLoading: Boolean = true
) {
    if (isLoading) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearLoadingIndicator(
                    modifier = Modifier.width(72.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "加载中...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 加载指示器预览
 */
@Composable
fun LoadingIndicatorPreview() {
    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "圆形指示器",
                style = MaterialTheme.typography.titleMedium
            )
            LoadingIndicator(style = LoadingIndicatorStyle.CIRCULAR)
            
            Text(
                text = "点状指示器",
                style = MaterialTheme.typography.titleMedium
            )
            LoadingIndicator(style = LoadingIndicatorStyle.DOTS)
            
            Text(
                text = "音乐波形指示器",
                style = MaterialTheme.typography.titleMedium
            )
            LoadingIndicator(style = LoadingIndicatorStyle.MUSIC)
        }
    }
}