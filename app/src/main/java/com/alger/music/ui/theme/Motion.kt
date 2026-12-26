package com.alger.music.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Material 3 Expressive 动效弹簧规格（对齐 M3 Expressive 官方弹簧 token）。
 *
 * material3 1.4.0 stable 中 MotionScheme 及 MaterialTheme(motionScheme=) 均为 internal，
 * 因此按官方 Expressive 规格（springy.physical 弹簧族）自建一套动效规格，
 * 通过 LocalExpressiveMotion 在全局提供。
 */
class ExpressiveMotion(
    val defaultSpatialSpec: FiniteAnimationSpec<Float> = spring(dampingRatio = 0.8f, stiffness = 380f),
    val fastSpatialSpec: FiniteAnimationSpec<Float> = spring(dampingRatio = 0.9f, stiffness = 1400f),
    val slowSpatialSpec: FiniteAnimationSpec<Float> = spring(dampingRatio = 0.9f, stiffness = 200f),
    val defaultEffectsSpec: FiniteAnimationSpec<Float> = spring(dampingRatio = 1f, stiffness = 1600f),
    val fastEffectsSpec: FiniteAnimationSpec<Float> = spring(dampingRatio = 1f, stiffness = 3800f),
    val slowEffectsSpec: FiniteAnimationSpec<Float> = spring(dampingRatio = 1f, stiffness = 800f)
)

/** 全局 M3 Expressive 动效，由 AlgerMusicTheme 提供 */
val LocalExpressiveMotion = staticCompositionLocalOf { ExpressiveMotion() }

/** M3 Expressive 常用弹簧：明显过冲的"果冻感"，用于按压/选中强调 */
object ExpressiveSprings {
    /** 按压缩放 / 弹跳强调 */
    fun <T> bouncy(stiffness: Float = Spring.StiffnessMediumLow): FiniteAnimationSpec<T> =
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = stiffness)

    /** 强过冲，用于小型图标弹跳 */
    fun <T> snappy(stiffness: Float = Spring.StiffnessMedium): FiniteAnimationSpec<T> =
        spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = stiffness)
}
