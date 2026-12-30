package dev.section.ui.mobile.title

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import dev.section.domain.catalog.TitleKind
import dev.section.domain.catalog.TitleList
import dev.section.ui.mobile.R
import dev.section.ui.mobile.shell.Chip
import dev.section.ui.mobile.shell.LongText
import dev.section.ui.mobile.shell.rememberLinkOpener
import dev.section.ui.mobile.theme.titleSize
import java.util.Locale
import dev.section.designsystem.R as DesignR

/** The name, facts, buttons and description. [details] is null until loaded. */
@Composable
internal fun TitleSummary(
    title: Title,
    details: TitleDetails?,
    isSaved: Boolean,
    onSave: () -> Unit,
    onOpenGenre: (TitleList.Genre) -> Unit,
) {
    Column(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            title.name,
            Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.primary,
            style = titleSize(title.name, 46, 38, 30),
        )
        if (!details?.tagline.isNullOrEmpty()) {
            Text(
                details.tagline,
                Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    lineHeight = 26.sp
                ),
            )
        }
        Facts(title, details)
        Button(
            onClick = {},
            Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(
                painterResource(DesignR.drawable.ic_play_filled),
                contentDescription = null,
                Modifier.size(28.dp)
            )
            Text(
                stringResource(if (title.kind == TitleKind.Movie) R.string.play else R.string.play_episode),
                Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            )
        }
        Actions(details?.trailer?.url, isSaved, onSave)
        if (details != null) {
            if (details.description.isNotEmpty()) LongText(details.description)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                details.genres.forEach { genre -> Chip(genre.name) { onOpenGenre(genre) } }
            }
        }
    }
}

@Composable
private fun Facts(title: Title, details: TitleDetails?) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodyLarge
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        title.year?.let { Text(it, color = colors.onSurfaceVariant, style = style) }
        title.rating?.let {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    painterResource(DesignR.drawable.ic_star),
                    contentDescription = null,
                    Modifier.size(18.dp),
                    tint = colors.primary,
                )
                Text(
                    "TMDB %.1f".format(Locale.ROOT, it),
                    color = colors.primary,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                )
            }
        }
        details?.ageRating?.let {
            Text(
                it,
                Modifier
                    .background(colors.surfaceContainerHigh, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            )
        }
        details?.minutes?.let {
            Text(
                stringResource(R.string.minutes, it.toString()),
                color = colors.onSurfaceVariant,
                style = style
            )
        }
    }
}

@Composable
private fun Actions(trailerUrl: String?, isSaved: Boolean, onSave: () -> Unit) {
    val openLink = rememberLinkOpener()
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Action(
            if (isSaved) DesignR.drawable.ic_check else DesignR.drawable.ic_add,
            if (isSaved) R.string.saved else R.string.save,
            RoundedCornerShape(28.dp, 10.dp, 10.dp, 28.dp),
            highlighted = isSaved,
            onClick = onSave,
        )
        if (trailerUrl != null) {
            Action(DesignR.drawable.ic_trailer, R.string.trailer) { openLink(trailerUrl) }
        }
        Action(DesignR.drawable.ic_download, R.string.download)
        Action(
            DesignR.drawable.ic_thumb_up,
            R.string.react,
            RoundedCornerShape(10.dp, 28.dp, 28.dp, 10.dp)
        )
    }
}

@Composable
private fun RowScope.Action(
    @DrawableRes icon: Int,
    label: Int,
    shape: RoundedCornerShape = RoundedCornerShape(10.dp),
    highlighted: Boolean = false,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val content = if (highlighted) colors.onPrimary else colors.onSecondaryContainer
    Column(
        Modifier
            .weight(1f)
            .height(72.dp)
            .clip(shape)
            .background(if (highlighted) colors.primary else colors.secondaryContainer)
            .clickable(role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = content)
        Text(
            stringResource(label),
            color = content,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, lineHeight = 16.sp),
            maxLines = 1,
        )
    }
}
