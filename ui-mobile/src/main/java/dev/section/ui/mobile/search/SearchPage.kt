package dev.section.ui.mobile.search

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.catalog.GenreCard
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.domain.profile.Profile
import dev.section.presentation.catalog.BrowseViewModel
import dev.section.presentation.catalog.GenresViewModel
import dev.section.presentation.catalog.Load
import dev.section.presentation.catalog.PeopleViewModel
import dev.section.ui.common.R
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.LoadFailed
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.shell.gridShape
import dev.section.ui.mobile.shell.listShape
import dev.section.ui.mobile.title.CastRow
import kotlinx.coroutines.delay
import java.util.Locale
import dev.section.designsystem.R as DesignR

private const val TypingPause = 350L

/**
 * Finds movies, series and people, and shows the genres until something is typed.
 *
 * @param genres returns the genres of movies or of series.
 * @param recent the names of the last results that were opened.
 */
@Composable
internal fun SearchPage(
    model: BrowseViewModel,
    peopleModel: PeopleViewModel,
    genres: @Composable (TitleKind) -> GenresViewModel,
    recent: List<String>,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf<TitleKind?>(null) }
    val titles by model.titles.collectAsState()
    val people by peopleModel.people.collectAsState()
    val query = text.trim()
    LaunchedEffect(query, kind) {
        if (query.isEmpty()) return@LaunchedEffect
        delay(TypingPause)
        model.show(TitleList.Search(query, kind))
        peopleModel.search(query)
    }
    val genresModel = genres(kind ?: TitleKind.Movie)
    val cards by genresModel.genres.collectAsState()
    val openResult = { name: String, route: Route ->
        onUpdate { it.addSearch(name) }
        onOpen(route)
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
    ) {
        SearchField(text, onChange = { text = it }, onBack)
        LazyColumn(Modifier.fillMaxSize()) {
            item { KindButtons(kind, onSelect = { kind = it }) }
            if (query.isEmpty()) {
                itemsIndexed(recent) { i, name ->
                    RecentSearch(
                        name,
                        listShape(i, recent.size),
                        onSearch = { text = name },
                        onRemove = { onUpdate { it.copy(recentSearches = it.recentSearches - name) } },
                    )
                }
                when (val load = cards) {
                    Load.Loading -> Unit
                    Load.Failed -> item { LoadFailed(genresModel::load) }
                    is Load.Ready -> genreGrid(load.value, onOpen)
                }
            } else {
                if (kind == null && people.isNotEmpty()) {
                    item {
                        CastRow(stringResource(R.string.people), people) { openResult(it.name, it) }
                        Spacer(Modifier.height(16.dp))
                    }
                }
                when (val load = titles) {
                    Load.Loading -> Unit
                    Load.Failed -> item { LoadFailed(model::loadMore) }
                    is Load.Ready -> {
                        if (load.value.isEmpty() && (kind != null || people.isEmpty())) item { NothingFound() }
                        itemsIndexed(load.value) { i, title ->
                            Result(title, listShape(i, load.value.size)) {
                                openResult(title.name, Route.Details(title))
                            }
                        }
                        item { LaunchedEffect(load.value.size) { model.loadMore() } }
                    }
                }
            }
            item { Spacer(Modifier
                .navigationBarsPadding()
                .height(16.dp)) }
        }
    }
}

@Composable
private fun SearchField(text: String, onChange: (String) -> Unit, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val keyboard = LocalSoftwareKeyboardController.current
    val requester = remember { FocusRequester() }
    var opened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!opened) requester.requestFocus()
        opened = true
    }
    val hint = stringResource(R.string.search_hint)
    val style = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface, fontSize = 18.sp)
    Row(
        Modifier
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
            .fillMaxWidth()
            .height(60.dp)
            .background(colors.surfaceContainerHigh, CircleShape)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onBack) {
            Icon(painterResource(DesignR.drawable.ic_back), stringResource(R.string.back))
        }
        BasicTextField(
            text,
            onChange,
            Modifier
                .weight(1f)
                .focusRequester(requester)
                .semantics { contentDescription = hint },
            textStyle = style,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { field ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) Text(
                        hint,
                        color = colors.onSurfaceVariant,
                        style = style,
                        maxLines = 1
                    )
                    field()
                }
            },
        )
        if (text.isNotEmpty()) {
            val clear = {
                onChange("")
                requester.requestFocus()
                keyboard?.show()
                Unit
            }
            IconButton(clear) {
                Icon(painterResource(DesignR.drawable.ic_close), stringResource(R.string.clear))
            }
        }
    }
}

/** Limits the search to movies or series. Tapping the selected one again removes the limit. */
@Composable
private fun KindButtons(selected: TitleKind?, onSelect: (TitleKind?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TitleKind.entries.forEach { kind ->
            val isSelected = kind == selected
            val radius by animateDpAsState(if (isSelected) 16.dp else 24.dp, label = "radius")
            Box(
                Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(radius))
                    .background(if (isSelected) colors.primary else colors.surfaceContainerHigh)
                    .toggleable(
                        isSelected,
                        role = Role.Checkbox
                    ) { onSelect(kind.takeIf { _ -> it }) }
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(if (kind == TitleKind.Movie) R.string.tab_movies else R.string.tab_series),
                    color = if (isSelected) colors.onPrimary else colors.onSurface,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                )
            }
        }
    }
}

@Composable
private fun RecentSearch(
    name: String,
    shape: RoundedCornerShape,
    onSearch: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 3.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainer)
            .clickable(role = Role.Button, onClick = onSearch)
            .padding(start = 16.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(DesignR.drawable.ic_history),
            contentDescription = null,
            Modifier.size(22.dp),
            tint = colors.onSurfaceVariant,
        )
        Text(
            name,
            Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(onRemove) {
            Icon(
                painterResource(DesignR.drawable.ic_close),
                stringResource(R.string.remove),
                Modifier.size(20.dp),
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

private fun LazyListScope.genreGrid(cards: List<GenreCard>, onOpen: (Route) -> Unit) {
    item {
        Text(
            stringResource(R.string.browse_by_category),
            Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
    }
    itemsIndexed(cards.chunked(2)) { row, pair ->
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            pair.forEachIndexed { column, card ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(108.dp)
                        .clip(gridShape(row * 2 + column, cards.size, 2))
                        .clickable { onOpen(Route.Browse(card.genre, card.genre.name)) },
                ) {
                    TitleImage(card.image, Modifier.fillMaxSize())
                    Text(
                        card.genre.name,
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .background(MaterialTheme.colorScheme.background, CircleShape)
                            .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 2.dp),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            lineHeight = 28.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Result(title: Title, shape: RoundedCornerShape, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 3.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 20.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TitleImage(
            title.poster,
            Modifier
                .size(64.dp, 96.dp)
                .clip(RoundedCornerShape(18.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                title.name,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 24.sp
                )
            )
            val kind =
                stringResource(if (title.kind == TitleKind.Movie) R.string.movie else R.string.one_series)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOfNotNull(kind, title.year).forEach {
                    Text(
                        it,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
        title.rating?.let {
            Text(
                "%.1f".format(Locale.ROOT, it),
                color = colors.primary,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            )
        }
    }
}

@Composable
private fun NothingFound() {
    Text(
        stringResource(R.string.nothing_found),
        Modifier.padding(horizontal = 16.dp, vertical = 22.dp),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.headlineLarge,
    )
}
