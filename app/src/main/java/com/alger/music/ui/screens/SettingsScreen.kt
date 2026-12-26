package com.alger.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alger.music.ui.theme.*
import com.alger.music.ui.viewmodel.SettingsViewModel

/**
 * 设置页组件（真实设置，持久化到 DataStore）
 *
 * @param onLogout 退出登录回调
 * @param onAbout 跳转关于页回调
 * @param onNavigateToLogin 跳转登录页回调
 * @param onNavigateToPlayerSettings 跳转播放设置回调
 * @param onNavigateToQualitySettings 跳转音质设置回调
 */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onAbout: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToPlayerSettings: () -> Unit = {},
    onNavigateToQualitySettings: () -> Unit = {},
    onNavigateToRecentPlay: () -> Unit = {},
    onNavigateToFavorite: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    // 当前打开的选择对话框（null 表示无）
    var selectDialog by remember { mutableStateOf<SettingSelectRequest?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        // 基础设置
        item {
            SettingsSection(title = "基础设置") {
                SettingSelectRow(
                    icon = Icons.Outlined.Palette,
                    title = "主题模式",
                    value = themeModeLabel(settings.themeMode),
                    onClick = {
                        selectDialog = SettingSelectRequest(
                            title = "主题模式",
                            options = listOf(
                                "跟随系统" to 0,
                                "浅色" to 1,
                                "深色" to 2
                            ),
                            selectedIndex = settings.themeMode,
                            onSelect = { viewModel.setThemeMode(it) }
                        )
                    }
                )
                SettingSelectRow(
                    icon = Icons.Outlined.TextFields,
                    title = "字体风格",
                    value = if (settings.useSerifFont) "衬线（英文）" else "无衬线（默认）",
                    onClick = {
                        selectDialog = SettingSelectRequest(
                            title = "字体风格",
                            options = listOf(
                                "无衬线（默认）" to 0,
                                "衬线（英文）" to 1
                            ),
                            selectedIndex = if (settings.useSerifFont) 1 else 0,
                            onSelect = { viewModel.setUseSerifFont(it == 1) }
                        )
                    }
                )
            }
        }

        // 播放设置
        item {
            SettingsSection(title = "播放设置") {
                SettingSwitchRow(
                    title = "自动播放",
                    subtitle = "启动应用后自动继续上次播放",
                    checked = settings.autoPlay,
                    onCheckedChange = { viewModel.setAutoPlay(it) }
                )
                SettingSelectRow(
                    icon = Icons.Outlined.HighQuality,
                    title = "默认音质",
                    value = qualityLabel(settings.musicQuality),
                    onClick = {
                        selectDialog = SettingSelectRequest(
                            title = "默认音质",
                            options = listOf(
                                "标准 (128kbps)" to "standard",
                                "较高 (192kbps)" to "higher",
                                "极高 (320kbps)" to "exhigh",
                                "无损 (FLAC)" to "lossless",
                                "Hi-Res" to "hires"
                            ),
                            selectedIndex = qualityOptions.indexOf(settings.musicQuality),
                            onSelect = { viewModel.setMusicQuality(qualityOptions[it]) }
                        )
                    }
                )
            }
        }

        // 导航入口
        item {
            SettingsNavSection(
                onLogin = onNavigateToLogin,
                onRecentPlay = onNavigateToRecentPlay,
                onFavorite = onNavigateToFavorite,
                onPlayerSettings = onNavigateToPlayerSettings,
                onQualitySettings = onNavigateToQualitySettings
            )
        }

        // 其他设置
        item {
            SettingsSection(title = "其他") {
                SettingSelectRow(
                    icon = Icons.Outlined.Info,
                    title = "版本",
                    value = com.alger.music.BuildConfig.VERSION_NAME,
                    onClick = onAbout
                )
            }
        }

        // 退出登录
        item {
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Logout,
                    contentDescription = "退出登录",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("退出登录")
            }
        }
    }

    // 选择对话框
    selectDialog?.let { request ->
        SettingSelectDialog(
            request = request,
            onDismiss = { selectDialog = null }
        )
    }
}

/** 播放音质的合法取值（顺序与对话框选项一致） */
private val qualityOptions = listOf("standard", "higher", "exhigh", "lossless", "hires")

private fun qualityLabel(value: String): String {
    val index = qualityOptions.indexOf(value)
    val labels = listOf("标准", "较高", "极高", "无损", "Hi-Res")
    return if (index >= 0) labels[index] else "较高"
}

private fun themeModeLabel(mode: Int): String = when (mode) {
    1 -> "浅色"
    2 -> "深色"
    else -> "跟随系统"
}

/**
 * 选择类设置项的弹窗请求
 *
 * @param title 对话框标题
 * @param options 选项列表（标签 to 值）
 * @param selectedIndex 当前选中索引（-1 表示未选中）
 * @param onSelect 选中回调（传索引）
 */
private data class SettingSelectRequest(
    val title: String,
    val options: List<Pair<String, Any>>,
    val selectedIndex: Int,
    val onSelect: (Int) -> Unit
)

/**
 * 选择对话框（MD3 风格，单选即点即生效）
 */
@Composable
private fun SettingSelectDialog(
    request: SettingSelectRequest,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = request.title,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column {
                request.options.forEachIndexed { index, (label, _) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                request.onSelect(index)
                                onDismiss()
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = index == request.selectedIndex,
                            onClick = {
                                request.onSelect(index)
                                onDismiss()
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/**
 * 设置页导航入口区域
 */
@Composable
private fun SettingsNavSection(
    onLogin: () -> Unit,
    onRecentPlay: () -> Unit,
    onFavorite: () -> Unit,
    onPlayerSettings: () -> Unit,
    onQualitySettings: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "更多",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        SettingsNavRow(
            title = "最近播放",
            icon = Icons.Outlined.History,
            onClick = onRecentPlay
        )
        SettingsNavRow(
            title = "我的收藏",
            icon = Icons.Outlined.FavoriteBorder,
            onClick = onFavorite
        )
        SettingsNavRow(
            title = "账号登录",
            icon = Icons.Outlined.Person,
            onClick = onLogin
        )
        SettingsNavRow(
            title = "播放设置",
            icon = Icons.Outlined.PlayArrow,
            onClick = onPlayerSettings
        )
        SettingsNavRow(
            title = "音质设置",
            icon = Icons.Outlined.HighQuality,
            onClick = onQualitySettings
        )
    }
}

/**
 * 设置页导航入口行
 */
@Composable
private fun SettingsNavRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 设置区域组件
 */
@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        content()
        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * 选择类设置项行（点击弹对话框）
 */
@Composable
private fun SettingSelectRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 设置页预览
 */
@Composable
fun SettingsScreenPreview() {
    AlgerMusicTheme {
        SettingsScreen()
    }
}
