package dev.section.ui.tv.person

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.catalog.Person
import dev.section.presentation.catalog.Load
import dev.section.presentation.catalog.PersonViewModel
import dev.section.ui.common.R
import dev.section.ui.common.formatDate
import dev.section.ui.tv.navigation.TvRoute
import dev.section.ui.tv.shell.CardRow
import dev.section.ui.tv.shell.FocusColumn
import dev.section.ui.tv.shell.FocusMemory
import dev.section.ui.tv.shell.LoadFailed
import dev.section.ui.tv.shell.LoadingPage
import dev.section.ui.tv.shell.PosterCard
import dev.section.ui.tv.shell.TextCard
import dev.section.ui.tv.shell.TextPanel
import dev.section.ui.tv.shell.TitleImage
import dev.section.ui.tv.shell.rememberFocusMemory
import dev.section.ui.tv.shell.remembered
import dev.section.ui.tv.theme.colors
import java.util.Locale

/** The page of one actor. */
@Composable
internal fun PersonPage(model: PersonViewModel, route: TvRoute.Person, onOpen: (TvRoute) -> Unit) {
    val person by model.person.collectAsState()
    when (val load = person) {
        Load.Loading -> LoadingPage()
        Load.Failed -> LoadFailed(model::load)
        is Load.Ready -> PersonRows(route, load.value, onOpen)
    }
}

@Composable
private fun PersonRows(route: TvRoute.Person, person: Person, onOpen: (TvRoute) -> Unit) {
    val memory = rememberFocusMemory()
    var focusedRow by rememberSaveable { mutableIntStateOf(0) }
    val rows = buildList<@Composable () -> Unit> {
        add { Summary(route, person, memory) }
        if (person.knownFor.isNotEmpty()) add {
            CardRow(stringResource(R.string.known_for), Modifier.padding(start = 40.dp)) {
                itemsIndexed(person.knownFor) { i, title ->
                    PosterCard(
                        title,
                        onClick = { onOpen(TvRoute.Details(title)) },
                        Modifier.remembered(
                            memory,
                            "title ${title.id}",
                            isFirst = i == 0 && person.biography.isEmpty()
                        ),
                    )
                }
            }
        }
    }
    FocusColumn(rows, focusedRow, onFocusRow = { focusedRow = it }, firstTop = 30.dp, top = 250.dp)
}

@Composable
private fun Summary(route: TvRoute.Person, person: Person, memory: FocusMemory) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.ENGLISH
    var reading by remember { mutableStateOf(false) }
    if (reading) TextPanel(route.name, person.biography, onDismiss = { reading = false })
    Row(
        Modifier
            .padding(start = 48.dp)
            .height(330.dp),
        horizontalArrangement = Arrangement.spacedBy(36.dp),
    ) {
        TitleImage(
            route.photo,
            Modifier
                .size(200.dp, 290.dp)
                .clip(RoundedCornerShape(40.dp)),
        )
        Column(Modifier.width(560.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                route.name,
                Modifier.semantics { heading() },
                color = colors.primary,
                style = MaterialTheme.typography.headlineLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            listOf(
                R.string.born to person.birthday?.let { formatDate(it, locale) },
                R.string.birthplace to person.birthplace,
            ).forEach { (label, value) ->
                if (!value.isNullOrEmpty()) {
                    Text(
                        "${stringResource(label)}: $value",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (person.biography.isNotEmpty()) {
                TextCard(
                    stringResource(R.string.see_more),
                    person.biography,
                    onClick = { reading = true },
                    Modifier
                        .padding(top = 12.dp)
                        .remembered(memory, "biography", isFirst = true),
                    width = 540.dp,
                )
            }
        }
    }
}
