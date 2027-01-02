package dev.section.ui.tv.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Typography
import dev.section.designsystem.PerdeFonts

/** Returns the TV text styles for [language], a code such as "en" or "ckb". */
internal fun tvTypography(language: String): Typography {
    val body = PerdeFonts.body(language)
    return Typography(
        displayLarge = title(84, 84),
        displayMedium = title(56, 60),
        displaySmall = title(52, 55),
        headlineLarge = title(44, 50),
        headlineMedium = title(36, 42),
        headlineSmall = title(30, 36),
        titleLarge = title(22, 28, FontWeight.ExtraBold),
        bodyLarge = text(body, 17, 26, FontWeight.Normal),
        bodyMedium = text(body, 15, 22, FontWeight.Normal),
        labelLarge = text(body, 18, 26, FontWeight.SemiBold),
        labelMedium = text(body, 16, 24, FontWeight.SemiBold),
        labelSmall = text(body, 14, 20, FontWeight.SemiBold),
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
