package dev.section.ui.mobile.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.designsystem.PerdeMotion
import dev.section.designsystem.PerdeRadius
import dev.section.domain.catalog.Title
import dev.section.ui.mobile.shell.SectionRow
import dev.section.ui.mobile.shell.TitleImage

@Composable
internal fun PosterRow(
    heading: String,
    titles: List<Title>,
    onOpen: (Title) -> Unit,
    onSeeAll: () -> Unit
) {
    SectionRow(heading, 8.dp, onSeeAll = onSeeAll) {
        itemsIndexed(titles, key = { _, title -> title.id }) { _, title ->
            Poster(title, Modifier.size(128.dp, 192.dp), onOpen)
        }
    }
}

/** Posters with their place in the list next to them. */
@Composable
internal fun NumberedRow(
    heading: String,
    titles: List<Title>,
    onOpen: (Title) -> Unit,
    onSeeAll: () -> Unit
) {
    SectionRow(heading, 14.dp, onSeeAll = onSeeAll) {
        itemsIndexed(titles, key = { _, title -> title.id }) { i, title ->
            Row(
                horizontalArrangement = Arrangement.spacedBy((-5).dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    "${i + 1}",
                    Modifier
                        .endAtBaseline()
                        .clearAndSetSemantics {},
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 132.sp,
                        letterSpacing = (-6).sp,
                    ),
                )
                Poster(title, Modifier.size(116.dp, 174.dp), onOpen)
            }
        }
    }
}

/** Narrow images. Tapping one widens it, and tapping it again opens the title. */
@Composable
internal fun ExpandingRow(
    heading: String,
    titles: List<Title>,
    onOpen: (Title) -> Unit,
    onSeeAll: () -> Unit
) {
    var expanded by rememberSaveable { mutableIntStateOf(0) }
    SectionRow(heading, 8.dp, onSeeAll = onSeeAll) {
        itemsIndexed(titles, key = { _, title -> title.id }) { i, title ->
            val isExpanded = i == expanded
            val width by animateDpAsState(
                if (isExpanded) 236.dp else if (i == expanded + 1) 88.dp else 72.dp,
                tween(450, easing = PerdeMotion.BarSlide),
                label = "width",
            )
            val nameAlpha by animateFloatAsState(if (isExpanded) 1f else 0f, label = "name")
            Box(
                Modifier
                    .size(width, 210.dp)
                    .clip(RoundedCornerShape(PerdeRadius.Group))
                    .clickable { if (isExpanded) onOpen(title) else expanded = i },
            ) {
                TitleImage(title.backdrop, Modifier.fillMaxSize(), contentDescription = title.name)
                if (nameAlpha > 0f) {
                    Text(
                        title.name,
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .alpha(nameAlpha)
                            .background(
                                MaterialTheme.colorScheme.background,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 2.dp)
                            .clearAndSetSemantics {},
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            lineHeight = 28.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun Poster(title: Title, modifier: Modifier, onOpen: (Title) -> Unit) {
    TitleImage(
        title.poster,
        modifier
            .clip(RoundedCornerShape(PerdeRadius.Poster))
            .clickable { onOpen(title) },
        contentDescription = title.name,
    )
}

/** Leaves out the space below a text's baseline. */
private fun Modifier.endAtBaseline() = layout { measurable, constraints ->
    val text = measurable.measure(constraints)
    layout(text.width, text[LastBaseline]) { text.place(0, 0) }
}
