package com.alger.music.ui.tv

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import com.alger.music.BuildConfig

/**
 * 电视端方向键兼容处理。
 *
 * 输入框（BasicTextField/OutlinedTextField）和滑动条（Slider）会消费上下方向键，
 * 导致遥控器聚焦到这些组件后无法再移动焦点。这里在预览阶段拦截上下键并主动移动焦点。
 */
fun Modifier.tvVerticalDpadFocus(focusManager: FocusManager): Modifier =
    onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
                Key.DirectionUp -> {
                    focusManager.moveFocus(FocusDirection.Up)
                    true
                }

                Key.DirectionDown -> {
                    focusManager.moveFocus(FocusDirection.Down)
                    true
                }

                else -> false
            }
        } else {
            false
        }
    }

/** 仅电视版生效，直接加到输入框/滑动条自身的 modifier 上。 */
@Composable
fun Modifier.tvVerticalDpadFocusIfTv(): Modifier {
    if (!BuildConfig.IS_TV) return this
    val focusManager = LocalFocusManager.current
    return this.then(Modifier.tvVerticalDpadFocus(focusManager))
}
