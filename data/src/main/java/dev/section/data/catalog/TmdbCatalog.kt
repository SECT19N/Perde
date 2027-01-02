package dev.section.data.catalog

import dev.section.data.BuildConfig
import dev.section.data.api.createHttpClient
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.catalog.Episode
import dev.section.domain.catalog.HomeTitles
import dev.section.domain.catalog.Person
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.domain.catalog.TitleSort
import dev.section.domain.catalog.TitlesPage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val ACTION = 28
private const val COMEDY = 35
private const val THRILLER = 53
private const val NEWS = 10763
private const val TALK = 10767

/** TMDB refuses pages after this one. */
private const val MAX_PAGES = 500

/** Creates a catalog that reads from TMDB. */
fun createCatalogRepository(): CatalogRepository = TmdbCatalog(createHttpClient())

internal class TmdbCatalog(private val client: HttpClient) : CatalogRepository {
    override suspend fun home(language: String) = load {
        coroutineScope {
            val featured = async { titles("trending/all/day", language, TitleKind.Movie) }
            val topShows = async { page(TitleList.TopShows, 1, language) }
            val action = async { page(TitleList.Action, 1, language) }
            val comedy = async { page(TitleList.Comedy, 1, language) }
            val thriller = async { page(TitleList.Thriller, 1, language) }
            HomeTitles(
                featured = featured.await().titles.take(4),
                topShows = topShows.await().titles.take(10),
                action = action.await().titles,
                comedy = comedy.await().titles,
                thriller = thriller.await().titles,
            )
        }
    }

    override suspend fun titles(list: TitleList, page: Int, language: String) =
        load { page(list, page, language) }

    override suspend fun genres(kind: TitleKind, language: String) = load {
        coroutineScope {
            val genres = async { get<TmdbGenres>("genre/${kind.path}/list", language).genres }
            val popular = (1..3).map { page ->
                async {
                    get<TmdbList<TmdbTitle>>(
                        "discover/${kind.path}",
                        language,
                        *discover(kind, TitleSort.Popular),
                        "page" to "$page",
                    ).results
                }
            }
            genres.await().toCards(kind, popular.awaitAll().flatten())
        }
    }

    override suspend fun people(query: String, language: String) = load {
        get<TmdbList<TmdbFoundPerson>>("search/person", language, "query" to query).results
            .filter { it.profilePath != null && !it.adult }
            .map { it.toCastMember() }
    }

    override suspend fun details(title: Title, language: String): TitleDetails? = load {
        get<TmdbDetails>(
            "${title.kind.path}/${title.id}",
            language,
            "append_to_response" to "credits,videos,images,reviews,recommendations,external_ids," +
                    "release_dates,content_ratings,translations",
            "include_video_language" to "$language,en",
            "include_image_language" to "null",
        ).toDetails(title.kind)
    }

    override suspend fun episodes(series: Title, season: Int, language: String): List<Episode>? =
        load {
            get<TmdbEpisodes>(
                "tv/${series.id}/season/$season",
                language
            ).episodes.map { it.toEpisode() }
        }

    override suspend fun person(id: Int, language: String): Person? = load {
        get<TmdbPerson>(
            "person/$id",
            language,
            "append_to_response" to "combined_credits,translations"
        ).toPerson()
    }

    private suspend fun page(list: TitleList, page: Int, language: String): TitlesPage =
        when (list) {
            TitleList.TopShows -> titles(
                "tv/top_rated",
                language,
                TitleKind.Series,
                "page" to "$page"
            )

            TitleList.Action -> hollywood(ACTION, page, language)
            TitleList.Comedy -> hollywood(COMEDY, page, language)
            TitleList.Thriller -> hollywood(THRILLER, page, language)
            is TitleList.Genre -> titles(
                "discover/${list.kind.path}",
                language,
                list.kind,
                "with_genres" to "${list.id}",
                "page" to "$page",
            )

            is TitleList.All -> titles(
                "discover/${list.kind.path}",
                language,
                list.kind,
                *discover(list.kind, list.sort),
                list.genreId?.let { "with_genres" to "$it" } ?: ("without_genres" to "$NEWS,$TALK"),
                "page" to "$page",
            )

            is TitleList.Search -> titles(
                "search/${list.kind?.path ?: "multi"}",
                language,
                list.kind ?: TitleKind.Movie,
                "query" to list.query,
                "page" to "$page",
            )

            is TitleList.Series -> TitlesPage(
                get<TmdbCollection>("collection/${list.id}", language).parts
                    .toTitles(TitleKind.Movie)
                    .sortedBy { it.year ?: "9999" },
                isLast = true,
            )
        }

    /** Sorts by [sort], leaving out titles that few people have rated. */
    private fun discover(kind: TitleKind, sort: TitleSort): Array<Pair<String, String>> {
        val date = if (kind == TitleKind.Movie) "primary_release_date" else "first_air_date"
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
        return when (sort) {
            TitleSort.Popular -> arrayOf("sort_by" to "popularity.desc", "vote_count.gte" to "100")
            TitleSort.TopRated -> arrayOf(
                "sort_by" to "vote_average.desc",
                "vote_count.gte" to "500"
            )

            TitleSort.Newest -> arrayOf(
                "sort_by" to "$date.desc",
                "$date.lte" to today,
                "vote_count.gte" to "20",
            )
        }
    }

    /** Popular English-language movies of a [genre] that enough people have rated. */
    private suspend fun hollywood(genre: Int, page: Int, language: String) = titles(
        "discover/movie",
        language,
        TitleKind.Movie,
        "with_genres" to "$genre",
        "with_original_language" to "en",
        "vote_count.gte" to "200",
        "page" to "$page",
    )

    private suspend fun titles(
        path: String,
        language: String,
        kind: TitleKind,
        vararg parameters: Pair<String, String>,
    ): TitlesPage {
        val list = get<TmdbList<TmdbTitle>>(path, language, *parameters)
        val page = parameters.toMap()["page"]?.toInt() ?: 1
        return TitlesPage(
            list.results.toTitles(kind),
            isLast = page >= minOf(list.totalPages, MAX_PAGES)
        )
    }

    private suspend inline fun <reified T> get(
        path: String,
        language: String,
        vararg parameters: Pair<String, String>,
    ): T = client.get("https://api.themoviedb.org/3/$path") {
        bearerAuth(BuildConfig.TMDB_TOKEN)
        parameter("language", if (language == "ar") "ar" else "en")
        parameters.forEach { (name, value) -> parameter(name, value) }
    }.body()

    private suspend fun <T> load(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Timber.w(e, "Couldn't load from TMDB")
        null
    }
}

private val TitleKind.path
    get() = when (this) {
        TitleKind.Movie -> "movie"
        TitleKind.Series -> "tv"
    }
