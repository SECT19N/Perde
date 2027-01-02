package dev.section.ui.tv.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.section.domain.profile.Appearance
import dev.section.ui.common.R
import dev.section.ui.common.hueColor
import dev.section.ui.common.rememberColorScheme
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.SidePanel
import dev.section.ui.tv.shell.focusedAtStart
import dev.section.ui.tv.theme.colors

private const val HueStep = 10

/** The main colours that [appearance] gives the app. */
@Composable
internal fun Swatch(appearance: Appearance) {
    val scheme = rememberColorScheme(appearance, initial = colors)
    Row(
        Modifier
            .background(colors.surface, CircleShape)
            .padding(2.dp)
            .size(76.dp, 26.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        listOf(
            Triple(scheme.primary, 2f, RoundedCornerShape(topStart = 13.dp, bottomStart = 13.dp)),
            Triple(scheme.secondaryContainer, 1f, RoundedCornerShape(0.dp)),
            Triple(scheme.tertiary, 1f, RoundedCornerShape(topEnd = 13.dp, bottomEnd = 13.dp)),
        ).forEach { (color, weight, shape) ->
            Box(
                Modifier
                    .weight(weight)
                    .fillMaxHeight()
                    .background(color, shape),
            )
        }
    }
}

/** A panel for changing the hue with left and right. */
@Composable
internal fun HuePanel(hue: Int, onChange: (Int) -> Unit, onDismiss: () -> Unit) {
    val name = stringResource(R.string.my_colour)
    val hues = remember { Brush.horizontalGradient((0..360 step 30).map { hueColor(it % 360) }) }
    SidePanel(name, onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            FocusSurface(
                onDismiss,
                Modifier
                    .padding(8.dp)
                    .focusedAtStart()
                    .onKeyEvent {
                        val change = when (it.key) {
                            Key.DirectionRight -> HueStep
                            Key.DirectionLeft -> -HueStep
                            else -> return@onKeyEvent false
                        }
                        if (it.type == KeyEventType.KeyDown) onChange((hue + change).mod(360))
                        true
                    }
                    .semantics {
                        contentDescription = name
                        progressBarRangeInfo = ProgressBarRangeInfo(hue.toFloat(), 0f..359f)
                    }
                    .fillMaxWidth()
                    .height(52.dp),
                radius = 26.dp,
                focusedRadius = 26.dp,
            ) {
                Box(
                    Modifier
                        .matchParentSize()
                        .background(hues),
                )
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (260 * hue / 360).dp + 4.dp)
                        .size(36.dp)
                        .background(colors.surface, CircleShape)
                        .padding(5.dp)
                        .background(hueColor(hue), CircleShape),
                )
            }
        }
    }
}
