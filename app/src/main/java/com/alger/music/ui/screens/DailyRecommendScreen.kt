package com.alger.music.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alger.music.ui.components.EmptyState
import com.alger.music.ui.components.EmptyStateType
import com.alger.music.ui.components.FullScreenLoading
import com.alger.music.ui.components.SongItem
import com.alger.music.ui.viewmodel.DailyRecommendViewModel

/**
 * 每日推荐页
 */
@Composable
fun DailyRecommendScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: () -> Unit,
    viewModel: DailyRecommendViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回"
                )
            }
            Text(
                text = "每日推荐",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            )
            if (uiState.songs.isNotEmpty()) {
                Button(
                    onClick = {
                        viewModel.playAll()
                        onNavigateToPlayer()
                    },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "播放全部",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text("播放全部")
                }
            }
        }

        Divider(modifier = Modifier.fillMaxWidth())

        if (uiState.isLoading) {
            FullScreenLoading()
            return@Column
        }

        if (uiState.songs.isEmpty()) {
            EmptyState(type = EmptyStateType.NO_DATA)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(
                    items = uiState.songs,
                    key = { _, song -> song.id }
                ) { index, song ->
                    SongItem(
                        song = song,
                        showIndex = true,
                        index = index,
                        onClick = {
                            viewModel.playSong(song)
                            onNavigateToPlayer()
                        }
                    )
                }
            }
        }
    }
}
