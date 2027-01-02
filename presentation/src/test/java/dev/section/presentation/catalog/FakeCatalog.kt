package dev.section.presentation.catalog

import dev.section.domain.catalog.CastMember
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.catalog.Episode
import dev.section.domain.catalog.GenreCard
import dev.section.domain.catalog.HomeTitles
import dev.section.domain.catalog.Person
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.domain.catalog.TitlesPage
import kotlinx.coroutines.delay

/** Answers after a second with [home], or with a page of [pages]. */
internal class FakeCatalog(
    var home: HomeTitles? = null,
    var pages: Map<Int, TitlesPage> = emptyMap(),
) : CatalogRepository {
    override suspend fun home(language: String): HomeTitles? {
        delay(1000)
        return home
    }

    override suspend fun titles(list: TitleList, page: Int, language: String): TitlesPage? {
        delay(1000)
        return pages[page]
    }

    override suspend fun genres(kind: TitleKind, language: String): List<GenreCard>? = null
    override suspend fun people(query: String, language: String): List<CastMember>? = null
    override suspend fun details(title: Title, language: String): TitleDetails? = null
    override suspend fun episodes(series: Title, season: Int, language: String): List<Episode>? =
        null

    override suspend fun person(id: Int, language: String): Person? = null
}

internal fun movie(id: Int) = Title(id, TitleKind.Movie, "Movie $id")
