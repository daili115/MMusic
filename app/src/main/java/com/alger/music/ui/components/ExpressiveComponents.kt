package com.alger.music.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.ExpressiveSprings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive 组件库（material3 1.4.0 上自绘实现）：
 * - Modifier.pressScale：M3E 标志性的按压弹性缩放
 * - WavyProgressIndicator：波浪进度条（确定/不确定两种形态）
 * - ContainedLoadingIndicator：液态波浪圆斑加载指示器
 */

/**
 * M3 Expressive 按压弹性：按下轻微缩小、松手果冻式回弹。
 * 注意：仅观察按下/抬起，不消费事件，因此可与后续的 clickable 共存
 * （detectTapGestures 会消费 down 导致 clickable 失效，这里必须手动观察）。
 * （Composable 修饰符工厂：composed 在 foundation 1.9 已移除）
 */
@Composable
fun Modifier.pressScale(pressedScale: Float = 0.94f): Modifier {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = ExpressiveSprings.bouncy(),
        label = "pressScale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            awaitEachGesture {
                // 非消费式观察：不抢走 clickable 的事件
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                do {
                    val event = awaitPointerEvent()
                } while (event.changes.any { it.pressed })
                pressed = false
            }
        }
}

/**
 * M3 Expressive 按压综合反馈：按压缩放 + 圆角形状变形（M3E 标志性的 shape morph）。
 * 按下时容器缩小且圆角收拢，松手弹簧回弹。
 * 仅观察按下/抬起，不消费事件，可与后续的 clickable 共存。
 */
@Composable
fun Modifier.pressExpress(
    pressedScale: Float = 0.94f,
    baseCorner: Dp? = null,
    pressedCorner: Dp? = null
): Modifier {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = ExpressiveSprings.bouncy(),
        label = "pressExpressScale"
    )
    val radius by animateDpAsState(
        targetValue = if (pressed && pressedCorner != null && baseCorner != null) pressedCorner else (baseCorner ?: 0.dp),
        animationSpec = ExpressiveSprings.bouncy(stiffness = 600f),
        label = "pressExpressCorner"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (baseCorner != null) {
                Modifier.clip(RoundedCornerShape(radius))
            } else Modifier
        )
        .pointerInput(Unit) {
            awaitEachGesture {
                // 非消费式观察：不抢走 clickable 的事件
                awaitFirstDown(requireUnconsumed = false)
                pressed = true
                do {
                    val event = awaitPointerEvent()
                } while (event.changes.any { it.pressed })
                pressed = false
            }
        }
}

/**
 * M3 Expressive 连体按钮组：相邻按钮以小圆角相连、首尾大圆角，
 * 形成 M3E Button Group 的"连体胶囊"轮廓。
 *
 * @param buttons 每个按钮的内容（通常为 IconButton）
 */
@Composable
fun ExpressiveButtonGroup(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    innerCorner: Dp = 7.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    buttons: List<@Composable () -> Unit>
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        buttons.forEachIndexed { index, button ->
            val isFirst = index == 0
            val isLast = index == buttons.lastIndex
            val shape = RoundedCornerShape(
                topStart = if (isFirst) cornerRadius else innerCorner,
                bottomStart = if (isFirst) cornerRadius else innerCorner,
                topEnd = if (isLast) cornerRadius else innerCorner,
                bottomEnd = if (isLast) cornerRadius else innerCorner
            )
            Surface(
                shape = shape,
                color = containerColor,
                modifier = Modifier.pressScale(0.92f)
            ) {
                Box(
                    modifier = Modifier.size(width = 64.dp, height = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    button()
                }
            }
        }
    }
}

/**
 * M3 Expressive 波浪进度条。
 *
 * @param progress 0f..1f；为 null 时进入不确定形态（波浪持续流动）
 * @param strokeWidth 波浪线宽
 * @param amplitude 波浪振幅（峰值）
 * @param activeColor 进度/波浪颜色；trackColor 背景轨道颜色
 */
