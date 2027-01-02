package dev.section.ui.tv.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

/** Remembers which control of a page has focus, and gives it back when the page is shown again. */
internal class FocusMemory(var key: String? = null) {
    var isRestored = false
}

@Composable
internal fun rememberFocusMemory(): FocusMemory =
    rememberSaveable(
        saver = Saver(
            { it.key.orEmpty() },
            { FocusMemory(it.ifEmpty { null }) })
    ) { FocusMemory() }

/** @param isFirst whether this control gets focus the first time the page is shown. */
@Composable
internal fun Modifier.remembered(
    memory: FocusMemory,
    key: String,
    isFirst: Boolean = false
): Modifier {
    val requester = remember { FocusRequester() }
    LaunchedEffect(memory, key, isFirst) {
        if (!memory.isRestored && (memory.key == key || (memory.key == null && isFirst))) {
            requester.requestFocus()
            memory.isRestored = true
            memory.key = key
        }
    }
    return focusRequester(requester)
        .onFocusChanged { if (it.hasFocus && memory.isRestored) memory.key = key }
}

/** Takes focus as soon as it is shown. */
@Composable
internal fun Modifier.focusedAtStart(): Modifier {
    val requester = remember { FocusRequester() }
    LaunchedEffect(Unit) { requester.requestFocus() }
    return focusRequester(requester)
}
