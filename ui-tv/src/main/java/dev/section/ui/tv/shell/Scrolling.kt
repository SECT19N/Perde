package dev.section.ui.tv.shell

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Scrolls only as far as needed to keep the focused control [margin] away from the edges. */
@Composable
internal fun ScrollWithMargin(margin: Dp, content: @Composable () -> Unit) =
    ScrollBy(margin, content) { offset, size, container, edge ->
        when {
            offset < edge -> offset - edge
            offset + size > container - edge -> offset + size - container + edge
            else -> 0f
        }
    }

/** Doesn't scroll when focus moves. */
@Composable
internal fun KeepScroll(content: @Composable () -> Unit) =
    ScrollBy(0.dp, content) { _, _, _, _ -> 0f }

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ScrollBy(
    space: Dp,
    content: @Composable () -> Unit,
    distance: (offset: Float, size: Float, container: Float, edge: Float) -> Float,
) {
    val edge = with(LocalDensity.current) { space.toPx() }
    val spec = remember(edge) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float) =
                distance(offset, size, containerSize, edge)
        }
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides spec, content = content)
}
