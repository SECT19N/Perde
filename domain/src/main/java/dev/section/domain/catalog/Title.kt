package dev.section.domain.catalog

import kotlinx.serialization.Serializable

enum class TitleKind { Movie, Series }

/**
 * A movie or series.
 *
 * @property rating from 0 to 10, or null when nobody has rated it.
 * @property poster the address of a tall image.
 * @property backdrop the address of a wide image.
 */
@Serializable
data class Title(
    val id: Int,
    val kind: TitleKind,
    val name: String,
    val year: String? = null,
    val rating: Double? = null,
    val poster: String? = null,
    val backdrop: String? = null,
    val description: String = "",
)

/**
 * @property ageRating such as "PG-13".
 * @property seasons the season numbers of a series.
 * @property makers the director of a movie, or the creators of a series.
 * @property photos the addresses of wide images.
 * @property series the film series that a movie belongs to.
 */
data class TitleDetails(
    val tagline: String,
    val description: String,
    val ageRating: String?,
    val minutes: Int?,
    val seasons: List<Int>,
    val genres: List<TitleList.Genre>,
    val videos: List<Video>,
    val photos: List<String>,
    val cast: List<CastMember>,
    val makers: List<String>,
    val series: FilmSeries?,
    val reviews: List<Review>,
    val facts: TitleFacts,
    val similar: List<Title>,
) {
    val trailer get() = videos.find { it.isTrailer }
}

/**
 * @property releaseDate written as "2024-02-27".
 * @property language a language code.
 * @property countries country codes.
 * @property companies the networks of a series, or the studios of a movie.
 * @property budget in US dollars.
 * @property revenue in US dollars.
 */
data class TitleFacts(
    val writers: List<String>,
    val releaseDate: String?,
    val language: String?,
    val countries: List<String>,
    val companies: List<String>,
    val episodes: Int?,
    val budget: Long?,
    val revenue: Long?,
    val website: String?,
    val imdbUrl: String?,
)

data class Video(val name: String, val url: String, val image: String, val isTrailer: Boolean)

data class CastMember(val id: Int, val name: String, val role: String, val photo: String?)

data class FilmSeries(val list: TitleList.Series, val name: String, val image: String?)

/** @property rating from 0 to 10. */
data class Review(val author: String, val rating: Double?, val text: String)

/** @property birthday written as "1995-12-27". */
data class Person(
    val biography: String,
    val birthday: String?,
    val birthplace: String?,
    val knownFor: List<Title>,
)

data class Episode(
    val number: Int,
    val name: String,
    val description: String,
    val minutes: Int?,
    val image: String?,
)

data class HomeTitles(
    val featured: List<Title>,
    val topShows: List<Title>,
    val action: List<Title>,
    val comedy: List<Title>,
    val thriller: List<Title>,
)

/** Titles that can be shown a page at a time. */
@Serializable
sealed interface TitleList {
    @Serializable
    data object TopShows : TitleList

    @Serializable
    data object Action : TitleList

    @Serializable
    data object Comedy : TitleList

    @Serializable
    data object Thriller : TitleList

    @Serializable
    data class Genre(val id: Int, val kind: TitleKind, val name: String) : TitleList

    /** The movies of a film series, oldest first. */
    @Serializable
    data class Series(val id: Int) : TitleList

    /** @property genreId null for every genre. */
    @Serializable
    data class All(val kind: TitleKind, val genreId: Int?, val sort: TitleSort) : TitleList

    /** @property kind null for both movies and series. */
    @Serializable
    data class Search(val query: String, val kind: TitleKind?) : TitleList
}

enum class TitleSort { Popular, Newest, TopRated }

data class TitlesPage(val titles: List<Title>, val isLast: Boolean)

/** @property image a wide image of a popular title in the genre. */
data class GenreCard(val genre: TitleList.Genre, val image: String?)
