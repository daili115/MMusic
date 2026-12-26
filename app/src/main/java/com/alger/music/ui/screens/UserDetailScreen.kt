package com.alger.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
 * 用户详情页组件
 *
 * @param userDetail 用户详情
 * @param playlists 用户歌单列表
 * @param isLoading 是否加载中
 * @param onPlaylistClick 歌单点击回调
 * @param onFollowClick 关注回调
 */
@Composable
fun UserDetailScreen(
    userDetail: UserDetail?,
    modifier: Modifier = Modifier,
    playlists: List<Playlist> = emptyList(),
    isLoading: Boolean = false,
    onPlaylistClick: (Playlist) -> Unit = {},
    onFollowClick: () -> Unit = {}
) {
    if (userDetail == null) {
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
        // 用户信息头部
        item {
            UserDetailHeader(
                userDetail = userDetail,
                onFollowClick = onFollowClick
            )
        }

        // 用户歌单
        if (playlists.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "创建的歌单 (${playlists.size})",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(playlists) { playlist ->
                        PlaylistItem(
                            playlist = playlist,
                            onClick = { onPlaylistClick(playlist) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 用户详情头部组件
 */
@Composable
private fun UserDetailHeader(
    userDetail: UserDetail,
    modifier: Modifier = Modifier,
    onFollowClick: () -> Unit = {}
) {
    val profile = userDetail.profile

    if (profile == null) return

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // 封面
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            AsyncImage(
                model = profile.backgroundUrl ?: profile.avatarUrl,
                contentDescription = "用户背景",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 渐变遮罩
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                androidx.compose.ui.graphics.Color.Transparent,
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                            )
                        )
                    )
            )

            // 用户信息
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 头像
                    AsyncImage(
                        model = profile.avatarUrl,
                        contentDescription = "用户头像",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(50)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // 名称和等级
                    Column {
                        Text(
                            text = profile.nickname,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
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
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "听歌${userDetail.listenSongs}首",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 统计信息
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                label = "关注",
                value = profile.follows
            )
            StatItem(
                label = "粉丝",
                value = profile.followeds
            )
            StatItem(
                label = "歌单",
                value = profile.playlistCount
            )
        }

        // 简介
        if (!profile.signature.isNullOrBlank()) {
            Text(
                text = profile.signature,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 操作按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onFollowClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = if (profile.followed) Icons.Filled.Check else Icons.Outlined.Add,
                    contentDescription = if (profile.followed) "已关注" else "关注",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (profile.followed) "已关注" else "关注")
            }
        }

        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )
    }
}

/**
 * 统计项组件
 */
@Composable
private fun StatItem(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 用户详情页预览
 */
@Composable
fun UserDetailScreenPreview() {
    val sampleUserDetail = UserDetail(
        level = 8,
        listenSongs = 12345,
        profile = Profile(
            userId = 1,
            nickname = "音乐爱好者",
            avatarUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            follows = 100,
            followeds = 500,
            playlistCount = 20,
            signature = "热爱音乐，享受生活"
        )
    )

    AlgerMusicTheme {
        UserDetailScreen(
            userDetail = sampleUserDetail
        )
    }
}