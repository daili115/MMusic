package com.alger.music.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import com.alger.music.ui.components.FullPlayer
import com.alger.music.ui.components.QueueDrawer
import com.alger.music.ui.viewmodel.LyricViewModel
import com.alger.music.ui.viewmodel.PlayerViewModel

/**
 * 播放器页
 * 全屏播放器（Apple Music 风格），展示当前歌曲并提供完整播放控制
 */
@OptIn(ExperimentalMaterial3Api::class)
@UnstableApi
@Composable
fun PlayerScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLyric: () -> Unit,
    onNavigateToComments: (Long) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    viewModel: PlayerViewModel = hiltViewModel(),
    lyricViewModel: LyricViewModel = hiltViewModel()
) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val lyric by lyricViewModel.lyric.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var queueVisible by remember { mutableStateOf(false) }
    var moreVisible by remember { mutableStateOf(false) }
    var sleepDialogVisible by remember { mutableStateOf(false) }

    // 无正在播放歌曲时给出提示
    if (playerState.currentSong == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "当前没有正在播放的歌曲",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onNavigateBack) {
                    Text("返回")
                }
            }
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FullPlayer(
            playerState = playerState,
            lyric = lyric,
            volume = playerState.volume,
            onVolumeChange = { viewModel.setVolume(it) },
            onDismiss = onNavigateBack,
            onPlayPause = { viewModel.togglePlayPause() },
            onNext = { viewModel.playNext() },
            onPrevious = { viewModel.playPrevious() },
            onProgressChange = { position -> viewModel.seekTo(position) },
            onPlayModeChange = { _ -> viewModel.cyclePlayMode() },
            onFavoriteClick = {
                val songId = playerState.currentSong?.sourceId?.toLongOrNull()
                    ?: playerState.currentSong?.id?.toLongOrNull()
                if (songId != null) {
                    val target = !(playerState.currentSong?.isFavorite ?: false)
                    viewModel.toggleFavorite(songId)
                    android.widget.Toast.makeText(
                        context,
                        if (target) "已收藏" else "已取消收藏",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onLyricClick = onNavigateToLyric,
            onArtistClick = { artistId -> onNavigateToArtist(artistId) },
            onQueueClick = { queueVisible = true },
            onShareClick = {
                val song = playerState.currentSong
                if (song != null) {
                    val songId = song.sourceId ?: song.id
                    val text = "《${song.title}》- ${song.artist}\nhttps://music.163.com/song?id=$songId"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, "分享歌曲"))
                }
            },
            onMoreClick = { moreVisible = true }
        )

        QueueDrawer(
            playerState = playerState,
            isVisible = queueVisible,
            onDismiss = { queueVisible = false },
            onSongClick = { index -> viewModel.playAtIndex(index) },
            onRemoveSong = { index -> viewModel.removeFromQueue(index) },
            onClearQueue = {
                viewModel.clearQueue()
                queueVisible = false
            }
        )
    }

    if (moreVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { moreVisible = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                val songId = playerState.currentSong?.sourceId?.toLongOrNull()
                    ?: playerState.currentSong?.id?.toLongOrNull()
                PlayerSheetAction(
                    icon = Icons.Filled.Comment,
                    title = "歌曲评论",
                    onClick = {
                        moreVisible = false
                        if (songId != null) onNavigateToComments(songId)
                    }
                )
                PlayerSheetAction(
                    icon = Icons.Filled.Bedtime,
                    title = if (viewModel.hasSleepTimer()) "睡眠定时（已开启）" else "睡眠定时",
                    onClick = {
                        moreVisible = false
                        sleepDialogVisible = true
                    }
                )
                PlayerSheetAction(
                    icon = Icons.Filled.Share,
                    title = "分享歌曲",
                    onClick = {
                        moreVisible = false
                        val song = playerState.currentSong
                        val id = song?.sourceId ?: song?.id
                        val text = "《${song?.title}》- ${song?.artist}\nhttps://music.163.com/song?id=$id"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, "分享歌曲"))
                    }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (sleepDialogVisible) {
        AlertDialog(
            onDismissRequest = { sleepDialogVisible = false },
            title = { Text("睡眠定时") },
            confirmButton = {},
            dismissButton = {},
            text = {
                Column {
                    Text(
                        text = "到达设定时间后自动暂停播放",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    listOf(15, 30, 45, 60, 90).forEach { minutes ->
                        Text(
                            text = "$minutes 分钟",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSleepTimer(minutes)
                                    sleepDialogVisible = false
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                    if (viewModel.hasSleepTimer()) {
                        Text(
                            text = "关闭定时",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.cancelSleepTimer()
                                    sleepDialogVisible = false
                                }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun PlayerSheetAction(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
