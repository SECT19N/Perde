package dev.section.ui.tv.title

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import dev.section.domain.catalog.Episode
import dev.section.domain.catalog.FilmSeries
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import dev.section.presentation.catalog.Load
import dev.section.ui.common.R
import dev.section.ui.common.rememberLinkOpener
import dev.section.ui.common.seasonName
import dev.section.ui.common.titleFacts
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.CardRow
import dev.section.ui.tv.shell.Choice
import dev.section.ui.tv.shell.ChoicePanel
import dev.section.ui.tv.shell.FocusMemory
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.LabelledCard
import dev.section.ui.tv.shell.NamedPoster
import dev.section.ui.tv.shell.Overlay
import dev.section.ui.tv.shell.PosterCard
import dev.section.ui.tv.shell.ScrollWithMargin
import dev.section.ui.tv.shell.TextCard
import dev.section.ui.tv.shell.TextPanel
import dev.section.ui.tv.shell.TitleImage
import dev.section.ui.tv.shell.focusedAtStart
import dev.section.ui.tv.shell.remembered
import java.util.Locale

private val RowStart = Modifier.padding(start = 40.dp, bottom = 28.dp)

/** The rows below the summary that have something to show. */
internal fun titleRows(
    title: Title,
    details: TitleDetails,
    memory: FocusMemory,
    onOpen: (TvRoute) -> Unit,
): List<@Composable () -> Unit> = buildList {
    with(details) {
        if (cast.isNotEmpty()) add { CastRow(this@with, memory, onOpen) }
        if (videos.isNotEmpty()) add { VideoRow(this@with, memory) }
        if (photos.isNotEmpty()) add { PhotoRow(photos, memory) }
        series?.let { add { SeriesRow(it, memory, onOpen) } }
        if (similar.isNotEmpty()) {
            add {
                CardRow(stringResource(R.string.similar), RowStart) {
                    itemsIndexed(similar) { _, other ->
                        PosterCard(
                            other,
                            onClick = { onOpen(TvRoute.Details(other)) },
                            Modifier.remembered(memory, "similar ${other.id}"),
                        )
                    }
                }
            }
        }
        add { DetailsRow(title, this@with, memory, onOpen) }
        if (reviews.isNotEmpty()) add { ReviewRow(this@with, memory) }
    }
}

/** The episodes of one [season], after a button for choosing another. */
@Composable
internal fun EpisodeRow(
    season: Int,
    seasons: List<Int>,
    episodes: Load<List<Episode>>,
    memory: FocusMemory,
    onSelectSeason: (Int) -> Unit,
) {
    var choosing by remember { mutableStateOf(false) }
    if (choosing) {
        ChoicePanel(
            stringResource(R.string.episodes),
            seasons.map { Choice(it, seasonName(it)) },
            season,
            onSelect = {
                choosing = false
                onSelectSeason(it)
            },
            onDismiss = { choosing = false },
        )
    }
    var opened by remember { mutableStateOf<Episode?>(null) }
    opened?.let { TextPanel(it.label, it.description, onDismiss = { opened = null }) }
    val retry = stringResource(R.string.retry)
    CardRow(stringResource(R.string.episodes), RowStart) {
        item {
            TextCard(
                stringResource(R.string.episodes),
                seasonName(season),
                onClick = { choosing = true },
                Modifier.remembered(memory, "season"),
                width = 150.dp,
            )
        }
        when (episodes) {
            Load.Loading -> Unit
            Load.Failed -> item {
                TextCard(
                    stringResource(R.string.load_failed),
                    retry,
                    onClick = { onSelectSeason(season) })
            }

            is Load.Ready -> itemsIndexed(episodes.value) { _, episode ->
                LabelledCard(
                    episode.label,
                    episode.image,
                    onClick = { if (episode.description.isNotEmpty()) opened = episode },
                    Modifier.remembered(memory, "episode ${episode.number}"),
                )
            }
        }
    }
}

private val Episode.label get() = "$number. $name"

@Composable
private fun CastRow(details: TitleDetails, memory: FocusMemory, onOpen: (TvRoute) -> Unit) {
    CardRow(stringResource(R.string.cast), RowStart) {
        itemsIndexed(details.cast) { i, member ->
            Box(Modifier.width(112.dp)) {
                NamedPoster(
                    member.name,
                    member.photo,
                    onClick = { onOpen(TvRoute.Person(member.id, member.name, member.photo)) },
                    Modifier.remembered(memory, "cast $i"),
                    height = 144.dp,
                    detail = member.role,
                )
            }
        }
    }
}

