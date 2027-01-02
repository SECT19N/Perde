package dev.section.ui.tv.browse

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.domain.catalog.TitleSort
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.GenresViewModel
import dev.section.presentation.catalog.Load
import dev.section.ui.common.R
import dev.section.ui.common.label
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.Choice
import dev.section.ui.tv.shell.ChoicePanel
import dev.section.ui.tv.shell.HeaderButton
import dev.section.ui.tv.shell.LoadFailed
import dev.section.ui.tv.shell.PageHeader
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.designsystem.R as DesignR

/** Every movie or every series, by genre. */
@Composable
internal fun TitlesPage(
    name: String,
    kind: TitleKind,
    model: BrowseViewModel,
    genresModel: GenresViewModel,
    onOpen: (TvRoute) -> Unit,
) {
    val titles by model.titles.collectAsState()
    val genres by genresModel.genres.collectAsState()
    var genreId by rememberSaveable { mutableStateOf<Int?>(null) }
    var sort by rememberSaveable { mutableStateOf(TitleSort.Popular) }
    val memory = rememberFocusMemory()
    LaunchedEffect(genreId, sort) { model.show(TitleList.All(kind, genreId, sort)) }
    Column {
        PageHeader(name) {
            val found =
                (genres as? Load.Ready)?.value.orEmpty().map { Choice(it.genre.id, it.genre.name) }
            Picker(
                stringResource(R.string.genre),
                listOf(Choice(null, stringResource(R.string.all_genres))) + found,
                genreId,
                onOpen = { if (genres == Load.Failed) genresModel.load() },
                onSelect = { genreId = it },
            )
            Picker(
                stringResource(R.string.sort),
                TitleSort.entries.map { Choice(it, stringResource(it.label)) },
                sort,
                onSelect = { sort = it },
            )
        }
        when (val load = titles) {
            Load.Loading -> Unit
            Load.Failed -> LoadFailed(model::loadMore)
            is Load.Ready -> TitleGrid(load.value, memory, onOpen, onEnd = model::loadMore)
        }
    }
}

/** A button that shows the [selected] choice and opens a panel to change it. */
@Composable
internal fun <T> Picker(
    name: String,
    choices: List<Choice<T>>,
    selected: T,
    onOpen: () -> Unit = {},
    onSelect: (T) -> Unit,
) {
    var choosing by remember { mutableStateOf(false) }
    if (choosing) {
        ChoicePanel(
            name,
            choices,
            selected,
            onSelect = {
                choosing = false
                onSelect(it)
            },
            onDismiss = { choosing = false },
        )
    }
    HeaderButton(
        choices.find { it.value == selected }?.label ?: name,
        onClick = {
            onOpen()
            choosing = true
        },
        icon = DesignR.drawable.ic_expand,
    )
}
