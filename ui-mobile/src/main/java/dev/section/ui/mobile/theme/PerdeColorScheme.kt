package dev.section.ui.mobile.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.dynamiccolor.ColorSpec.SpecVersion
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.DynamicScheme
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFidelity
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant
import dev.section.designsystem.PerdeColors
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Contrast
import dev.section.domain.profile.Palette
import dev.section.domain.profile.PaletteStyle
import dev.section.domain.profile.Theme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

internal fun hueColor(hue: Int) = Color(Hct.from(hue.toDouble(), 64.0, 58.0).toInt())

/**
 * Returns the colours for [appearance], worked out in the background when it changes.
 *
 * @param initial shown until the first colours are ready. Without it, they are worked out right away.
 */
@Composable
internal fun rememberColorScheme(
    appearance: Appearance,
    initial: ColorScheme? = null
): ColorScheme {
    val current by rememberUpdatedState(appearance)
    var scheme by remember { mutableStateOf(initial ?: colorScheme(appearance)) }
    LaunchedEffect(Unit) {
        snapshotFlow { current }
            .distinctUntilChangedBy { it.colourKey }
            .drop(if (initial == null) 1 else 0)
            .conflate()
            .collect { scheme = withContext(Dispatchers.Default) { colorScheme(it) } }
    }
    return scheme
}

/** @param seed the colour to base the scheme on instead of the palette. */
internal fun colorScheme(appearance: Appearance, seed: Color? = null): ColorScheme {
    val dark = appearance.theme != Theme.Light
    val scheme = when {
        seed != null -> generatedScheme(appearance.style, seed, dark, appearance.contrast)
        appearance.style != PaletteStyle.Original ->
            generatedScheme(appearance.style, appearance.seed, dark, appearance.contrast)

        dark -> perdeDark(appearance.contrast)
        else -> perdeLight(appearance.contrast)
    }
    if (appearance.theme != Theme.Black) return scheme
    return scheme.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLow = Color(0xFF0A0A0A),
    )
}

private fun perdeDark(contrast: Contrast): ColorScheme {
    val scheme = darkColorScheme(
        primary = PerdeColors.Primary,
        onPrimary = PerdeColors.OnPrimary,
        secondary = PerdeColors.Secondary,
        onSecondary = PerdeColors.OnSecondary,
        secondaryContainer = PerdeColors.SecondaryContainer,
        onSecondaryContainer = PerdeColors.OnSecondaryContainer,
        tertiary = PerdeColors.Tertiary,
        onTertiary = PerdeColors.OnTertiary,
        tertiaryContainer = PerdeColors.TertiaryContainer,
        onTertiaryContainer = PerdeColors.OnTertiaryContainer,
        error = PerdeColors.Error,
        onError = PerdeColors.OnError,
        background = PerdeColors.Surface,
        onBackground = PerdeColors.OnSurface,
        surface = PerdeColors.Surface,
        onSurface = PerdeColors.OnSurface,
        onSurfaceVariant = PerdeColors.OnSurfaceVariant,
        outline = PerdeColors.Outline,
        surfaceContainerLow = PerdeColors.SurfaceContainerLow,
        surfaceContainer = PerdeColors.SurfaceContainer,
        surfaceContainerHigh = PerdeColors.SurfaceContainerHigh,
        surfaceContainerHighest = PerdeColors.SurfaceContainerHighest,
    )
    if (contrast == Contrast.Standard) return scheme
    val high = contrast == Contrast.High
    return scheme.copy(
        primary = Color(if (high) 0xFFFFF0C4 else 0xFFFFE79F),
        onPrimary = Color(0xFF1E1500),
        onSecondaryContainer = Color.White,
        onBackground = Color.White,
        onSurface = Color.White,
        onSurfaceVariant = Color(if (high) 0xFFFFEDF2 else 0xFFEBD0DA),
        outline = Color(if (high) 0xFFC99AAD else 0xFF94607A),
    )
}

