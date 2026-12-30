package dev.section.domain.player

import kotlinx.coroutines.flow.StateFlow

interface VideoPlayer {
    val state: StateFlow<PlaybackState>
    val positionMs: Long

    /** Null when the length is unknown. */
    val durationMs: Long?

    fun load(url: String)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)

    /** Frees the player. It can't be used afterwards. */
    fun release()
}

enum class PlaybackState { Idle, Buffering, Playing, Paused, Ended, Failed }
