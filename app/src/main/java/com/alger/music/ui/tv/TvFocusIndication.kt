package com.alger.music.ui.tv

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * 电视遥控器焦点高亮。
 *
 * 手机上 clickable 默认只有水波纹，遥控器移动焦点时几乎看不出当前选中项；
 * 这里替换默认 Indication，在获得焦点时绘制一圈描边，方便电视端使用方向键操作。
 */
class TvFocusIndication(private val color: Color) : IndicationNodeFactory {

    override fun create(interactionSource: InteractionSource): DelegatableNode =
        TvFocusNode(color, interactionSource)

    override fun equals(other: Any?): Boolean =
        other is TvFocusIndication && other.color == color

    override fun hashCode(): Int = color.hashCode()
}

private class TvFocusNode(
    private val color: Color,
    private val interactionSource: InteractionSource
) : Modifier.Node(), DrawModifierNode {

    private var focused = false
    private var pressed = false

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is FocusInteraction.Focus -> focused = true
                    is FocusInteraction.Unfocus -> focused = false
                    is PressInteraction.Press -> pressed = true
                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> pressed = false
                }
                invalidateDraw()
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (focused) {
            val strokeWidth = 4.dp.toPx()
            val inset = strokeWidth / 2
            drawRoundRect(
                color = if (pressed) color else color.copy(alpha = 0.9f),
                topLeft = Offset(inset, inset),
                size = Size(
                    (size.width - strokeWidth).coerceAtLeast(0f),
                    (size.height - strokeWidth).coerceAtLeast(0f)
                ),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(width = strokeWidth)
            )
        }
    }
}
