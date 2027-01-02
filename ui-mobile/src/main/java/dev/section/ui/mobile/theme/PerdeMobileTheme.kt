package dev.section.ui.mobile.theme

import androidx.activity.compose.LocalActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.text.intl.Locale
import androidx.core.view.WindowCompat
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Theme
import dev.section.ui.common.rememberColorScheme

@Composable
internal fun PerdeMobileTheme(
    appearance: Appearance = Appearance(),
    content: @Composable () -> Unit
) {
    val language = Locale.current.language
    val light = appearance.theme == Theme.Light
    val window = LocalActivity.current?.window
    LaunchedEffect(window, light) {
        if (window != null) {
            WindowCompat.getInsetsController(window, window.decorView).run {
                isAppearanceLightStatusBars = light
                isAppearanceLightNavigationBars = light
            }
        }
    }
    MaterialTheme(
        colorScheme = rememberColorScheme(appearance),
        typography = remember(language) { perdeTypography(language) },
        content = content,
    )
}
