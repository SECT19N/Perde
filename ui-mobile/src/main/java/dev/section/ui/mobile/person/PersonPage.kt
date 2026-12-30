package dev.section.ui.mobile.person

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import dev.section.designsystem.PerdeRadius
import dev.section.presentation.catalog.Load
import dev.section.presentation.catalog.PersonViewModel
import dev.section.ui.mobile.R
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.LabelledValues
import dev.section.ui.mobile.shell.LoadFailed
import dev.section.ui.mobile.shell.LongText
import dev.section.ui.mobile.shell.PageHeader
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.shell.formatDate
import dev.section.ui.mobile.shell.posterGrid
import java.util.Locale

/** The page of one actor. */
@Composable
internal fun PersonPage(
    model: PersonViewModel,
    route: Route.Person,
    columns: Int,
    onOpen: (Route) -> Unit,
    onBack: () -> Unit,
) {
    val load by model.person.collectAsState()
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.ENGLISH
    LazyColumn(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        item { PageHeader(route.name, onBack) }
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TitleImage(
                    route.photo,
                    Modifier
                        .padding(vertical = 8.dp)
                        .size(220.dp, 300.dp)
                        .clip(RoundedCornerShape(PerdeRadius.Hero)),
                    contentDescription = route.name,
                )
            }
        }
        when (val person = load) {
            Load.Loading -> Unit
            Load.Failed -> item { LoadFailed(model::load) }
            is Load.Ready -> with(person.value) {
                if (biography.isNotEmpty()) {
                    item { Box(Modifier.padding(16.dp)) { LongText(biography, lines = 5) } }
                }
                item {
                    LabelledValues(
                        R.string.born to birthday?.let { formatDate(it, locale) },
                        R.string.birthplace to birthplace,
                    )
                }
                if (knownFor.isNotEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.known_for),
                            Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 24.dp,
                                bottom = 12.dp
                            ),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    posterGrid(knownFor, columns) { onOpen(Route.Details(it)) }
                }
            }
        }
    }
}