@Composable
private fun VideoRow(details: TitleDetails, memory: FocusMemory) {
    val openLink = rememberLinkOpener()
    CardRow(stringResource(R.string.videos), RowStart) {
        itemsIndexed(details.videos) { i, video ->
            LabelledCard(
                video.name,
                video.image,
                onClick = { openLink(video.url) },
                Modifier.remembered(memory, "video $i"),
            )
        }
    }
}

/** Photos that open full screen. */
@Composable
private fun PhotoRow(photos: List<String>, memory: FocusMemory) {
    var opened by remember { mutableStateOf<Int?>(null) }
    opened?.let { first -> PhotoViewer(photos, first, onDismiss = { opened = null }) }
    val label = stringResource(R.string.photos)
    CardRow(label, RowStart) {
        itemsIndexed(photos) { i, photo ->
            FocusSurface(
                onClick = { opened = i },
                Modifier
                    .remembered(memory, "photo $i")
                    .width(176.dp)
                    .height(99.dp),
            ) {
                TitleImage(photo, Modifier.fillMaxSize(), contentDescription = "$label ${i + 1}")
            }
        }
    }
}

@Composable
private fun PhotoViewer(photos: List<String>, first: Int, onDismiss: () -> Unit) {
    Overlay(onDismiss, Color.Black) {
        ScrollWithMargin(0.dp) {
            LazyRow(Modifier.fillMaxSize(), rememberLazyListState(first)) {
                itemsIndexed(photos) { i, photo ->
                    FocusSurface(
                        onDismiss,
                        (if (i == first) Modifier.focusedAtStart() else Modifier).fillParentMaxSize(),
                        radius = 0.dp,
                        focusedRadius = 0.dp,
                        outlined = false,
                    ) {
                        TitleImage(photo, Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

/** Opens all the movies of [series]. */
@Composable
private fun SeriesRow(series: FilmSeries, memory: FocusMemory, onOpen: (TvRoute) -> Unit) {
    CardRow(series.name, RowStart) {
        item {
            LabelledCard(
                stringResource(R.string.see_all),
                series.image,
                onClick = { onOpen(TvRoute.Browse(series.list, series.name)) },
                Modifier.remembered(memory, "series"),
            )
        }
    }
}

/** The full description, the genres and everything else that is known. */
@Composable
private fun DetailsRow(
    title: Title,
    details: TitleDetails,
    memory: FocusMemory,
    onOpen: (TvRoute) -> Unit,
) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.ENGLISH
    val openLink = rememberLinkOpener()
    var reading by remember { mutableStateOf<Pair<String, String>?>(null) }
    reading?.let { (name, text) -> TextPanel(name, text, onDismiss = { reading = null }) }
    val genre = stringResource(R.string.genre)
    val facts = titleFacts(title.kind, details, locale)
        .filterNot { (_, value) -> value.isNullOrEmpty() }
        .map { (label, value) -> stringResource(label) to value.orEmpty() }
    val links = listOf(
        "IMDb" to details.facts.imdbUrl,
        stringResource(R.string.website) to details.facts.website,
    )
    CardRow(stringResource(R.string.details), RowStart) {
        if (details.description.isNotEmpty()) item {
            TextCard(
                details.tagline.ifEmpty { title.name },
                details.description,
                onClick = { reading = title.name to details.description },
                Modifier.remembered(memory, "description"),
                width = 320.dp,
            )
        }
        itemsIndexed(details.genres) { _, item ->
            TextCard(
                genre,
                item.name,
                onClick = { onOpen(TvRoute.Browse(item, item.name)) },
                Modifier.remembered(memory, "genre ${item.id}"),
                width = 150.dp,
            )
        }
        itemsIndexed(facts) { i, fact ->
            TextCard(
                fact.first,
                fact.second,
                onClick = { reading = fact },
                Modifier.remembered(memory, "fact $i"),
                width = 190.dp,
            )
        }
        itemsIndexed(links) { i, (name, url) ->
            if (url != null) {
                TextCard(
                    name,
                    url,
                    onClick = { openLink(url) },
                    Modifier.remembered(memory, "link $i")
                )
            }
        }
    }
}

@Composable
private fun ReviewRow(details: TitleDetails, memory: FocusMemory) {
    var opened by remember { mutableStateOf<Int?>(null) }
    opened?.let {
        val review = details.reviews[it]
        TextPanel(review.author, review.text, onDismiss = { opened = null })
    }
    CardRow(stringResource(R.string.reviews), RowStart) {
        itemsIndexed(details.reviews) { i, review ->
            val rating = review.rating?.let { " · ${it.toInt()}/10" }.orEmpty()
            TextCard(
                review.author + rating,
                review.text,
                onClick = { opened = i },
                Modifier.remembered(memory, "review $i"),
                width = 320.dp,
            )
        }
    }
}
