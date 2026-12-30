package dev.section.domain.profile

import dev.section.domain.catalog.Title
import kotlinx.serialization.Serializable

enum class ProfileShape { Gem, Flower, Clover, Cookie, Burst, Sunny }

enum class ProfileColour { Pink, Blue, Orange, Yellow, Green, Purple }

private const val MaxRecentSearches = 3

/** @property language a code such as "en" or "ckb". */
@Serializable
data class Profile(
    val id: String,
    val name: String,
    val language: String,
    val shape: ProfileShape = ProfileShape.Gem,
    val colour: ProfileColour = ProfileColour.Pink,
    val appearance: Appearance = Appearance(),
    val playback: Playback = Playback(),
    val lists: List<SavedList> = listOf(SavedList("watch_later")),
    val recentSearches: List<String> = emptyList(),
) {
    fun hasSaved(title: Title) = lists.any { title in it }

    /** Adds [list], or replaces the one with the same id. */
    fun save(list: SavedList) =
        if (lists.any { it.id == list.id }) {
            copy(lists = lists.map { if (it.id == list.id) list else it })
        } else {
            copy(lists = lists + list)
        }

    fun removeList(id: String) = copy(lists = lists.filter { it.id != id })

    /** Puts [search] first, and drops the oldest ones. */
    fun addSearch(search: String) =
        copy(recentSearches = (listOf(search) + (recentSearches - search)).take(MaxRecentSearches))
}

@Serializable
data class Profiles(val all: List<Profile> = emptyList(), private val selectedId: String? = null) {
    /** The profile in use, or null when there are none. */
    val selected get() = all.find { it.id == selectedId } ?: all.firstOrNull()

    fun select(id: String) = copy(selectedId = id)

    /** Adds [profile], or replaces the one with the same id. */
    fun save(profile: Profile) =
        if (all.any { it.id == profile.id }) {
            copy(all = all.map { if (it.id == profile.id) profile else it })
        } else {
            copy(all = all + profile)
        }

    /** Changes the profile in use. */
    fun updateSelected(change: (Profile) -> Profile) = selected?.let { save(change(it)) } ?: this

    fun remove(id: String) = copy(all = all.filter { it.id != id })
}
