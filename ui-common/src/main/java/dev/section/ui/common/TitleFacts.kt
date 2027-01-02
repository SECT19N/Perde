package dev.section.ui.common

import dev.section.domain.catalog.TitleDetails
import dev.section.domain.catalog.TitleKind
import java.util.Locale

/** Returns the labels and values of everything known about a title. */
fun titleFacts(kind: TitleKind, details: TitleDetails, locale: Locale): List<Pair<Int, String?>> {
    val isMovie = kind == TitleKind.Movie
    val facts = details.facts
    return listOf(
        (if (isMovie) R.string.director else R.string.creator) to details.makers.joinToString(),
        R.string.writers to facts.writers.joinToString(),
        R.string.release_date to facts.releaseDate?.let { formatDate(it, locale) },
        R.string.episodes to facts.episodes?.toString(),
        R.string.original_language to facts.language?.let {
            Locale.forLanguageTag(it).getDisplayLanguage(locale)
        },
        R.string.country to facts.countries.joinToString {
            Locale.Builder().setRegion(it).build().getDisplayCountry(locale)
        },
        (if (isMovie) R.string.studios else R.string.networks) to facts.companies.joinToString(),
        R.string.budget to facts.budget?.let(::dollars),
        R.string.revenue to facts.revenue?.let(::dollars),
    )
}

private fun dollars(amount: Long) = "\u200E$%,d".format(Locale.ENGLISH, amount)
