package dev.section.ui.mobile.browse

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import dev.section.domain.catalog.TitleList
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.Load
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.LoadFailed
import dev.section.ui.mobile.shell.PageHeader
import dev.section.ui.mobile.shell.RefreshBox
import dev.section.ui.mobile.shell.posterGrid

/** A grid of titles that loads more as it is scrolled. */
@Composable
internal fun BrowsePage(
    model: BrowseViewModel,
    list: TitleList,
    name: String,
    columns: Int,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
) {
    val titles by model.titles.collectAsState()
    val refreshing by model.refreshing.collectAsState()
    LaunchedEffect(list) { model.show(list) }
    RefreshBox(refreshing, enabled = titles != Load.Loading, model::refresh) {
        LazyColumn(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            item { PageHeader(name, onBack) }
            when (val load = titles) {
                Load.Loading -> Unit
                Load.Failed -> item { LoadFailed(model::loadMore) }
                is Load.Ready -> {
                    posterGrid(load.value, columns) { onOpen(Route.Details(it)) }
                    item { LaunchedEffect(load.value.size, refreshing) { model.loadMore() } }
                }
            }
        }
    }
}
