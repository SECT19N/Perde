package dev.section.ui.tv.shell

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import dev.section.ui.tv.theme.colors

/** An image from the internet that fills its space. */
@Composable
internal fun TitleImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    AsyncImage(
        url,
        contentDescription,
        modifier.background(colors.surfaceContainerHigh),
        contentScale = ContentScale.Crop,
    )
}
