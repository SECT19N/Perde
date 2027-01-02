package dev.section.data.profile

import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Playback
import dev.section.domain.profile.Profile
import dev.section.domain.profile.Profiles
import dev.section.domain.profile.SavedList
import dev.section.domain.profile.Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataStoreProfileRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "profiles.json") }
    private val dana = Profile(
        "1", "Dana", "ckb",
        appearance = Appearance(theme = Theme.Light, hue = 42),
        playback = Playback(subtitles = null, speedPercent = 125),
    )

    /** Opens the saved profiles, runs [block], then closes them as if the app had stopped. */
    private fun <T> session(block: suspend (DataStoreProfileRepository, Profiles) -> T): T =
        runBlocking {
            val job = Job()
            val scope = CoroutineScope(job + Dispatchers.IO)
            val repository = DataStoreProfileRepository(profilesStore(scope) { file }, scope)
            val result = withTimeout(5_000) {
                block(
                    repository,
                    repository.profiles.filterNotNull().first()
                )
            }
            job.cancelAndJoin()
            result
        }

    @Test
    fun `saved profiles are there after a restart`() {
        session { repository, loaded ->
            assertEquals(Profiles(), loaded)
            repeat(50) { i -> repository.update { it.save(dana.copy(name = "Dana $i")) } }
            repository.update { it.save(dana).select("1") }
            while (!file.exists() || "\"Dana\"" !in file.readText()) kotlinx.coroutines.delay(10)
        }
        assertEquals(dana, session { _, loaded -> loaded.selected })
    }

    @Test
    fun `values from another version fall back to the defaults`() {
        file.writeText("""{"all":[{"id":"1","name":"Dana","language":"en","shape":"Heart","new":1}]}""")
        assertEquals(Profile("1", "Dana", "en"), session { _, loaded -> loaded.selected })
    }

    @Test
    fun `saved titles without a description still load`() {
        file.writeText(
            """{"all":[{"id":"1","name":"Dana","language":"en","lists":[{"id":"a","titles":[{"id":1,"kind":"Movie","name":"Dune"}]}]}]}""",
        )
        val expected = listOf(SavedList("a", titles = listOf(Title(1, TitleKind.Movie, "Dune"))))
        assertEquals(expected, session { _, loaded -> loaded.selected?.lists })
    }

    @Test
    fun `an unreadable file starts empty`() {
        file.writeText("oops")
        assertEquals(Profiles(), session { _, loaded -> loaded })
    }
}
