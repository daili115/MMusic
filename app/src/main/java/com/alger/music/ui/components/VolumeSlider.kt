package com.alger.music.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.*

/**
 * 音量滑块组件
 *
 * @param volume 当前音量 (0-100)
 * @param onVolumeChange 音量变化回调
 * @param showIcon 是否显示图标
 * @param showValue 是否显示数值
 */
@Composable
fun VolumeSlider(
    volume: Int,
    modifier: Modifier = Modifier,
    onVolumeChange: (Int) -> Unit = {},
    showIcon: Boolean = true,
    showValue: Boolean = false,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 音量图标
        if (showIcon) {
            IconButton(
                onClick = {
                    if (volume > 0) {
                        onVolumeChange(0)
                    } else {
                        onVolumeChange(50)
                    }
                },
                modifier = Modifier.size(40.dp),
                enabled = enabled
            ) {
                Icon(
                    imageVector = getVolumeIcon(volume),
                    contentDescription = "音量",
                    tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        // 音量滑块
        Slider(
            value = volume.toFloat(),
            onValueChange = { newValue ->
                onVolumeChange(newValue.toInt())
            },
            modifier = Modifier.weight(1f),
            valueRange = 0f..100f,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        // 音量数值
        if (showValue) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$volume%",
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.width(40.dp)
            )
        }
    }
}

/**
 * 获取音量图标
 */
private fun getVolumeIcon(volume: Int): androidx.compose.ui.graphics.vector.ImageVector {
    return when {
        volume == 0 -> Icons.Outlined.VolumeOff
        volume <= 30 -> Icons.Outlined.VolumeMute
        volume <= 70 -> Icons.Outlined.VolumeDown
        else -> Icons.Filled.VolumeUp
    }
}

/**
 * 竖向音量滑块组件
 */
@Composable
fun VerticalVolumeSlider(
    volume: Int,
    modifier: Modifier = Modifier,
    onVolumeChange: (Int) -> Unit = {},
    showIcon: Boolean = true,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .width(48.dp)
            .height(200.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 音量图标
        if (showIcon) {
            IconButton(
                onClick = {
                    if (volume > 0) {
                        onVolumeChange(0)
                    } else {
                        onVolumeChange(50)
                    }
                },
                modifier = Modifier.size(40.dp),
                enabled = enabled
            ) {
                Icon(
                    imageVector = getVolumeIcon(volume),
                    contentDescription = "音量",
                    tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 竖向滑块
        VerticalSlider(
            value = volume.toFloat(),
            onValueChange = { newValue ->
                onVolumeChange(newValue.toInt())
            },
            modifier = Modifier
                .width(40.dp)
                .height(120.dp),
            valueRange = 0f..100f,
            enabled = enabled
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 音量数值
        Text(
            text = "$volume",
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

/**
 * 竖向滑块组件
 */
@Composable
private fun VerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true
) {
    // 反转值，因为竖向滑块是从上到下递减
    val reversedValue = valueRange.endInclusive - value + valueRange.start

    Slider(
        value = reversedValue,
        onValueChange = { newValue ->
            // 反转回正常值
            val normalValue = valueRange.endInclusive - newValue + valueRange.start
            onValueChange(normalValue)
        },
        modifier = modifier,
        valueRange = valueRange,
        enabled = enabled,
        colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.primary,
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

/**
 * 音量控制面板组件
 */
@Composable
fun VolumeControlPanel(
    volume: Int,
    modifier: Modifier = Modifier,
    onVolumeChange: (Int) -> Unit = {},
    onMute: () -> Unit = {},
    onMaxVolume: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // 标题
        Text(
            text = "音量控制",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 音量滑块
        VolumeSlider(
            volume = volume,
            onVolumeChange = onVolumeChange,
            showIcon = true,
            showValue = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 快捷按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // 静音按钮
            OutlinedButton(
                onClick = onMute,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VolumeOff,
                    contentDescription = "静音",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("静音")
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 最大音量按钮
            OutlinedButton(
                onClick = onMaxVolume,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.VolumeUp,
                    contentDescription = "最大音量",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("最大")
            }
        }
    }
}

/**
 * 音量滑块预览
 */
@Composable
fun VolumeSliderPreview() {
    var volume by remember { mutableIntStateOf(50) }

    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            VolumeSlider(
                volume = volume,
                onVolumeChange = { volume = it },
                showIcon = true,
                showValue = true
            )
        }
    }
}