package dev.section.ui.tv.title

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import dev.section.domain.catalog.TitleKind
import dev.section.domain.profile.Profile
import dev.section.presentation.catalog.Load
import dev.section.presentation.catalog.TitleViewModel
import dev.section.ui.common.R
import dev.section.ui.common.rememberLinkOpener
import dev.section.ui.tv.lists.SavePanel
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.ActionButton
import dev.section.ui.tv.shell.Facts
import dev.section.ui.tv.shell.FocusColumn
import dev.section.ui.tv.shell.FocusMemory
import dev.section.ui.tv.shell.TitleImage
import dev.section.ui.tv.shell.TvButton
import dev.section.ui.tv.shell.fadedEdges
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.shell.remembered
import dev.section.ui.tv.theme.TitleTheme
import dev.section.ui.tv.theme.colors
import dev.section.designsystem.R as DesignR

/** The page of one movie or series. */
@Composable
internal fun TitlePage(
    model: TitleViewModel,
    title: Title,
    profile: Profile,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (TvRoute) -> Unit,
) {
    val load by model.details.collectAsState()
    val season by model.season.collectAsState()
    val episodes by model.episodes.collectAsState()
    var focusedRow by rememberSaveable { mutableIntStateOf(0) }
    val memory = rememberFocusMemory()
    TitleTheme(title.poster, profile.appearance) {
        val details = (load as? Load.Ready)?.value
        val summary = @Composable { Summary(title, details, profile, memory, onUpdate) }
        val rows = buildList {
            add(summary)
            if (load == Load.Failed) add { Retry(model::load) }
            season?.let { number ->
                add {
                    EpisodeRow(
                        number,
                        details?.seasons.orEmpty(),
                        episodes,
                        memory,
                        model::selectSeason
                    )
                }
            }
            if (details != null) addAll(titleRows(title, details, memory, onOpen))
        }
        val imageAlpha by animateFloatAsState(if (focusedRow == 0) 1f else 0.3f, label = "image")
        Box(
            Modifier
                .fillMaxSize()
                .background(colors.background),
        ) {
            TitleImage(
                title.backdrop,
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = imageAlpha }
                    .fadedEdges(start = 0.78f, bottom = 0.45f),
            )
            FocusColumn(
                rows,
                focusedRow,
                onFocusRow = { focusedRow = it },
                firstTop = 30.dp,
                top = 250.dp
            )
        }
    }
}

@Composable
private fun Retry(onRetry: () -> Unit) {
    Column(Modifier.padding(start = 48.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.load_failed), style = MaterialTheme.typography.titleLarge)
        TvButton(stringResource(R.string.retry), onRetry)
    }
}

/** The name, facts, description and buttons. [details] is null until loaded. */
@Composable
private fun Summary(
    title: Title,
    details: TitleDetails?,
    profile: Profile,
    memory: FocusMemory,
    onUpdate: ((Profile) -> Profile) -> Unit,
) {
    var saving by remember { mutableStateOf(false) }
    if (saving) SavePanel(title, profile, onUpdate, onDismiss = { saving = false })
    val openLink = rememberLinkOpener()
    Column(
        Modifier
            .padding(start = 48.dp)
            .height(330.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            title.name,
            Modifier
                .width(460.dp)
                .semantics { heading() },
            color = colors.primary,
            style = with(MaterialTheme.typography) { if (title.name.length > 14) headlineLarge else displayMedium },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Facts(title, details)
        Text(
            details?.description ?: title.description,
            Modifier.width(460.dp),
            style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton(
                stringResource(if (title.kind == TitleKind.Movie) R.string.play else R.string.play_episode),
                DesignR.drawable.ic_play_filled,
                onClick = {},
                Modifier.remembered(memory, "play", isFirst = true),
                isMain = true,
            )
            val isSaved = profile.hasSaved(title)
            ActionButton(
                stringResource(if (isSaved) R.string.saved else R.string.save_to),
                if (isSaved) DesignR.drawable.ic_check else DesignR.drawable.ic_add,
                onClick = { saving = true },
                Modifier.remembered(memory, "save"),
            )
            details?.trailer?.let { trailer ->
                ActionButton(
                    stringResource(R.string.trailer),
                    DesignR.drawable.ic_trailer,
                    onClick = { openLink(trailer.url) },
                    Modifier.remembered(memory, "trailer"),
                )
            }
            ActionButton(
                stringResource(R.string.react),
                DesignR.drawable.ic_thumb_up,
                onClick = {},
                Modifier.remembered(memory, "react"),
            )
        }
    }
}
