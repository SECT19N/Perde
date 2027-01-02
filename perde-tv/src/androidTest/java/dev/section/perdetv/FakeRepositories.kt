package dev.section.perdetv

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
import dev.section.domain.profile.Profile
import dev.section.domain.profile.ProfileRepository
import dev.section.domain.profile.Profiles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Returns the same titles every time, named after the row they are in. */
class FakeCatalog : CatalogRepository {
    private fun titles(row: String) =
        List(10) { Title("$row $it".hashCode(), TitleKind.Movie, "$row $it") }

    override suspend fun home(language: String) =
        HomeTitles(
            titles("Featured"),
            titles("Show"),
            titles("Action"),
            titles("Comedy"),
            titles("Thriller")
        )

    override suspend fun titles(list: TitleList, page: Int, language: String) =
        TitlesPage(titles("Movie"), isLast = true)

    override suspend fun genres(kind: TitleKind, language: String) = emptyList<GenreCard>()
    override suspend fun people(query: String, language: String) = emptyList<CastMember>()
    override suspend fun details(title: Title, language: String): TitleDetails? = null
    override suspend fun episodes(series: Title, season: Int, language: String): List<Episode>? =
        null

    override suspend fun person(id: Int, language: String): Person? = null
}

class FakeProfiles : ProfileRepository {
    override val profiles =
        MutableStateFlow<Profiles?>(Profiles(listOf(Profile("1", "Dana", "en"))))

    override fun update(change: (Profiles) -> Profiles) = profiles.update { it?.let(change) }
}
