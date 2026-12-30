package dev.section.perde

import dev.section.data.dataModule
import dev.section.player.playerModule
import dev.section.presentation.Features
import dev.section.presentation.presentationModule
import org.koin.dsl.module

val phoneEntry = module {
    includes(dataModule, playerModule, presentationModule)
    single { Features(downloads = true) }
}
