package dev.section.ui.mobile.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.section.ui.mobile.R
import dev.section.ui.mobile.theme.hueColor
import kotlin.math.roundToInt

private val Hues = List(13) { hueColor(it * 30 % 360) }
private val HueThumbWidth = 17.dp

/** Picks a [hue] from 0 to 359. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HueSlider(hue: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.my_colour)
    val colors = MaterialTheme.colorScheme
    val state = remember { SliderState(hue.toFloat(), trackRange = 0f..359f) }
    state.value = hue.toFloat()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Slider(
            state = state,
            onValueChange = { onChange(it.roundToInt()) },
            modifier = modifier
                .height(56.dp)
                .semantics { contentDescription = label },
            thumb = {
                Box(
                    Modifier
                        .size(HueThumbWidth, 48.dp)
                        .background(colors.background)
                        .padding(horizontal = 6.dp)
                        .background(colors.onBackground),
                )
            },
            track = {
                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .drawBehind {
                            val inset = HueThumbWidth.toPx() / 2
                            drawRoundRect(
                                Brush.horizontalGradient(Hues),
                                topLeft = Offset(-inset, 0f),
                                size = size.copy(width = size.width + inset * 2),
                                cornerRadius = CornerRadius(size.height / 2),
                            )
                        },
                )
            },
        )
    }
}
