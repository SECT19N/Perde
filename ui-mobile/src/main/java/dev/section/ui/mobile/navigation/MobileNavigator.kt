package dev.section.ui.mobile.navigation

import androidx.navigation3.runtime.NavKey

/** Changes [stack], the open screens with the visible one last. */
internal class MobileNavigator(private val stack: MutableList<NavKey>) {
    /** The visible tab, or null when a screen without the bottom bar is open. */
    val currentTab: Tab? get() = Tab.entries.find { it.route == stack.last() }

    /** Opens [route], moving it to the top if it is already open. */
    fun open(route: Route) {
        if (stack.last() == route) return
        stack.remove(route)
        stack.add(route)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    /** Opens [tab] on top of Home, closing anything else. */
    fun selectTab(tab: Tab) {
        if (tab == currentTab) return
        startFrom(Route.Home)
        open(tab.route)
    }

    /** Opens Home with nothing to go back to. */
    fun finishWelcome() = startFrom(Route.Home)

    private fun startFrom(route: Route) {
        if (stack[0] != route) stack[0] = route
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
}
