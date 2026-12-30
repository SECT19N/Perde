package dev.section.ui.mobile.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.profile.Appearance
import dev.section.domain.profile.Contrast
import dev.section.domain.profile.Palette
import dev.section.domain.profile.Theme
import dev.section.ui.mobile.R
import dev.section.ui.mobile.shell.Choice
import dev.section.ui.mobile.shell.DetailPage
import dev.section.ui.mobile.shell.Setting
import dev.section.ui.mobile.shell.SettingGroup
import dev.section.ui.mobile.shell.StepSlider
import dev.section.ui.mobile.shell.choiceSetting
import dev.section.ui.mobile.theme.PerdeMobileTheme
import dev.section.ui.mobile.theme.label
import dev.section.designsystem.R as DesignR

@Composable
internal fun AppearancePage(
    appearance: Appearance,
    onChange: (Appearance) -> Unit,
    onBack: () -> Unit
) {
    DetailPage(stringResource(R.string.appearance), onBack) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp)) {
            SectionTitle(stringResource(R.string.colour), Modifier.padding(bottom = 12.dp))
            PaletteGrid(appearance, onSelect = { onChange(appearance.copy(palette = it)) })
            HueSlider(
                hue = if (appearance.palette == Palette.Custom) appearance.hue else 210,
                onChange = { onChange(appearance.copy(palette = Palette.Custom, hue = it)) },
                Modifier.padding(top = 12.dp),
            )
            SectionTitle(stringResource(R.string.style), Modifier.padding(vertical = 12.dp))
            StyleGrid(appearance, onSelect = { onChange(appearance.withStyle(it)) })
        }
        ColourSettings(appearance, onChange)
        ToolbarSettings(appearance, onChange)
        PostersPerRow(appearance.postersPerRow) { onChange(appearance.copy(postersPerRow = it)) }
    }
}

@Composable
private fun ColourSettings(appearance: Appearance, onChange: (Appearance) -> Unit) {
    SettingGroup(
        choiceSetting(
            DesignR.drawable.ic_contrast,
            stringResource(R.string.contrast),
            Contrast.entries.map { Choice(it, stringResource(it.label)) },
            appearance.contrast,
            onSelect = { onChange(appearance.copy(contrast = it)) },
        ),
        choiceSetting(
            DesignR.drawable.ic_theme,
            stringResource(R.string.theme),
            Theme.entries.map { Choice(it, stringResource(it.label)) },
            appearance.theme,
            onSelect = { onChange(appearance.copy(theme = it)) },
        ),
        Setting(
            DesignR.drawable.ic_colors,
            stringResource(R.string.title_colours),
            checked = appearance.titleColours,
            onClick = { onChange(appearance.copy(titleColours = !appearance.titleColours)) },
        ),
    )
}

@Composable
private fun ToolbarSettings(appearance: Appearance, onChange: (Appearance) -> Unit) {
    val floating = Setting(
        DesignR.drawable.ic_toolbar,
        stringResource(R.string.floating_toolbar),
        checked = appearance.floatingToolbar,
        onClick = { onChange(appearance.copy(floatingToolbar = !appearance.floatingToolbar)) },
    )
    val hide = Setting(
        DesignR.drawable.ic_hide_toolbar,
        stringResource(R.string.hide_toolbar),
        checked = appearance.hideToolbar,
        onClick = { onChange(appearance.copy(hideToolbar = !appearance.hideToolbar)) },
    )
    if (appearance.floatingToolbar) SettingGroup(floating, hide) else SettingGroup(floating)
}

@Composable
private fun PostersPerRow(count: Int, onChange: (Int) -> Unit) {
    val label = stringResource(R.string.posters_per_row)
    Column(
        Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 40.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(28.dp))
            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            val style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
            Text(label, style = style)
            Text(count.toString(), style = style)
        }
        StepSlider(count, 2..4, label, onChange)
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier
            .padding(horizontal = 2.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

@Preview(widthDp = 412, heightDp = 1250)
@Composable
private fun AppearancePagePreview() {
    PerdeMobileTheme {
        AppearancePage(Appearance(), onChange = {}, onBack = {})
    }
}
