package dev.section.presentation.catalog

import dev.section.domain.catalog.TitleList
import dev.section.domain.catalog.TitlesPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BrowseViewModelTest {
    private val catalog = FakeCatalog(pages = pages(1, 2, 3))
    private val model by lazy { BrowseViewModel(catalog, "en") }

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `refreshing starts again from the first page`() = runTest {
        model.show(TitleList.Action)
        advanceUntilIdle()
        model.loadMore()
        advanceUntilIdle()
        assertEquals(ready(1, 2), model.titles.value)

        catalog.pages = pages(11, 12, 13)
        model.refresh()
        runCurrent()
        assertTrue(model.refreshing.value)
        assertEquals(ready(1, 2), model.titles.value)

        advanceUntilIdle()
        assertFalse(model.refreshing.value)
        assertEquals(ready(11), model.titles.value)

        model.loadMore()
        advanceUntilIdle()
        assertEquals(ready(11, 12), model.titles.value)
    }

    @Test
    fun `a failed refresh keeps the titles and the place in the list`() = runTest {
        model.show(TitleList.Action)
        advanceUntilIdle()

        catalog.pages = emptyMap()
        model.refresh()
        advanceUntilIdle()
        assertFalse(model.refreshing.value)
        assertEquals(ready(1), model.titles.value)

        catalog.pages = pages(1, 2, 3)
        model.loadMore()
        advanceUntilIdle()
        assertEquals(ready(1, 2), model.titles.value)
    }

    @Test
    fun `showing another list stops refreshing`() = runTest {
        model.show(TitleList.Action)
        advanceUntilIdle()

        model.refresh()
        runCurrent()
        model.show(TitleList.Comedy)
        assertFalse(model.refreshing.value)
        advanceUntilIdle()
        assertEquals(ready(1), model.titles.value)
    }

    /** Pages with one movie each. */
    private fun pages(vararg ids: Int) = ids.withIndex().associate { (i, id) ->
        i + 1 to TitlesPage(listOf(movie(id)), isLast = i == ids.lastIndex)
    }

    private fun ready(vararg ids: Int) = Load.Ready(ids.map(::movie))
}
