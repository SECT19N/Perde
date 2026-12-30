package dev.section.ui.mobile.theme

import androidx.annotation.StringRes
import dev.section.domain.profile.Contrast
import dev.section.domain.profile.Palette
import dev.section.domain.profile.PaletteStyle
import dev.section.domain.profile.Theme
import dev.section.ui.mobile.R

@get:StringRes
internal val Palette.label
    get() = when (this) {
        Palette.Perde -> R.string.palette_perde
        Palette.Rose -> R.string.rose
        Palette.Orange -> R.string.orange
        Palette.Olive -> R.string.olive
        Palette.Green -> R.string.green
        Palette.Teal -> R.string.teal
        Palette.Blue -> R.string.blue
        Palette.Violet -> R.string.violet
        Palette.Custom -> R.string.my_colour
    }

@get:StringRes
internal val PaletteStyle.label
    get() = when (this) {
        PaletteStyle.Original -> R.string.style_original
        PaletteStyle.TonalSpot -> R.string.style_tonal
        PaletteStyle.Vibrant -> R.string.style_vibrant
        PaletteStyle.Expressive -> R.string.style_expressive
        PaletteStyle.FruitSalad -> R.string.style_fruit_salad
        PaletteStyle.Rainbow -> R.string.style_rainbow
        PaletteStyle.Neutral -> R.string.style_neutral
        PaletteStyle.Monochrome -> R.string.style_monochrome
        PaletteStyle.Fidelity -> R.string.style_fidelity
        PaletteStyle.Content -> R.string.style_content
    }

@get:StringRes
internal val Contrast.label
    get() = when (this) {
        Contrast.Standard -> R.string.contrast_standard
        Contrast.Medium -> R.string.contrast_medium
        Contrast.High -> R.string.contrast_high
    }

@get:StringRes
internal val Theme.label
    get() = when (this) {
        Theme.Dark -> R.string.theme_dark
        Theme.Light -> R.string.theme_light
        Theme.Black -> R.string.theme_black
    }
