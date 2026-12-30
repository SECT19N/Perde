package dev.section.ui.mobile.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.designsystem.PerdeRadius
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.domain.catalog.TitleSort
import dev.section.domain.profile.Profile
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.GenresViewModel
import dev.section.presentation.catalog.Load
import dev.section.ui.mobile.R
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.Choice
import dev.section.ui.mobile.shell.ChoiceSheet
import dev.section.ui.mobile.shell.EmptyBlock
import dev.section.ui.mobile.shell.LoadFailed
import dev.section.ui.mobile.shell.RefreshBox
import dev.section.ui.mobile.shell.TabPage
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.shell.drawable
import dev.section.ui.mobile.shell.posterGrid
import dev.section.ui.mobile.theme.colorScheme
import dev.section.ui.mobile.theme.label
import kotlinx.coroutines.flow.drop
import dev.section.designsystem.R as DesignR

/** A tab with every movie or every series, by genre. */
@Composable
internal fun TitlesTab(
    name: String,
    kind: TitleKind,
    model: BrowseViewModel,
    genresModel: GenresViewModel,
    profile: Profile,
    onAccount: () -> Unit,
    onSearch: (() -> Unit)?,
    onOpen: (Route) -> Unit,
) {
    val titles by model.titles.collectAsState()
    val refreshing by model.refreshing.collectAsState()
    val genres by genresModel.genres.collectAsState()
    var genreId by rememberSaveable { mutableStateOf<Int?>(null) }
    var sort by rememberSaveable { mutableStateOf(TitleSort.Popular) }
    LaunchedEffect(genreId, sort) { model.show(TitleList.All(kind, genreId, sort)) }

    RefreshBox(refreshing, enabled = titles != Load.Loading, model::refresh) {
        TabPage(name, profile, onAccount, onSearch = onSearch, spacing = 0.dp) {
            item {
                Row(
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val found = (genres as? Load.Ready)?.value.orEmpty().map { Choice(it.genre.id, it.genre.name) }
                    Picker(
                        stringResource(R.string.genre),
                        listOf(Choice(null, stringResource(R.string.all_genres))) + found,
                        genreId,
                        onOpen = { if (genres == Load.Failed) genresModel.load() },
                        onSelect = { genreId = it },
                    )
                    Picker(
                        stringResource(R.string.sort),
                        TitleSort.entries.map { Choice(it, stringResource(it.label)) },
                        sort,
                        onSelect = { sort = it },
                    )
                }
            }
            when (val load = titles) {
                Load.Loading -> item { EmptyBlock(220, PerdeRadius.Hero) }
                Load.Failed -> item { LoadFailed(model::loadMore) }
                is Load.Ready -> {
                    load.value.firstOrNull()?.let { first ->
                        item { LargeTitle(first, onOpen = { onOpen(Route.Details(first)) }) }
                    }
                    posterGrid(load.value.drop(1), profile.appearance.postersPerRow, below = true) {
                        onOpen(Route.Details(it))
                    }
                    item { LaunchedEffect(load.value.size, refreshing) { model.loadMore() } }
                }
            }
        }
    }
}

private val TitleSort.label
    get() = when (this) {
        TitleSort.Popular -> R.string.sort_popular
        TitleSort.Newest -> R.string.sort_newest
        TitleSort.TopRated -> R.string.sort_top_rated
    }

/** A button that shows the [selected] choice and opens a sheet to change it. */
@Composable
private fun <T> RowScope.Picker(
    name: String,
    choices: List<Choice<T>>,
    selected: T,
    onOpen: () -> Unit = {},
    onSelect: (T) -> Unit,
) {
    var choosing by remember { mutableStateOf(false) }
    if (choosing) {
        ChoiceSheet(
            name,
            choices,
            selected,
            onSelect = {
                choosing = false
                onSelect(it)
            },
            onDismiss = { choosing = false },
        )
    }
    Row(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClickLabel = name, role = Role.Button) {
                onOpen()
                choosing = true
            }
            .height(48.dp)
            .padding(start = 16.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            choices.find { it.value == selected }?.label ?: name,
            Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(painterResource(DesignR.drawable.ic_expand), contentDescription = null)
    }
}

@Composable
private fun LargeTitle(title: Title, onOpen: () -> Unit) {
    Box(
        Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(34.dp, 34.dp, 10.dp, 10.dp))
            .clickable(onClick = onOpen),
    ) {
        TitleImage(title.backdrop, Modifier.fillMaxSize())
        Text(
            title.name,
            Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
                .widthIn(max = 270.dp)
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(22.dp))
                .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 4.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 34.sp),
        )
    }
}
