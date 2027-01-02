package dev.section.ui.tv.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.intl.Locale
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import dev.section.domain.profile.Appearance
import dev.section.ui.common.colorScheme
import dev.section.ui.common.mainColor
import dev.section.ui.common.rememberColorScheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val LocalColors = staticCompositionLocalOf<ColorScheme> { error("No theme") }

/** The colours in use. */
internal val colors: ColorScheme
    @Composable @ReadOnlyComposable get() = LocalColors.current

@Composable
internal fun PerdeTvTheme(appearance: Appearance = Appearance(), content: @Composable () -> Unit) =
    ColorTheme(rememberColorScheme(appearance), content)

/** Uses the colours of [poster], unless [appearance] turns that off. */
@Composable
internal fun TitleTheme(poster: String?, appearance: Appearance, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val own by produceState<ColorScheme?>(null, poster, appearance) {
        value = if (poster == null || !appearance.titleColours) {
            null
        } else {
            withContext(Dispatchers.Default) {
                mainColor(context, poster)?.let { colorScheme(appearance, it) }
            }
        }
    }
    ColorTheme(own ?: colors, content)
}

@Composable
private fun ColorTheme(scheme: ColorScheme, content: @Composable () -> Unit) {
    val language = Locale.current.language
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = scheme.primary,
            onPrimary = scheme.onPrimary,
            background = scheme.background,
            onBackground = scheme.onBackground,
            surface = scheme.surface,
            onSurface = scheme.onSurface,
            surfaceVariant = scheme.surfaceContainerHigh,
            onSurfaceVariant = scheme.onSurfaceVariant,
        ),
        typography = remember(language) { tvTypography(language) },
    ) {
        CompositionLocalProvider(
            LocalColors provides scheme,
            LocalContentColor provides scheme.onSurface,
            content = content,
        )
    }
}
