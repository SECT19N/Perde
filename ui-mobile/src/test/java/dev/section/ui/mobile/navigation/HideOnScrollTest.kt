package dev.section.ui.mobile.navigation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HideOnScrollTest {
    private val bar = HideOnScroll(keepVisibleWithinPx = 90f, ignoreBelowPx = 3f)

    private fun scrollDown(px: Float) {
        bar.onPostScroll(Offset(0f, -px), Offset.Zero, NestedScrollSource.UserInput)
    }

    @Test
    fun `stays while near the top`() {
        scrollDown(80f)
        assertFalse(bar.hidden)
    }

    @Test
    fun `hides going down and returns going up`() {
        scrollDown(200f)
        assertTrue(bar.hidden)
        scrollDown(-10f)
        assertFalse(bar.hidden)
    }

    @Test
    fun `ignores tiny movements`() {
        scrollDown(200f)
        scrollDown(-2f)
        assertTrue(bar.hidden)
    }

    @Test
    fun `changing screen brings it back`() {
        scrollDown(200f)
        bar.reset()
        assertFalse(bar.hidden)
    }
}
