package com.alger.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.alger.music.BuildConfig
import com.alger.music.data.model.Song
import com.alger.music.ui.theme.*
import com.alger.music.ui.viewmodel.SongActionsViewModel

/**
 * 歌曲列表项样式
 */
enum class SongItemStyle {
    STANDARD,    // 标准样式 - 带封面、标题、歌手、专辑
    COMPACT,     // 紧凑样式 - 带封面、标题、歌手
    MINI,        // 迷你样式 - 带小封面、标题、歌手
    SIMPLE       // 简约样式 - 仅标题、歌手
}

/**
 * 歌曲列表项组件
 *
 * @param song 歌曲数据
 * @param style 列表项样式
 * @param isPlaying 是否正在播放
 * @param isFavorite 是否收藏
 * @param showIndex 是否显示序号
 * @param index 序号
 * @param showCover 是否显示封面
 * @param showAlbum 是否显示专辑
 * @param showDuration 是否显示时长
 * @param showMore 是否显示更多按钮
 * @param showFavorite 是否显示收藏按钮
 * @param onClick 点击事件
 * @param onFavoriteClick 收藏点击事件
 * @param onMoreClick 更多点击事件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongItem(
    song: Song,
    modifier: Modifier = Modifier,
    style: SongItemStyle = SongItemStyle.STANDARD,
    isPlaying: Boolean = false,
    isFavorite: Boolean = false,
    showIndex: Boolean = false,
    index: Int = 0,
    showCover: Boolean = true,
    showAlbum: Boolean = true,
    showDuration: Boolean = true,
    showMore: Boolean = true,
    showFavorite: Boolean = true,
    onClick: () -> Unit = {},
    onFavoriteClick: (() -> Unit)? = null,
    onMoreClick: () -> Unit = {}
) {
    // 未显式传入收藏回调时，默认接 SongActionsViewModel（本地库自动识别收藏状态），
    // 避免列表页红心点击无响应
    val songActions: SongActionsViewModel = hiltViewModel()
    val favoriteAction = onFavoriteClick ?: { songActions.toggleFavorite(song) }
    when (style) {
        SongItemStyle.STANDARD -> StandardSongItem(
            song = song,
            modifier = modifier,
            isPlaying = isPlaying,
            isFavorite = isFavorite,
            showIndex = showIndex,
            index = index,
            showCover = showCover,
            showAlbum = showAlbum,
            showDuration = showDuration,
            showMore = showMore,
            showFavorite = showFavorite,
            onClick = onClick,
            onFavoriteClick = favoriteAction,
            onMoreClick = onMoreClick
        )
        SongItemStyle.COMPACT -> CompactSongItem(
            song = song,
            modifier = modifier,
            isPlaying = isPlaying,
            isFavorite = isFavorite,
            showCover = showCover,
            showDuration = showDuration,
            showMore = showMore,
            showFavorite = showFavorite,
            onClick = onClick,
            onFavoriteClick = favoriteAction,
            onMoreClick = onMoreClick
        )
        SongItemStyle.MINI -> MiniSongItem(
            song = song,
            modifier = modifier,
            isPlaying = isPlaying,
            onClick = onClick
        )
        SongItemStyle.SIMPLE -> SimpleSongItem(
            song = song,
            modifier = modifier,
            isPlaying = isPlaying,
            showDuration = showDuration,
            onClick = onClick
        )
    }
}

/**
 * 标准样式歌曲项
 */
