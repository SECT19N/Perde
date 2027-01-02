package dev.section.perde

import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class AppEntryTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `everything that is injected is provided`() {
        phoneEntry.verify(
            extraTypes = listOf(
                Boolean::class,
                Int::class,
                String::class,
                Title::class,
                TitleKind::class
            ),
        )
    }
}
