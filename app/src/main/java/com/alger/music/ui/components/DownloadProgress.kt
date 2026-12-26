package com.alger.music.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.DownloadInfo
import com.alger.music.data.model.DownloadStatus
import com.alger.music.ui.theme.*

/**
 * 下载进度组件
 *
 * @param downloadInfo 下载信息
 * @param showProgressText 是否显示进度文字
 * @param showSpeed 是否显示下载速度
 */
@Composable
fun DownloadProgress(
    downloadInfo: DownloadInfo,
    modifier: Modifier = Modifier,
    showProgressText: Boolean = true,
    showSpeed: Boolean = false,
    showSize: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 进度条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            // 进度
            val progressColor = when (downloadInfo.status) {
                DownloadStatus.DOWNLOADING -> MaterialTheme.colorScheme.primary
                DownloadStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                DownloadStatus.ERROR -> MaterialTheme.colorScheme.error
                DownloadStatus.PAUSED -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(downloadInfo.progress.toFloat() / 100f)
                    .fillMaxHeight()
                    .background(progressColor)
            )
        }

        // 进度信息
        if (showProgressText || showSize) {
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 状态和进度
                if (showProgressText) {
                    Text(
                        text = getDownloadStatusText(downloadInfo.status, downloadInfo.progress),
                        style = MaterialTheme.typography.labelSmall,
                        color = when (downloadInfo.status) {
                            DownloadStatus.ERROR -> MaterialTheme.colorScheme.error
                            DownloadStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                // 文件大小
                if (showSize) {
                    Text(
                        text = "${downloadInfo.getFormattedDownloadedSize()} / ${downloadInfo.getFormattedFileSize()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 获取下载状态文本
 */
private fun getDownloadStatusText(status: DownloadStatus, progress: Int): String {
    return when (status) {
        DownloadStatus.PENDING -> "等待下载"
        DownloadStatus.DOWNLOADING -> "下载中 $progress%"
        DownloadStatus.PAUSED -> "已暂停 $progress%"
        DownloadStatus.COMPLETED -> "下载完成"
        DownloadStatus.ERROR -> "下载失败"
        DownloadStatus.CANCELLED -> "已取消"
    }
}

/**
 * 下载进度列表项组件
 */
@Composable
fun DownloadProgressItem(
    downloadInfo: DownloadInfo,
    modifier: Modifier = Modifier,
    onPause: () -> Unit = {},
    onResume: () -> Unit = {},
    onCancel: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 文件信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = downloadInfo.songName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = downloadInfo.artistName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            DownloadProgress(
                downloadInfo = downloadInfo,
                showProgressText = true,
                showSize = true
            )
        }

        // 操作按钮
        when (downloadInfo.status) {
            DownloadStatus.DOWNLOADING -> {
                IconButton(onClick = onPause) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = "暂停",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "取消",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            DownloadStatus.PAUSED -> {
                IconButton(onClick = onResume) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "继续",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "取消",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            DownloadStatus.ERROR -> {
                IconButton(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "重试",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            else -> {}
        }
    }
}

/**
 * 简单下载进度指示器
 */
@Composable
fun SimpleDownloadIndicator(
    progress: Int,
    modifier: Modifier = Modifier,
    status: DownloadStatus = DownloadStatus.DOWNLOADING
) {
    Box(
        modifier = modifier.size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { progress.toFloat() / 100f },
            modifier = Modifier.size(24.dp),
            color = when (status) {
                DownloadStatus.DOWNLOADING -> MaterialTheme.colorScheme.primary
                DownloadStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                DownloadStatus.ERROR -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            strokeWidth = 2.dp,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Text(
            text = "$progress",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

/**
 * 下载进度预览
 */
@Composable
fun DownloadProgressPreview() {
    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            DownloadProgress(
                downloadInfo = DownloadInfo(
                    songName = "起风了",
                    artistName = "买辣椒也用券",
                    progress = 65,
                    status = DownloadStatus.DOWNLOADING,
                    fileSize = 1024 * 1024 * 5,
                    downloadedSize = 1024 * 1024 * 3
                )
            )
        }
    }
}