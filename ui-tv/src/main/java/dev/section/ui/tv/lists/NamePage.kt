package dev.section.ui.tv.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.ui.common.R
import dev.section.ui.tv.search.KeyGrid
import dev.section.ui.tv.shell.Overlay
import dev.section.ui.tv.shell.TvButton
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.theme.colors

/** Covers the page with keys for typing the name of a list. */
@Composable
internal fun NamePage(
    title: String,
    saveLabel: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
    name: String = "",
) {
    var draft by rememberSaveable { mutableStateOf(name) }
    Overlay(onDismiss, colors.background) {
        Row(
            Modifier.padding(start = 132.dp, top = 27.dp),
            horizontalArrangement = Arrangement.spacedBy(60.dp)
        ) {
            KeyGrid(
                draft,
                stringResource(R.string.list_name),
                rememberFocusMemory(),
                onChange = { draft = it.capitalised() },
            )
            Column(Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(28.dp)) {
                Text(title, style = MaterialTheme.typography.headlineLarge)
                TvButton(
                    saveLabel,
                    onClick = { onSave(draft.trim()) },
                    enabled = draft.isNotBlank()
                )
            }
        }
    }
}

internal fun String.capitalised() = replaceFirstChar(Char::uppercaseChar)
