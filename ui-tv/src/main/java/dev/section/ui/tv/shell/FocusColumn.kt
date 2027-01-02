package dev.section.ui.tv.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Rows that scroll to the one that has focus.
 *
 * @param firstTop where the first row is while it has focus.
 * @param top where the other rows are while they have focus.
 */
@Composable
internal fun FocusColumn(
    rows: List<@Composable () -> Unit>,
    focusedRow: Int,
    onFocusRow: (Int) -> Unit,
    firstTop: Dp,
    top: Dp,
) {
    val state = rememberLazyListState()
    val density = LocalDensity.current
    LaunchedEffect(focusedRow) {
        val offset = if (focusedRow == 0) 0 else with(density) { (firstTop - top).roundToPx() }
        state.animateScrollToItem(focusedRow, offset)
    }
    KeepScroll {
        LazyColumn(
            Modifier.fillMaxSize(),
            state,
            contentPadding = PaddingValues(top = firstTop, bottom = 400.dp),
        ) {
            itemsIndexed(rows) { i, row ->
                Box(Modifier.onFocusChanged { if (it.hasFocus) onFocusRow(i) }) { row() }
            }
        }
    }
}
