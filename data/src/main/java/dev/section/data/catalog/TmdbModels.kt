package dev.section.data.catalog

import dev.section.domain.catalog.CastMember
import dev.section.domain.catalog.Episode
import dev.section.domain.catalog.FilmSeries
import dev.section.domain.catalog.GenreCard
import dev.section.domain.catalog.Person
import dev.section.domain.catalog.Review
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import dev.section.domain.catalog.TitleFacts
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.domain.catalog.Video
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val IMAGES = "https://image.tmdb.org/t/p"

@Serializable
internal data class TmdbList<T>(val results: List<T> = emptyList(), val totalPages: Int = 1)

@Serializable
internal data class TmdbTitle(
    val id: Int,
    val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    val overview: String = "",
    val releaseDate: String? = null,
    val firstAirDate: String? = null,
    val voteAverage: Double = 0.0,
    val voteCount: Int = 0,
    val genreIds: List<Int> = emptyList(),
    val character: String = "",
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val adult: Boolean = false,
    val softcore: Boolean = false,
)

@Serializable
internal data class TmdbDetails(
    val tagline: String = "",
    val overview: String = "",
    val runtime: Int? = null,
    val genres: List<TmdbGenre> = emptyList(),
    val belongsToCollection: TmdbCollection? = null,
    val releaseDate: String? = null,
    val firstAirDate: String? = null,
    val originalLanguage: String? = null,
    val originCountry: List<String> = emptyList(),
    val productionCompanies: List<TmdbName> = emptyList(),
    val networks: List<TmdbName> = emptyList(),
    val numberOfEpisodes: Int? = null,
    val budget: Long = 0,
    val revenue: Long = 0,
    val homepage: String? = null,
    val externalIds: TmdbExternalIds = TmdbExternalIds(),
    val images: TmdbImages = TmdbImages(),
    val reviews: TmdbList<TmdbReview> = TmdbList(),
    val seasons: List<TmdbSeason> = emptyList(),
    val createdBy: List<TmdbName> = emptyList(),
    val credits: TmdbCredits = TmdbCredits(),
    val videos: TmdbList<TmdbVideo> = TmdbList(),
    val recommendations: TmdbList<TmdbTitle> = TmdbList(),
    val releaseDates: TmdbList<TmdbReleases> = TmdbList(),
    val contentRatings: TmdbList<TmdbContentRating> = TmdbList(),
    val translations: TmdbTranslations = TmdbTranslations(),
)

@Serializable
internal data class TmdbName(val name: String)

@Serializable
internal data class TmdbGenres(val genres: List<TmdbGenre>)

@Serializable
internal data class TmdbFoundPerson(
    val id: Int,
    val name: String = "",
    val profilePath: String? = null,
    val adult: Boolean = false,
    val knownFor: List<TmdbTitle> = emptyList(),
)

@Serializable
internal data class TmdbGenre(val id: Int, val name: String)

@Serializable
internal data class TmdbCollection(
    val id: Int,
    val name: String = "",
    val backdropPath: String? = null,
    val parts: List<TmdbTitle> = emptyList(),
)

@Serializable
internal data class TmdbExternalIds(val imdbId: String? = null)

@Serializable
internal data class TmdbImages(val backdrops: List<TmdbImage> = emptyList())

@Serializable
internal data class TmdbImage(val filePath: String)

@Serializable
internal data class TmdbReview(
    val author: String = "",
    val content: String = "",
    val authorDetails: TmdbAuthor = TmdbAuthor(),
)

@Serializable
internal data class TmdbAuthor(val rating: Double? = null)

@Serializable
internal data class TmdbPerson(
    val biography: String = "",
    val birthday: String? = null,
    val placeOfBirth: String? = null,
    val combinedCredits: TmdbPersonCredits = TmdbPersonCredits(),
    val translations: TmdbPersonTranslations = TmdbPersonTranslations(),
)

