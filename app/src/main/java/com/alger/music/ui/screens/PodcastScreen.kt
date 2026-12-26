package com.alger.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.data.model.*
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*

/**
 * 播客页组件
 *
 * @param podcasts 播客列表
 * @param categories 分类列表
 * @param isLoading 是否加载中
 * @param onPodcastClick 播客点击回调
 * @param onCategoryChange 分类切换回调
 */
@Composable
fun PodcastScreen(
    modifier: Modifier = Modifier,
    podcasts: List<Radio> = emptyList(),
    categories: List<DjCategory> = emptyList(),
    selectedCategory: DjCategory? = null,
    isLoading: Boolean = false,
    onPodcastClick: (Radio) -> Unit = {},
    onCategoryChange: (DjCategory) -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 分类选择器
        if (categories.isNotEmpty()) {
            CategorySelector(
                categories = categories.map { it.name },
                selectedCategory = selectedCategory?.name ?: "",
                style = CategorySelectorStyle.CHIPS,
                onCategorySelected = { name ->
                    categories.find { it.name == name }?.let { onCategoryChange(it) }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // 播客列表
        if (isLoading) {
            FullScreenLoading()
            return
        }

        if (podcasts.isEmpty()) {
            EmptyState(type = EmptyStateType.NO_DATA)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = podcasts,
                    key = { radio -> radio.id }
                ) { radio ->
                    PodcastItem(
                        radio = radio,
                        onClick = { onPodcastClick(radio) }
                    )
                }
            }
        }
    }
}

/**
 * 播客项组件
 */
@Composable
private fun PodcastItem(
    radio: Radio,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面
            AsyncImage(
                model = radio.picUrl,
                contentDescription = "播客封面",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = radio.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (radio.dj != null) {
                        Text(
                            text = radio.dj.nickname,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = "${radio.programCount}期",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 播放按钮
            IconButton(
                onClick = onClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "播放",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * 播客页预览
 */
@Composable
fun PodcastScreenPreview() {
    val samplePodcasts = listOf(
        Radio(
            id = 1,
            name = "音乐故事",
            picUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            programCount = 100,
            dj = DjUser(userId = 1, nickname = "音乐主播")
        )
    )

    AlgerMusicTheme {
        PodcastScreen(
            podcasts = samplePodcasts
        )
    }
}