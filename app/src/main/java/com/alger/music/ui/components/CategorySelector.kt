package com.alger.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.*

/**
 * 分类选择器样式
 */
enum class CategorySelectorStyle {
    TABS,           // 标签页样式
    CHIPS,          // 芯片样式
    SCROLLABLE,     // 可滚动样式
    GRID,           // 网格样式
    PILLS           // 药丸样式
}

/**
 * 分类选择器组件
 *
 * @param categories 分类列表
 * @param selectedCategory 当前选中的分类
 * @param style 选择器样式
 * @param onCategorySelected 分类选择回调
 */
@Composable
fun CategorySelector(
    categories: List<String>,
    selectedCategory: String,
    modifier: Modifier = Modifier,
    style: CategorySelectorStyle = CategorySelectorStyle.TABS,
    onCategorySelected: (String) -> Unit = {}
) {
    when (style) {
        CategorySelectorStyle.TABS -> TabsCategorySelector(
            categories = categories,
            selectedCategory = selectedCategory,
            modifier = modifier,
            onCategorySelected = onCategorySelected
        )
        CategorySelectorStyle.CHIPS -> ChipsCategorySelector(
            categories = categories,
            selectedCategory = selectedCategory,
            modifier = modifier,
            onCategorySelected = onCategorySelected
        )
        CategorySelectorStyle.SCROLLABLE -> ScrollableCategorySelector(
            categories = categories,
            selectedCategory = selectedCategory,
            modifier = modifier,
            onCategorySelected = onCategorySelected
        )
        CategorySelectorStyle.GRID -> GridCategorySelector(
            categories = categories,
            selectedCategory = selectedCategory,
            modifier = modifier,
            onCategorySelected = onCategorySelected
        )
        CategorySelectorStyle.PILLS -> PillsCategorySelector(
            categories = categories,
            selectedCategory = selectedCategory,
            modifier = modifier,
            onCategorySelected = onCategorySelected
        )
    }
}

/**
 * 标签页样式分类选择器
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabsCategorySelector(
    categories: List<String>,
    selectedCategory: String,
    modifier: Modifier,
    onCategorySelected: (String) -> Unit
) {
    PrimaryScrollableTabRow(
        selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
        modifier = modifier,
        edgePadding = 16.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        categories.forEach { category ->
            Tab(
                selected = category == selectedCategory,
                onClick = { onCategorySelected(category) },
                text = {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 芯片样式分类选择器
 */
@Composable
private fun ChipsCategorySelector(
    categories: List<String>,
    selectedCategory: String,
    modifier: Modifier,
    onCategorySelected: (String) -> Unit
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            FilterChip(
                selected = category == selectedCategory,
                onClick = { onCategorySelected(category) },
                label = {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                shape = RoundedCornerShape(8.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

/**
 * 可滚动样式分类选择器
 */
@Composable
private fun ScrollableCategorySelector(
    categories: List<String>,
    selectedCategory: String,
    modifier: Modifier,
    onCategorySelected: (String) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        categories.forEach { category ->
            Text(
                text = category,
                style = MaterialTheme.typography.bodyLarge,
                color = if (category == selectedCategory)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { onCategorySelected(category) }
                    .padding(vertical = 8.dp)
            )
        }
    }
}

/**
 * 网格样式分类选择器
 */
@Composable
private fun GridCategorySelector(
    categories: List<String>,
    selectedCategory: String,
    modifier: Modifier,
    onCategorySelected: (String) -> Unit
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        categories.chunked(4).forEach { rowCategories ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowCategories.forEach { category ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (category == selectedCategory)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { onCategorySelected(category) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (category == selectedCategory)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                // 填充空白位置
                repeat(4 - rowCategories.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * 药丸样式分类选择器
 */
@Composable
private fun PillsCategorySelector(
    categories: List<String>,
    selectedCategory: String,
    modifier: Modifier,
    onCategorySelected: (String) -> Unit
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onCategorySelected(category) },
                shape = RoundedCornerShape(50),
                color = if (category == selectedCategory)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = if (category == selectedCategory) 0.dp else 1.dp
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (category == selectedCategory)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * 带标题的分类选择器
 */
@Composable
fun CategorySelectorWithTitle(
    title: String,
    categories: List<String>,
    selectedCategory: String,
    modifier: Modifier = Modifier,
    style: CategorySelectorStyle = CategorySelectorStyle.TABS,
    onCategorySelected: (String) -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        
        CategorySelector(
            categories = categories,
            selectedCategory = selectedCategory,
            style = style,
            onCategorySelected = onCategorySelected
        )
    }
}

/**
 * 分类选择器预览
 */
@Composable
fun CategorySelectorPreview() {
    var selectedCategory by remember { mutableStateOf("全部") }
    val categories = listOf("全部", "流行", "摇滚", "民谣", "电子", "古典", "爵士", "嘻哈")

    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "标签页样式",
                style = MaterialTheme.typography.titleMedium
            )
            CategorySelector(
                categories = categories,
                selectedCategory = selectedCategory,
                style = CategorySelectorStyle.TABS,
                onCategorySelected = { selectedCategory = it }
            )

            Text(
                text = "芯片样式",
                style = MaterialTheme.typography.titleMedium
            )
            CategorySelector(
                categories = categories,
                selectedCategory = selectedCategory,
                style = CategorySelectorStyle.CHIPS,
                onCategorySelected = { selectedCategory = it }
            )

            Text(
                text = "药丸样式",
                style = MaterialTheme.typography.titleMedium
            )
            CategorySelector(
                categories = categories,
                selectedCategory = selectedCategory,
                style = CategorySelectorStyle.PILLS,
                onCategorySelected = { selectedCategory = it }
            )
        }
    }
}