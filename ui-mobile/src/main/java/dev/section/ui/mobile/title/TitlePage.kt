package dev.section.ui.mobile.title

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.section.designsystem.PerdeRadius
import dev.section.domain.catalog.Title
import dev.section.domain.profile.Profile
import dev.section.presentation.catalog.Load
import dev.section.presentation.catalog.TitleViewModel
import dev.section.ui.common.R
import dev.section.ui.mobile.lists.SaveSheet
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.LoadFailed
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.shell.posterGrid
import dev.section.ui.mobile.theme.TitleTheme
import dev.section.designsystem.R as DesignR

/** The page of one movie or series. */
@Composable
internal fun TitlePage(
    model: TitleViewModel,
    title: Title,
    profile: Profile,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
) {
    val load by model.details.collectAsState()
    val season by model.season.collectAsState()
    val episodes by model.episodes.collectAsState()
    var tab by rememberSaveable { mutableStateOf(DetailTab.Similar) }
    var saving by remember { mutableStateOf(false) }
    val appearance = profile.appearance
    val list = rememberLazyListState()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 40.dp

    TitleTheme(title.poster, appearance) {
        if (saving) SaveSheet(title, profile, onUpdate, onDismiss = { saving = false })
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box {
                LazyColumn(state = list, contentPadding = PaddingValues(bottom = bottom)) {
                    item {
                        TitleImage(
                            title.backdrop,
                            Modifier
                                .fillMaxWidth()
                                .height(344.dp)
                                .clip(
                                    RoundedCornerShape(
                                        bottomStart = PerdeRadius.Hero,
                                        bottomEnd = PerdeRadius.Hero
                                    )
                                ),
                        )
                    }
                    item {
                        TitleSummary(
                            title,
                            (load as? Load.Ready)?.value,
                            isSaved = profile.hasSaved(title),
                            onSave = { saving = true },
                            onOpenGenre = { onOpen(Route.Browse(it, it.name)) },
                        )
                    }
                    when (val details = load) {
                        Load.Loading -> Unit
                        Load.Failed -> item { LoadFailed(model::load) }
                        is Load.Ready -> with(details.value) {
                            season?.let { episodeList(it, seasons, episodes, model::selectSeason) }
                            if (cast.isNotEmpty()) item {
                                CastRow(
                                    stringResource(R.string.cast),
                                    cast,
                                    onOpen
                                )
                            }
                            if (videos.isNotEmpty()) item { VideoRow(videos) }
                            if (photos.isNotEmpty()) item { PhotoRow(photos) }
                            series?.let { item { SeriesCard(it, onOpen) } }
                            item {
                                val tabs =
                                    if (reviews.isEmpty()) DetailTab.entries - DetailTab.Reviews else DetailTab.entries
                                Tabs(tabs, tab, onSelect = { tab = it })
                            }
                            when (tab) {
                                DetailTab.Similar ->
                                    posterGrid(
                                        similar,
                                        appearance.postersPerRow
                                    ) { onOpen(Route.Details(it)) }

                                DetailTab.Facts -> item { FactList(title.kind, this@with) }
                                DetailTab.Reviews -> reviewList(reviews)
                            }
                        }
                    }
                }
                val imageHeight = with(LocalDensity.current) { 268.dp.roundToPx() }
                val scrolled by remember(imageHeight) {
                    derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > imageHeight }
                }
                TopBar(title.name, scrolled, onBack)
            }
        }
    }
}

@Composable
private fun TopBar(name: String, solid: Boolean, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(
        if (solid) colors.background else Color.Transparent,
        label = "bar"
    )
    val alpha by animateFloatAsState(if (solid) 1f else 0f, label = "name")
    Row(
        Modifier
            .fillMaxWidth()
            .background(background)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onBack,
            colors = IconButtonDefaults.iconButtonColors(containerColor = colors.background)
        ) {
            Icon(
                painterResource(DesignR.drawable.ic_back),
                contentDescription = stringResource(R.string.back)
            )
        }
        if (alpha > 0f) {
            Text(
                name,
                Modifier.alpha(alpha),
                color = colors.primary,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private enum class DetailTab(val label: Int) {
    Similar(R.string.similar),
    Facts(R.string.details),
    Reviews(R.string.reviews),
}

@Composable
private fun Tabs(tabs: List<DetailTab>, selected: DetailTab, onSelect: (DetailTab) -> Unit) {
    SecondaryTabRow(
        tabs.indexOf(selected),
        Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp),
        containerColor = Color.Transparent,
    ) {
        tabs.forEach { tab ->
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                text = {
                    Text(
                        stringResource(tab.label),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
