package dev.section.ui.tv.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import dev.section.designsystem.PerdeColors

@OptIn(ExperimentalTvMaterial3Api::class)
private val Colors = darkColorScheme(
    primary = PerdeColors.Primary,
    onPrimary = PerdeColors.OnPrimary,
    secondary = PerdeColors.Secondary,
    onSecondary = PerdeColors.OnSecondary,
    secondaryContainer = PerdeColors.SecondaryContainer,
    onSecondaryContainer = PerdeColors.OnSecondaryContainer,
    tertiary = PerdeColors.Tertiary,
    onTertiary = PerdeColors.OnTertiary,
    error = PerdeColors.Error,
    onError = PerdeColors.OnError,
    background = PerdeColors.Surface,
    onBackground = PerdeColors.OnSurface,
    surface = PerdeColors.Surface,
    onSurface = PerdeColors.OnSurface,
    onSurfaceVariant = PerdeColors.OnSurfaceVariant,
    surfaceVariant = PerdeColors.SurfaceContainerHigh,
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PerdeTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
