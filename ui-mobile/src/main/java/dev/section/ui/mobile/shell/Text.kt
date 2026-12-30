package dev.section.ui.mobile.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.ui.mobile.R
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

/** Text cut to [lines] lines, with a "See more" button when it is longer. */
@Composable
internal fun LongText(text: String, lines: Int = 3) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var isLong by remember { mutableStateOf(false) }
    Column {
        Text(
            text,
            Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 26.sp,
                textDirection = TextDirection.Content
            ),
            maxLines = if (expanded) Int.MAX_VALUE else lines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) isLong = it.hasVisualOverflow },
        )
        if (isLong) {
            Text(
                stringResource(if (expanded) R.string.see_less else R.string.see_more),
                Modifier
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            )
        }
    }
}

@Composable
internal fun Chip(text: String, onClick: () -> Unit) {
    Text(
        text,
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

/** A list of labels with their values. Empty values are left out. */
@Composable
internal fun LabelledValues(vararg values: Pair<Int, String?>) {
    val shown = values.filterNot { (_, value) -> value.isNullOrEmpty() }
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        shown.forEachIndexed { i, (label, value) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainer,
                        listShape(i, shown.size)
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    stringResource(label),
                    Modifier.width(96.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    value.orEmpty(),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

/** Writes a date such as "2024-02-27" the way [locale] does. */
internal fun formatDate(date: String, locale: Locale): String = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).parse(date)
        ?.let { DateFormat.getDateInstance(DateFormat.LONG, locale).format(it) } ?: date
} catch (_: ParseException) {
    date
}

/** Returns a function that opens a link, or does nothing when no app can. */
@Composable
internal fun rememberLinkOpener(): (String) -> Unit {
    val handler = LocalUriHandler.current
    return { link ->
        try {
            handler.openUri(link)
        } catch (_: IllegalArgumentException) {
        }
    }
}
