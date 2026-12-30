package dev.section.ui.mobile.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.section.designsystem.PerdeFonts

/** Returns the phone text styles for [language], a code such as "en" or "ckb". */
internal fun perdeTypography(language: String): Typography {
    val body = PerdeFonts.body(language)
    val bodyLineHeight = if (PerdeFonts.usesArabicScript(language)) 28 else 24
    return Typography(
        displayLarge = title(68, 70),
        displayMedium = title(48, 50),
        displaySmall = title(46, 48),
        headlineLarge = title(34, 44),
        headlineMedium = title(32, 40),
        titleLarge = title(24, 32, FontWeight.ExtraBold),
        bodyLarge = text(body, 16, bodyLineHeight, FontWeight.Normal),
        bodyMedium = text(body, 14, 20, FontWeight.Normal),
        labelLarge = text(body, 14, 20, FontWeight.SemiBold),
    )
}

private fun title(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Black) =
    text(PerdeFonts.Display, size, lineHeight, weight)

private fun text(family: FontFamily, size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

/** Returns the style for a movie or series name, in one of three sizes so that long names fit. */
@Composable
internal fun titleSize(name: String, short: Int, medium: Int, long: Int): TextStyle {
    val size = if (name.length <= 20) short else if (name.length <= 36) medium else long
    return MaterialTheme.typography.displaySmall.copy(
        fontSize = size.sp,
        lineHeight = (size * 1.05f).sp
    )
}
