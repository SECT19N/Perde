package dev.section.ui.mobile.navigation

import androidx.navigation3.runtime.NavKey
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleList
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface Route : NavKey {
    @Serializable
    data object Welcome : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object Movies : Route

    @Serializable
    data object Series : Route

    @Serializable
    data object Live : Route

    @Serializable
    data object Sports : Route

    @Serializable
    data object Search : Route

    @Serializable
    data class Details(val title: Title) : Route

    @Serializable
    data class Person(val id: Int, val name: String, val photo: String?) : Route

    @Serializable
    data class Browse(val list: TitleList, val name: String) : Route

    @Serializable
    data object MyLists : Route

    @Serializable
    data class MyList(val id: String) : Route

    @Serializable
    data object Account : Route

    @Serializable
    data object Appearance : Route

    @Serializable
    data object Playback : Route
}
