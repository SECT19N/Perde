package dev.section.ui.tv.browse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleList
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.Load
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.FocusMemory
import dev.section.ui.tv.shell.LoadFailed
import dev.section.ui.tv.shell.LoadingPage
import dev.section.ui.tv.shell.NamedPoster
import dev.section.ui.tv.shell.PageHeader
import dev.section.ui.tv.shell.ScrollWithMargin
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.shell.remembered

/** Every title of [list]. */
@Composable
internal fun BrowsePage(
    model: BrowseViewModel,
    list: TitleList,
    name: String,
    onOpen: (TvRoute) -> Unit
) {
    val titles by model.titles.collectAsState()
    LaunchedEffect(list) { model.show(list) }
    when (val load = titles) {
        Load.Loading -> LoadingPage()
        Load.Failed -> LoadFailed(model::loadMore)
        is Load.Ready -> Column {
            PageHeader(name)
            TitleGrid(load.value, rememberFocusMemory(), onOpen, onEnd = model::loadMore)
        }
    }
}

/** @param onEnd called when the last titles come into view. */
@Composable
internal fun TitleGrid(
    titles: List<Title>,
    memory: FocusMemory,
    onOpen: (TvRoute) -> Unit,
    onEnd: () -> Unit = {},
) {
    ScrollWithMargin(64.dp) {
        LazyVerticalGrid(
            GridCells.Fixed(6),
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 8.dp, end = 48.dp, top = 12.dp, bottom = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            itemsIndexed(titles, key = { _, title -> title.key }) { i, title ->
                NamedPoster(
                    title.name,
                    title.poster,
                    onClick = { onOpen(TvRoute.Details(title)) },
                    Modifier.remembered(memory, title.key, isFirst = i == 0),
                )
                if (i == titles.lastIndex) LaunchedEffect(titles.size) { onEnd() }
            }
        }
    }
}

internal val Title.key get() = "$kind $id"
