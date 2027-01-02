package dev.section.ui.tv.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.section.ui.common.R
import dev.section.designsystem.R as DesignR

internal enum class MenuItem(
    val route: TvRoute,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int = icon,
) {
    Search(TvRoute.Search, R.string.search, DesignR.drawable.ic_search),
    Home(
        TvRoute.Home,
        R.string.tab_home,
        DesignR.drawable.ic_home,
        DesignR.drawable.ic_home_filled
    ),
    Movies(
        TvRoute.Movies,
        R.string.tab_movies,
        DesignR.drawable.ic_movies,
        DesignR.drawable.ic_movies_filled
    ),
    Series(
        TvRoute.Series,
        R.string.tab_series,
        DesignR.drawable.ic_series,
        DesignR.drawable.ic_series_filled
    ),
    Live(
        TvRoute.Live,
        R.string.tab_live,
        DesignR.drawable.ic_live,
        DesignR.drawable.ic_live_filled
    ),
    Sports(
        TvRoute.Sports,
        R.string.tab_sports,
        DesignR.drawable.ic_sports,
        DesignR.drawable.ic_sports_filled
    ),
    Lists(TvRoute.Lists(), R.string.my_lists, DesignR.drawable.ic_bookmark),
    Settings(TvRoute.Settings, R.string.settings, DesignR.drawable.ic_settings),
}
