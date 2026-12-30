package dev.section.ui.mobile.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.catalog.Title
import dev.section.domain.profile.Profile
import dev.section.domain.profile.SavedList
import dev.section.ui.mobile.R
import dev.section.ui.mobile.shell.NameField
import dev.section.ui.mobile.shell.PerdeSheet
import dev.section.ui.mobile.shell.SheetButton
import dev.section.ui.mobile.shell.content
import dev.section.ui.mobile.shell.drawable
import dev.section.ui.mobile.theme.colorScheme
import dev.section.ui.mobile.theme.label
import dev.section.designsystem.R as DesignR
import java.util.UUID

internal val SavedList.label
    @Composable get() = name.ifEmpty { stringResource(R.string.watch_later) }

/** A sheet for choosing which lists [title] is in. */
@Composable
internal fun SaveSheet(
    title: Title,
    profile: Profile,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by remember { mutableStateOf(false) }
    if (creating) {
        NewListSheet(onUpdate, onDismiss, listOf(title))
        return
    }
    PerdeSheet(stringResource(R.string.save_to), onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            profile.lists.forEach { list ->
                ListChoice(list, title in list) { onUpdate { it.save(list.toggle(title)) } }
            }
        }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SheetButton(
                stringResource(R.string.new_list),
                MaterialTheme.colorScheme.surfaceContainerHighest,
                MaterialTheme.colorScheme.onSurface,
                onClick = { creating = true },
            )
            SheetButton(
                stringResource(R.string.done),
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.onPrimary,
                onDismiss,
            )
        }
    }
}

@Composable
private fun ListChoice(list: SavedList, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.onPrimary else colors.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (selected) 28.dp else 10.dp))
            .background(if (selected) colors.primary else colors.surfaceContainerHighest)
            .toggleable(selected, role = Role.Checkbox) { onClick() }
            .heightIn(min = 56.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            list.label,
            Modifier.weight(1f),
            color = content,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
        )
        Text(list.titles.size.toString(), color = content, style = MaterialTheme.typography.bodyMedium)
        if (selected) {
            Icon(painterResource(DesignR.drawable.ic_check), contentDescription = null, tint = content)
        }
    }
}

/** A sheet for creating a list that starts with [titles]. */
@Composable
internal fun NewListSheet(
    onUpdate: ((Profile) -> Profile) -> Unit,
    onDismiss: () -> Unit,
    titles: List<Title> = emptyList(),
) {
    ListNameSheet(
        stringResource(R.string.new_list),
        stringResource(R.string.create),
        onSave = { name ->
            onUpdate { it.save(SavedList(UUID.randomUUID().toString(), name, titles)) }
            onDismiss()
        },
        onDismiss = onDismiss,
    )
}

/** A sheet for typing the name of a list. */
@Composable
internal fun ListNameSheet(
    title: String,
    saveLabel: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
    name: String = "",
) {
    var draft by remember { mutableStateOf(name) }
    PerdeSheet(title, onDismiss) {
        NameField(stringResource(R.string.list_name), draft, onChange = { draft = it })
        Row(Modifier.padding(top = 12.dp)) {
            SheetButton(
                saveLabel,
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.onPrimary,
                onClick = { onSave(draft.trim()) },
                enabled = draft.isNotBlank(),
            )
        }
    }
}