private fun perdeLight(contrast: Contrast): ColorScheme {
    val k = contrast.level.toFloat()
    val surface = oklch(.972f, .014f)
    val onSurface = oklch(.24f - k * .1f, .06f)
    return lightColorScheme(
        primary = oklch(.46f - k * .14f, .15f),
        onPrimary = Color.White,
        secondary = oklch(.5f - k * .14f, .15f, hue = 5f),
        onSecondary = Color.White,
        secondaryContainer = oklch(.87f, .068f),
        onSecondaryContainer = oklch(.3f - k * .1f, .11f),
        tertiary = Color(0xFF2C7FB8),
        error = Color(0xFFB3261E),
        onError = Color.White,
        background = surface,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        onSurfaceVariant = oklch(.45f - k * .17f, .06f),
        outline = oklch(.8f - k * .3f, .045f),
        surfaceContainerLow = oklch(.955f, .02f),
        surfaceContainer = oklch(.935f, .027f),
        surfaceContainerHigh = oklch(.895f, .043f),
        surfaceContainerHighest = oklch(.85f, .058f),
    )
}

private fun oklch(lightness: Float, chroma: Float, hue: Float = 355f): Color {
    val angle = Math.toRadians(hue.toDouble()).toFloat()
    return Color(lightness, chroma * cos(angle), chroma * sin(angle), 1f, ColorSpaces.Oklab)
        .convert(ColorSpaces.Srgb)
}

private val Contrast.level
    get() = when (this) {
        Contrast.Standard -> 0.0
        Contrast.Medium -> 0.5
        Contrast.High -> 1.0
    }

private val Appearance.seed
    get() = when (palette) {
        Palette.Perde -> Color(0xFF8A2F51)
        Palette.Rose -> Color(0xFFE0486E)
        Palette.Orange -> Color(0xFFD9671F)
        Palette.Olive -> Color(0xFF8E8A1E)
        Palette.Green -> Color(0xFF2F8F4E)
        Palette.Teal -> Color(0xFF14858C)
        Palette.Blue -> Color(0xFF2E6FD6)
        Palette.Violet -> Color(0xFF7A55D8)
        Palette.Custom -> hueColor(hue)
    }

private fun generatedScheme(
    style: PaletteStyle,
    seed: Color,
    dark: Boolean,
    contrast: Contrast
): ColorScheme {
    val scheme = dynamicScheme(style, Hct.fromInt(seed.toArgb()), dark, contrast.level)
    return (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = Color(scheme.primary),
        onPrimary = Color(scheme.onPrimary),
        secondary = Color(scheme.secondary),
        onSecondary = Color(scheme.onSecondary),
        secondaryContainer = Color(scheme.secondaryContainer),
        onSecondaryContainer = Color(scheme.onSecondaryContainer),
        tertiary = Color(scheme.tertiary),
        onTertiary = Color(scheme.onTertiary),
        tertiaryContainer = Color(scheme.tertiaryContainer),
        onTertiaryContainer = Color(scheme.onTertiaryContainer),
        error = Color(scheme.error),
        onError = Color(scheme.onError),
        background = Color(scheme.surface),
        onBackground = Color(scheme.onSurface),
        surface = Color(scheme.surface),
        onSurface = Color(scheme.onSurface),
        onSurfaceVariant = Color(scheme.onSurfaceVariant),
        outline = Color(scheme.outlineVariant),
        surfaceContainerLow = Color(scheme.surfaceContainerLow),
        surfaceContainer = Color(scheme.surfaceContainer),
        surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
        surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
    )
}

private fun dynamicScheme(
    style: PaletteStyle,
    seed: Hct,
    dark: Boolean,
    contrast: Double
): DynamicScheme {
    val new = SpecVersion.SPEC_2025
    val old = SpecVersion.SPEC_2021
    return when (style) {
        PaletteStyle.Original, PaletteStyle.TonalSpot -> SchemeTonalSpot(seed, dark, contrast, new)
        PaletteStyle.Vibrant -> SchemeVibrant(seed, dark, contrast, new)
        PaletteStyle.Expressive -> SchemeExpressive(seed, dark, contrast, new)
        PaletteStyle.FruitSalad -> SchemeFruitSalad(seed, dark, contrast, old)
        PaletteStyle.Rainbow -> SchemeRainbow(seed, dark, contrast, old)
        PaletteStyle.Neutral -> SchemeNeutral(seed, dark, contrast, new)
        PaletteStyle.Monochrome -> SchemeMonochrome(seed, dark, contrast, old)
        PaletteStyle.Fidelity -> SchemeFidelity(seed, dark, contrast, old)
        PaletteStyle.Content -> SchemeContent(seed, dark, contrast, old)
    }
}
