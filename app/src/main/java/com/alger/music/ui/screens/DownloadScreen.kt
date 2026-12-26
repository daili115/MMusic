package com.alger.music.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 下载管理页组件
 *
 * @param downloads 下载列表
 * @param isLoading 是否加载中
 * @param onSongClick 歌曲点击回调
 * @param onPause 暂停下载回调
 * @param onResume 继续下载回调
 * @param onCancel 取消下载回调
 * @param onRetry 重试下载回调
 * @param onClearCompleted 清除已完成回调
 */
@Composable
fun DownloadScreen(
    modifier: Modifier = Modifier,
    downloads: List<DownloadInfo> = emptyList(),
    isLoading: Boolean = false,
    onSongClick: (DownloadInfo) -> Unit = {},
    onPause: (DownloadInfo) -> Unit = {},
    onResume: (DownloadInfo) -> Unit = {},
    onCancel: (DownloadInfo) -> Unit = {},
    onRetry: (DownloadInfo) -> Unit = {},
    onClearCompleted: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 头部
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "下载管理",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            // 统计信息
            val completedCount = downloads.count { it.status == DownloadStatus.COMPLETED }
            val downloadingCount = downloads.count { it.status == DownloadStatus.DOWNLOADING }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (completedCount > 0) {
                    Text(
                        text = "已完成 $completedCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                if (downloadingCount > 0) {
                    Text(
                        text = "下载中 $downloadingCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 清除已完成按钮
        if (downloads.any { it.status == DownloadStatus.COMPLETED }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClearCompleted) {
                    Text(
                        text = "清除已完成",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Divider(modifier = Modifier.fillMaxWidth())

        // 下载列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        if (downloads.isEmpty()) {
            EmptyState(
                type = EmptyStateType.NO_DOWNLOADS,
                actionText = "去下载",
                onAction = {}
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(
                    items = downloads,
                    key = { download -> download.id }
                ) { downloadInfo ->
                    DownloadProgressItem(
                        downloadInfo = downloadInfo,
                        onPause = { onPause(downloadInfo) },
                        onResume = { onResume(downloadInfo) },
                        onCancel = { onCancel(downloadInfo) },
                        onRetry = { onRetry(downloadInfo) }
                    )
                }
            }
        }
    }
}

/**
 * 下载管理页预览
 */
@Composable
fun DownloadScreenPreview() {
    val sampleDownloads = listOf(
        DownloadInfo(
            songName = "起风了",
            artistName = "买辣椒也用券",
            progress = 65,
            status = DownloadStatus.DOWNLOADING,
            fileSize = 1024 * 1024 * 5,
            downloadedSize = 1024 * 1024 * 3
        ),
        DownloadInfo(
            songName = "晴天",
            artistName = "周杰伦",
            progress = 100,
            status = DownloadStatus.COMPLETED,
            fileSize = 1024 * 1024 * 4,
            downloadedSize = 1024 * 1024 * 4
        )
    )

    AlgerMusicTheme {
        DownloadScreen(
            downloads = sampleDownloads
        )
    }
}