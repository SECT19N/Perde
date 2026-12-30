package dev.section.ui.mobile.title

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.designsystem.PerdeRadius
import dev.section.domain.catalog.Episode
import dev.section.presentation.catalog.Load
import dev.section.ui.mobile.R
import dev.section.ui.mobile.shell.Choice
import dev.section.ui.mobile.shell.ChoiceSheet
import dev.section.ui.mobile.shell.LoadFailed
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.shell.listShape
import dev.section.designsystem.R as DesignR

/** The episodes of one [season], with a button for choosing another. */
internal fun LazyListScope.episodeList(
    season: Int,
    seasons: List<Int>,
    episodes: Load<List<Episode>>,
    onSelectSeason: (Int) -> Unit,
) {
    item { Header(season, seasons, onSelectSeason) }
    when (episodes) {
        Load.Loading -> Unit
        Load.Failed -> item { LoadFailed { onSelectSeason(season) } }
        is Load.Ready -> itemsIndexed(episodes.value) { i, episode ->
            EpisodeRow(episode, listShape(i, episodes.value.size))
        }
    }
}

@Composable
private fun Header(season: Int, seasons: List<Int>, onSelect: (Int) -> Unit) {
    var choosing by remember { mutableStateOf(false) }
    if (choosing) {
        ChoiceSheet(
            stringResource(R.string.episodes),
            seasons.map { Choice(it, seasonName(it)) },
            season,
            onSelect = {
                choosing = false
                onSelect(it)
            },
            onDismiss = { choosing = false },
        )
    }
    Row(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.episodes),
            Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 26.sp, lineHeight = 34.sp),
        )
        Row(
            Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(PerdeRadius.Field))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(role = Role.Button) { choosing = true }
                .padding(start = 16.dp, end = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                seasonName(season),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
            )
            Icon(painterResource(DesignR.drawable.ic_expand), contentDescription = null)
        }
    }
}

@Composable
private fun seasonName(season: Int) =
    if (season == 0) stringResource(R.string.specials) else stringResource(
        R.string.season_number,
        season.toString()
    )

@Composable
private fun EpisodeRow(episode: Episode, shape: RoundedCornerShape) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 3.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(enabled = episode.description.isNotEmpty()) { expanded = !expanded }
            .animateContentSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        EpisodeSummary(episode)
        if (expanded) {
            Text(
                episode.description,
                Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Content),
            )
        }
    }
}

@Composable
private fun EpisodeSummary(episode: Episode) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TitleImage(
            episode.image,
            Modifier
                .size(124.dp, 78.dp)
                .clip(RoundedCornerShape(18.dp)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                "${episode.number}. ${episode.name}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                ),
            )
            episode.minutes?.let {
                Text(
                    stringResource(R.string.minutes, it.toString()),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        Icon(
            painterResource(DesignR.drawable.ic_play_filled),
            contentDescription = null,
            Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}
