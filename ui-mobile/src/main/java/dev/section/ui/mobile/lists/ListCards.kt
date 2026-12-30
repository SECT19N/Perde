package dev.section.ui.mobile.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.designsystem.PerdeRadius
import dev.section.domain.profile.Profile
import dev.section.domain.profile.SavedList
import dev.section.ui.mobile.R
import dev.section.ui.mobile.navigation.Route
import dev.section.ui.mobile.shell.SectionRow
import dev.section.ui.mobile.shell.TitleImage
import dev.section.ui.mobile.shell.content
import dev.section.ui.mobile.shell.drawable
import dev.section.ui.mobile.theme.colorScheme
import dev.section.ui.mobile.theme.label
import dev.section.designsystem.R as DesignR

/** The lists of a profile, for the Home tab. */
@Composable
internal fun ListRow(
    lists: List<SavedList>,
    onUpdate: ((Profile) -> Profile) -> Unit,
    onOpen: (Route) -> Unit,
) {
    val modifier = Modifier
        .size(172.dp, 148.dp)
        .clip(RoundedCornerShape(PerdeRadius.Group))
    SectionRow(stringResource(R.string.my_lists), 8.dp, onSeeAll = { onOpen(Route.MyLists) }) {
        item { NewListCard(onUpdate, modifier) }
        items(lists) { list -> ListCard(list, modifier) { onOpen(Route.MyList(list.id)) } }
    }
}

/** Shows the last titles added to [list]. */
@Composable
internal fun ListCard(list: SavedList, modifier: Modifier, onClick: () -> Unit) {
    Card(list.label, list.titles.size.toString(), modifier, onClick) {
        list.titles.take(3).forEach { title ->
            TitleImage(
                title.poster,
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

/** Opens a sheet for creating a list. */
@Composable
internal fun NewListCard(onUpdate: ((Profile) -> Profile) -> Unit, modifier: Modifier) {
    var creating by remember { mutableStateOf(false) }
    if (creating) NewListSheet(onUpdate, onDismiss = { creating = false })
    Card(stringResource(R.string.new_list), "", modifier, onClick = { creating = true }) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painterResource(DesignR.drawable.ic_add),
                contentDescription = null,
                Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun Card(
    name: String,
    count: String,
    modifier: Modifier,
    onClick: () -> Unit,
    images: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .background(colors.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.surfaceContainerHigh),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            content = images,
        )
        Row(
            Modifier.padding(start = 14.dp, end = 14.dp, top = 9.dp, bottom = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp, lineHeight = 20.sp)
            Text(name, Modifier.weight(1f), style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(count, color = colors.onSurfaceVariant, style = style)
        }
    }
}
