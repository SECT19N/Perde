package dev.section.ui.mobile.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.section.domain.profile.Playback
import dev.section.domain.profile.Profile
import dev.section.domain.profile.ProfileColour
import dev.section.domain.profile.ProfileShape
import dev.section.ui.mobile.R
import dev.section.ui.mobile.shell.NameField
import dev.section.ui.mobile.shell.PerdeSheet
import dev.section.ui.mobile.shell.ProfileBadge
import dev.section.ui.mobile.shell.SheetButton
import dev.section.ui.mobile.shell.background
import dev.section.ui.mobile.shell.content
import dev.section.ui.mobile.shell.drawable
import java.util.UUID
import dev.section.designsystem.R as DesignR

/**
 * A sheet for creating a profile.
 *
 * @param count how many profiles there are already.
 */
@Composable
internal fun NewProfileSheet(count: Int, onCreate: (Profile) -> Unit, onDismiss: () -> Unit) {
    val language = Locale.current.language
    val draft = remember {
        Profile(
            id = UUID.randomUUID().toString(),
            name = "",
            language = language,
            shape = ProfileShape.entries[count % ProfileShape.entries.size],
            colour = ProfileColour.entries[(count + 3) % ProfileColour.entries.size],
            playback = Playback(subtitles = language),
        )
    }
    ProfileSheet(
        title = stringResource(R.string.add_profile),
        profile = draft,
        saveLabel = stringResource(R.string.create),
        onSave = onCreate,
        onDelete = null,
        onDismiss = onDismiss,
    )
}

/** A sheet for changing [profile]. It can be deleted when [onDelete] is set. */
@Composable
internal fun EditProfileSheet(
    profile: Profile,
    onSave: (Profile) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    ProfileSheet(
        title = stringResource(R.string.edit_profile),
        profile = profile,
        saveLabel = stringResource(R.string.save),
        onSave = onSave,
        onDelete = onDelete,
        onDismiss = onDismiss,
    )
}

@Composable
private fun ProfileSheet(
    title: String,
    profile: Profile,
    saveLabel: String,
    onSave: (Profile) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(profile) }
    PerdeSheet(title, onDismiss) {
        ProfileBadge(
            draft,
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 18.dp),
            size = 104.dp,
        )
        NameField(stringResource(R.string.name), draft.name, onChange = { draft = draft.copy(name = it) })
        OptionRow(
            ProfileShape.entries,
            selected = draft.shape,
            label = stringResource(R.string.shape),
            selectedRadius = 22.dp,
            color = { if (it == draft.shape) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest },
            onSelect = { draft = draft.copy(shape = it) },
            Modifier.padding(top = 12.dp),
        ) { shape ->
            Icon(
                painterResource(shape.drawable),
                contentDescription = null,
                Modifier.size(34.dp),
                tint = if (shape == draft.shape) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            )
        }
        OptionRow(
            ProfileColour.entries,
            selected = draft.colour,
            label = stringResource(R.string.colour),
            selectedRadius = 30.dp,
            color = { it.background },
            onSelect = { draft = draft.copy(colour = it) },
            Modifier.padding(top = 4.dp),
        ) { colour ->
            if (colour == draft.colour) {
                Icon(
                    painterResource(DesignR.drawable.ic_check),
                    contentDescription = null,
                    Modifier.size(26.dp),
                    tint = colour.content,
                )
            }
        }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onDelete != null) {
                SheetButton(
                    stringResource(R.string.delete_profile),
                    MaterialTheme.colorScheme.surfaceContainerHighest,
                    MaterialTheme.colorScheme.error,
                    onDelete,
                )
            }
            SheetButton(
                saveLabel,
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.onPrimary,
                onClick = { onSave(draft.copy(name = draft.name.trim())) },
                enabled = draft.name.isNotBlank(),
            )
        }
    }
}

/** A row for picking one of [options], with [content] drawn on each. */
@Composable
private fun <T> OptionRow(
    options: List<T>,
    selected: T,
    label: String,
    selectedRadius: Dp,
    color: @Composable (T) -> Color,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(T) -> Unit,
) {
    Row(modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEachIndexed { i, option ->
            val start = if (i == 0) 22.dp else 8.dp
            val end = if (i == options.lastIndex) 22.dp else 8.dp
            val shape =
                if (option == selected) RoundedCornerShape(selectedRadius) else RoundedCornerShape(
                    start,
                    end,
                    end,
                    start
                )
            Box(
                Modifier
                    .weight(1f)
                    .height(60.dp)
                    .clip(shape)
                    .background(color(option))
                    .selectable(option == selected, role = Role.RadioButton) { onSelect(option) }
                    .semantics { contentDescription = "$label ${i + 1}" },
                contentAlignment = Alignment.Center,
            ) { content(option) }
        }
    }
}
