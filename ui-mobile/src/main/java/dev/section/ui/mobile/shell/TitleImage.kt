package dev.section.ui.mobile.shell

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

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
        modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentScale = ContentScale.Crop,
    )
}
