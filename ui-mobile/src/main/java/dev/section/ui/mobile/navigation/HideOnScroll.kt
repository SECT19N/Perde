package dev.section.ui.mobile.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/** Hides the bottom bar while scrolling down and brings it back on the way up. */
internal class HideOnScroll(
    private val keepVisibleWithinPx: Float,
    private val ignoreBelowPx: Float,
) : NestedScrollConnection {
    var hidden by mutableStateOf(false)
        private set

    private var scrolled = 0f

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource
    ): Offset {
        scrolled = (scrolled - consumed.y).coerceAtLeast(0f)
        when {
            scrolled <= keepVisibleWithinPx -> hidden = false
            consumed.y < -ignoreBelowPx -> hidden = true
            consumed.y > ignoreBelowPx -> hidden = false
        }
        return Offset.Zero
    }

    fun reset() {
        scrolled = 0f
        hidden = false
    }
}
