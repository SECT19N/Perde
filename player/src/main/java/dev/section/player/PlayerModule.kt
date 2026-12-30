package dev.section.player

import dev.section.domain.player.VideoPlayer
import dev.section.player.exo.ExoVideoPlayer
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val playerModule = module {
    factory<VideoPlayer> { ExoVideoPlayer(androidContext()) }
}
