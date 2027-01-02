package dev.section.ui.tv.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.profile.Profile
import dev.section.domain.profile.ProfileColour
import dev.section.domain.profile.ProfileShape
import dev.section.ui.common.R
import dev.section.ui.common.background
import dev.section.ui.common.content
import dev.section.ui.common.drawable
import dev.section.ui.common.newProfile
import dev.section.ui.tv.lists.capitalised
import dev.section.ui.tv.search.KeyGrid
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.Overlay
import dev.section.ui.tv.shell.ProfileBadge
import dev.section.ui.tv.shell.TvButton
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.theme.colors
import dev.section.designsystem.R as DesignR

/**
 * Covers the page with a form for creating a profile.
 *
 * @param count how many profiles there are already.
 */
@Composable
internal fun NewProfileEditor(count: Int, onCreate: (Profile) -> Unit, onDismiss: () -> Unit) {
    val language = Locale.current.language
    ProfileEditor(
        stringResource(R.string.add_profile),
        remember { newProfile(count, language) },
        stringResource(R.string.create),
        onCreate,
        onDelete = null,
        onDismiss,
    )
}

/** Covers the page with a form for changing [profile]. It can be deleted when [onDelete] is set. */
@Composable
internal fun ProfileEditor(
    title: String,
    profile: Profile,
    saveLabel: String,
    onSave: (Profile) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(profile) }
    Overlay(onDismiss, colors.background) {
        Row(
            Modifier.padding(start = 64.dp, top = 27.dp),
            horizontalArrangement = Arrangement.spacedBy(64.dp)
        ) {
            KeyGrid(
                draft.name,
                stringResource(R.string.name),
                rememberFocusMemory(),
                onChange = { draft = draft.copy(name = it.capitalised()) },
            )
            Column(Modifier.width(440.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(
                    Modifier.height(110.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileBadge(draft, 100.dp)
                    Text(title, style = MaterialTheme.typography.headlineMedium)
                }
                Options(
                    ProfileShape.entries,
                    draft.shape,
                    stringResource(R.string.shape),
                    color = { if (it == draft.shape) colors.primary else colors.surfaceContainerHigh },
                    onSelect = { draft = draft.copy(shape = it) },
                ) { shape ->
                    Icon(
                        painterResource(shape.drawable),
                        contentDescription = null,
                        Modifier
                            .align(Alignment.Center)
                            .size(34.dp),
                        tint = if (shape == draft.shape) colors.onPrimary else colors.onSurface,
                    )
                }
                Options(
                    ProfileColour.entries,
                    draft.colour,
                    stringResource(R.string.colour),
                    color = { it.background },
                    onSelect = { draft = draft.copy(colour = it) },
                ) { colour ->
                    if (colour == draft.colour) {
                        Icon(
                            painterResource(DesignR.drawable.ic_check),
                            contentDescription = null,
                            Modifier.align(Alignment.Center),
                            tint = colour.content,
                        )
                    }
                }
                Row(
                    Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TvButton(
                        saveLabel,
                        onClick = { onSave(draft.copy(name = draft.name.trim())) },
                        enabled = draft.name.isNotBlank(),
                    )
                    if (onDelete != null) {
                        TvButton(
                            stringResource(R.string.delete_profile),
                            onDelete,
                            color = colors.surfaceContainerHigh,
                            contentColor = colors.error,
                        )
                    }
                }
            }
        }
    }
}

/** A row for picking one of [options], with [content] drawn on each. */
@Composable
private fun <T> Options(
    options: List<T>,
    current: T,
    label: String,
    color: @Composable (T) -> Color,
    onSelect: (T) -> Unit,
    content: @Composable BoxScope.(T) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        options.forEachIndexed { i, option ->
            FocusSurface(
                onClick = { onSelect(option) },
                Modifier
                    .size(60.dp)
                    .semantics {
                        contentDescription = "$label ${i + 1}"
                        selected = option == current
                    },
                radius = if (option == current) 30.dp else 16.dp,
                focusedRadius = 30.dp,
                color = color(option),
            ) { content(option) }
        }
    }
}