@Serializable
internal data class TmdbPersonCredits(
    val cast: List<TmdbTitle> = emptyList(),
    val crew: List<TmdbTitle> = emptyList()
)

@Serializable
internal data class TmdbPersonTranslations(val translations: List<TmdbPersonTranslation> = emptyList())

@Serializable
internal data class TmdbPersonTranslation(
    @SerialName("iso_639_1") val language: String,
    val data: TmdbBiography = TmdbBiography()
)

@Serializable
internal data class TmdbBiography(val biography: String = "")

@Serializable
internal data class TmdbSeason(val seasonNumber: Int, val episodeCount: Int = 0)

@Serializable
internal data class TmdbCredits(
    val cast: List<TmdbCast> = emptyList(),
    val crew: List<TmdbCrew> = emptyList()
)

@Serializable
internal data class TmdbCast(
    val id: Int,
    val name: String,
    val character: String = "",
    val profilePath: String? = null,
)

@Serializable
internal data class TmdbCrew(val name: String, val job: String = "")

@Serializable
internal data class TmdbVideo(
    val key: String,
    val name: String = "",
    val site: String = "",
    val type: String = "",
    val official: Boolean = false,
)

@Serializable
internal data class TmdbReleases(
    @SerialName("iso_3166_1") val country: String,
    val releaseDates: List<TmdbRelease> = emptyList(),
)

@Serializable
internal data class TmdbRelease(val certification: String = "")

@Serializable
internal data class TmdbContentRating(
    @SerialName("iso_3166_1") val country: String,
    val rating: String = ""
)

@Serializable
internal data class TmdbTranslations(val translations: List<TmdbTranslation> = emptyList())

@Serializable
internal data class TmdbTranslation(
    @SerialName("iso_639_1") val language: String,
    val data: TmdbText = TmdbText()
)

@Serializable
internal data class TmdbText(val overview: String = "")

@Serializable
internal data class TmdbEpisodes(val episodes: List<TmdbEpisode> = emptyList())

@Serializable
internal data class TmdbEpisode(
    val episodeNumber: Int,
    val name: String = "",
    val overview: String = "",
    val runtime: Int? = null,
    val stillPath: String? = null,
)

/**
 * Converts these to titles, leaving out people, adult titles and those without images.
 *
 * @param kind the kind of titles that don't name their own.
 */
internal fun List<TmdbTitle>.toTitles(kind: TitleKind): List<Title> = mapNotNull {
    val ownKind = when (it.mediaType) {
        null -> kind
        "movie" -> TitleKind.Movie
        "tv" -> TitleKind.Series
        else -> return@mapNotNull null
    }
    if (it.adult || it.softcore || it.posterPath == null || it.backdropPath == null) return@mapNotNull null
    Title(
        id = it.id,
        kind = ownKind,
        name = it.title ?: it.name ?: return@mapNotNull null,
        year = (it.releaseDate ?: it.firstAirDate)?.take(4)?.ifEmpty { null },
        rating = it.voteAverage.takeIf { rating -> rating > 0 },
        poster = "$IMAGES/w342${it.posterPath}",
        backdrop = "$IMAGES/w1280${it.backdropPath}",
        description = it.overview,
    )
}.distinctBy { it.kind to it.id }

internal fun TmdbFoundPerson.toCastMember() = CastMember(
    id = id,
    name = name,
    role = knownFor.mapNotNull { it.title ?: it.name }.joinToString(),
    photo = profilePath?.let { "$IMAGES/h632$it" },
)

/** Gives every genre an image from [titles], a different one where possible. */
internal fun List<TmdbGenre>.toCards(kind: TitleKind, titles: List<TmdbTitle>): List<GenreCard> {
    val used = mutableSetOf<Int>()
    return map { genre ->
        val matches =
            titles.filter { genre.id in it.genreIds && it.backdropPath != null && !it.adult && !it.softcore }
        val title = matches.find { it.id !in used } ?: matches.firstOrNull()
        title?.let { used += it.id }
        GenreCard(
            TitleList.Genre(genre.id, kind, genre.name),
            title?.let { "$IMAGES/w780${it.backdropPath}" })
    }
}

