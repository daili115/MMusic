package com.alger.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 电台详情页组件
 *
 * @param radio 电台数据
 * @param programs 节目列表
 * @param isLoading 是否加载中
 * @param onProgramClick 节目点击回调
 * @param onSubscribe 订阅回调
 */
@Composable
fun RadioDetailScreen(
    radio: Radio?,
    modifier: Modifier = Modifier,
    programs: List<Program> = emptyList(),
    isLoading: Boolean = false,
    onProgramClick: (Program) -> Unit = {},
    onSubscribe: () -> Unit = {}
) {
    if (radio == null) {
        if (isLoading) {
            FullScreenLoading()
        } else {
            EmptyState(type = EmptyStateType.NO_DATA)
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        // 电台信息头部
        item {
            RadioHeader(
                radio = radio,
                onSubscribe = onSubscribe
            )
        }

        // 节目列表
        if (isLoading) {
            item {
                ListLoadingIndicator()
            }
        } else if (programs.isEmpty()) {
            item {
                EmptyState(
                    type = EmptyStateType.NO_DATA,
                    modifier = Modifier.height(200.dp)
                )
            }
        } else {
            items(programs) { program ->
                ProgramItem(
                    program = program,
                    onClick = { onProgramClick(program) }
                )
            }
        }
    }
}

/**
 * 电台头部组件
 */
@Composable
private fun RadioHeader(
    radio: Radio,
    modifier: Modifier = Modifier,
    onSubscribe: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 封面和信息
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面
            AsyncImage(
                model = radio.picUrl,
                contentDescription = "电台封面",
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            // 信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = radio.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )

                // 主播
                if (radio.dj != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = radio.dj.avatarUrl,
                            contentDescription = "主播头像",
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = radio.dj.nickname,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 统计信息
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${radio.programCount}期",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${radio.subCount}订阅",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 描述
        if (!radio.desc.isNullOrBlank()) {
            Text(
                text = radio.desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 订阅按钮
        Button(
            onClick = onSubscribe,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(
                imageVector = if (radio.subed) Icons.Filled.Check else Icons.Filled.Add,
                contentDescription = if (radio.subed) "已订阅" else "订阅",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (radio.subed) "已订阅" else "订阅")
        }

        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
    }
}

/**
 * 节目项组件
 */
@Composable
private fun ProgramItem(
    program: Program,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 封面
        AsyncImage(
            model = program.coverUrl,
            contentDescription = "节目封面",
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = program.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${program.listenerCount}次播放",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatDuration(program.duration),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 播放按钮
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "播放",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * 格式化时长
 */
private fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

/**
 * 电台详情页预览
 */
@Composable
fun RadioDetailScreenPreview() {
    val sampleRadio = Radio(
        id = 1,
        name = "音乐故事",
        picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
        desc = "分享音乐背后的故事",
        programCount = 100,
        subCount = 5000,
        dj = DjUser(userId = 1, nickname = "音乐主播")
    )

    val samplePrograms = listOf(
        Program(
            id = 1,
            name = "第一期：周杰伦的音乐之路",
            coverUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            listenerCount = 10000,
            duration = 1800000
        )
    )

    AlgerMusicTheme {
        RadioDetailScreen(
            radio = sampleRadio,
            programs = samplePrograms
        )
    }
}