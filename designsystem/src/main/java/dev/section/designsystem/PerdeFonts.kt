package dev.section.designsystem

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

object PerdeFonts {
    val Display = FontFamily(
        Font(R.font.zain_800, FontWeight.ExtraBold),
        Font(R.font.zain_900, FontWeight.Black),
    )

    private val Latin = FontFamily(
        Font(R.font.google_sans_flex_400, FontWeight.Normal),
        Font(R.font.google_sans_flex_600, FontWeight.SemiBold),
        Font(R.font.google_sans_flex_700, FontWeight.Bold),
    )

    private val Arabic = FontFamily(
        Font(R.font.vazirmatn_400, FontWeight.Normal),
        Font(R.font.vazirmatn_600, FontWeight.SemiBold),
        Font(R.font.vazirmatn_700, FontWeight.Bold),
    )

    /** Returns the text font for [language], a code such as "en" or "ckb". */
    fun body(language: String): FontFamily = if (usesArabicScript(language)) Arabic else Latin

    fun usesArabicScript(language: String): Boolean = language == "ckb" || language == "ar"
}
