package dev.section.ui.mobile.shell

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Picks a whole number from [range]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StepSlider(value: Int, range: IntRange, label: String, onChange: (Int) -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val colors =
        SliderDefaults.colors(inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest)
    val state = remember(range) {
        SliderState(
            value.toFloat(),
            steps = range.last - range.first - 1,
            trackRange = range.first.toFloat()..range.last.toFloat(),
        )
    }
    state.value = value.toFloat()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Slider(
            state = state,
            onValueChange = { onChange(it.roundToInt()) },
            modifier = Modifier
                .height(56.dp)
                .semantics { contentDescription = label },
            interactionSource = interactions,
            thumb = {
                SliderDefaults.Thumb(interactions, colors = colors, thumbSize = DpSize(5.dp, 48.dp))
            },
            track = {
                SliderDefaults.Track(
                    it,
                    Modifier.height(28.dp),
                    colors = colors,
                    drawStopIndicator = null,
                    drawTick = { _, _ -> },
                    thumbTrackGapSize = 6.dp,
                    trackInsideCornerSize = 5.dp,
                )
            },
        )
    }
}
