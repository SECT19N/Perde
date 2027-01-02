package dev.section.ui.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.section.domain.catalog.TitleSort
import dev.section.domain.profile.SavedList

val SavedList.label
    @Composable get() = name.ifEmpty { stringResource(R.string.watch_later) }

@get:StringRes
val TitleSort.label
    get() = when (this) {
        TitleSort.Popular -> R.string.sort_popular
        TitleSort.Newest -> R.string.sort_newest
        TitleSort.TopRated -> R.string.sort_top_rated
    }

@Composable
fun seasonName(season: Int) =
    if (season == 0) stringResource(R.string.specials) else stringResource(
        R.string.season_number,
        season.toString()
    )
