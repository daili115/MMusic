package com.alger.music.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.*

/**
 * 空状态类型
 */
enum class EmptyStateType {
    NO_DATA,          // 无数据
    NO_RESULTS,       // 无搜索结果
    NO_PLAYLIST,      // 无歌单
    NO_SONGS,         // 无歌曲
    NO_DOWNLOADS,     // 无下载
    NO_HISTORY,       // 无历史
    NO_FAVORITES,     // 无收藏
    NETWORK_ERROR,    // 网络错误
    LOAD_ERROR,       // 加载错误
    CUSTOM            // 自定义
}

/**
 * 空状态组件
 *
 * @param type 空状态类型
 * @param title 标题（自定义时使用）
 * @param message 描述信息（自定义时使用）
 * @param icon 图标（自定义时使用）
 * @param actionText 操作按钮文本
 * @param onAction 操作按钮点击事件
 */
@Composable
fun EmptyState(
    modifier: Modifier = Modifier,
    type: EmptyStateType = EmptyStateType.NO_DATA,
    title: String? = null,
    message: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    actionText: String? = null,
    onAction: () -> Unit = {}
) {
    val (displayTitle, displayMessage, displayIcon) = when (type) {
        EmptyStateType.NO_DATA -> Triple(
            "暂无数据",
            "这里还没有任何内容",
            Icons.Filled.FolderOff
        )
        EmptyStateType.NO_RESULTS -> Triple(
            "未找到结果",
            "试试其他关键词搜索",
            Icons.Filled.SearchOff
        )
        EmptyStateType.NO_PLAYLIST -> Triple(
            "暂无歌单",
            "去发现更多精彩歌单",
            Icons.Filled.LibraryMusic
        )
        EmptyStateType.NO_SONGS -> Triple(
            "暂无歌曲",
            "去搜索喜欢的歌曲",
            Icons.Filled.MusicNote
        )
        EmptyStateType.NO_DOWNLOADS -> Triple(
            "暂无下载",
            "去下载喜欢的歌曲",
            Icons.Filled.Download
        )
        EmptyStateType.NO_HISTORY -> Triple(
            "暂无播放历史",
            "开始播放歌曲吧",
            Icons.Filled.History
        )
        EmptyStateType.NO_FAVORITES -> Triple(
            "暂无收藏",
            "去收藏喜欢的歌曲",
            Icons.Filled.FavoriteBorder
        )
        EmptyStateType.NETWORK_ERROR -> Triple(
            "网络连接失败",
            "请检查网络连接后重试",
            Icons.Filled.WifiOff
        )
        EmptyStateType.LOAD_ERROR -> Triple(
            "加载失败",
            "请稍后重试",
            Icons.Filled.ErrorOutline
        )
        EmptyStateType.CUSTOM -> Triple(
            title ?: "暂无内容",
            message ?: "",
            icon ?: Icons.Filled.Info
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 图标
            Icon(
                imageVector = displayIcon,
                contentDescription = displayTitle,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )

            // 标题
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            // 描述
            if (displayMessage.isNotBlank()) {
                Text(
                    text = displayMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // 操作按钮
            if (!actionText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onAction,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = actionText)
                }
            }
        }
    }
}

/**
 * 简单空状态组件
 */
@Composable
fun SimpleEmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * 列表空状态组件
 */
@Composable
fun ListEmptyState(
    message: String = "暂无数据",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = message,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 错误状态组件
 */
@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    retryText: String = "重试",
    onRetry: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = "错误",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            OutlinedButton(
                onClick = onRetry,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(text = retryText)
            }
        }
    }
}

/**
 * 网络错误状态组件
 */
@Composable
fun NetworkErrorState(
    modifier: Modifier = Modifier,
    retryText: String = "重试",
    onRetry: () -> Unit = {}
) {
    EmptyState(
        modifier = modifier,
        type = EmptyStateType.NETWORK_ERROR,
        actionText = retryText,
        onAction = onRetry
    )
}

/**
 * 空状态预览
 */
@Composable
fun EmptyStatePreview() {
    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            EmptyState(
                type = EmptyStateType.NO_DATA,
                actionText = "刷新",
                onAction = {}
            )
        }
    }
}