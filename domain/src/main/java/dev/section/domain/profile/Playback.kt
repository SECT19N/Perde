package dev.section.domain.profile

import kotlinx.serialization.Serializable

enum class VideoQuality { Auto, Uhd, FullHd, Hd, Sd }

/** What happens to a playing video when its page is left. */
enum class OnLeave { Bar, Window }

/**
 * How videos play.
 *
 * @property speedPercent the starting speed, where 100 is normal.
 * @property subtitles a language code, or null for none.
 * @property audio a language code.
 */
@Serializable
data class Playback(
    val quality: VideoQuality = VideoQuality.Auto,
    val speedPercent: Int = 100,
    val subtitles: String? = "ckb",
    val audio: String = "en",
    val playNext: Boolean = true,
    val skipIntros: Boolean = false,
    val skipButtonSeconds: Int = 85,
    val doubleTapSeconds: Int = 10,
    val swipeControls: Boolean = true,
    val extraDim: Boolean = true,
    val holdToSpeedUp: Boolean = true,
    val onLeave: OnLeave = OnLeave.Bar,
    val wifiDownloadsOnly: Boolean = true,
)
