package dev.section.domain.profile

import kotlinx.serialization.Serializable

enum class Palette { Perde, Rose, Orange, Olive, Green, Teal, Blue, Violet, Custom }

enum class PaletteStyle {
    Original, TonalSpot, Vibrant, Expressive, FruitSalad, Rainbow, Neutral, Monochrome, Fidelity, Content
}

enum class Contrast { Standard, Medium, High }

enum class Theme { Dark, Light, Black }

/**
 * How the app looks.
 *
 * @property hue the hue of [Palette.Custom], from 0 to 359.
 * @property perdeStyle the style of [Palette.Perde]. The other palettes share [paletteStyle].
 */
@Serializable
data class Appearance(
    val palette: Palette = Palette.Perde,
    val hue: Int = 210,
    val perdeStyle: PaletteStyle = PaletteStyle.Original,
    val paletteStyle: PaletteStyle = PaletteStyle.Vibrant,
    val contrast: Contrast = Contrast.Standard,
    val theme: Theme = Theme.Dark,
    val titleColours: Boolean = true,
    val floatingToolbar: Boolean = true,
    val hideToolbar: Boolean = true,
    val postersPerRow: Int = 3,
) {
    val style get() = if (palette == Palette.Perde) perdeStyle else paletteStyle

    /** The styles that [palette] can use. */
    val styles
        get() = PaletteStyle.entries -
                if (palette == Palette.Perde) PaletteStyle.Content else PaletteStyle.Original

    /** The settings that decide the colours. */
    val colourKey
        get() = listOf(palette, hue.takeIf { palette == Palette.Custom }, style, contrast, theme)

    fun withStyle(style: PaletteStyle) =
        if (palette == Palette.Perde) copy(perdeStyle = style) else copy(paletteStyle = style)
}