@Composable
fun WavyProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    strokeWidth: Dp = 3.dp,
    amplitude: Dp = 2.5.dp,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
) {
    val transition = rememberInfiniteTransition(label = "wavyProgress")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
        label = "wavy_phase"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wavy_breathe"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height((strokeWidth.value * 2 + amplitude.value * 2 + 2).dp)
    ) {
        val midY = size.height / 2f
        val strokePx = strokeWidth.toPx()
        val amp = amplitude.toPx()

        // 背景轨道（确定形态才画）
        if (progress != null) {
            drawLine(
                color = trackColor,
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        val head = if (progress != null) size.width * progress.coerceIn(0f, 1f) else size.width
        if (head <= 0f) return@Canvas

        // 波浪：靠近进度头部振幅最大，向起点方向衰减；不确定形态全宽均匀呼吸
        val wavelength = size.width / 4.2f
        val path = Path()
        var x = 0f
        while (x <= head) {
            val decay = if (progress != null) {
                // 波前两侧 40% 区域振幅明显，向前端收敛到峰值
                val t = (x / head).coerceIn(0f, 1f)
                (0.35f + 0.65f * t)
            } else 1f
            val y = midY - amp * decay * breathe *
                    sin((x / wavelength * 2 * PI).toDouble() + phase.toDouble()).toFloat()
            if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
            x += 4f
        }
        drawPath(
            path = path,
            color = activeColor,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
    }
}

/**
 * 可拖拽/点按跳转的波浪进度条（迷你播放器胶囊上方使用）。
 *
 * @param progress 0f..1f
 * @param bufferedProgress 0f..1f
 * @param onProgressChange 拖动/点按时回调目标位置（毫秒）
 */
@Composable
fun WavySeekBar(
    progress: Float,
    bufferedProgress: Float,
    duration: Long,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    onProgressChange: (Long) -> Unit = {}
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableStateOf(0f) }
    val display = if (isDragging) dragProgress else progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(18.dp)
            .pointerInput(duration) {
                detectTapGestures(
                    onPress = { offset ->
                        val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                        dragProgress = fraction
                        isDragging = true
                        try {
                            awaitRelease()
                        } finally {
                            isDragging = false
                        }
                        if (duration > 0) {
                            onProgressChange((fraction * duration).toLong())
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // 缓冲进度（细线）
        if (bufferedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(bufferedProgress.coerceIn(0f, 1f))
                    .height(2.dp)
                    .background(
                        activeColor.copy(alpha = 0.25f),
                        RoundedCornerShape(1.dp)
                    )
            )
        }
        // 波浪进度（拖动时振幅加大，给"抓取"手感）
        WavyProgressIndicator(
            progress = display,
            strokeWidth = 2.5.dp,
            amplitude = if (isDragging) 4.dp else 2.2.dp,
            activeColor = activeColor,
            modifier = Modifier
        )
    }
}

/**
 * M3 Expressive 液态加载指示器：边缘呈波浪形旋转呼吸的圆斑。
 */
@Composable
fun ContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val transition = rememberInfiniteTransition(label = "contained")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "blob_phase"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(900, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "blob_breathe"
    )

    Canvas(modifier = modifier.size(size)) {
        val radius = (size.toPx() / 2f) * 0.62f
        val amp = radius * 0.16f * breathe
        val lobes = 5
        val path = Path()
        val steps = 120
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
            val r = radius + amp * sin(lobes * theta + phase * 3f) +
                    amp * 0.5f * cos(lobes / 2f * theta - phase * 2f)
            val cx = this.center.x + r * cos(theta)
            val cy = this.center.y + r * sin(theta)
            if (i == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
        }
        path.close()
        drawPath(path = path, color = color)

        // 中心小圆点，呼应 M3E contained 指示器的"核心"
        drawCircle(
            color = color.copy(alpha = (0.35f * breathe).coerceAtMost(0.5f)),
            radius = radius * 0.32f * breathe,
            center = this.center
        )
    }
}

/** 底部导航项描述 */
data class NavItemSpec(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * M3 Expressive 底部导航：选中项药丸指示器弹性展开 + 图标果冻弹跳。
 * 替代默认 NavigationBar，保留同等的系统导航栏避让。
 */
@Composable
fun ExpressiveNavigationBar(
    items: List<NavItemSpec>,
    selectedIndex: Int,
    onItemSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    // 图标果冻弹跳（M3E bouncy spring）
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.15f else 1f,
                        animationSpec = ExpressiveSprings.bouncy(stiffness = 700f),
                        label = "navIconScale_$index"
                    )
                    // 药丸指示器：弹性缩放出现/消失
                    val pillScale by animateFloatAsState(
                        targetValue = if (selected) 1f else 0f,
                        animationSpec = ExpressiveSprings.bouncy(stiffness = 800f),
                        label = "navPillScale_$index"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(stiffness = 1600f),
                        label = "navIconTint_$index"
                    )
                    val labelTint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(stiffness = 1600f),
                        label = "navLabelTint_$index"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onItemSelect(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            // 药丸背景
                            Surface(
                                modifier = Modifier
                                    .size(width = 52.dp, height = 30.dp)
                                    .scale(pillScale),
                                shape = RoundedCornerShape(15.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {}
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(24.dp)
                                    .scale(iconScale)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = labelTint
                        )
                    }
                }
            }
            // 系统导航栏避让
            Spacer(
                modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
            )
        }
    }
}
