package dev.section.ui.tv.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import dev.section.ui.common.R
import dev.section.ui.tv.theme.colors
import java.util.Locale
import dev.section.designsystem.R as DesignR

/** The year, rating, age rating and length of [title]. */
@Composable
internal fun Facts(title: Title, details: TitleDetails? = null, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.labelMedium
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        title.year?.let { Text(it, color = colors.onSurfaceVariant, style = style) }
        title.rating?.let {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painterResource(DesignR.drawable.ic_star),
                    contentDescription = null,
                    Modifier.size(18.dp),
                    tint = colors.primary,
                )
                Text("TMDB %.1f".format(Locale.ROOT, it), color = colors.primary, style = style)
            }
        }
        details?.ageRating?.let {
            Text(
                it,
                Modifier
                    .background(colors.surfaceContainerHigh, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                style = MaterialTheme.typography.labelSmall,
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

/**
 * Fades the start and bottom of an image into the background.
 *
 * @param start how much of the width fades, from 0 to 1.
 * @param bottom how much of the height fades, from 0 to 1.
 */
@Composable
internal fun Modifier.fadedEdges(start: Float, bottom: Float): Modifier {
    val color = colors.background
    val clear = color.copy(alpha = 0f)
    return drawWithContent {
        drawContent()
        val isLtr = layoutDirection == LayoutDirection.Ltr
        drawRect(
            Brush.horizontalGradient(
                0f to color,
                start to clear,
                startX = if (isLtr) 0f else size.width,
                endX = if (isLtr) size.width else 0f,
            ),
        )
        drawRect(Brush.verticalGradient(1f - bottom to clear, 1f to color))
    }
}
