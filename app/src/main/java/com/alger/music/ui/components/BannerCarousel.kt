package com.alger.music.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.alger.music.data.model.Banner
import com.alger.music.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/**
 * 轮播图组件
 *
 * @param banners 轮播图数据列表
 * @param autoPlay 是否自动播放
 * @param autoPlayInterval 自动播放间隔（毫秒）
 * @param showIndicator 是否显示指示器
 * @param indicatorPosition 指示器位置
 * @param onClick 点击事件
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BannerCarousel(
    banners: List<Banner>,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    autoPlayInterval: Long = 3000L,
    showIndicator: Boolean = true,
    indicatorPosition: IndicatorPosition = IndicatorPosition.BOTTOM_CENTER,
    onClick: (Banner) -> Unit = {}
) {
    if (banners.isEmpty()) {
        // 空状态占位
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "暂无轮播图",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { banners.size })
    val coroutineScope = rememberCoroutineScope()

    // 自动播放
    LaunchedEffect(autoPlay, banners.size) {
        if (autoPlay && banners.size > 1) {
            while (true) {
                delay(autoPlayInterval)
                coroutineScope.launch {
                    val nextPage = (pagerState.currentPage + 1) % banners.size
                    pagerState.animateScrollToPage(nextPage)
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // 轮播图
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            pageSize = PageSize.Fill,
            pageSpacing = 12.dp
        ) { page ->
            val banner = banners[page]

            // 计算缩放和透明度效果
            val pageOffset = pagerState.currentPage - page + pagerState.currentPageOffsetFraction
            val scaleFactor = 1f - (pageOffset.absoluteValue * 0.1f)
            val alpha = 1f - (pageOffset.absoluteValue * 0.3f)

            BannerItem(
                banner = banner,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scaleFactor
                        scaleY = scaleFactor
                        this.alpha = alpha
                    }
                    .clickable { onClick(banner) }
            )
        }

        // 指示器
        if (showIndicator && banners.size > 1) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(bottom = 12.dp),
                contentAlignment = when (indicatorPosition) {
                    IndicatorPosition.BOTTOM_LEFT -> Alignment.BottomStart
                    IndicatorPosition.BOTTOM_CENTER -> Alignment.BottomCenter
                    IndicatorPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
                }
            ) {
                BannerIndicator(
                    count = banners.size,
                    currentPage = pagerState.currentPage,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

/**
 * 单个轮播图项
 */
@Composable
private fun BannerItem(
    banner: Banner,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = banner.imageUrl,
        contentDescription = banner.title ?: "轮播图",
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp)),
        contentScale = ContentScale.Crop
    )
}

/**
 * 轮播图指示器
 */
@Composable
private fun BannerIndicator(
    count: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == currentPage) 16.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == currentPage) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
            )
        }
    }
}

/**
 * 指示器位置
 */
enum class IndicatorPosition {
    BOTTOM_LEFT,
    BOTTOM_CENTER,
    BOTTOM_RIGHT
}

/**
 * 带标题的轮播图组件
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BannerCarouselWithTitle(
    banners: List<Banner>,
    modifier: Modifier = Modifier,
    title: String? = null,
    autoPlay: Boolean = true,
    autoPlayInterval: Long = 3000L,
    showIndicator: Boolean = true,
    onClick: (Banner) -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // 标题
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // 轮播图
        BannerCarousel(
            banners = banners,
            autoPlay = autoPlay,
            autoPlayInterval = autoPlayInterval,
            showIndicator = showIndicator,
            onClick = onClick
        )
    }
}

/**
 * 无限循环轮播图组件
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InfiniteBannerCarousel(
    banners: List<Banner>,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    autoPlayInterval: Long = 3000L,
    showIndicator: Boolean = true,
    onClick: (Banner) -> Unit = {}
) {
    if (banners.isEmpty()) return

    // 使用一个很大的初始页数来模拟无限循环
    val pageCount = Int.MAX_VALUE
    val initialPage = pageCount / 2 - (pageCount / 2 % banners.size)

    val pagerState = rememberPagerState(
        pageCount = { pageCount },
        initialPage = initialPage
    )
    val coroutineScope = rememberCoroutineScope()

    // 自动播放
    LaunchedEffect(autoPlay) {
        if (autoPlay) {
            while (true) {
                delay(autoPlayInterval)
                coroutineScope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // 轮播图
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            pageSize = PageSize.Fill,
            pageSpacing = 12.dp
        ) { page ->
            val actualPage = page % banners.size
            val banner = banners[actualPage]

            BannerItem(
                banner = banner,
                modifier = Modifier.pressScale(0.97f).clickable { onClick(banner) }
            )
        }

        // 指示器
        if (showIndicator && banners.size > 1) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                BannerIndicator(
                    count = banners.size,
                    currentPage = pagerState.currentPage % banners.size,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

/**
 * 轮播图预览
 */
@Composable
fun BannerCarouselPreview() {
    val sampleBanners = listOf(
        Banner(
            id = 1,
            imageUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            title = "华语新歌"
        ),
        Banner(
            id = 2,
            imageUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            title = "热门歌单"
        ),
        Banner(
            id = 3,
            imageUrl = "https://p2.music.126.net/diGAyEmpymX8G9JTkfMCLA==/109951163699673355.jpg",
            title = "排行榜"
        )
    )

    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            BannerCarousel(
                banners = sampleBanners,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}