package dev.section.presentation.catalog

import dev.section.domain.catalog.HomeTitles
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
class HomeViewModelTest {
    private val old = home(1)
    private val new = home(2)

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `refreshing keeps the old titles until the new ones arrive`() = runTest {
        val catalog = FakeCatalog(home = old)
        val model = HomeViewModel(catalog, "en")
        advanceUntilIdle()

        catalog.home = new
        model.refresh()
        runCurrent()
        assertTrue(model.refreshing.value)
        assertEquals(Load.Ready(old), model.titles.value)

        advanceUntilIdle()
        assertFalse(model.refreshing.value)
        assertEquals(Load.Ready(new), model.titles.value)
    }

    @Test
    fun `a failed refresh keeps the old titles`() = runTest {
        val catalog = FakeCatalog(home = old)
        val model = HomeViewModel(catalog, "en")
        advanceUntilIdle()

        catalog.home = null
        model.refresh()
        advanceUntilIdle()
        assertFalse(model.refreshing.value)
        assertEquals(Load.Ready(old), model.titles.value)
    }

    private fun home(id: Int) =
        HomeTitles(listOf(movie(id)), emptyList(), emptyList(), emptyList(), emptyList())
}
