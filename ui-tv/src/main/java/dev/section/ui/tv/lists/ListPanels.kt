package dev.section.ui.tv.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.section.domain.catalog.Title
import dev.section.domain.profile.Profile
import dev.section.domain.profile.SavedList
import dev.section.ui.common.R
import dev.section.ui.common.label
import dev.section.ui.tv.shell.PanelRow
import dev.section.ui.tv.shell.ScrollWithMargin
import dev.section.ui.tv.shell.SidePanel
import dev.section.ui.tv.shell.focusedAtStart
import java.util.UUID

/** A panel for choosing which lists [title] is in. */
@Composable
internal fun SavePanel(
    title: Title,
    profile: Profile,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by remember { mutableStateOf(false) }
    if (creating) {
        NewListPage(onUpdate, onDismiss, listOf(title))
        return
    }
    SidePanel(stringResource(R.string.save_to), onDismiss) {
        ScrollWithMargin(56.dp) {
            LazyColumn(
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(profile.lists) { i, list ->
                    PanelRow(
                        list.label,
                        isSelected = title in list,
                        onClick = { onUpdate { it.save(list.toggle(title)) } },
                        modifier = if (i == 0) Modifier.focusedAtStart() else Modifier,
                    )
                }
                item {
                    PanelRow(
                        stringResource(R.string.new_list),
                        isSelected = false,
                        onClick = { creating = true })
                }
            }
        }
    }
}

/** A page for creating a list that starts with [titles]. */
@Composable
internal fun NewListPage(
    onUpdate: ((Profile) -> Profile) -> Unit,
    onDismiss: () -> Unit,
    titles: List<Title> = emptyList(),
) {
    NamePage(
        stringResource(R.string.new_list),
        stringResource(R.string.create),
        onSave = { name ->
            onUpdate { it.save(SavedList(UUID.randomUUID().toString(), name, titles)) }
            onDismiss()
        },
        onDismiss = onDismiss,
    )
}

/** A panel for renaming [list]. It can be deleted when [onDelete] is set. */
@Composable
internal fun EditListPanel(
    list: SavedList,
    onSave: (SavedList) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var renaming by remember { mutableStateOf(false) }
    if (renaming) {
        NamePage(
            stringResource(R.string.rename),
            stringResource(R.string.done),
            onSave = { onSave(list.copy(name = it)) },
            onDismiss = onDismiss,
            name = list.label,
        )
        return
    }
    SidePanel(list.label, onDismiss) {
        LazyColumn(
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                PanelRow(
                    stringResource(R.string.rename),
                    isSelected = false,
                    onClick = { renaming = true },
                    Modifier.focusedAtStart(),
                )
            }
            if (onDelete != null) {
                item {
                    PanelRow(
                        stringResource(R.string.delete_list),
                        isSelected = false,
                        onDelete
                    )
                }
            }
        }
    }
}
