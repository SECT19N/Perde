package dev.section.domain.catalog

/**
 * Finds movies and series.
 *
 * Every function takes a language code such as "en" or "ckb", and returns null when loading fails.
 */
interface CatalogRepository {
    suspend fun home(language: String): HomeTitles?

    /** Returns one page of [list], counted from 1. */
    suspend fun titles(list: TitleList, page: Int, language: String): TitlesPage?

    suspend fun genres(kind: TitleKind, language: String): List<GenreCard>?

    /** Finds people by name. Their role is what they are known for. */
    suspend fun people(query: String, language: String): List<CastMember>?

    suspend fun details(title: Title, language: String): TitleDetails?

    suspend fun episodes(series: Title, season: Int, language: String): List<Episode>?

    suspend fun person(id: Int, language: String): Person?
}
