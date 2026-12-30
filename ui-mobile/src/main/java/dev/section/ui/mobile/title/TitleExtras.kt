package dev.section.ui.mobile.title

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.os.ConfigurationCompat
import dev.section.designsystem.PerdeRadius
import dev.section.domain.catalog.CastMember
import dev.section.domain.catalog.FilmSeries
import dev.section.domain.catalog.Review
import dev.section.domain.catalog.TitleDetails
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.Video
import dev.section.ui.mobile.R
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.Chip
import dev.section.ui.mobile.shell.LabelledValues
import dev.section.ui.mobile.shell.LongText
import dev.section.ui.mobile.shell.SectionRow
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.shell.formatDate
import dev.section.ui.mobile.shell.listShape
import dev.section.ui.mobile.shell.rememberLinkOpener
import java.util.Locale
import dev.section.designsystem.R as DesignR

private val RowTop = Modifier.padding(top = 12.dp)

@Composable
internal fun CastRow(heading: String, cast: List<CastMember>, onOpen: (Route.Person) -> Unit) {
    SectionRow(heading, 8.dp, RowTop) {
        items(cast) { member ->
            Column(
                Modifier
                    .width(112.dp)
                    .clip(RoundedCornerShape(PerdeRadius.Poster))
                    .clickable { onOpen(Route.Person(member.id, member.name, member.photo)) },
            ) {
                TitleImage(
                    member.photo,
                    Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(RoundedCornerShape(PerdeRadius.Poster)),
                )
                Text(
                    member.name,
                    Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    member.role,
                    Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
internal fun VideoRow(videos: List<Video>) {
    val openLink = rememberLinkOpener()
    SectionRow(stringResource(R.string.videos), 8.dp, RowTop) {
        items(videos) { video ->
            Column(
                Modifier
                    .width(240.dp)
                    .clip(RoundedCornerShape(PerdeRadius.Poster))
                    .clickable { openLink(video.url) },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    TitleImage(
                        video.image,
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(16 / 9f)
                            .clip(RoundedCornerShape(PerdeRadius.Poster)),
                    )
                    Icon(
                        painterResource(DesignR.drawable.ic_play_filled),
                        contentDescription = null,
                        Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .padding(10.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Text(
                    video.name,
                    Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Photos that open full screen. */
@Composable
internal fun PhotoRow(photos: List<String>) {
    var opened by remember { mutableStateOf<Int?>(null) }
    opened?.let { first -> PhotoViewer(photos, first, onDismiss = { opened = null }) }
    val label = stringResource(R.string.photos)
    SectionRow(label, 8.dp, RowTop) {
        itemsIndexed(photos) { i, photo ->
            TitleImage(
                photo,
                Modifier
                    .size(240.dp, 135.dp)
                    .clip(RoundedCornerShape(PerdeRadius.Poster))
                    .clickable { opened = i },
                contentDescription = "$label ${i + 1}",
            )
        }
    }
}

@Composable
private fun PhotoViewer(photos: List<String>, first: Int, onDismiss: () -> Unit) {
    Dialog(
        onDismiss,
        DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        HorizontalPager(
            rememberPagerState(first) { photos.size },
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(interactionSource = null, indication = null, onClick = onDismiss),
        ) { page ->
            TitleImage(
                photos[page],
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16 / 9f),
            )
        }
    }
}

/** Opens all the movies of [series]. */
@Composable
internal fun SeriesCard(series: FilmSeries, onOpen: (Route) -> Unit) {
    Box(
        Modifier
            .padding(start = 16.dp, end = 16.dp, top = 24.dp)
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(PerdeRadius.Group))
            .clickable { onOpen(Route.Browse(series.list, series.name)) },
    ) {
        TitleImage(series.image, Modifier.fillMaxSize())
        Row(
            Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(16.dp))
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                series.name,
                Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    lineHeight = 28.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(painterResource(DesignR.drawable.ic_chevron), contentDescription = null)
        }
    }
}

@Composable
internal fun FactList(kind: TitleKind, details: TitleDetails) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.ENGLISH
    val openLink = rememberLinkOpener()
    val isMovie = kind == TitleKind.Movie
    val facts = details.facts
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LabelledValues(
            (if (isMovie) R.string.director else R.string.creator) to details.makers.joinToString(),
            R.string.writers to facts.writers.joinToString(),
            R.string.release_date to facts.releaseDate?.let { formatDate(it, locale) },
            R.string.episodes to facts.episodes?.toString(),
            R.string.original_language to facts.language?.let {
                Locale.forLanguageTag(it).getDisplayLanguage(locale)
            },
            R.string.country to facts.countries.joinToString {
                Locale.Builder().setRegion(it).build().getDisplayCountry(locale)
            },
            (if (isMovie) R.string.studios else R.string.networks) to facts.companies.joinToString(),
            R.string.budget to facts.budget?.let(::dollars),
            R.string.revenue to facts.revenue?.let(::dollars),
        )
        Row(
            Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            facts.imdbUrl?.let { Chip("IMDb") { openLink(it) } }
            facts.website?.let { Chip(stringResource(R.string.website)) { openLink(it) } }
        }
    }
}

private fun dollars(amount: Long) = "\u200E$%,d".format(Locale.ENGLISH, amount)

internal fun LazyListScope.reviewList(reviews: List<Review>) {
    itemsIndexed(reviews) { i, review ->
        Column(
            Modifier
                .padding(start = 16.dp, end = 16.dp, bottom = 3.dp)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer, listShape(i, reviews.size))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    review.author,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
                )
                review.rating?.let {
                    val color = MaterialTheme.colorScheme.primary
                    Icon(
                        painterResource(DesignR.drawable.ic_star),
                        contentDescription = null,
                        Modifier.size(18.dp),
                        color
                    )
                    Text(
                        it.toInt().toString(),
                        color = color,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            LongText(review.text, lines = 4)
        }
    }
}
