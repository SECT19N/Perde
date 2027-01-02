package dev.section.ui.tv.shell

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import dev.section.ui.tv.theme.colors

/**
 * A control that the remote can focus. Its corners grow while it is focused.
 *
 * @param bottomRadius the radius of the bottom corners while it isn't focused.
 * @param outlined whether focus draws an outline around it.
 */
@Composable
internal fun FocusSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    radius: Dp = 18.dp,
    bottomRadius: Dp = radius,
    focusedRadius: Dp = 32.dp,
    color: Color = Color.Transparent,
    contentColor: Color = colors.onSurface,
    focusedColor: Color = color,
    focusedContentColor: Color = contentColor,
    outlined: Boolean = true,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable BoxScope.() -> Unit,
) {
    val focused by interactionSource.collectIsFocusedAsState()
    val growth by animateFloatAsState(if (focused) 1f else 0f, tween(250), label = "corners")
    val top = lerp(radius, focusedRadius, growth)
    val bottom = lerp(bottomRadius, focusedRadius, growth)
    val shape = RoundedCornerShape(top, top, bottom, bottom)
    val outline = if (outlined) {
        Border(
            BorderStroke(3.dp, colors.primary),
            inset = 5.5.dp,
            shape = RoundedCornerShape(
                top + 5.5.dp,
                top + 5.5.dp,
                bottom + 5.5.dp,
                bottom + 5.5.dp
            ),
        )
    } else {
        Border.None
    }
    Surface(
        onClick,
        modifier,
        enabled = enabled,
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = color,
            contentColor = contentColor,
            focusedContainerColor = focusedColor,
            focusedContentColor = focusedContentColor,
            pressedContainerColor = focusedColor,
            pressedContentColor = focusedContentColor,
            disabledContainerColor = colors.surfaceContainer,
            disabledContentColor = colors.onSurfaceVariant,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = outline,
            focusedDisabledBorder = outline
        ),
        interactionSource = interactionSource,
        content = content,
    )
}
