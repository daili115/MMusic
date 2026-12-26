package com.alger.music.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.Song

/**
 * 歌曲操作菜单（长按/更多按钮弹出）
 *
 * 提供主流音乐 App 常见的歌曲操作入口：下一首播放、收藏、下载、查看歌手/专辑。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongActionSheet(
    song: Song?,
    onDismiss: () -> Unit,
    isFavorite: Boolean = false,
    onPlayNext: (Song) -> Unit = {},
    onToggleFavorite: (Song) -> Unit = {},
    onDownload: (Song) -> Unit = {},
    onArtistClick: (Song) -> Unit = {},
    onAlbumClick: (Song) -> Unit = {}
) {
    if (song == null) return

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SongCover(coverUrl = song.picUrl, size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.getArtistName().ifBlank { "未知歌手" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        SongActionRow(
            icon = Icons.Outlined.PlaylistPlay,
            title = "下一首播放",
            onClick = {
                onPlayNext(song)
                onDismiss()
            }
        )
        SongActionRow(
            icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            title = if (isFavorite) "取消收藏" else "收藏",
            onClick = {
                onToggleFavorite(song)
                onDismiss()
            }
        )
        SongActionRow(
            icon = Icons.Outlined.Download,
            title = "下载",
            onClick = {
                onDownload(song)
                onDismiss()
            }
        )
        SongActionRow(
            icon = Icons.Outlined.Person,
            title = "查看歌手",
            onClick = {
                onArtistClick(song)
                onDismiss()
            }
        )
        SongActionRow(
            icon = Icons.Outlined.Album,
            title = "查看专辑",
            onClick = {
                onAlbumClick(song)
                onDismiss()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SongActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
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
    }
}
