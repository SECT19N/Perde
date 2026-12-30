package dev.section.ui.tv

import androidx.compose.runtime.Composable
import dev.section.ui.tv.home.HomeScreen
import dev.section.ui.tv.theme.PerdeTvTheme

/** The TV UI. */
@Composable
fun TvApp(appName: String) {
    PerdeTvTheme {
        HomeScreen(title = appName)
    }
}
