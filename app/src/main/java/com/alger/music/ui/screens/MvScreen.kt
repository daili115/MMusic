package com.alger.music.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * MV页组件
 *
 * @param mvs MV列表
 * @param isLoading 是否加载中
 * @param onMvClick MV点击回调
 */
@Composable
fun MvScreen(
    modifier: Modifier = Modifier,
    mvs: List<Mv> = emptyList(),
    isLoading: Boolean = false,
    onMvClick: (Mv) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 标题
        Text(
            text = "MV",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp)
        )

        Divider(modifier = Modifier.fillMaxWidth())

        // MV列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        if (mvs.isEmpty()) {
            EmptyState(type = EmptyStateType.NO_DATA)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 分组显示MV
                items(mvs.chunked(2)) { mvPair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        mvPair.forEach { mv ->
                            MvCard(
                                mv = mv,
                                modifier = Modifier.weight(1f),
                                onClick = { onMvClick(mv) }
                            )
                        }
                        // 填充空白
                        if (mvPair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * MV页预览
 */
@Composable
fun MvScreenPreview() {
    val sampleMvs = listOf(
        Mv(
            id = 1,
            name = "起风了",
            artistName = "买辣椒也用券",
            cover = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            duration = 300000,
            playCount = 1000000
        ),
        Mv(
            id = 2,
            name = "晴天",
            artistName = "周杰伦",
            cover = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            duration = 240000,
            playCount = 5000000
        )
    )

    AlgerMusicTheme {
        MvScreen(
            mvs = sampleMvs
        )
    }
}