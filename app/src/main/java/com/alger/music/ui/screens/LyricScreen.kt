package com.alger.music.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alger.music.BuildConfig
import com.alger.music.ui.components.LyricViewStyle
import com.alger.music.ui.viewmodel.LyricViewModel
import com.alger.music.ui.viewmodel.PlayerViewModel

/**
 * 歌词页
 * 全屏歌词展示，跟随播放进度滚动
 */
@Composable
fun LyricScreen(
    onNavigateBack: () -> Unit,
    onNavigateToArtist: (String) -> Unit = {},
    playerViewModel: PlayerViewModel = hiltViewModel(),
    lyricViewModel: LyricViewModel = hiltViewModel()
) {
    val playerState by playerViewModel.playerState.collectAsStateWithLifecycle()
    val lyric by lyricViewModel.lyric.collectAsStateWithLifecycle()
    var lyricStyle by remember {
        mutableStateOf(if (BuildConfig.IS_TV) LyricViewStyle.LEFT else LyricViewStyle.NORMAL)
    }
    val context = LocalContext.current

    val currentSong = playerState.currentSong

    LyricFullScreen(
        lyric = lyric,
        currentPosition = playerState.currentPosition,
        duration = playerState.duration,
        songTitle = currentSong?.title ?: "",
        artistName = currentSong?.artist ?: "",
        artistId = currentSong?.artistId,
        coverUrl = currentSong?.coverUrl,
        style = lyricStyle,
        isFavorite = currentSong?.isFavorite == true,
        onArtistClick = {
            currentSong?.artistId?.let { onNavigateToArtist(it) }
        },
        onFavoriteClick = {
            val songId = currentSong?.sourceId?.toLongOrNull()
                ?: currentSong?.id?.toLongOrNull()
            if (songId != null) {
                val target = !(currentSong?.isFavorite ?: false)
                playerViewModel.toggleFavorite(songId)
                Toast.makeText(
                    context,
                    if (target) "已收藏" else "已取消收藏",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        isPlaying = playerState.isPlaying,
        onPlayPause = { playerViewModel.togglePlayPause() },
        onNext = { playerViewModel.playNext() },
        onPrevious = { playerViewModel.playPrevious() },
        volume = playerState.volume,
        onVolumeChange = { playerViewModel.setVolume(it) },
        onSeek = { playerViewModel.seekTo(it) },
        onDismiss = onNavigateBack,
        onLyricClick = { index ->
            // 点击歌词行跳转到对应进度
            lyric?.lrcTimeArray?.getOrNull(index)?.let { time ->
                playerViewModel.seekTo(time)
            }
        },
        onStyleChange = { lyricStyle = it }
    )
}
