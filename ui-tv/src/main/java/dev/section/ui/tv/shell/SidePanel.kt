package dev.section.ui.tv.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.ui.tv.theme.colors
import dev.section.designsystem.R as DesignR

internal val Scrim = Color(0x9910040A)

/** Covers the page and keeps focus until it is dismissed. */
@Composable
internal fun Overlay(
    onDismiss: () -> Unit,
    background: Color = Scrim,
    content: @Composable BoxScope.() -> Unit,
) {
    Dialog(
        onDismiss,
        DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        (LocalView.current.parent as? DialogWindowProvider)?.window?.setDimAmount(0f)
        CompositionLocalProvider(LocalContentColor provides colors.onSurface) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(background),
                content = content,
            )
        }
    }
}

/** A panel at the end of the screen. */
@Composable
internal fun SidePanel(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Overlay(onDismiss) {
        Column(
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 48.dp, top = 27.dp, bottom = 27.dp)
                .width(360.dp)
                .fillMaxHeight()
                .background(colors.surfaceContainer, RoundedCornerShape(48.dp))
                .padding(horizontal = 20.dp, vertical = 28.dp),
        ) {
            Text(
                title,
                Modifier
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
            )
            content()
        }
    }
}

/** @property trailing drawn after the label. */
internal class Choice<out T>(
    val value: T,
    val label: String,
    val font: FontFamily? = null,
    val modifier: Modifier = Modifier,
    val trailing: (@Composable () -> Unit)? = null,
)

/** A panel for picking one of [choices]. */
@Composable
internal fun <T> ChoicePanel(
    title: String,
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    SidePanel(title, onDismiss) {
        val start = choices.indexOfFirst { it.value == selected }.coerceAtLeast(0)
        ScrollWithMargin(56.dp) {
            LazyColumn(
                state = rememberLazyListState((start - 2).coerceAtLeast(0)),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(choices) { i, choice ->
                    PanelRow(
                        choice.label,
                        isSelected = choice.value == selected,
                        onClick = { onSelect(choice.value) },
                        modifier = (if (i == start) Modifier.focusedAtStart() else Modifier).then(
                            choice.modifier
                        ),
                        font = choice.font,
                        trailing = choice.trailing,
                    )
                }
            }
        }
    }
}

/** A row of a panel, with a check mark when it is selected. */
@Composable
internal fun PanelRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    font: FontFamily? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    FocusSurface(
        onClick,
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        radius = if (isSelected) 24.dp else 12.dp,
        focusedRadius = 24.dp,
        color = if (isSelected) colors.primary else colors.surfaceContainerHighest,
        contentColor = if (isSelected) colors.onPrimary else colors.onSurface,
    ) {
        Row(
            Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val style = MaterialTheme.typography.labelMedium
            Text(
                label,
                Modifier.weight(1f),
                style = style.copy(fontFamily = font ?: style.fontFamily)
            )
            trailing?.invoke()
            if (isSelected) Icon(
                painterResource(DesignR.drawable.ic_check),
                contentDescription = null
            )
        }
    }
}
