package dev.section.ui.mobile.playback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.ui.mobile.R
import dev.section.ui.mobile.shell.PerdeSheet
import dev.section.ui.mobile.shell.StepSlider

private const val STEP = 5
private val Presets = listOf(50, 100, 125, 150, 200)

/** Formats a speed, such as 125 as "1.25x". */
internal fun speedLabel(percent: Int) = "${(percent / 100f).toString().removeSuffix(".0")}x"

/** Picks a speed from 0.25x to 3x. */
@Composable
internal fun SpeedSheet(percent: Int, onChange: (Int) -> Unit, onDismiss: () -> Unit) {
    val title = stringResource(R.string.default_speed)
    PerdeSheet(title, onDismiss) {
        Text(
            speedLabel(percent),
            Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 76.sp,
                lineHeight = 80.sp
            ),
        )
        StepSlider(percent / STEP, 25 / STEP..300 / STEP, title) { onChange(it * STEP) }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                Modifier.padding(top = 8.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Presets.forEach { preset ->
                    Preset(preset, preset == percent, Modifier.weight(1f)) { onChange(preset) }
                }
            }
        }
    }
}

@Composable
private fun Preset(percent: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(if (selected) 24.dp else 10.dp))
            .background(if (selected) colors.primary else colors.surfaceContainerHighest)
            .selectable(selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            speedLabel(percent),
            color = if (selected) colors.onPrimary else colors.onSurface,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
