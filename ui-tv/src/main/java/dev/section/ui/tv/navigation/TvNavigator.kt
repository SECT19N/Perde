package dev.section.ui.tv.navigation

import androidx.navigation3.runtime.NavKey

/** Changes [stack], the open pages with the visible one last. */
internal class TvNavigator(private val stack: MutableList<NavKey>) {
    /** Whether the visible page is the last one before leaving the app. */
    val isAtRoot get() = stack.size == 1

    /** Opens [route], moving it to the top if it is already open. */
    fun open(route: TvRoute) {
        if (stack.last() == route) return
        stack.remove(route)
        stack.add(route)
    }

    fun back() {
        if (!isAtRoot) stack.removeAt(stack.lastIndex)
    }

    /** Opens the page of [item] on top of Home, closing anything else. */
    fun select(item: MenuItem) {
        if (item.route == stack.last()) return
        openHome()
        open(item.route)
    }

    /** Opens Home with nothing to go back to. */
    fun openHome() {
        if (stack[0] != TvRoute.Home) stack[0] = TvRoute.Home
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
}
