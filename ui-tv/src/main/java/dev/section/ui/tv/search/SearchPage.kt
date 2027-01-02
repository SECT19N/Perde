package dev.section.ui.tv.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.domain.profile.Profile
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.GenresViewModel
import dev.section.presentation.catalog.Load
import dev.section.presentation.catalog.PeopleViewModel
import dev.section.ui.common.R
import dev.section.ui.tv.browse.key
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.HeaderButton
import dev.section.ui.tv.shell.LabelledCard
import dev.section.ui.tv.shell.NamedPoster
import dev.section.ui.tv.shell.PanelRow
import dev.section.ui.tv.shell.ScrollWithMargin
import dev.section.ui.tv.shell.TvButton
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.shell.remembered
import dev.section.ui.tv.theme.colors
import kotlinx.coroutines.delay

private const val TypingPause = 350L
private const val Columns = 4

/**
 * Finds movies, series and people, and shows the genres until something is typed.
 *
 * @param genres returns the genres of movies or of series.
 * @param recent the names of the last results that were opened.
 */
@Composable
internal fun SearchPage(
    model: BrowseViewModel,
    peopleModel: PeopleViewModel,
    genres: @Composable (TitleKind) -> GenresViewModel,
    recent: List<String>,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (TvRoute) -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf<TitleKind?>(null) }
    val titles by model.titles.collectAsState()
    val people by peopleModel.people.collectAsState()
    val memory = rememberFocusMemory()
    val query = text.trim()
    LaunchedEffect(query, kind) {
        if (query.isEmpty()) return@LaunchedEffect
        delay(TypingPause)
        model.show(TitleList.Search(query, kind))
        peopleModel.search(query)
    }
    val genresModel = genres(kind ?: TitleKind.Movie)
    val cards by genresModel.genres.collectAsState()
    val openResult = { name: String, route: TvRoute ->
        onUpdate { it.addSearch(name) }
        onOpen(route)
    }
    Row(
        Modifier
            .fillMaxSize()
            .padding(start = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        KeyGrid(
            text,
            stringResource(R.string.search_hint),
            memory,
            onChange = { text = it },
            Modifier.padding(top = 27.dp),
        )
        ScrollWithMargin(60.dp) {
            LazyVerticalGrid(
                GridCells.Fixed(Columns),
                Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 8.dp,
                    end = 40.dp,
                    top = 35.dp,
                    bottom = 48.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                wide { KindButtons(kind, onSelect = { kind = it }) }
                if (query.isEmpty()) {
                    itemsIndexed(recent, span = { _, _ -> GridItemSpan(maxLineSpan) }) { _, name ->
                        PanelRow(name, isSelected = false, onClick = { text = name })
                    }
                    when (val load = cards) {
                        Load.Loading -> Unit
                        Load.Failed -> wide { Retry(genresModel::load) }
                        is Load.Ready -> {
                            wide { Heading(stringResource(R.string.browse_by_category)) }
                            itemsIndexed(
                                load.value,
                                span = { _, _ -> GridItemSpan(Columns / 2) }) { _, card ->
                                LabelledCard(
                                    card.genre.name,
                                    card.image,
                                    onClick = {
                                        onOpen(
                                            TvRoute.Browse(
                                                card.genre,
                                                card.genre.name
                                            )
                                        )
                                    },
                                    Modifier
                                        .remembered(memory, "genre ${card.genre.id}")
                                        .fillMaxWidth(),
                                )
                            }
                        }
                    }
                } else {
                    if (kind == null && people.isNotEmpty()) {
                        wide { Heading(stringResource(R.string.people)) }
                        itemsIndexed(people.take(Columns)) { _, person ->
                            NamedPoster(
                                person.name,
                                person.photo,
                                onClick = {
                                    openResult(
                                        person.name,
                                        TvRoute.Person(person.id, person.name, person.photo)
                                    )
                                },
                                Modifier.remembered(memory, "person ${person.id}"),
                                height = 130.dp,
                            )
                        }
                    }
                    when (val load = titles) {
                        Load.Loading -> Unit
                        Load.Failed -> wide { Retry(model::loadMore) }
                        is Load.Ready -> {
                            if (load.value.isEmpty() && (kind != null || people.isEmpty())) {
                                wide { Heading(stringResource(R.string.nothing_found)) }
                            }
                            itemsIndexed(load.value) { i, title ->
                                NamedPoster(
                                    title.name,
                                    title.poster,
                                    onClick = { openResult(title.name, TvRoute.Details(title)) },
                                    Modifier.remembered(memory, title.key),
                                    height = 160.dp,
                                )
                                if (i == load.value.lastIndex) LaunchedEffect(load.value.size) { model.loadMore() }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun LazyGridScope.wide(content: @Composable () -> Unit) =
    item(span = { GridItemSpan(maxLineSpan) }) { content() }

@Composable
private fun Heading(text: String) = Text(text, style = MaterialTheme.typography.titleLarge)

@Composable
private fun Retry(onRetry: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(
            stringResource(R.string.load_failed),
            Modifier.weight(1f),
            color = colors.primary,
            style = MaterialTheme.typography.headlineSmall,
        )
        TvButton(stringResource(R.string.retry), onRetry)
    }
}

/** Limits the search to movies or series. Pressing the selected one again removes the limit. */
@Composable
private fun KindButtons(selected: TitleKind?, onSelect: (TitleKind?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        TitleKind.entries.forEach { kind ->
            HeaderButton(
                stringResource(if (kind == TitleKind.Movie) R.string.tab_movies else R.string.tab_series),
                onClick = { onSelect(kind.takeIf { it != selected }) },
                isSelected = kind == selected,
            )
        }
    }
}
