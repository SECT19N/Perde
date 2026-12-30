package dev.section.ui.mobile.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleList
import dev.section.domain.profile.Profile
import dev.section.presentation.catalog.HomeViewModel
import dev.section.presentation.catalog.Load
import dev.section.ui.mobile.R
import dev.section.ui.mobile.lists.ListRow
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.LoadFailed
import dev.section.ui.mobile.shell.RefreshBox
import dev.section.ui.mobile.shell.TabPage
import dev.section.ui.mobile.shell.placeholder

@Composable
internal fun HomePage(
    model: HomeViewModel,
    appName: String,
    profile: Profile,
    onAccount: () -> Unit,
    onSearch: (() -> Unit)?,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (Route) -> Unit,
) {
    val titles by model.titles.collectAsState()
    val refreshing by model.refreshing.collectAsState()
    val openTitle = { title: Title -> onOpen(Route.Details(title)) }
    val seeAll = { list: TitleList, name: String -> { onOpen(Route.Browse(list, name)) } }
    RefreshBox(refreshing, enabled = titles != Load.Loading, model::refresh) {
        TabPage(appName, profile, onAccount, isBrand = true, onSearch = onSearch) {
            when (val load = titles) {
                Load.Loading -> placeholder()
                Load.Failed -> item { LoadFailed(model::load) }
                is Load.Ready -> with(load.value) {
                    if (featured.isNotEmpty()) item {
                        FeaturedTitles(featured, profile, onUpdate, openTitle)
                    }
                    item {
                        ListRow(profile.lists, onUpdate, onOpen)
                    }
                    item {
                        val name = stringResource(R.string.top_shows)
                        NumberedRow(name, topShows, openTitle, seeAll(TitleList.TopShows, name))
                    }
                    item {
                        val name = stringResource(R.string.hollywood_action)
                        ExpandingRow(name, action, openTitle, seeAll(TitleList.Action, name))
                    }
                    item {
                        val name = stringResource(R.string.hollywood_comedy)
                        PosterRow(name, comedy, openTitle, seeAll(TitleList.Comedy, name))
                    }
                    item {
                        val name = stringResource(R.string.thriller)
                        PosterRow(name, thriller, openTitle, seeAll(TitleList.Thriller, name))
                    }
                }
            }
        }
    }
}
