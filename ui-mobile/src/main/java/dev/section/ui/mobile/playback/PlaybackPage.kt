package dev.section.ui.mobile.playback

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.section.domain.profile.OnLeave
import dev.section.domain.profile.Playback
import dev.section.domain.profile.VideoQuality
import dev.section.ui.common.R
import dev.section.ui.common.speedLabel
import dev.section.ui.mobile.shell.Choice
import dev.section.ui.mobile.shell.DetailPage
import dev.section.ui.mobile.shell.Languages
import dev.section.ui.mobile.shell.Setting
import dev.section.ui.mobile.shell.SettingGroup
import dev.section.ui.mobile.shell.choiceSetting
import dev.section.ui.mobile.theme.PerdeMobileTheme
import dev.section.designsystem.R as DesignR

@Composable
internal fun PlaybackPage(playback: Playback, onChange: (Playback) -> Unit, onBack: () -> Unit) {
    DetailPage(stringResource(R.string.playback), onBack) {
        VideoSettings(playback, onChange)
        SkipSettings(playback, onChange)
        PlayerSettings(playback, onChange)
        SettingGroup(
            Setting(
                DesignR.drawable.ic_wifi,
                stringResource(R.string.wifi_only),
                checked = playback.wifiDownloadsOnly,
                onClick = { onChange(playback.copy(wifiDownloadsOnly = !playback.wifiDownloadsOnly)) },
            ),
        )
    }
}

@Composable
private fun VideoSettings(playback: Playback, onChange: (Playback) -> Unit) {
    var choosingSpeed by remember { mutableStateOf(false) }
    if (choosingSpeed) {
        SpeedSheet(
            playback.speedPercent,
            onChange = { onChange(playback.copy(speedPercent = it)) },
            onDismiss = { choosingSpeed = false },
        )
    }
    SettingGroup(
        choiceSetting(
            DesignR.drawable.ic_quality,
            stringResource(R.string.quality),
            qualityChoices(),
            playback.quality,
            onSelect = { onChange(playback.copy(quality = it)) },
        ),
        Setting(
            DesignR.drawable.ic_speed,
            stringResource(R.string.default_speed),
            speedLabel(playback.speedPercent),
            onClick = { choosingSpeed = true },
        ),
        choiceSetting(
            DesignR.drawable.ic_subtitles,
            stringResource(R.string.subtitles),
            listOf(Choice(null, stringResource(R.string.off))) + Languages,
            playback.subtitles,
            onSelect = { onChange(playback.copy(subtitles = it)) },
        ),
        choiceSetting(
            DesignR.drawable.ic_audio,
            stringResource(R.string.audio),
            Languages,
            playback.audio,
            onSelect = { onChange(playback.copy(audio = it)) },
        ),
    )
}

@Composable
private fun SkipSettings(playback: Playback, onChange: (Playback) -> Unit) {
    SettingGroup(
        Setting(
            DesignR.drawable.ic_next,
            stringResource(R.string.play_next),
            checked = playback.playNext,
            onClick = { onChange(playback.copy(playNext = !playback.playNext)) },
        ),
        Setting(
            DesignR.drawable.ic_skip,
            stringResource(R.string.skip_intros),
            checked = playback.skipIntros,
            onClick = { onChange(playback.copy(skipIntros = !playback.skipIntros)) },
        ),
        choiceSetting(
            DesignR.drawable.ic_skip,
            stringResource(R.string.skip_button),
            listOf(30, 60, 85, 90).map {
                Choice(
                    it,
                    stringResource(R.string.skip_seconds, it.toString())
                )
            },
            playback.skipButtonSeconds,
            onSelect = { onChange(playback.copy(skipButtonSeconds = it)) },
        ),
        choiceSetting(
            DesignR.drawable.ic_timer,
            stringResource(R.string.double_tap),
            listOf(5, 10, 15, 30).map {
                Choice(
                    it,
                    stringResource(R.string.seconds, it.toString())
                )
            },
            playback.doubleTapSeconds,
            onSelect = { onChange(playback.copy(doubleTapSeconds = it)) },
        ),
    )
}

@Composable
private fun PlayerSettings(playback: Playback, onChange: (Playback) -> Unit) {
    val swipe = Setting(
        DesignR.drawable.ic_brightness,
        stringResource(R.string.swipe_controls),
        checked = playback.swipeControls,
        onClick = { onChange(playback.copy(swipeControls = !playback.swipeControls)) },
    )
    val dim = Setting(
        DesignR.drawable.ic_moon,
        stringResource(R.string.extra_dim),
        checked = playback.extraDim,
        onClick = { onChange(playback.copy(extraDim = !playback.extraDim)) },
    )
    val hold = Setting(
        DesignR.drawable.ic_hold,
        stringResource(R.string.hold_speed),
        checked = playback.holdToSpeedUp,
        onClick = { onChange(playback.copy(holdToSpeedUp = !playback.holdToSpeedUp)) },
    )
    val leave = choiceSetting(
        DesignR.drawable.ic_floating_window,
        stringResource(R.string.on_leave),
        listOf(
            Choice(OnLeave.Bar, stringResource(R.string.leave_bar)),
            Choice(OnLeave.Window, stringResource(R.string.leave_window)),
        ),
        playback.onLeave,
        onSelect = { onChange(playback.copy(onLeave = it)) },
    )
    if (playback.swipeControls) SettingGroup(swipe, dim, hold, leave) else SettingGroup(
        swipe,
        hold,
        leave
    )
}

@Composable
private fun qualityChoices(): List<Choice<VideoQuality>> {
    val perHour = @Composable { gb: String -> stringResource(R.string.gb_per_hour, gb) }
    return listOf(
        Choice(VideoQuality.Auto, stringResource(R.string.quality_auto), "1080p"),
        Choice(VideoQuality.Uhd, "4K", perHour("7")),
        Choice(VideoQuality.FullHd, "1080p", perHour("3")),
        Choice(VideoQuality.Hd, "720p", perHour("1.5")),
        Choice(VideoQuality.Sd, "480p", perHour("0.7")),
    )
}

@Preview(widthDp = 412, heightDp = 1050)
@Composable
private fun PlaybackPagePreview() {
    PerdeMobileTheme {
        PlaybackPage(Playback(), onChange = {}, onBack = {})
    }
}
