package dev.section.ui.mobile.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.section.domain.catalog.Title

/** Posters in rows of [columns]. [below] is true when the grid continues something above it. */
internal fun LazyListScope.posterGrid(
    titles: List<Title>,
    columns: Int,
    below: Boolean = false,
    onOpen: (Title) -> Unit,
) {
    itemsIndexed(titles.chunked(columns)) { row, rowTitles ->
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            rowTitles.forEachIndexed { column, title ->
                TitleImage(
                    title.poster,
                    Modifier
                        .weight(1f)
                        .aspectRatio(2 / 3f)
                        .clip(gridShape(row * columns + column, titles.size, columns, below))
                        .clickable { onOpen(title) },
                    contentDescription = title.name,
                )
            }
            repeat(columns - rowTitles.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
