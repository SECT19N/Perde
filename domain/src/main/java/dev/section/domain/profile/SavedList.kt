package dev.section.domain.profile

import dev.section.domain.catalog.Title
import kotlinx.serialization.Serializable

/**
 * @property name empty for the "Watch later" list until it is renamed.
 * @property titles the last added one first.
 */
@Serializable
data class SavedList(val id: String, val name: String = "", val titles: List<Title> = emptyList()) {
    operator fun contains(title: Title) = titles.any { it.isSame(title) }

    /** Adds [title], or removes it if it is already here. */
    fun toggle(title: Title) =
        copy(titles = if (title in this) titles.filterNot { it.isSame(title) } else listOf(title) + titles)
}

private fun Title.isSame(other: Title) = id == other.id && kind == other.kind
