package dev.section.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

/** Writes a date such as "2024-02-27" the way [locale] does. */
fun formatDate(date: String, locale: Locale): String = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(date)
        ?.let { DateFormat.getDateInstance(DateFormat.LONG, locale).format(it) } ?: date
} catch (_: ParseException) {
    date
}

/** Returns a function that opens a link, or does nothing when no app can. */
@Composable
fun rememberLinkOpener(): (String) -> Unit {
    val handler = LocalUriHandler.current
    return { link ->
        try {
            handler.openUri(link)
        } catch (_: IllegalArgumentException) {
        }
    }
}

/** Formats a speed, such as 125 as "1.25x". */
fun speedLabel(percent: Int) = "${(percent / 100f).toString().removeSuffix(".0")}x"
