package dev.section.ui.tv.shell

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.ui.tv.theme.colors

/** A large button with only text. */
@Composable
internal fun TvButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = colors.primary,
    contentColor: Color = colors.onPrimary,
    enabled: Boolean = true,
) {
    FocusSurface(
        onClick,
        modifier.height(60.dp),
        radius = 30.dp,
        focusedRadius = 30.dp,
        color = color,
        contentColor = contentColor,
        enabled = enabled,
    ) {
        Text(
            text,
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

/** A small button at the top of a page. */
@Composable
internal fun HeaderButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    isSelected: Boolean = false,
) {
    FocusSurface(
        onClick,
        modifier.height(44.dp),
        radius = 16.dp,
        focusedRadius = 22.dp,
        color = if (isSelected) colors.primary else colors.surfaceContainerHigh,
        contentColor = if (isSelected) colors.onPrimary else colors.onSurface,
        focusedColor = colors.primary,
        focusedContentColor = colors.onPrimary,
    ) {
        Row(
            Modifier
                .align(Alignment.Center)
                .padding(start = 18.dp, end = if (icon == null) 18.dp else 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            if (icon != null) Icon(painterResource(icon), contentDescription = null)
        }
    }
}

/**
 * A button that shows its label while it is focused.
 *
 * @param isMain whether it stands out and always shows its label.
 */
@Composable
internal fun ActionButton(
    label: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isMain: Boolean = false,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    FocusSurface(
        onClick,
        modifier
            .height(56.dp)
            .semantics { contentDescription = label },
        focusedRadius = 28.dp,
        color = if (isMain) colors.primary else colors.secondaryContainer,
        contentColor = if (isMain) colors.onPrimary else colors.onSecondaryContainer,
        interactionSource = source,
    ) {
        Row(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(28.dp))
            AnimatedVisibility(
                isMain || focused,
                enter = expandHorizontally() + fadeIn(),
                exit = shrinkHorizontally() + fadeOut(),
            ) {
                Text(
                    label,
                    Modifier.padding(start = 8.dp, end = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
        }
    }
}
