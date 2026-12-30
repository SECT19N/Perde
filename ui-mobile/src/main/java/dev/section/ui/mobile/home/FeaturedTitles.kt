package dev.section.ui.mobile.home

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import dev.section.domain.profile.Profile
import dev.section.ui.mobile.R
import dev.section.ui.mobile.lists.SaveSheet
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.theme.titleSize
import kotlin.math.abs
import dev.section.designsystem.R as DesignR

private val Slide = CubicBezierEasing(0.3f, 1f, 0.35f, 1f)
private val PeekWidth = 48.dp
private val Gap = 8.dp

/** One large title at a time, with the next one peeking in. */
@Composable
internal fun FeaturedTitles(
    titles: List<Title>,
    profile: Profile,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (Title) -> Unit,
) {
    var current by rememberSaveable { mutableIntStateOf(0) }
    val title = titles[current]
    var saving by remember { mutableStateOf(false) }
    if (saving) SaveSheet(title, profile, onUpdate, onDismiss = { saving = false })
    Column(
        Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Images(titles, current, onSelect = { current = it }, onOpen = onOpen)
        Text(
            title.name,
            color = MaterialTheme.colorScheme.primary,
            style = titleSize(title.name, 42, 34, 28),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val kind = if (title.kind == TitleKind.Movie) R.string.movie else R.string.one_series
            listOfNotNull(
                stringResource(kind),
                title.year,
                title.rating?.let { "TMDB %.1f".format(java.util.Locale.ROOT, it) },
            ).forEach {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(Modifier.weight(1f))
            Dots(titles, current, onSelect = { current = it })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {},
                Modifier
                    .weight(1f)
                    .height(56.dp),
            ) {
                Icon(
                    painterResource(DesignR.drawable.ic_play_filled),
                    contentDescription = null,
                    Modifier.size(26.dp)
                )
                Text(
                    stringResource(R.string.play),
                    Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                )
            }
            val isSaved = profile.hasSaved(title)
            SmallButton(
                if (isSaved) DesignR.drawable.ic_check else DesignR.drawable.ic_add,
                stringResource(if (isSaved) R.string.saved else R.string.save),
                if (isSaved) 28.dp else 20.dp,
                highlighted = isSaved,
            ) { saving = true }
            SmallButton(DesignR.drawable.ic_info, stringResource(R.string.details), 28.dp) {
                onOpen(
                    title
                )
            }
        }
    }
}

@Composable
private fun Images(
    titles: List<Title>,
    current: Int,
    onSelect: (Int) -> Unit,
    onOpen: (Title) -> Unit
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val step by rememberUpdatedState { by: Int -> onSelect((current + by + titles.size) % titles.size) }
    BoxWithConstraints {
        val single = titles.size == 1
        val mainWidth = if (single) maxWidth else maxWidth - PeekWidth - Gap
        val peek = if (current < titles.lastIndex) current + 1 else current - 1
        Row(
            Modifier
                .height(340.dp)
                .pointerInput(rtl) {
                    var dragged = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragged = 0f },
                        onDragEnd = {
                            if (abs(dragged) > 40.dp.toPx()) step(if ((dragged < 0) != rtl) 1 else -1)
                        },
                    ) { _, amount -> dragged += amount }
                },
        ) {
            titles.forEachIndexed { i, title ->
                val width =
                    animated(if (i == current) mainWidth else if (i == peek) PeekWidth else 0.dp)
                val gap = animated(if (!single && i == minOf(current, peek)) Gap else 0.dp)
                val radius = animated(if (i == current) 40.dp else 24.dp)
                if (width > 0.dp) {
                    Box(
                        Modifier
                            .padding(end = gap)
                            .width(width)
                            .clip(RoundedCornerShape(radius))
                            .clickable(onClickLabel = title.name) {
                                if (i == current) onOpen(title) else onSelect(
                                    i
                                )
                            },
                    ) {
                        TitleImage(
                            title.backdrop,
                            Modifier
                                .requiredWidth(mainWidth)
                                .height(340.dp),
                            contentDescription = title.name,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun animated(target: Dp): Dp {
    val value by animateDpAsState(target, tween(500, easing = Slide), label = "featured")
    return value
}

@Composable
private fun Dots(titles: List<Title>, current: Int, onSelect: (Int) -> Unit) {
    Row {
        titles.forEachIndexed { i, title ->
            val selected = i == current
            val width by animateDpAsState(if (selected) 20.dp else 8.dp, tween(300), label = "dot")
            Box(
                Modifier
                    .size(24.dp)
                    .selectable(
                        selected,
                        interactionSource = null,
                        indication = null,
                        role = Role.Tab
                    ) { onSelect(i) }
                    .semantics { contentDescription = title.name },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(width, 8.dp)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            CircleShape,
                        ),
                )
            }
        }
    }
}

@Composable
private fun SmallButton(
    @DrawableRes icon: Int,
    label: String,
    radius: Dp,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick,
        Modifier.size(64.dp, 56.dp),
        shape = RoundedCornerShape(radius),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (highlighted) colors.primary else colors.secondaryContainer,
            contentColor = if (highlighted) colors.onPrimary else colors.onSecondaryContainer,
        ),
        contentPadding = ButtonDefaults.TextButtonContentPadding,
    ) {
        Icon(painterResource(icon), contentDescription = label, Modifier.size(26.dp))
    }
}
