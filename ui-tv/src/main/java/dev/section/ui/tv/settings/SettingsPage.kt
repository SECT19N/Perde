package dev.section.ui.tv.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Contrast
import dev.section.domain.profile.Palette
import dev.section.domain.profile.Playback
import dev.section.domain.profile.Profile
import dev.section.domain.profile.Profiles
import dev.section.domain.profile.Theme
import dev.section.domain.profile.VideoQuality
import dev.section.ui.common.R
import dev.section.ui.common.label
import dev.section.ui.common.speedLabel
import dev.section.ui.tv.profile.ProfileEditor
import dev.section.ui.tv.shell.Choice
import dev.section.ui.tv.shell.ChoicePanel
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.Languages
import dev.section.ui.tv.shell.ScrollWithMargin
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.shell.remembered
import dev.section.ui.tv.theme.colors
import dev.section.designsystem.R as DesignR

/** @property panel opened by the row, and given a function that closes it. */
private class Setting(
    val label: String,
    val value: String = "",
    val onClick: () -> Unit = {},
    val panel: (@Composable (onDismiss: () -> Unit) -> Unit)? = null,
)

@Composable
internal fun SettingsPage(
    profiles: Profiles,
    onUpdate: ((Profiles) -> Profiles) -> Unit,
    onProfiles: () -> Unit,
) {
    val profile = profiles.selected ?: return
    val save = { new: Profile -> onUpdate { it.save(new) } }
    val settings = profileSettings(profiles, onUpdate) +
            playbackSettings(profile.playback) { save(profile.copy(playback = it)) } +
            appearanceSettings(profile.appearance) { save(profile.copy(appearance = it)) } +
            Setting(stringResource(R.string.whos_watching), profile.name, onProfiles)
    var opened by remember { mutableStateOf<Int?>(null) }
    opened?.let { settings[it].panel?.invoke { opened = null } }
    val memory = rememberFocusMemory()
    Row(Modifier.padding(start = 8.dp, end = 40.dp)) {
        Column(
            Modifier
                .width(232.dp)
                .fillMaxHeight()
                .padding(top = 40.dp, bottom = 27.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                stringResource(R.string.settings),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(Modifier.weight(1f))
            Image(painterResource(DesignR.drawable.tmdb_logo), contentDescription = "TMDB")
            Text(
                stringResource(R.string.tmdb_notice),
                Modifier.padding(end = 20.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                ),
            )
        }
        ScrollWithMargin(80.dp) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 48.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(settings) { i, setting ->
                    SettingRow(
                        setting,
                        isFirst = i == 0,
                        isLast = i == settings.lastIndex,
                        onClick = { if (setting.panel != null) opened = i else setting.onClick() },
                        Modifier.remembered(memory, "$i", isFirst = i == 0),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    setting: Setting,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusSurface(
        onClick,
        modifier
            .fillMaxWidth()
            .height(64.dp),
        radius = if (isFirst) 28.dp else 8.dp,
        bottomRadius = if (isLast) 28.dp else 8.dp,
        color = colors.surfaceContainer,
        focusedColor = colors.primary,
        focusedContentColor = colors.onPrimary,
        outlined = false,
    ) {
        Row(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 26.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val style = MaterialTheme.typography.labelLarge
            Text(setting.label, Modifier.weight(1f), style = style, maxLines = 1)
            Text(setting.value, style = style, maxLines = 1)
        }
    }
}

@Composable
private fun profileSettings(
    profiles: Profiles,
    onUpdate: ((Profiles) -> Profiles) -> Unit,
): List<Setting> {
    val profile = profiles.selected ?: return emptyList()
    val editTitle = stringResource(R.string.edit_profile)
    return listOf(
        choiceSetting(stringResource(R.string.language), Languages, profile.language) { code ->
            onUpdate { it.save(profile.copy(language = code)) }
        },
        Setting(editTitle) { onDismiss ->
            val delete = {
                onDismiss()
                onUpdate { it.remove(profile.id) }
            }
            ProfileEditor(
                editTitle,
                profile,
                stringResource(R.string.save),
                onSave = { changed ->
                    onDismiss()
                    onUpdate { it.save(changed) }
                },
                onDelete = delete.takeIf { profiles.all.size > 1 },
                onDismiss,
            )
        },
    )
}

@Composable
private fun playbackSettings(playback: Playback, onChange: (Playback) -> Unit): List<Setting> {
    val speeds = ((50..200 step 25) + playback.speedPercent).distinct().sorted()
    return listOf(
        choiceSetting(
            stringResource(R.string.subtitles),
            listOf(Choice(null, stringResource(R.string.off))) + Languages,
            playback.subtitles,
        ) { onChange(playback.copy(subtitles = it)) },
        choiceSetting(stringResource(R.string.audio), Languages, playback.audio) {
            onChange(playback.copy(audio = it))
        },
        choiceSetting(stringResource(R.string.quality), qualities(), playback.quality) {
            onChange(playback.copy(quality = it))
        },
        choiceSetting(
            stringResource(R.string.default_speed),
            speeds.map { Choice(it, speedLabel(it)) },
            playback.speedPercent,
        ) { onChange(playback.copy(speedPercent = it)) },
        switchSetting(stringResource(R.string.play_next), playback.playNext) {
            onChange(playback.copy(playNext = it))
        },
        switchSetting(stringResource(R.string.skip_intros), playback.skipIntros) {
            onChange(playback.copy(skipIntros = it))
        },
        choiceSetting(
            stringResource(R.string.skip_button),
            listOf(30, 60, 85, 90).map {
                Choice(
                    it,
                    stringResource(R.string.skip_seconds, it.toString())
                )
            },
            playback.skipButtonSeconds,
        ) { onChange(playback.copy(skipButtonSeconds = it)) },
    )
}

@Composable
private fun appearanceSettings(
    appearance: Appearance,
    onChange: (Appearance) -> Unit
): List<Setting> {
    val colour = stringResource(R.string.colour)
    return listOf(
        Setting(colour, stringResource(appearance.palette.label)) { onDismiss ->
            var mixing by remember { mutableStateOf(false) }
            if (mixing) {
                HuePanel(
                    appearance.hue,
                    onChange = { onChange(appearance.copy(hue = it)) },
                    onDismiss
                )
            } else {
                ChoicePanel(
                    colour,
                    Palette.entries.map {
                        Choice(
                            it,
                            stringResource(it.label)
                        ) { Swatch(appearance.copy(palette = it)) }
                    },
                    appearance.palette,
                    onSelect = {
                        onChange(appearance.copy(palette = it))
                        if (it == Palette.Custom) mixing = true else onDismiss()
                    },
                    onDismiss,
                )
            }
        },
        choiceSetting(
            stringResource(R.string.style),
            appearance.styles.map {
                Choice(
                    it,
                    stringResource(it.label)
                ) { Swatch(appearance.withStyle(it)) }
            },
            appearance.style,
        ) { onChange(appearance.withStyle(it)) },
        choiceSetting(
            stringResource(R.string.contrast),
            Contrast.entries.map { Choice(it, stringResource(it.label)) },
            appearance.contrast,
        ) { onChange(appearance.copy(contrast = it)) },
        choiceSetting(
            stringResource(R.string.theme),
            Theme.entries.map { Choice(it, stringResource(it.label)) },
            appearance.theme,
        ) { onChange(appearance.copy(theme = it)) },
        switchSetting(stringResource(R.string.title_colours), appearance.titleColours) {
            onChange(appearance.copy(titleColours = it))
        },
    )
}

@Composable
private fun qualities() = listOf(
    Choice(VideoQuality.Auto, stringResource(R.string.quality_auto)),
    Choice(VideoQuality.Uhd, "4K"),
    Choice(VideoQuality.FullHd, "1080p"),
    Choice(VideoQuality.Hd, "720p"),
    Choice(VideoQuality.Sd, "480p"),
)

/** A setting that opens a panel with [choices]. */
private fun <T> choiceSetting(
    label: String,
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
) = Setting(label, choices.find { it.value == selected }?.label.orEmpty()) { onDismiss ->
    ChoicePanel(
        label,
        choices,
        selected,
        onSelect = {
            onDismiss()
            onSelect(it)
        },
        onDismiss,
    )
}

/** A setting that is on or off. */
@Composable
private fun switchSetting(label: String, isOn: Boolean, onChange: (Boolean) -> Unit) =
    Setting(
        label,
        stringResource(if (isOn) R.string.on else R.string.off),
        onClick = { onChange(!isOn) })
