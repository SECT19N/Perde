package dev.section.ui.mobile.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.profile.Profile
import dev.section.domain.profile.SavedList
import dev.section.ui.mobile.R
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.DetailPage
import dev.section.ui.mobile.shell.PageHeader
import dev.section.ui.mobile.shell.PerdeSheet
import dev.section.ui.mobile.shell.SheetButton
import dev.section.ui.mobile.shell.drawable
import dev.section.ui.mobile.shell.gridShape
import dev.section.ui.mobile.shell.posterGrid
import dev.section.ui.mobile.theme.colorScheme
import dev.section.ui.mobile.theme.label
import dev.section.designsystem.R as DesignR

@Composable
internal fun MyListsPage(
    lists: List<SavedList>,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
) {
    DetailPage(stringResource(R.string.my_lists), onBack) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val cards = listOf(null) + lists
            cards.chunked(2).forEachIndexed { row, pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    pair.forEachIndexed { column, list ->
                        val modifier = Modifier
                            .weight(1f)
                            .height(176.dp)
                            .clip(gridShape(row * 2 + column, cards.size, 2))
                        if (list == null) {
                            NewListCard(onUpdate, modifier)
                        } else {
                            ListCard(list, modifier) { onOpen(Route.MyList(list.id)) }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/** The titles in one list. */
@Composable
internal fun MyListPage(
    id: String,
    profile: Profile,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
) {
    val list = profile.lists.find { it.id == id } ?: return
    var editing by remember { mutableStateOf(false) }
    if (editing) {
        EditListSheet(
            list,
            onSave = { changed ->
                editing = false
                onUpdate { it.save(changed) }
            },
            onDelete = {
                editing = false
                onBack()
                onUpdate { it.removeList(id) }
            }.takeIf { profile.lists.size > 1 },
            onDismiss = { editing = false },
        )
    }
    LazyColumn(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        item {
            PageHeader(list.label, onBack) {
                IconButton(onClick = { editing = true }) {
                    Icon(painterResource(DesignR.drawable.ic_more), stringResource(R.string.more))
                }
            }
        }
        if (list.titles.isEmpty()) item { EmptyList(onSearch = { onOpen(Route.Search) }) }
        posterGrid(list.titles, profile.appearance.postersPerRow) { onOpen(Route.Details(it)) }
    }
}

/** A sheet for renaming [list]. It can be deleted when [onDelete] is set. */
@Composable
private fun EditListSheet(
    list: SavedList,
    onSave: (SavedList) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var renaming by remember { mutableStateOf(false) }
    if (renaming) {
        ListNameSheet(
            stringResource(R.string.rename),
            stringResource(R.string.done),
            onSave = { onSave(list.copy(name = it)) },
            onDismiss = onDismiss,
            name = list.label,
        )
        return
    }
    PerdeSheet(list.label, onDismiss) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (onDelete != null) {
                SheetButton(
                    stringResource(R.string.delete_list),
                    MaterialTheme.colorScheme.surfaceContainerHighest,
                    MaterialTheme.colorScheme.error,
                    onDelete,
                )
            }
            SheetButton(
                stringResource(R.string.rename),
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.onPrimary,
                onClick = { renaming = true },
            )
        }
    }
}

@Composable
private fun EmptyList(onSearch: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 60.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(DesignR.drawable.ic_bookmark),
            contentDescription = null,
            Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(
            stringResource(R.string.empty_list),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
        )
        Button(onSearch, Modifier.height(56.dp)) {
            Text(stringResource(R.string.search), style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
        }
    }
}
