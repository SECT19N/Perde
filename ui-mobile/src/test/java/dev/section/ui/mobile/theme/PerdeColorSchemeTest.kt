package dev.section.ui.mobile.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Palette
import dev.section.domain.profile.PaletteStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class PerdeColorSchemeTest {
    @Test
    fun `vibrant palettes match the design`() {
        assertSwatch(
            Appearance(Palette.Rose),
            0xFF3D0D26,
            0xFFFFDDE8,
            0xFFFF8BA0,
            0xFF802053,
            0xFFB5A0FF
        )
        assertSwatch(
            Appearance(Palette.Blue),
            0xFF0E1B4C,
            0xFFE1E4FF,
            0xFF85ADFF,
            0xFF213DA1,
            0xFFFBABFF
        )
        assertSwatch(
            Appearance(Palette.Green),
            0xFF002515,
            0xFFC9FDDD,
            0xFF51FA8A,
            0xFF006C46,
            0xFF76E7FF
        )
    }

    @Test
    fun `generated Perde styles match the design`() {
        fun perde(style: PaletteStyle) = Appearance(perdeStyle = style)
        assertSwatch(
            perde(PaletteStyle.TonalSpot),
            0xFF271D1F,
            0xFFF6E0E4,
            0xFFF3B6C6,
            0xFF4E343B,
            0xFFFADCFF
        )
        assertSwatch(
            perde(PaletteStyle.Expressive),
            0xFF34171B,
            0xFFFFDDE0,
            0xFFFFBDCF,
            0xFF102A2B,
            0xFF7CFFFE
        )
        assertSwatch(
            perde(PaletteStyle.FruitSalad),
            0xFF35262A,
            0xFFF6DCE1,
            0xFFDEB7FF,
            0xFF563A70,
            0xFFFFB1C6
        )
        assertSwatch(
            perde(PaletteStyle.Rainbow),
            0xFF2A2A2A,
            0xFFE2E2E2,
            0xFFFFB1C6,
            0xFF5B3F47,
            0xFFEEBD93
        )
        assertSwatch(
            perde(PaletteStyle.Neutral),
            0xFF231F1F,
            0xFFEDE3E4,
            0xFFD6C2C5,
            0xFF413A3B,
            0xFFFFF3FA
        )
        assertSwatch(
            perde(PaletteStyle.Monochrome),
            0xFF2A2A2A,
            0xFFE2E2E2,
            0xFFFFFFFF,
            0xFF474747,
            0xFFE2E2E2
        )
        assertSwatch(
            perde(PaletteStyle.Fidelity),
            0xFF31272A,
            0xFFF0DEE1,
            0xFFFFB1C6,
            0xFF683C49,
            0xFF8AD986
        )
    }

    @Test
    fun `custom hue matches the design`() {
        assertEquals(Color(226, 93, 143), hueColor(0))
        assertEquals(Color(0, 154, 171), hueColor(210))
    }

    private fun assertSwatch(appearance: Appearance, vararg expected: Long) {
        val colors = colorScheme(appearance)
        val actual = with(colors) {
            listOf(surfaceContainerHigh, onSurface, primary, secondaryContainer, tertiary)
        }
        assertEquals(
            expected.map { it.toString(16) },
            actual.map { it.toArgb().toUInt().toString(16) },
        )
    }
}
