package com.alger.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.data.model.Artist
import com.alger.music.ui.theme.*

/**
 * 歌手卡片样式
 */
enum class ArtistItemStyle {
    NORMAL,      // 正常样式 - 圆形头像 + 名称
    LARGE,       // 大卡片样式 - 大圆形头像 + 名称 + 描述
    COMPACT,     // 紧凑样式 - 小圆形头像 + 名称
    HORIZONTAL   // 横向样式 - 头像和信息横向排列
}

/**
 * 歌手卡片组件
 *
 * @param artist 歌手数据
 * @param style 卡片样式
 * @param showAlbumCount 是否显示专辑数量
 * @param showMusicCount 是否显示歌曲数量
 * @param showFollow 是否显示关注状态
 * @param isFollowed 是否已关注
 * @param onClick 点击事件
 * @param onPlayClick 播放点击事件
 * @param onFollowClick 关注点击事件
 */
@Composable
fun ArtistItem(
    artist: Artist,
    modifier: Modifier = Modifier,
    style: ArtistItemStyle = ArtistItemStyle.NORMAL,
    showAlbumCount: Boolean = false,
    showMusicCount: Boolean = false,
    showFollow: Boolean = false,
    isFollowed: Boolean = false,
    onClick: () -> Unit = {},
    onPlayClick: () -> Unit = {},
    onFollowClick: () -> Unit = {}
) {
    when (style) {
        ArtistItemStyle.NORMAL -> NormalArtistItem(
            artist = artist,
            modifier = modifier,
            showAlbumCount = showAlbumCount,
            onClick = onClick
        )
        ArtistItemStyle.LARGE -> LargeArtistItem(
            artist = artist,
            modifier = modifier,
            showMusicCount = showMusicCount,
            showFollow = showFollow,
            isFollowed = isFollowed,
            onClick = onClick,
            onPlayClick = onPlayClick,
            onFollowClick = onFollowClick
        )
        ArtistItemStyle.COMPACT -> CompactArtistItem(
            artist = artist,
            modifier = modifier,
            onClick = onClick
        )
        ArtistItemStyle.HORIZONTAL -> HorizontalArtistItem(
            artist = artist,
            modifier = modifier,
            showAlbumCount = showAlbumCount,
            showMusicCount = showMusicCount,
            showFollow = showFollow,
            isFollowed = isFollowed,
            onClick = onClick,
            onPlayClick = onPlayClick,
            onFollowClick = onFollowClick
        )
    }
}

/**
 * 正常样式歌手卡片
 */
@Composable
private fun NormalArtistItem(
    artist: Artist,
    modifier: Modifier,
    showAlbumCount: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .width(100.dp)
            .pressScale()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 圆形头像
        ArtistAvatar(
            avatarUrl = artist.picUrl,
            size = 80.dp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 歌手名称
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // 专辑数量
        if (showAlbumCount && artist.albumSize > 0) {
            Text(
                text = "${artist.albumSize}张专辑",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

/**
 * 大卡片样式歌手
 */
@Composable
private fun LargeArtistItem(
    artist: Artist,
    modifier: Modifier,
    showMusicCount: Boolean,
    showFollow: Boolean,
    isFollowed: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressScale()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 大圆形头像
        Box {
            ArtistAvatar(
                avatarUrl = artist.picUrl,
                size = 120.dp
            )

            // 播放按钮
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "播放",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 歌手名称
        Text(
            text = artist.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // 歌曲数量
        if (showMusicCount && artist.musicSize > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${artist.musicSize}首歌曲",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 关注按钮
        if (showFollow) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onFollowClick,
                modifier = Modifier.height(32.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isFollowed) "已关注" else "关注",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

/**
 * 紧凑样式歌手卡片
 */
@Composable
private fun CompactArtistItem(
    artist: Artist,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale()
            .clickable { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 小圆形头像
        ArtistAvatar(
            avatarUrl = artist.picUrl,
            size = 40.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 歌手名称
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * 横向样式歌手卡片
 */
@Composable
private fun HorizontalArtistItem(
    artist: Artist,
    modifier: Modifier,
    showAlbumCount: Boolean,
    showMusicCount: Boolean,
    showFollow: Boolean,
    isFollowed: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale()
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 圆形头像
        ArtistAvatar(
            avatarUrl = artist.picUrl,
            size = 64.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 歌手信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = artist.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (showAlbumCount || showMusicCount) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showMusicCount && artist.musicSize > 0) {
                        Text(
                            text = "${artist.musicSize}首歌曲",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (showAlbumCount && artist.albumSize > 0) {
                        if (showMusicCount && artist.musicSize > 0) {
                            Text(
                                text = " · ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${artist.albumSize}张专辑",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 播放按钮
        IconButton(
            onClick = onPlayClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "播放",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }

        // 关注按钮
        if (showFollow) {
            Spacer(modifier = Modifier.width(4.dp))
            OutlinedButton(
                onClick = onFollowClick,
                modifier = Modifier.height(32.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isFollowed) "已关注" else "关注",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

/**
 * 歌手头像组件
 */
@Composable
fun ArtistAvatar(
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp
) {
    AsyncImage(
        model = avatarUrl,
        contentDescription = "歌手头像",
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentScale = ContentScale.Crop
    )
}

/**
 * 歌手卡片预览
 */
@Composable
fun ArtistItemPreview() {
    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text(
                text = "正常样式",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            ArtistItem(
                artist = Artist(
                    id = 1,
                    name = "周杰伦",
                    picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
                    albumSize = 30,
                    musicSize = 300
                ),
                style = ArtistItemStyle.NORMAL,
                showAlbumCount = true
            )
        }
    }
}