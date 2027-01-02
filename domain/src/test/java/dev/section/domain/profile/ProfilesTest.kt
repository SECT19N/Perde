package dev.section.domain.profile

import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfilesTest {
    private val dana = Profile("1", "Dana", "en")
    private val rojin = Profile("2", "Rojin", "ckb")
    private val both = Profiles().save(dana).save(rojin)

    @Test
    fun `the first profile is selected until another is chosen`() {
        assertNull(Profiles().selected)
        assertEquals(dana, both.selected)
        assertEquals(rojin, both.select("2").selected)
    }

    @Test
    fun `each profile keeps its own appearance`() {
        val light = dana.copy(appearance = Appearance(theme = Theme.Light))
        val changed = both.save(light)
        assertEquals(listOf(light, rojin), changed.all)
        assertEquals(Theme.Dark, changed.select("2").selected?.appearance?.theme)
    }

    @Test
    fun `removing the selected profile selects the first one left`() {
        assertEquals(dana, both.select("2").remove("2").selected)
    }

    @Test
    fun `saving a title again removes it, even if its rating changed`() {
        val movie = Title(1, TitleKind.Movie, "Dune", rating = 7.8)
        val series = Title(1, TitleKind.Series, "Dark")
        val saved = dana.save(dana.lists.first().toggle(movie))
        assertTrue(saved.hasSaved(movie.copy(rating = 8.0)))
        assertFalse(saved.hasSaved(series))
        assertFalse(
            saved.save(saved.lists.first().toggle(movie.copy(rating = 8.0))).hasSaved(movie)
        )
    }

    @Test
    fun `lists belong to the selected profile`() {
        val changed = both.updateSelected { it.save(SavedList("a", "Friday")) }
        assertEquals(listOf("", "Friday"), changed.selected?.lists?.map { it.name })
        assertEquals(1, changed.select("2").selected?.lists?.size)
        assertEquals(both, changed.updateSelected { it.removeList("a") })
    }

    @Test
    fun `the last three searches are kept without repeats`() {
        val searched = listOf(
            "a",
            "b",
            "c",
            "a",
            "d"
        ).fold(dana) { profile, search -> profile.addSearch(search) }
        assertEquals(listOf("d", "a", "c"), searched.recentSearches)
    }
}
