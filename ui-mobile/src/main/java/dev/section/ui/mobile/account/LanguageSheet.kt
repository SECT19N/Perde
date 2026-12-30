package dev.section.ui.mobile.account

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.intl.Locale
import dev.section.ui.mobile.R
import dev.section.ui.mobile.shell.ChoiceSheet
import dev.section.ui.mobile.shell.Languages

@Composable
internal fun LanguageSheet(onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    ChoiceSheet(
        title = stringResource(R.string.language),
        choices = Languages,
        selected = Locale.current.language,
        onSelect = { code ->
            onDismiss()
            onSelect(code)
        },
        onDismiss = onDismiss,
    )
}
