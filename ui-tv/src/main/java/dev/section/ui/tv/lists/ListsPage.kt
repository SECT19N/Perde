package dev.section.ui.tv.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.profile.Profile
import dev.section.ui.common.R
import dev.section.ui.common.label
import dev.section.ui.tv.browse.Picker
import dev.section.ui.tv.browse.TitleGrid
import dev.section.ui.tv.browse.key
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.Choice
import dev.section.ui.tv.shell.HeaderButton
import dev.section.ui.tv.shell.PageHeader
import dev.section.ui.tv.shell.TvButton
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.shell.remembered
import dev.section.ui.tv.theme.colors
import dev.section.designsystem.R as DesignR

/** The saved titles, from every list or from one. */
@Composable
internal fun ListsPage(
    initialId: String?,
    profile: Profile,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (TvRoute) -> Unit,
) {
    var id by rememberSaveable { mutableStateOf(initialId) }
    val list = profile.lists.find { it.id == id }
    val titles = list?.titles ?: profile.lists.flatMap { it.titles }.distinctBy { it.key }
    val memory = rememberFocusMemory()
    if (!memory.isRestored && titles.none { it.key == memory.key }) memory.key = null
    var creating by remember { mutableStateOf(false) }
    if (creating) NewListPage(onUpdate, onDismiss = { creating = false })
    var editing by remember { mutableStateOf(false) }
    if (editing && list != null) {
        EditListPanel(
            list,
            onSave = { changed ->
                editing = false
                onUpdate { it.save(changed) }
            },
            onDelete = {
                editing = false
                id = null
                onUpdate { it.removeList(list.id) }
            }.takeIf { profile.lists.size > 1 },
            onDismiss = { editing = false },
        )
    }
    Column {
        PageHeader(stringResource(R.string.my_lists)) {
            Picker(
                stringResource(R.string.my_lists),
                listOf(Choice(null, stringResource(R.string.all_lists))) +
                        profile.lists.map { Choice(it.id, it.label) },
                list?.id,
                onSelect = { id = it },
            )
            if (list != null) {
                HeaderButton(
                    stringResource(R.string.more),
                    onClick = { editing = true },
                    icon = DesignR.drawable.ic_edit,
                )
            }
            HeaderButton(
                stringResource(R.string.new_list),
                onClick = { creating = true },
                icon = DesignR.drawable.ic_add,
            )
        }
        if (titles.isEmpty()) {
            EmptyList(
                onSearch = { onOpen(TvRoute.Search) },
                Modifier.remembered(memory, "search", isFirst = true),
            )
        } else {
            TitleGrid(titles, memory, onOpen)
        }
    }
}

@Composable
private fun EmptyList(onSearch: () -> Unit, buttonModifier: Modifier) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(end = 48.dp, bottom = 27.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(DesignR.drawable.ic_bookmark),
            contentDescription = null,
            Modifier.size(120.dp),
            tint = colors.secondary,
        )
        Text(stringResource(R.string.empty_list), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.save_hint),
            Modifier.padding(top = 4.dp, bottom = 24.dp),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
        TvButton(stringResource(R.string.search), onSearch, buttonModifier)
    }
}
