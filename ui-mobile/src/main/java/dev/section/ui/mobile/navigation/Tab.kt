package dev.section.ui.mobile.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.section.ui.mobile.R
import dev.section.designsystem.R as DesignR

internal enum class Tab(
    val route: Route,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int,
) {
    Home(Route.Home, R.string.tab_home, DesignR.drawable.ic_home, DesignR.drawable.ic_home_filled),
    Movies(
        Route.Movies,
        R.string.tab_movies,
        DesignR.drawable.ic_movies,
        DesignR.drawable.ic_movies_filled
    ),
    Series(
        Route.Series,
        R.string.tab_series,
        DesignR.drawable.ic_series,
        DesignR.drawable.ic_series_filled
    ),
    Live(Route.Live, R.string.tab_live, DesignR.drawable.ic_live, DesignR.drawable.ic_live_filled),
    Sports(
        Route.Sports,
        R.string.tab_sports,
        DesignR.drawable.ic_sports,
        DesignR.drawable.ic_sports_filled
    ),
}
