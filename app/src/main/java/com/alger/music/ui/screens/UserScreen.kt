package com.alger.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 用户中心页组件
 *
 * @param userDetail 用户详情
 * @param isLoggedIn 是否已登录
 * @param isLoading 是否加载中
 * @param onLogin 登录回调
 * @param onUserDetail 用户详情点击回调
 * @param onFavoriteClick 收藏点击回调
 * @param onHistoryClick 历史点击回调
 * @param onDownloadClick 下载点击回调
 * @param onSettingsClick 设置点击回调
 */
@Composable
fun UserScreen(
    modifier: Modifier = Modifier,
    userDetail: UserDetail? = null,
    isLoggedIn: Boolean = false,
    isLoading: Boolean = false,
    onLogin: () -> Unit = {},
    onUserDetail: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onDownloadClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    if (isLoading) {
        FullScreenLoading()
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        // 用户信息
        item {
            UserHeader(
                userDetail = userDetail,
                isLoggedIn = isLoggedIn,
                onLogin = onLogin,
                onUserDetail = onUserDetail
            )
        }

        // 功能菜单
        item {
            UserMenuSection(
                onFavoriteClick = onFavoriteClick,
                onHistoryClick = onHistoryClick,
                onDownloadClick = onDownloadClick,
                onSettingsClick = onSettingsClick
            )
        }
    }
}

/**
 * 用户头部组件
 */
@Composable
private fun UserHeader(
    userDetail: UserDetail?,
    isLoggedIn: Boolean,
    modifier: Modifier = Modifier,
    onLogin: () -> Unit = {},
    onUserDetail: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { if (isLoggedIn) onUserDetail() else onLogin() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLoggedIn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoggedIn && userDetail?.profile != null) {
                // 用户头像
                AsyncImage(
                    model = userDetail.profile.avatarUrl,
                    contentDescription = "用户头像",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(50)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                // 用户信息
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = userDetail.profile.nickname,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lv.${userDetail.level}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "听歌${userDetail.listenSongs}首",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = "详情",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                // 未登录状态
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "登录",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "点击登录",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = "登录",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 用户菜单区域组件
 */
@Composable
private fun UserMenuSection(
    modifier: Modifier = Modifier,
    onFavoriteClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onDownloadClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val menuItems = listOf(
        MenuItem(Icons.Outlined.Favorite, "我的收藏", onFavoriteClick),
        MenuItem(Icons.Outlined.History, "播放历史", onHistoryClick),
        MenuItem(Icons.Outlined.Download, "下载管理", onDownloadClick),
        MenuItem(Icons.Outlined.Settings, "设置", onSettingsClick)
    )

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        menuItems.forEach { item ->
            MenuItemRow(
                icon = item.icon,
                title = item.title,
                onClick = item.onClick
            )
        }
    }
}

/**
 * 菜单项数据类
 */
private data class MenuItem(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val onClick: () -> Unit
)

/**
 * 菜单项行组件
 */
@Composable
private fun MenuItemRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = "进入",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 用户中心页预览
 */
@Composable
fun UserScreenPreview() {
    val sampleUserDetail = UserDetail(
        level = 8,
        listenSongs = 12345,
        profile = Profile(
            userId = 1,
            nickname = "音乐爱好者",
            avatarUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"
        )
    )

    AlgerMusicTheme {
        UserScreen(
            userDetail = sampleUserDetail,
            isLoggedIn = true
        )
    }
}