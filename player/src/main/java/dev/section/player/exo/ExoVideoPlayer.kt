package dev.section.player.exo

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import dev.section.domain.player.PlaybackState
import dev.section.domain.player.VideoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

/** [VideoPlayer] backed by Media3 ExoPlayer. */
class ExoVideoPlayer(context: Context) : VideoPlayer {
    internal val exo: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build()

    private val _state = MutableStateFlow(PlaybackState.Idle)
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    override val positionMs: Long get() = exo.currentPosition
    override val durationMs: Long? get() = exo.duration.takeIf { it != C.TIME_UNSET }

    init {
        exo.addListener(object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                _state.value = player.toPlaybackState()
            }

            override fun onPlayerError(error: PlaybackException) {
                Timber.e(error, "Playback failed: %s", error.errorCodeName)
            }
        })
    }

    override fun load(url: String) {
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
    }

    override fun play() = exo.play()
    override fun pause() = exo.pause()
    override fun seekTo(positionMs: Long) = exo.seekTo(positionMs)
    override fun release() = exo.release()
}

private fun Player.toPlaybackState(): PlaybackState = when {
    playerError != null -> PlaybackState.Failed
    playbackState == Player.STATE_IDLE -> PlaybackState.Idle
    playbackState == Player.STATE_ENDED -> PlaybackState.Ended
    !playWhenReady -> PlaybackState.Paused
    playbackState == Player.STATE_BUFFERING -> PlaybackState.Buffering
    else -> PlaybackState.Playing
}

/** Shows the video from [player], without controls. */
@OptIn(UnstableApi::class)
@Composable
fun ExoVideoSurface(player: ExoVideoPlayer, modifier: Modifier = Modifier) {
    PlayerSurface(player = player.exo, modifier = modifier)
}
