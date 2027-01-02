package dev.section.ui.tv.shell

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import kotlinx.coroutines.launch

/** A panel with a long [text] that up and down scroll. */
@Composable
internal fun TextPanel(title: String, text: String, onDismiss: () -> Unit) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val step = with(LocalDensity.current) { 200.dp.toPx() }
    SidePanel(title, onDismiss) {
        Text(
            text,
            Modifier
                .focusedAtStart()
                .onKeyEvent {
                    val distance = when (it.key) {
                        Key.DirectionDown -> step
                        Key.DirectionUp -> -step
                        else -> return@onKeyEvent false
                    }
                    if (it.type == KeyEventType.KeyDown) scope.launch {
                        scroll.animateScrollBy(
                            distance
                        )
                    }
                    true
                }
                .focusable()
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(8.dp),
            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
        )
    }
}
