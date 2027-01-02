package dev.section.ui.tv.navigation

import androidx.navigation3.runtime.NavKey
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleList
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface TvRoute : NavKey {
    @Serializable
    data object Welcome : TvRoute

    @Serializable
    data object Profiles : TvRoute

    @Serializable
    data object Search : TvRoute

    @Serializable
    data object Home : TvRoute

    @Serializable
    data object Movies : TvRoute

    @Serializable
    data object Series : TvRoute

    @Serializable
    data object Live : TvRoute

    @Serializable
    data object Sports : TvRoute

    /** @property id the list to show, or null for all of them. */
    @Serializable
    data class Lists(val id: String? = null) : TvRoute

    @Serializable
    data object Settings : TvRoute

    @Serializable
    data class Details(val title: Title) : TvRoute

    @Serializable
    data class Person(val id: Int, val name: String, val photo: String?) : TvRoute

    @Serializable
    data class Browse(val list: TitleList, val name: String) : TvRoute
}
