package dev.section.ui.tv.shell

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.designsystem.PerdeMotion
import dev.section.domain.catalog.Title
import dev.section.ui.common.R
import dev.section.ui.tv.theme.colors

/** A heading over a row of cards. Coming back to the row focuses the card that was focused last. */
@Composable
internal fun CardRow(
    heading: String,
    modifier: Modifier = Modifier,
    cards: LazyListScope.() -> Unit
) {
    Column(modifier) {
        Text(
            heading,
            Modifier
                .padding(start = 8.dp, bottom = 10.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
        )
        ScrollWithMargin(48.dp) {
            LazyRow(
                Modifier.focusRestorer(),
                contentPadding = PaddingValues(start = 8.dp, end = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                content = cards,
            )
        }
    }
}

/** A wide image that widens while it is focused. */
@Composable
internal fun BackdropCard(title: Title, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val width by animateDpAsState(
        if (focused) 192.dp else 144.dp,
        tween(300, easing = PerdeMotion.BarSlide),
        label = "width",
    )
    FocusSurface(onClick, modifier.size(width, 108.dp), interactionSource = source) {
        TitleImage(title.backdrop, Modifier.fillMaxSize(), contentDescription = title.name)
    }
}

/** A poster without its name. */
@Composable
internal fun PosterCard(title: Title, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FocusSurface(onClick, modifier.size(120.dp, 180.dp)) {
        TitleImage(title.poster, Modifier.fillMaxSize(), contentDescription = title.name)
    }
}

/** A poster with its name under it, as wide as its space. */
@Composable
internal fun NamedPoster(
    name: String,
    image: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 174.dp,
    detail: String? = null,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    Column {
        FocusSurface(
            onClick,
            modifier
                .fillMaxWidth()
                .height(height),
            interactionSource = source,
        ) {
            TitleImage(image, Modifier.fillMaxSize(), contentDescription = name)
        }
        Text(
            name,
            Modifier.padding(top = 10.dp),
            color = if (focused) colors.primary else colors.onSurface,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (detail != null) {
            Text(
                detail,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A wide image with its [name] on it. */
@Composable
internal fun LabelledCard(
    name: String,
    image: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FocusSurface(onClick, modifier.size(176.dp, 99.dp)) {
        TitleImage(image, Modifier.fillMaxSize())
        Text(
            name,
            Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .widthIn(max = 150.dp)
                .background(colors.background, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 2.dp),
            color = colors.onSurface,
            style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Content),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Opens everything in a row. */
@Composable
internal fun SeeAllCard(height: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FocusSurface(onClick, modifier.size(120.dp, height), color = colors.surfaceContainerHigh) {
        Text(
            stringResource(R.string.see_all),
            Modifier.align(Alignment.Center),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

/** A card with a [label] over some [text]. */
@Composable
internal fun TextCard(
    label: String,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 220.dp,
) {
    FocusSurface(onClick, modifier.size(width, 99.dp), color = colors.surfaceContainer) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            Text(
                label,
                color = colors.primary,
                style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Content),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text,
                style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Content),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
