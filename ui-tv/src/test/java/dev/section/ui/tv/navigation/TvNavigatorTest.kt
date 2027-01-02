package dev.section.ui.tv.navigation

import androidx.navigation3.runtime.NavKey
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TvNavigatorTest {
    private val stack = mutableListOf<NavKey>(TvRoute.Home)
    private val navigator = TvNavigator(stack)

    @Test
    fun `back from any menu page goes to home`() {
        navigator.select(MenuItem.Movies)
        navigator.select(MenuItem.Settings)
        assertEquals(listOf(TvRoute.Home, TvRoute.Settings), stack)
        assertFalse(navigator.isAtRoot)
        navigator.back()
        assertEquals(listOf(TvRoute.Home), stack)
        assertTrue(navigator.isAtRoot)
    }

    @Test
    fun `back from a title returns to the page it was opened from`() {
        navigator.select(MenuItem.Movies)
        navigator.open(TvRoute.Details(Title(1, TitleKind.Movie, "Dune")))
        navigator.back()
        assertEquals(listOf(TvRoute.Home, TvRoute.Movies), stack)
    }

    @Test
    fun `back on home stays there`() {
        navigator.back()
        assertEquals(listOf(TvRoute.Home), stack)
    }

    @Test
    fun `choosing a profile leaves nothing to go back to`() {
        navigator.select(MenuItem.Series)
        navigator.open(TvRoute.Profiles)
        navigator.openHome()
        assertEquals(listOf(TvRoute.Home), stack)
    }

    @Test
    fun `welcome ends on home`() {
        stack[0] = TvRoute.Welcome
        navigator.openHome()
        assertEquals(listOf(TvRoute.Home), stack)
    }
}
