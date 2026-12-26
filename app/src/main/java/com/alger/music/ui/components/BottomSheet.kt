package com.alger.music.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.*
import kotlin.math.roundToInt

/**
 * 底部抽屉状态
 */
enum class BottomSheetState {
    HIDDEN,       // 隐藏
    COLLAPSED,    // 收起
    EXPANDED,     // 展开
    HALF_EXPANDED // 半展开
}

/**
 * 底部抽屉组件
 *
 * @param isVisible 是否可见
 * @param sheetState 抽屉状态
 * @param showDragHandle 是否显示拖拽手柄
 * @param showScrim 是否显示遮罩
 * @param scrimColor 遮罩颜色
 * @param onDismiss 关闭回调
 * @param onStateChanged 状态变化回调
 * @param content 抽屉内容
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
    showDragHandle: Boolean = true,
    showScrim: Boolean = true,
    scrimColor: Color = Color.Black.copy(alpha = 0.5f),
    onDismiss: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    if (isVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            modifier = modifier,
            sheetState = sheetState,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = 0.dp,
                bottomEnd = 0.dp
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            scrimColor = if (showScrim) scrimColor else Color.Transparent,
            dragHandle = if (showDragHandle) {
                {
                    BottomSheetDragHandle()
                }
            } else null,
            content = content
        )
    }
}

/**
 * 底部抽屉拖拽手柄
 */
@Composable
fun BottomSheetDragHandle(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(32.dp)
                .height(4.dp),
            shape = RoundedCornerShape(2.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        ) {}
    }
}

/**
 * 自定义底部抽屉组件（可拖拽）
 */
@Composable
fun CustomBottomSheet(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    initialHeight: Float = 0.5f, // 初始高度比例 (0-1)
    maxHeight: Float = 0.9f,     // 最大高度比例
    minHeight: Float = 0.3f,     // 最小高度比例
    showDragHandle: Boolean = true,
    onDismiss: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    var sheetHeight by remember { mutableFloatStateOf(initialHeight) }
    val screenHeight = 800f // 假设屏幕高度，实际使用时需要获取真实高度

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(300, easing = EaseOut)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(300, easing = EaseIn)
        ) + fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(sheetHeight)
                .offset { IntOffset(0, ((1 - sheetHeight) * screenHeight).roundToInt()) }
                .clip(RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                ))
                .background(MaterialTheme.colorScheme.surface)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            // 根据高度决定最终状态
                            if (sheetHeight < minHeight) {
                                onDismiss()
                            } else if (sheetHeight > maxHeight * 0.8f) {
                                sheetHeight = maxHeight
                            } else if (sheetHeight < minHeight * 1.2f) {
                                sheetHeight = minHeight
                            }
                        },
                        onVerticalDrag = { _, dragAmount ->
                            val newHeight = sheetHeight - (dragAmount / screenHeight)
                            sheetHeight = newHeight.coerceIn(minHeight, maxHeight)
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 拖拽手柄
                if (showDragHandle) {
                    BottomSheetDragHandle()
                }

                // 内容
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    content = content
                )
            }
        }
    }
}

/**
 * 简单底部抽屉组件
 */
@Composable
fun SimpleBottomSheet(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismiss: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(300)
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(300)
        ) + fadeOut()
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                )),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 拖拽手柄
                BottomSheetDragHandle()

                // 标题
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // 内容
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    content = content
                )
            }
        }
    }
}

/**
 * 选项底部抽屉组件
 */
@Composable
fun OptionsBottomSheet(
    isVisible: Boolean,
    options: List<BottomSheetOption>,
    modifier: Modifier = Modifier,
    title: String? = null,
    onOptionSelected: (BottomSheetOption) -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    SimpleBottomSheet(
        isVisible = isVisible,
        modifier = modifier,
        title = title,
        onDismiss = onDismiss
    ) {
        options.forEach { option ->
            OptionItem(
                option = option,
                onClick = {
                    onOptionSelected(option)
                    onDismiss()
                }
            )
        }
    }
}

/**
 * 底部抽屉选项
 */
data class BottomSheetOption(
    val id: String,
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val enabled: Boolean = true
)

/**
 * 选项项组件
 */
@Composable
private fun OptionItem(
    option: BottomSheetOption,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = option.enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (option.icon != null) {
            Icon(
                imageVector = option.icon,
                contentDescription = option.title,
                tint = if (option.enabled)
                    MaterialTheme.colorScheme.onSurface
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
        }

        Text(
            text = option.title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (option.enabled)
                MaterialTheme.colorScheme.onSurface
            else
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

/**
 * 底部抽屉预览
 */
@Composable
fun BottomSheetPreview() {
    var isVisible by remember { mutableStateOf(true) }

    AlgerMusicTheme {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Button(
                onClick = { isVisible = true },
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text("显示底部抽屉")
            }

            SimpleBottomSheet(
                isVisible = isVisible,
                title = "更多操作",
                onDismiss = { isVisible = false }
            ) {
                repeat(5) { index ->
                    Text(
                        text = "选项 $index",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}