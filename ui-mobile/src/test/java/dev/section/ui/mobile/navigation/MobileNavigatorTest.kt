package dev.section.ui.mobile.navigation

import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MobileNavigatorTest {
    private val stack = mutableListOf<NavKey>(Route.Welcome)
    private val navigator = MobileNavigator(stack)

    private fun reachHome() = navigator.finishWelcome()

    @Test
    fun `first launch ends on home with nothing to go back to`() {
        navigator.finishWelcome()
        assertEquals(listOf(Route.Home), stack)
    }

    @Test
    fun `back from any tab goes to home`() {
        reachHome()
        navigator.selectTab(Tab.Movies)
        navigator.selectTab(Tab.Live)
        assertEquals(listOf(Route.Home, Route.Live), stack)
        navigator.back()
        assertEquals(listOf(Route.Home), stack)
    }

    @Test
    fun `selecting home clears the other tab`() {
        reachHome()
        navigator.selectTab(Tab.Sports)
        navigator.selectTab(Tab.Home)
        assertEquals(listOf(Route.Home), stack)
    }

    @Test
    fun `search opens over the tab and returns to it`() {
        reachHome()
        navigator.selectTab(Tab.Series)
        navigator.open(Route.Search)
        navigator.open(Route.Search)
        assertNull(navigator.currentTab)
        navigator.back()
        assertEquals(Tab.Series, navigator.currentTab)
    }

    @Test
    fun `back never empties the stack`() {
        navigator.back()
        assertEquals(listOf(Route.Welcome), stack)
    }

    @Test
    fun `opening a page again moves it to the top`() {
        reachHome()
        val actor = Route.Person(1, "Zendaya", null)
        navigator.open(actor)
        navigator.open(Route.Search)
        navigator.open(actor)
        assertEquals(listOf(Route.Home, Route.Search, actor), stack)
    }
}
