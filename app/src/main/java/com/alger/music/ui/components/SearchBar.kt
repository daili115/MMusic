package com.alger.music.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alger.music.BuildConfig
import com.alger.music.ui.theme.*
import com.alger.music.ui.tv.tvVerticalDpadFocus
import com.alger.music.ui.tv.tvVerticalDpadFocusIfTv

/**
 * 搜索栏样式
 */
enum class SearchBarStyle {
    NORMAL,      // 正常样式 - 带背景的搜索栏
    MINIMAL,     // 简约样式 - 无背景的搜索栏
    EXPANDABLE,  // 可展开样式 - 点击展开的搜索栏
    FLOATING     // 浮动样式 - 带阴影的搜索栏
}

/**
 * 搜索栏组件
 *
 * @param value 搜索文本
 * @param onValueChange 文本变化回调
 * @param placeholder 提示文本
 * @param style 搜索栏样式
 * @param showSearchIcon 是否显示搜索图标
 * @param showClearIcon 是否显示清除图标
 * @param showLeadingIcon 是否显示前置图标
 * @param leadingIcon 前置图标
 * @param showTrailingIcon 是否显示后置图标
 * @param trailingIcon 后置图标
 * @param onSearch 搜索回调
 * @param onClear 清除回调
 * @param onLeadingClick 前置图标点击回调
 * @param onTrailingClick 后置图标点击回调
 * @param enabled 是否启用
 * @param readOnly 是否只读
 */
@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索歌曲、歌手、专辑",
    style: SearchBarStyle = SearchBarStyle.NORMAL,
    showSearchIcon: Boolean = true,
    showClearIcon: Boolean = true,
    showLeadingIcon: Boolean = false,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Filled.ArrowBack,
    showTrailingIcon: Boolean = false,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Filled.Mic,
    onSearch: (String) -> Unit = {},
    onClear: () -> Unit = { onValueChange("") },
    onLeadingClick: () -> Unit = {},
    onTrailingClick: () -> Unit = {},
    enabled: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Search
    ),
    keyboardActions: KeyboardActions = KeyboardActions(
        onSearch = { onSearch(value) }
    )
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    // 电视版：输入框会吞掉上下方向键，交给外部焦点系统处理
    val focusManager = LocalFocusManager.current
    val tvModifier = if (BuildConfig.IS_TV) {
        Modifier.tvVerticalDpadFocus(focusManager)
    } else {
        Modifier
    }

    when (style) {
        SearchBarStyle.NORMAL -> NormalSearchBar(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(tvModifier),
            placeholder = placeholder,
            showSearchIcon = showSearchIcon,
            showClearIcon = showClearIcon,
            showLeadingIcon = showLeadingIcon,
            leadingIcon = leadingIcon,
            showTrailingIcon = showTrailingIcon,
            trailingIcon = trailingIcon,
            onSearch = onSearch,
            onClear = onClear,
            onLeadingClick = onLeadingClick,
            onTrailingClick = onTrailingClick,
            enabled = enabled,
            readOnly = readOnly,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            isFocused = isFocused
        )
        SearchBarStyle.MINIMAL -> MinimalSearchBar(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(tvModifier),
            placeholder = placeholder,
            showSearchIcon = showSearchIcon,
            showClearIcon = showClearIcon,
            onSearch = onSearch,
            onClear = onClear,
            enabled = enabled,
            readOnly = readOnly,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource
        )
        SearchBarStyle.EXPANDABLE -> ExpandableSearchBar(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(tvModifier),
            placeholder = placeholder,
            onSearch = onSearch,
            onClear = onClear,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions
        )
        SearchBarStyle.FLOATING -> FloatingSearchBar(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(tvModifier),
            placeholder = placeholder,
            showSearchIcon = showSearchIcon,
            showClearIcon = showClearIcon,
            onSearch = onSearch,
            onClear = onClear,
            enabled = enabled,
            readOnly = readOnly,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource
        )
    }
}

/**
 * 正常样式搜索栏
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NormalSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    placeholder: String,
    showSearchIcon: Boolean,
    showClearIcon: Boolean,
    showLeadingIcon: Boolean,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    showTrailingIcon: Boolean,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    onLeadingClick: () -> Unit,
    onTrailingClick: () -> Unit,
    enabled: Boolean,
    readOnly: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    interactionSource: MutableInteractionSource,
    isFocused: Boolean
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 前置图标
            if (showLeadingIcon) {
                IconButton(
                    onClick = onLeadingClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = "返回",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            // 搜索图标
            if (showSearchIcon) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "搜索",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            // 输入框
            Box(
                modifier = Modifier.weight(1f)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth().tvVerticalDpadFocusIfTv(),
                    enabled = enabled,
                    readOnly = readOnly,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    interactionSource = interactionSource,
                    singleLine = true
                )
            }

            // 清除图标
            AnimatedVisibility(
                visible = showClearIcon && value.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Clear,
                        contentDescription = "清除",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 后置图标
            if (showTrailingIcon) {
                IconButton(
                    onClick = onTrailingClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = "语音搜索",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 简约样式搜索栏
 */
@Composable
private fun MinimalSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    placeholder: String,
    showSearchIcon: Boolean,
    showClearIcon: Boolean,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    enabled: Boolean,
    readOnly: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    interactionSource: MutableInteractionSource
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 搜索图标
        if (showSearchIcon) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "搜索",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }

        // 输入框
        Box(
            modifier = Modifier.weight(1f)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().tvVerticalDpadFocusIfTv(),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interactionSource,
                singleLine = true
            )
        }

        // 清除图标
        AnimatedVisibility(
            visible = showClearIcon && value.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Clear,
                    contentDescription = "清除",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 可展开样式搜索栏
 */
@Composable
private fun ExpandableSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    placeholder: String,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions
) {
    var isExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isExpanded) {
            // 未展开状态 - 显示搜索按钮
            IconButton(
                onClick = { isExpanded = true },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "搜索",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // 展开状态 - 显示搜索栏
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            isExpanded = false
                            onClear()
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "关闭",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1
                            )
                        }

                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            modifier = Modifier.fillMaxWidth().tvVerticalDpadFocusIfTv(),
                            enabled = enabled,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = keyboardOptions,
                            keyboardActions = keyboardActions,
                            singleLine = true
                        )
                    }

                    if (value.isNotEmpty()) {
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "清除",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 浮动样式搜索栏
 */
@Composable
private fun FloatingSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    placeholder: String,
    showSearchIcon: Boolean,
    showClearIcon: Boolean,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    enabled: Boolean,
    readOnly: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    interactionSource: MutableInteractionSource
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showSearchIcon) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "搜索",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth().tvVerticalDpadFocusIfTv(),
                    enabled = enabled,
                    readOnly = readOnly,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    interactionSource = interactionSource,
                    singleLine = true
                )
            }

            if (showClearIcon && value.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Clear,
                        contentDescription = "清除",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 搜索栏预览
 */
@Composable
fun SearchBarPreview() {
    var searchText by remember { mutableStateOf("") }

    AlgerMusicTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "正常样式",
                style = MaterialTheme.typography.titleMedium
            )
            SearchBar(
                value = searchText,
                onValueChange = { searchText = it },
                style = SearchBarStyle.NORMAL,
                onSearch = {}
            )

            Text(
                text = "浮动样式",
                style = MaterialTheme.typography.titleMedium
            )
            SearchBar(
                value = searchText,
                onValueChange = { searchText = it },
                style = SearchBarStyle.FLOATING,
                onSearch = {}
            )
        }
    }
}