@Composable
private fun StandardSongItem(
    song: Song,
    modifier: Modifier,
    isPlaying: Boolean,
    isFavorite: Boolean,
    showIndex: Boolean,
    index: Int,
    showCover: Boolean,
    showAlbum: Boolean,
    showDuration: Boolean,
    showMore: Boolean,
    showFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        // 窄屏（小屏设备或系统显示尺寸调大）时收紧固定元素，给歌名留出空间
        val compact = maxWidth < 340.dp
        val buttonSize = if (compact) 32.dp else 40.dp
        val iconSize = if (compact) 20.dp else 24.dp
        val isTv = BuildConfig.IS_TV

        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 电视版：整行不聚焦，左区（封面+歌名）与行内按钮为同级焦点，
                // 否则遥控器方向键无法进入行内红心/更多按钮
                .then(if (!isTv) Modifier.pressScale(0.97f).clickable { onClick() } else Modifier)
                .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 电视版可聚焦左区：序号 + 封面 + 歌曲信息
            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (isTv) Modifier
                            .pressScale(0.97f)
                            .clickable { onClick() }
                            .padding(vertical = 4.dp)
                        else Modifier
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 序号或播放状态
                if (showIndex) {
                    Box(
                        modifier = Modifier
                            .width(if (compact) 22.dp else 32.dp)
                            .height(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPlaying) {
                            PlayingIndicator(
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(if (compact) 6.dp else 8.dp))
                }

                // 封面
                if (showCover) {
                    SongCover(
                        coverUrl = song.picUrl,
                        size = 48.dp,
                        isPlaying = isPlaying
                    )
                    Spacer(modifier = Modifier.width(if (compact) 10.dp else 12.dp))
                }

                // 歌曲信息
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = song.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = if (compact) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    // 歌手 · 专辑合并为一行整体截断，避免两部分各自截断成 "… · …"
                    val subtitle = if (showAlbum && song.al != null && song.getAlbumName().isNotBlank()) {
                        "${song.getArtistName()} · ${song.getAlbumName()}"
                    } else {
                        song.getArtistName()
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 时长（窄屏隐藏，为歌名让位）
            if (showDuration && !compact) {
                Text(
                    text = song.getFormattedDuration(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // 收藏按钮
            if (showFavorite) {
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.size(buttonSize)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "取消收藏" else "收藏",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }

            // 更多按钮
            if (showMore) {
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(buttonSize)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "更多",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

/**
 * 紧凑样式歌曲项
 */
@Composable
private fun CompactSongItem(
    song: Song,
    modifier: Modifier,
    isPlaying: Boolean,
    isFavorite: Boolean,
    showCover: Boolean,
    showDuration: Boolean,
    showMore: Boolean,
    showFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val compact = maxWidth < 340.dp
        val isTv = BuildConfig.IS_TV
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 电视版：整行不聚焦，左区与行内按钮为同级焦点（同 StandardSongItem）
                .then(if (!isTv) Modifier.pressScale(0.97f).clickable { onClick() } else Modifier)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 电视版可聚焦左区：封面 + 歌曲信息
            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (isTv) Modifier
                            .pressScale(0.97f)
                            .clickable { onClick() }
                            .padding(vertical = 4.dp)
                        else Modifier
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 封面
                if (showCover) {
                    SongCover(
                        coverUrl = song.picUrl,
                        size = 40.dp,
                        isPlaying = isPlaying
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }

                // 歌曲信息
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = song.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = if (compact) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.getArtistName(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 时长
            if (showDuration) {
                Text(
                    text = song.getFormattedDuration(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // 收藏按钮
            if (showFavorite) {
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.size(if (compact) 32.dp else 36.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "取消收藏" else "收藏",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 更多按钮
            if (showMore) {
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(if (compact) 32.dp else 36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "更多",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * 迷你样式歌曲项
 */
@Composable
private fun MiniSongItem(
    song: Song,
    modifier: Modifier,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(0.97f)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 小封面
        SongCover(
            coverUrl = song.picUrl,
            size = 32.dp,
            isPlaying = isPlaying
        )
        Spacer(modifier = Modifier.width(8.dp))

        // 歌曲信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = song.name,
                style = MaterialTheme.typography.bodySmall,
                color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.getArtistName(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 简约样式歌曲项
 */
@Composable
private fun SimpleSongItem(
    song: Song,
    modifier: Modifier,
    isPlaying: Boolean,
    showDuration: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(0.97f)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 歌曲信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = song.name,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.getArtistName(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 时长
        if (showDuration) {
            Text(
                text = song.getFormattedDuration(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 歌曲封面组件
 */
@Composable
fun SongCover(
    coverUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    isPlaying: Boolean = false,
    cornerRadius: Dp = 4.dp
) {
    Box(
        modifier = modifier.size(size)
    ) {
        // 封面图片
        AsyncImage(
            model = coverUrl,
            contentDescription = "歌曲封面",
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(cornerRadius)),
            contentScale = ContentScale.Crop
        )

        // 播放状态遮罩 + 指示器
        // 只在正在播放时创建，避免每个列表项都挂载 AnimatedVisibility 的过渡与子组合开销
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.3f),
                                Color.Black.copy(alpha = 0.5f)
                            )
                        )
                    )
            )

            PlayingIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(size * 0.4f)
            )
        }
    }
}

/**
 * 播放指示器动画
 */
@Composable
fun PlayingIndicator(
    modifier: Modifier = Modifier
) {
    // 简单的播放图标
    Icon(
        imageVector = Icons.Filled.PlayArrow,
        contentDescription = "正在播放",
        tint = Color.White,
        modifier = modifier
    )
}

/**
 * 歌曲列表项预览
 */
@Composable
fun SongItemPreview() {
    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text(
                text = "标准样式",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            SongItem(
                song = Song(
                    id = 1,
                    name = "起风了",
                    ar = listOf(com.alger.music.data.model.Artist(id = 1, name = "买辣椒也用券")),
                    al = com.alger.music.data.model.Album(id = 1, name = "起风了"),
                    duration = 325000,
                    picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"
                ),
                isPlaying = true,
                showIndex = true,
                index = 0
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "紧凑样式",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            SongItem(
                song = Song(
                    id = 2,
                    name = "晴天",
                    ar = listOf(com.alger.music.data.model.Artist(id = 2, name = "周杰伦")),
                    duration = 269000,
                    picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"
                ),
                style = SongItemStyle.COMPACT,
                isFavorite = true
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "迷你样式",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            SongItem(
                song = Song(
                    id = 3,
                    name = "稻香",
                    ar = listOf(com.alger.music.data.model.Artist(id = 3, name = "周杰伦")),
                    picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg"
                ),
                style = SongItemStyle.MINI
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "简约样式",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            SongItem(
                song = Song(
                    id = 4,
                    name = "七里香",
                    ar = listOf(com.alger.music.data.model.Artist(id = 4, name = "周杰伦")),
                    duration = 299000
                ),
                style = SongItemStyle.SIMPLE
            )
        }
    }
}