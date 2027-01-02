package dev.section.perdetv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.profile.ProfileRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

@OptIn(ExperimentalTestApi::class)
class RemoteControlTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun open() {
        loadKoinModules(
            module {
                single<CatalogRepository> { FakeCatalog() }
                single<ProfileRepository> { FakeProfiles() }
            },
        )
        scenario = ActivityScenario.launch(MainActivity::class.java)
        assertFocused("Featured 0")
    }

    @After
    fun close() = scenario.close()

    @Test
    fun leftOpensTheMenuOnTheCurrentPageAndRightClosesIt() {
        press(KEYCODE_DPAD_RIGHT)
        assertFocused("Featured 1")
        press(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT)
        assertFocused("Home")
        compose.waitUntilExactlyOneExists(hasText("Settings"))
        press(KEYCODE_DPAD_RIGHT)
        assertFocused("Featured 0")
    }

    @Test
    fun closingTheMenuReturnsToTheSameRow() {
        press(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)
        assertFocused("Action 0")
        press(KEYCODE_DPAD_LEFT)
        assertFocused("Home")
        press(KEYCODE_DPAD_RIGHT)
        assertFocused("Action 0")
    }

    @Test
    fun aRowRemembersItsCard() {
        press(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT)
        assertFocused("Show 2")
        press(KEYCODE_DPAD_DOWN)
        press(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_UP)
        assertFocused("Show 2")
    }

    @Test
    fun goingBackFocusesTheCardThatWasOpened() {
        press(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER)
        assertFocused("Play")
        press(KEYCODE_BACK)
        assertFocused("Featured 2")
    }

    @Test
    fun aPanelKeepsFocusAndGivesItBack() {
        press(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER)
        assertFocused("Movie 0")
        press(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT)
        press(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER)
        assertFocused("Popular", isDialog())
        repeat(4) { press(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_LEFT) }
        assertFocused("Top rated", isDialog())
        press(KEYCODE_BACK)
        assertFocused("Popular")
    }

    @Test
    fun backOnHomeAsksBeforeLeaving() {
        press(KEYCODE_BACK)
        assertFocused("Stay", isDialog())
        press(KEYCODE_DPAD_CENTER)
        assertFocused("Featured 0")
    }

    private fun press(vararg keys: Int) = keys.forEach {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(it)
        compose.waitForIdle()
    }

    private fun assertFocused(label: String, window: SemanticsMatcher = isRoot()) =
        compose.waitUntilExactlyOneExists(
            isFocused() and (hasText(label) or hasContentDescription(label)) and hasAnyAncestor(
                window
            ),
            5_000,
        )
}
