package com.alger.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.*
import com.alger.music.ui.tv.tvVerticalDpadFocusIfTv

/**
 * 播放速度选择器组件
 *
 * @param currentSpeed 当前播放速度
 * @param speeds 可选速度列表
 * @param onSpeedChange 速度变化回调
 */
@Composable
fun PlaybackSpeedSelector(
    currentSpeed: Float,
    modifier: Modifier = Modifier,
    speeds: List<Float> = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f),
    onSpeedChange: (Float) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 标题
        Text(
            text = "播放速度",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // 速度选项
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(speeds) { speed ->
                SpeedItem(
                    speed = speed,
                    isSelected = speed == currentSpeed,
                    onClick = { onSpeedChange(speed) }
                )
            }
        }
    }
}

/**
 * 单个速度选项组件
 */
@Composable
private fun SpeedItem(
    speed: Float,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(64.dp)
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = if (isSelected) 0.dp else 1.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (speed == 1.0f) "正常" else "${speed}x",
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 播放速度滑块组件
 */
@Composable
fun PlaybackSpeedSlider(
    currentSpeed: Float,
    modifier: Modifier = Modifier,
    minSpeed: Float = 0.5f,
    maxSpeed: Float = 2.0f,
    onSpeedChange: (Float) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // 标题和当前速度
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "播放速度",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = if (currentSpeed == 1.0f) "正常" else "${currentSpeed}x",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 滑块
        Slider(
            value = currentSpeed,
            onValueChange = onSpeedChange,
            modifier = Modifier.fillMaxWidth().tvVerticalDpadFocusIfTv(),
            valueRange = minSpeed..maxSpeed,
            steps = 5,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        // 速度标签
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${minSpeed}x",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "正常",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${maxSpeed}x",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 播放速度控制面板组件
 */
@Composable
fun PlaybackSpeedPanel(
    currentSpeed: Float,
    modifier: Modifier = Modifier,
    onSpeedChange: (Float) -> Unit = {},
    onReset: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // 标题
        Text(
            text = "播放速度",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 快捷选项
        PlaybackSpeedSelector(
            currentSpeed = currentSpeed,
            onSpeedChange = onSpeedChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 精确调节滑块
        PlaybackSpeedSlider(
            currentSpeed = currentSpeed,
            onSpeedChange = onSpeedChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 重置按钮
        OutlinedButton(
            onClick = onReset,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("恢复默认速度")
        }
    }
}

/**
 * 播放速度预览
 */
@Composable
fun PlaybackSpeedSelectorPreview() {
    var currentSpeed by remember { mutableFloatStateOf(1.0f) }

    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            PlaybackSpeedSelector(
                currentSpeed = currentSpeed,
                onSpeedChange = { currentSpeed = it }
            )
        }
    }
}