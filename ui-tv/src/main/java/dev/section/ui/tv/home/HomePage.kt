package dev.section.ui.tv.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.catalog.HomeTitles
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleList
import dev.section.domain.profile.SavedList
import dev.section.presentation.catalog.HomeViewModel
import dev.section.presentation.catalog.Load
import dev.section.ui.common.R
import dev.section.ui.common.label
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.BackdropCard
import dev.section.ui.tv.shell.CardRow
import dev.section.ui.tv.shell.Facts
import dev.section.ui.tv.shell.FocusColumn
import dev.section.ui.tv.shell.FocusMemory
import dev.section.ui.tv.shell.LabelledCard
import dev.section.ui.tv.shell.LoadFailed
import dev.section.ui.tv.shell.LoadingPage
import dev.section.ui.tv.shell.PosterCard
import dev.section.ui.tv.shell.SeeAllCard
import dev.section.ui.tv.shell.TitleImage
import dev.section.ui.tv.shell.fadedEdges
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.shell.remembered
import dev.section.ui.tv.theme.colors

@Composable
internal fun HomePage(model: HomeViewModel, lists: List<SavedList>, onOpen: (TvRoute) -> Unit) {
    val titles by model.titles.collectAsState()
    when (val load = titles) {
        Load.Loading -> LoadingPage()
        Load.Failed -> LoadFailed(model::load)
        is Load.Ready -> HomeRows(load.value, lists, onOpen)
    }
}

@Composable
private fun HomeRows(titles: HomeTitles, lists: List<SavedList>, onOpen: (TvRoute) -> Unit) {
    val memory = rememberFocusMemory()
    var shown by remember { mutableStateOf(titles.featured.firstOrNull()) }
    var focusedRow by rememberSaveable { mutableIntStateOf(0) }
    val rows = listOf<@Composable () -> Unit>(
        {
            CardRow(stringResource(R.string.popular_tonight), Modifier.height(188.dp)) {
                itemsIndexed(titles.featured, key = { _, title -> title.id }) { i, title ->
                    BackdropCard(
                        title,
                        onClick = { onOpen(TvRoute.Details(title)) },
                        Modifier
                            .onFocusChanged { if (it.isFocused) shown = title }
                            .remembered(memory, "featured ${title.id}", isFirst = i == 0),
                    )
                }
            }
        },
        {
            CardRow(stringResource(R.string.my_lists), Modifier.height(180.dp)) {
                itemsIndexed(lists, key = { _, list -> list.id }) { _, list ->
                    LabelledCard(
                        list.label,
                        list.titles.firstOrNull()?.backdrop,
                        onClick = { onOpen(TvRoute.Lists(list.id)) },
                        Modifier.remembered(memory, "list ${list.id}"),
                    )
                }
            }
        },
        { Posters(R.string.top_shows, titles.topShows, TitleList.TopShows, memory, onOpen) },
        { Posters(R.string.hollywood_action, titles.action, TitleList.Action, memory, onOpen) },
        { Posters(R.string.hollywood_comedy, titles.comedy, TitleList.Comedy, memory, onOpen) },
        { Posters(R.string.thriller, titles.thriller, TitleList.Thriller, memory, onOpen) },
    )
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(focusedRow == 0, enter = fadeIn(), exit = fadeOut()) {
            shown?.let { Featured(it) }
        }
        FocusColumn(
            rows,
            focusedRow,
            onFocusRow = { focusedRow = it },
            firstTop = 354.dp,
            top = 40.dp
        )
    }
}

@Composable
private fun Posters(
    heading: Int,
    titles: List<Title>,
    list: TitleList,
    memory: FocusMemory,
    onOpen: (TvRoute) -> Unit,
) {
    val name = stringResource(heading)
    CardRow(name, Modifier.height(260.dp)) {
        itemsIndexed(titles, key = { _, title -> title.id }) { _, title ->
            PosterCard(
                title,
                onClick = { onOpen(TvRoute.Details(title)) },
                Modifier.remembered(memory, "$heading ${title.id}"),
            )
        }
        item {
            SeeAllCard(
                180.dp,
                onClick = { onOpen(TvRoute.Browse(list, name)) },
                Modifier.remembered(memory, "$heading all"),
            )
        }
    }
}

/** The image, name and description of the focused title. */
@Composable
private fun Featured(title: Title) {
    Crossfade(title, label = "featured") { shown ->
        Box(Modifier.fillMaxSize()) {
            TitleImage(
                shown.backdrop,
                Modifier
                    .align(Alignment.TopEnd)
                    .size(660.dp, 420.dp)
                    .fadedEdges(start = 0.6f, bottom = 0.45f),
            )
            Column(
                Modifier
                    .padding(start = 8.dp)
                    .width(330.dp)
                    .height(344.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                Text(
                    shown.name,
                    color = colors.primary,
                    style = nameStyle(shown.name),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Facts(shown)
                Text(
                    shown.description,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun nameStyle(name: String) = with(MaterialTheme.typography) {
    when {
        name.length > 28 -> headlineSmall
        name.length > 16 -> headlineMedium
        else -> displaySmall
    }
}
