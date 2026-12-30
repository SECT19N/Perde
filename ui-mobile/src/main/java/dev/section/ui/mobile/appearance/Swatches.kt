package dev.section.ui.mobile.appearance

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Palette
import dev.section.domain.profile.PaletteStyle
import dev.section.ui.mobile.theme.label
import dev.section.ui.mobile.theme.rememberColorScheme
import dev.section.designsystem.R as DesignR

private val CornerGrow = CubicBezierEasing(0.3f, 1.5f, 0.5f, 1f)

@Composable
internal fun PaletteGrid(appearance: Appearance, onSelect: (Palette) -> Unit) {
    SwatchGrid(
        items = Palette.entries - Palette.Custom,
        columns = 4,
        height = 104.dp,
        selected = appearance.palette,
        look = { appearance.copy(palette = it) },
        label = { stringResource(it.label) },
        onSelect = onSelect,
    ) { colors, selected ->
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .drawBehind {
                    val quarter = Size(size.width / 2, size.height / 2)
                    drawRect(colors.primary)
                    drawRect(colors.secondaryContainer, Offset(0f, quarter.height), quarter)
                    drawRect(colors.tertiary, Offset(quarter.width, quarter.height), quarter)
                },
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(32.dp)
                        .background(colors.onSurface, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(DesignR.drawable.ic_check),
                        contentDescription = null,
                        Modifier.size(22.dp),
                        tint = colors.surfaceContainerHigh,
                    )
                }
            }
        }
    }
}

@Composable
internal fun StyleGrid(appearance: Appearance, onSelect: (PaletteStyle) -> Unit) {
    SwatchGrid(
        items = appearance.styles,
        columns = 3,
        height = 96.dp,
        selected = appearance.style,
        look = appearance::withStyle,
        label = { stringResource(it.label) },
        onSelect = onSelect,
    ) { colors, selected ->
        Row(
            Modifier
                .padding(horizontal = 14.dp)
                .height(36.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(
                Modifier
                    .weight(2f)
                    .fillMaxHeight()
                    .background(colors.primary, RoundedCornerShape(18.dp, 5.dp, 5.dp, 18.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        painterResource(DesignR.drawable.ic_check),
                        contentDescription = null,
                        tint = colors.onPrimary,
                    )
                }
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colors.secondaryContainer, RoundedCornerShape(5.dp)),
            )
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colors.tertiary, RoundedCornerShape(5.dp, 18.dp, 18.dp, 5.dp)),
            )
        }
    }
}

/**
 * A grid for picking one of [items], each drawn in its own colours.
 *
 * @param look the appearance an item would give the app.
 */
@Composable
private fun <T> SwatchGrid(
    items: List<T>,
    columns: Int,
    height: Dp,
    selected: T,
    look: (T) -> Appearance,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    swatch: @Composable ColumnScope.(colors: ColorScheme, selected: Boolean) -> Unit,
) {
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items.indices.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { i ->
                    val item = items[i]
                    val isSelected = item == selected
                    val colors =
                        rememberColorScheme(look(item), initial = MaterialTheme.colorScheme)
                    Column(
                        Modifier
                            .weight(1f)
                            .height(height)
                            .clip(swatchShape(i, items.size, columns, isSelected))
                            .background(colors.surfaceContainerHigh)
                            .selectable(isSelected, role = Role.RadioButton) { onSelect(item) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            8.dp,
                            Alignment.CenterVertically
                        ),
                    ) {
                        swatch(colors, isSelected)
                        Text(
                            label(item),
                            color = colors.onSurface,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                lineHeight = 16.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/** Rounds the outer corners of a full grid, and every corner of the selected item. */
@Composable
private fun swatchShape(index: Int, count: Int, columns: Int, selected: Boolean) =
    RoundedCornerShape(
        topStart = corner(selected, index == 0),
        topEnd = corner(selected, index == columns - 1),
        bottomEnd = corner(selected, index == count - 1),
        bottomStart = corner(selected, index == count - columns),
    )

@Composable
private fun corner(selected: Boolean, outer: Boolean): Dp {
    val radius by animateDpAsState(
        if (selected) 36.dp else if (outer) 28.dp else 8.dp,
        tween(350, easing = CornerGrow),
        label = "corner",
    )
    return radius.coerceAtLeast(0.dp)
}
