package dev.section.ui.tv.search

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.ui.common.R
import dev.section.ui.tv.shell.FocusMemory
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.remembered
import dev.section.ui.tv.theme.colors

private const val Digits = "0123456789"
private const val Latin = "abcdefghijklmnopqrstuvwxyz$Digits"
private const val Kurdish = "ابپتجچحخدرڕزژسشعغفڤقکگلڵمنوۆهەیێئ$Digits"
private const val Arabic = "ابتثجحخدذرزسشصضطظعغفقكلمنهويءةىأ$Digits"

/** A field with keys under it. People whose language isn't English can switch to Latin letters. */
@Composable
internal fun KeyGrid(
    text: String,
    hint: String,
    memory: FocusMemory,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ownLetters = when (Locale.current.language) {
        "ckb" -> Kurdish
        "ar" -> Arabic
        else -> Latin
    }
    var isLatin by rememberSaveable { mutableStateOf(false) }
    val rows = (if (isLatin) Latin else ownLetters).toList().chunked(6)
    val keyHeight = if (rows.size > 6) 36.dp else 44.dp
    Column(
        modifier
            .width(294.dp)
            .focusRestorer()
            .focusGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Field(text, hint)
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { letter ->
                    Key(
                        letter.toString(),
                        onClick = { onChange(text + letter) },
                        Modifier
                            .weight(1f)
                            .height(keyHeight)
                            .remembered(memory, "key $letter", isFirst = letter == rows[0][0]),
                    )
                }
                repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val wide = Modifier
                .weight(1f)
                .height(keyHeight)
            val color = colors.surfaceContainerHigh
            if (ownLetters != Latin) {
                Key(
                    if (isLatin) ownLetters.take(3) else "abc",
                    onClick = { isLatin = !isLatin },
                    wide,
                    color
                )
            }
            Key(
                "␣",
                onClick = { if (text.isNotEmpty()) onChange("$text ") },
                wide,
                color,
                stringResource(R.string.space)
            )
            Key(
                "⌫",
                onClick = { onChange(text.dropLast(1)) },
                wide,
                color,
                stringResource(R.string.delete)
            )
            Key(stringResource(R.string.clear), onClick = { onChange("") }, wide, color)
        }
    }
}

@Composable
private fun Field(text: String, hint: String) {
    Box(
        Modifier
            .padding(bottom = 6.dp)
            .fillMaxWidth()
            .height(60.dp)
            .background(colors.surfaceContainerHigh, RoundedCornerShape(30.dp))
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text.ifEmpty { hint },
            color = if (text.isEmpty()) colors.onSurfaceVariant else colors.onSurface,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = if (text.isEmpty()) TextOverflow.Ellipsis else TextOverflow.StartEllipsis,
        )
    }
}

@Composable
private fun Key(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    color: Color = colors.surfaceContainer,
    description: String = label,
) {
    FocusSurface(
        onClick,
        modifier.semantics { contentDescription = description },
        radius = 12.dp,
        focusedRadius = 22.dp,
        color = color,
        focusedColor = colors.primary,
        focusedContentColor = colors.onPrimary,
        outlined = false,
    ) {
        Text(
            label,
            Modifier.align(Alignment.Center),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}
