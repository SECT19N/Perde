package dev.section.ui.mobile.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import dev.section.designsystem.PerdeColors
import dev.section.designsystem.PerdeMotion
import dev.section.ui.mobile.R
import dev.section.ui.mobile.theme.PerdeMobileTheme
import dev.section.designsystem.R as DesignR

private val BarShape = RoundedCornerShape(32.dp)
private val TabShape = RoundedCornerShape(24.dp)
private val SearchShape = RoundedCornerShape(22.dp)

private val TabPadding = 18.dp
private val IconSize = 24.dp
private val LabelGap = 8.dp
private val MaxLabelWidth = 110.dp
private val MinTabWidth = 32.dp

/** The floating tab bar with the search button beside it. */
@Composable
internal fun BottomBar(
    selected: Tab,
    onSelect: (Tab) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TabRow(
            selected = selected,
            onSelect = onSelect,
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .floating(BarShape)
                .background(MaterialTheme.colorScheme.secondaryContainer, BarShape)
                .padding(8.dp)
                .selectableGroup(),
        )
        Box(
            Modifier
                .size(64.dp)
                .floating(SearchShape)
                .clip(SearchShape)
                .background(MaterialTheme.colorScheme.secondary)
                .clickable(role = Role.Button, onClick = onSearch),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(DesignR.drawable.ic_search),
                contentDescription = stringResource(R.string.search),
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.onSecondary,
            )
        }
    }
}

/** The selected tab grows to fit its label, and the others share what's left. */
@Composable
private fun TabRow(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val growth = Tab.entries.map { tab ->
        animateFloatAsState(
            targetValue = if (tab == selected) 1f else 0f,
            animationSpec = tween(400, easing = PerdeMotion.TabGrow),
            label = "tab",
        )
    }
    val labelStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labelWidths = Tab.entries.map { tab ->
        val label = stringResource(tab.label)
        remember(label, labelStyle, density) {
            with(density) {
                (measurer.measure(label, labelStyle, maxLines = 1).size.width + 1).coerceAtMost(
                    MaxLabelWidth.roundToPx()
                )
            }
        }
    }

    Layout(
        modifier = modifier,
        content = {
            Tab.entries.forEachIndexed { i, tab ->
                TabItem(tab, tab == selected, { growth[i].value }, { onSelect(tab) }) {
                    Text(
                        stringResource(tab.label),
                        style = labelStyle,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
    ) { items, constraints ->
        val total = constraints.maxWidth
        val widest = total - MinTabWidth.roundToPx() * (items.size - 1)
        val fixed = (TabPadding * 2 + IconSize + LabelGap).roundToPx()
        val grown = labelWidths.map { (fixed + it).coerceAtMost(widest) }
        val used = growth.indices.sumOf { (growth[it].value * grown[it]).toDouble() }.toFloat()
        val shares = growth.sumOf { (1f - it.value).toDouble() }.toFloat()
        val share = (total - used) / shares

        var x = 0f
        val edges = growth.indices.map { i ->
            val start = x
            x += share * (1f - growth[i].value) + grown[i] * growth[i].value
            start.toInt() to x.toInt()
        }
        val placed = items.mapIndexed { i, item ->
            val (start, end) = edges[i]
            item.measure(Constraints.fixed((end - start).coerceAtLeast(0), constraints.maxHeight))
        }
        layout(total, constraints.maxHeight) {
            placed.forEachIndexed { i, item -> item.placeRelative(edges[i].first, 0) }
        }
    }
}

@Composable
private fun TabItem(
    tab: Tab,
    selected: Boolean,
    growth: () -> Float,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(
        if (selected) colors.primary else colors.primary.copy(alpha = 0f),
        tween(250),
        label = "tab background",
    )
    val content by animateColorAsState(
        if (selected) colors.onPrimary else colors.onSecondaryContainer,
        tween(250),
        label = "tab content",
    )
    val name = stringResource(tab.label)
    Row(
        Modifier
            .clip(TabShape)
            .background(background)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = name },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(if (selected) tab.selectedIcon else tab.icon),
            contentDescription = null,
            modifier = Modifier.size(IconSize),
            tint = content,
        )
        Box(
            Modifier
                .clearAndSetSemantics {}
                .revealWidth(growth)
                .graphicsLayer { alpha = growth().coerceIn(0f, 1f) }
                .padding(start = LabelGap),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides content,
                content = label,
            )
        }
    }
}

/** Takes up only a [fraction] of the content's width, and cuts off the rest. */
private fun Modifier.revealWidth(fraction: () -> Float) =
    clipToBounds().layout { measurable, constraints ->
        val item = measurable.measure(constraints)
        layout(
            (item.width * fraction()).toInt().coerceIn(0, item.width),
            item.height
        ) { item.placeRelative(0, 0) }
    }

private fun Modifier.floating(shape: Shape) = dropShadow(
    shape,
    Shadow(radius = 22.dp, color = PerdeColors.Shadow, offset = DpOffset(0.dp, 8.dp)),
)

@Preview(widthDp = 412, locale = "en")
@Preview(widthDp = 412, locale = "ckb")
@Preview(widthDp = 320, locale = "en")
@Composable
private fun BottomBarPreview() {
    PerdeMobileTheme {
        BottomBar(Tab.Home, onSelect = {}, onSearch = {}, Modifier.padding(16.dp))
    }
}
