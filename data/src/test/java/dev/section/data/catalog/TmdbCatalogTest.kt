package dev.section.data.catalog

import dev.section.data.api.setUp
import dev.section.domain.catalog.CastMember
import dev.section.domain.catalog.Episode
import dev.section.domain.catalog.GenreCard
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TmdbCatalogTest {
    private val movie = Title(1, TitleKind.Movie, "Dune")
    private val series = Title(2, TitleKind.Series, "Dark")

    /** A catalog that gets [responses], matched by the end of the address. */
    private fun catalog(vararg responses: Pair<String, String>) = TmdbCatalog(
        HttpClient(
            MockEngine { request ->
                val body = responses.find { request.url.encodedPath.endsWith(it.first) }?.second
                if (body == null) {
                    respondError(HttpStatusCode.NotFound)
                } else {
                    respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
                }
            },
        ) { setUp() },
    )

    @Test
    fun `home leaves out people, adult titles and titles without images`() = runBlocking {
        val images = """"poster_path":"/p.jpg","backdrop_path":"/b.jpg""""
        val list = """{"results":[
            {"id":1,"media_type":"movie","title":"Dune","overview":"Sand.","release_date":"2021-09-15","vote_average":7.8,$images},
            {"id":2,"media_type":"tv","name":"Dark","first_air_date":"","vote_average":0,$images},
            {"id":3,"media_type":"person","name":"Someone"},
            {"id":4,"media_type":"movie","title":"Adult","adult":true,$images},
            {"id":5,"media_type":"movie","title":"No poster","poster_path":null}
        ]}"""
        val home =
            catalog("all/day" to list, "tv/top_rated" to list, "discover/movie" to list).home("en")
        val poster = "https://image.tmdb.org/t/p/w342/p.jpg"
        val backdrop = "https://image.tmdb.org/t/p/w1280/b.jpg"
        assertEquals(
            listOf(
                Title(1, TitleKind.Movie, "Dune", "2021", 7.8, poster, backdrop, "Sand."),
                Title(2, TitleKind.Series, "Dark", null, null, poster, backdrop),
            ),
            home?.featured,
        )
    }

    @Test
    fun `home fails when a row can't be loaded`() = runBlocking {
        assertNull(catalog("all/day" to """{"results":[]}""").home("en"))
    }

    @Test
    fun `movie details`() = runBlocking {
        val details = catalog(
            "movie/1" to """{"overview":"","runtime":155,"genres":[{"id":1,"name":"Drama"}],
                "belongs_to_collection":{"id":7,"name":"Dune Collection","backdrop_path":"/c.jpg"},"budget":0,"revenue":5,
                "external_ids":{"imdb_id":"tt1"},
                "credits":{"cast":[{"id":9,"name":"Zendaya","character":"Chani","profile_path":"/z.jpg"}],"crew":[{"name":"Hans","job":"Music"},{"name":"Denis","job":"Director"}]},
                "videos":{"results":[{"key":"clip","site":"YouTube","type":"Clip","official":true},
                    {"key":"fan","site":"YouTube","type":"Trailer"},{"key":"real","site":"YouTube","type":"Trailer","official":true}]},
                "release_dates":{"results":[{"iso_3166_1":"DE","release_dates":[{"certification":"12"}]},
                    {"iso_3166_1":"US","release_dates":[{"certification":""},{"certification":"PG-13"}]}]},
                "translations":{"translations":[{"iso_639_1":"en","data":{"overview":"Sand."}}]}}""",
        ).details(movie, "ar")!!
        assertEquals("Sand.", details.description)
        assertEquals("PG-13", details.ageRating)
        assertEquals(155, details.minutes)
        assertEquals(listOf("Denis"), details.makers)
        assertEquals(
            listOf(
                CastMember(
                    9,
                    "Zendaya",
                    "Chani",
                    "https://image.tmdb.org/t/p/h632/z.jpg"
                )
            ), details.cast
        )
        assertEquals("https://www.youtube.com/watch?v=real", details.trailer?.url)
        assertEquals(TitleList.Series(7), details.series?.list)
        assertNull(details.facts.budget)
        assertEquals(5L, details.facts.revenue)
        assertEquals("https://www.imdb.com/title/tt1", details.facts.imdbUrl)
    }

    @Test
    fun `specials come after the other seasons and empty seasons are left out`() = runBlocking {
        val details = catalog(
            "tv/2" to """{"seasons":[{"season_number":0,"episode_count":9},{"season_number":1,"episode_count":7},
                {"season_number":2,"episode_count":8},{"season_number":3,"episode_count":0}],
                "content_ratings":{"results":[{"iso_3166_1":"US","rating":"TV-MA"}]}}""",
        ).details(series, "en")!!
        assertEquals(listOf(1, 2, 0), details.seasons)
        assertEquals("TV-MA", details.ageRating)
    }

    @Test
    fun episodes() = runBlocking {
        val body =
            """{"episodes":[{"episode_number":1,"name":"Secrets","overview":"A boy.","runtime":51,"still_path":"/s.jpg"},
            {"episode_number":2,"name":"Lies","runtime":null,"still_path":null}]}"""
        assertEquals(
            listOf(
                Episode(1, "Secrets", "A boy.", 51, "https://image.tmdb.org/t/p/w300/s.jpg"),
                Episode(2, "Lies", "", null, null)
            ),
            catalog("tv/2/season/1" to body).episodes(series, 1, "en"),
        )
    }

    @Test
    fun `a film series is one page, oldest first`() = runBlocking {
        val images = """"poster_path":"/p.jpg","backdrop_path":"/b.jpg""""
        val catalog = catalog(
            "collection/7" to """{"id":7,"parts":[{"id":2,"title":"Two","release_date":"2024-02-27",$images},
                {"id":3,"title":"Three","release_date":"",$images},{"id":1,"title":"One","release_date":"2021-09-15",$images}]}""",
        )
        val page = catalog.titles(TitleList.Series(7), 1, "en")!!
        assertEquals(listOf(1, 2, 3), page.titles.map { it.id })
        assertTrue(page.isLast)
    }

    @Test
    fun `a person is known for their most rated titles, but not for being themselves`() =
        runBlocking {
            val images = """"poster_path":"/p.jpg","backdrop_path":"/b.jpg""""
            val person = catalog(
                "person/9" to """{"biography":"","combined_credits":{"cast":[
                {"id":1,"media_type":"movie","title":"Small","vote_count":5,"character":"A",$images},
                {"id":2,"media_type":"tv","name":"Talk show","vote_count":900,"character":"Self - Guest",$images},
                {"id":3,"media_type":"movie","title":"Big","vote_count":90,"character":"B",$images}]},
                "translations":{"translations":[{"iso_639_1":"en","data":{"biography":"An actor."}}]}}""",
            ).person(9, "ar")!!
            assertEquals("An actor.", person.biography)
            assertEquals(listOf("Big", "Small"), person.knownFor.map { it.name })
        }

    @Test
    fun `search finds titles and people separately`() = runBlocking {
        val images = """"poster_path":"/p.jpg","backdrop_path":"/b.jpg""""
        val catalog = catalog(
            "search/multi" to """{"total_pages":2,"results":[{"id":9,"media_type":"person","name":"Zendaya"},
                {"id":2,"media_type":"tv","name":"Dark",$images}]}""",
            "search/person" to """{"results":[{"id":9,"name":"Zendaya","profile_path":"/z.jpg",
                "known_for":[{"id":1,"title":"Dune"},{"id":3,"name":"Euphoria"}]},{"id":10,"name":"No photo"}]}""",
        )
        val list = TitleList.Search("d", null)
        val page = catalog.titles(list, 1, "en")!!
        assertEquals(listOf("Dark"), page.titles.map { it.name })
        assertFalse(page.isLast)
        assertTrue(catalog.titles(list, 2, "en")!!.isLast)
        assertEquals(
            listOf(
                CastMember(
                    9,
                    "Zendaya",
                    "Dune, Euphoria",
                    "https://image.tmdb.org/t/p/h632/z.jpg"
                )
            ),
            catalog.people("z", "en"),
        )
    }

    @Test
    fun `genres get different images where possible`() = runBlocking {
        val genres = catalog(
            "genre/tv/list" to """{"genres":[{"id":1,"name":"Drama"},{"id":2,"name":"Crime"},{"id":3,"name":"News"}]}""",
            "discover/tv" to """{"results":[{"id":5,"genre_ids":[1,2],"backdrop_path":"/a.jpg"},
                {"id":6,"genre_ids":[2],"backdrop_path":"/b.jpg"}]}""",
        ).genres(TitleKind.Series, "en")

        fun card(id: Int, name: String, image: String?) =
            GenreCard(
                TitleList.Genre(id, TitleKind.Series, name),
                image?.let { "https://image.tmdb.org/t/p/w780/$it.jpg" })
        assertEquals(
            listOf(card(1, "Drama", "a"), card(2, "Crime", "b"), card(3, "News", null)),
            genres
        )
    }
}
