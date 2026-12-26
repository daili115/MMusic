package com.alger.music.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Material3 Shapes（MD3 Expressive：更大圆角、更圆润的容器）
val AppShapes = Shapes(
    // 小圆角 - 用于按钮、输入框、小卡片
    small = RoundedCornerShape(12.dp),

    // 中圆角 - 用于卡片、对话框
    medium = RoundedCornerShape(20.dp),

    // 大圆角 - 用于底部抽屉、大卡片
    large = RoundedCornerShape(28.dp),

    // 超大圆角 - 用于模态底部抽屉
    extraLarge = RoundedCornerShape(36.dp)
)

// 自定义形状
val CardShape = RoundedCornerShape(12.dp)
val CardShapeSmall = RoundedCornerShape(8.dp)
val CardShapeLarge = RoundedCornerShape(16.dp)

// 按钮形状
val ButtonShape = RoundedCornerShape(20.dp)
val ButtonShapeSmall = RoundedCornerShape(16.dp)
val ButtonShapeLarge = RoundedCornerShape(24.dp)

// 输入框形状
val TextFieldShape = RoundedCornerShape(12.dp)
val SearchBarShape = RoundedCornerShape(24.dp)

// 图片形状
val ImageShape = RoundedCornerShape(8.dp)
val ImageShapeRound = RoundedCornerShape(12.dp)
val ImageShapeCircle = RoundedCornerShape(50)

// 底部抽屉形状
val BottomSheetShape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = 0.dp,
    bottomEnd = 0.dp
)

// 对话框形状
val DialogShape = RoundedCornerShape(24.dp)

// 列表项形状
val ListItemShape = RoundedCornerShape(8.dp)

// 专辑封面形状
val AlbumCoverShape = RoundedCornerShape(8.dp)

// 歌手头像形状
val ArtistAvatarShape = RoundedCornerShape(50)

// 歌单封面形状
val PlaylistCoverShape = RoundedCornerShape(8.dp)

// 进度条形状
val ProgressIndicatorShape = RoundedCornerShape(4.dp)

// 标签形状
val ChipShape = RoundedCornerShape(16.dp)
val TagShape = RoundedCornerShape(8.dp)

// 播放控制栏形状
val PlayControlShape = RoundedCornerShape(24.dp)

// 迷你播放器形状
val MiniPlayerShape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = 0.dp,
    bottomEnd = 0.dp
)

// 波纹效果形状
val RippleShape = RoundedCornerShape(8.dp)