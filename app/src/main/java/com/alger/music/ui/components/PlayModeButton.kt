package com.alger.music.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alger.music.player.PlayMode
import com.alger.music.ui.theme.*

/**
 * 播放模式按钮组件
 *
 * @param playMode 当前播放模式
 * @param onPlayModeChange 播放模式变化回调
 * @param showLabel 是否显示标签
 */
@Composable
fun PlayModeButton(
    playMode: PlayMode,
    modifier: Modifier = Modifier,
    onPlayModeChange: (PlayMode) -> Unit = {},
    showLabel: Boolean = false,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .clickable(enabled = enabled) { onPlayModeChange(nextPlayMode(playMode)) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { onPlayModeChange(nextPlayMode(playMode)) },
            modifier = Modifier.size(40.dp),
            enabled = enabled
        ) {
            Icon(
                imageVector = getPlayModeIcon(playMode),
                contentDescription = playMode.displayName,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }

        if (showLabel) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = playMode.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

/**
 * 获取下一个播放模式
 */
private fun nextPlayMode(currentMode: PlayMode): PlayMode {
    return when (currentMode) {
        PlayMode.SEQUENCE -> PlayMode.SINGLE_LOOP
        PlayMode.SINGLE_LOOP -> PlayMode.LIST_LOOP
        PlayMode.LIST_LOOP -> PlayMode.RANDOM
        PlayMode.RANDOM -> PlayMode.INTELLIGENCE
        PlayMode.INTELLIGENCE -> PlayMode.SEQUENCE
    }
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
 * 播放模式选择器组件
 */
@Composable
fun PlayModeSelector(
    currentMode: PlayMode,
    modifier: Modifier = Modifier,
    onModeSelected: (PlayMode) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "播放模式",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        PlayMode.entries.forEach { mode ->
            PlayModeItem(
                mode = mode,
                isSelected = mode == currentMode,
                onClick = { onModeSelected(mode) }
            )
        }
    }
}

/**
 * 单个播放模式选项组件
 */
@Composable
private fun PlayModeItem(
    mode: PlayMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = getPlayModeIcon(mode),
            contentDescription = mode.displayName,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = mode.displayName,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "已选择",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * 播放模式面板组件
 */
@Composable
fun PlayModePanel(
    currentMode: PlayMode,
    modifier: Modifier = Modifier,
    onModeChange: (PlayMode) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // 标题
        Text(
            text = "播放模式",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 当前模式
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = getPlayModeIcon(currentMode),
                    contentDescription = currentMode.displayName,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "当前模式",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = currentMode.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 模式列表
        PlayModeSelector(
            currentMode = currentMode,
            onModeSelected = onModeChange
        )
    }
}

/**
 * 播放模式按钮预览
 */
@Composable
fun PlayModeButtonPreview() {
    var playMode by remember { mutableStateOf(PlayMode.LIST_LOOP) }

    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            PlayModeButton(
                playMode = playMode,
                onPlayModeChange = { playMode = it },
                showLabel = true
            )
        }
    }
}