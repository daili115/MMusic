package com.alger.music.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alger.music.ui.viewmodel.RecentPlayViewModel

/**
 * 最近播放页
 */
@Composable
fun RecentPlayScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    viewModel: RecentPlayViewModel = hiltViewModel()
) {
    val historySongs by viewModel.historySongs.collectAsStateWithLifecycle()

    HistoryScreen(
        modifier = Modifier.fillMaxSize(),
        historySongs = historySongs,
        isLoading = false,
        onNavigateBack = onNavigateBack,
        onSongClick = { song ->
            viewModel.playSong(song)
            onNavigateToPlayer()
        },
        onPlayAll = {
            viewModel.playAll()
            onNavigateToPlayer()
        },
        onClearHistory = { viewModel.clearHistory() },
        onRemoveHistory = { song -> viewModel.removeHistory(song) }
    )
}