internal fun TmdbDetails.toDetails(kind: TitleKind) = TitleDetails(
    tagline = tagline,
    description = overview.ifEmpty { translations.translations.find { it.language == "en" }?.data?.overview.orEmpty() },
    ageRating = when (kind) {
        TitleKind.Movie -> releaseDates.results.find { it.country == "US" }?.releaseDates
            ?.firstNotNullOfOrNull { it.certification.ifEmpty { null } }

        TitleKind.Series -> contentRatings.results.find { it.country == "US" }?.rating?.ifEmpty { null }
    },
    minutes = runtime?.takeIf { it > 0 },
    seasons = seasons.filter { it.episodeCount > 0 }.map { it.seasonNumber }
        .sortedBy { if (it == 0) Int.MAX_VALUE else it },
    genres = genres.map { TitleList.Genre(it.id, kind, it.name) },
    videos = videos.results.filter { it.site == "YouTube" }
        .sortedWith(compareByDescending<TmdbVideo> { it.type == "Trailer" }.thenByDescending { it.official })
        .take(12)
        .map {
            Video(
                name = it.name,
                url = "https://www.youtube.com/watch?v=${it.key}",
                image = "https://img.youtube.com/vi/${it.key}/mqdefault.jpg",
                isTrailer = it.type == "Trailer",
            )
        },
    photos = images.backdrops.take(15).map { "$IMAGES/w1280${it.filePath}" },
    makers = when (kind) {
        TitleKind.Movie -> credits.crew.filter { it.job == "Director" }.map { it.name }
        TitleKind.Series -> createdBy.map { it.name }
    },
    cast = credits.cast.take(20).map { member ->
        CastMember(
            member.id,
            member.name,
            member.character,
            member.profilePath?.let { "$IMAGES/h632$it" })
    },
    series = belongsToCollection?.let { collection ->
        FilmSeries(
            TitleList.Series(collection.id),
            collection.name,
            collection.backdropPath?.let { "$IMAGES/w1280$it" })
    },
    reviews = reviews.results.map { Review(it.author, it.authorDetails.rating, it.content.trim()) },
    facts = TitleFacts(
        writers = credits.crew.filter { it.job in listOf("Screenplay", "Writer") }.map { it.name }
            .distinct().take(4),
        releaseDate = (releaseDate ?: firstAirDate)?.ifEmpty { null },
        language = originalLanguage,
        countries = originCountry,
        companies = (if (kind == TitleKind.Movie) productionCompanies else networks).map { it.name }
            .take(4),
        episodes = numberOfEpisodes,
        budget = budget.takeIf { it > 0 },
        revenue = revenue.takeIf { it > 0 },
        website = homepage?.ifEmpty { null },
        imdbUrl = externalIds.imdbId?.ifEmpty { null }?.let { "https://www.imdb.com/title/$it" },
    ),
    similar = recommendations.results.toTitles(kind),
)

internal fun TmdbEpisode.toEpisode() = Episode(
    number = episodeNumber,
    name = name,
    description = overview,
    minutes = runtime?.takeIf { it > 0 },
    image = stillPath?.let { "$IMAGES/w300$it" },
)

internal fun TmdbPerson.toPerson() = Person(
    biography = biography.ifEmpty { translations.translations.find { it.language == "en" }?.data?.biography.orEmpty() },
    birthday = birthday,
    birthplace = placeOfBirth,
    knownFor = (combinedCredits.cast.filterNot { it.character.startsWith("Self") } + combinedCredits.crew)
        .sortedByDescending { it.voteCount }
        .toTitles(TitleKind.Movie)
        .take(30),
)
