package dev.section.ui.tv.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.ui.common.R
import dev.section.ui.tv.theme.colors
import dev.section.designsystem.R as DesignR

/** The name of a page, with buttons next to it. */
@Composable
internal fun PageHeader(title: String, buttons: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.padding(start = 8.dp, end = 48.dp, top = 27.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        buttons()
    }
}

/** Blocks in place of a page that is loading. */
@Composable
internal fun LoadingPage() {
    Column(
        Modifier
            .fillMaxSize()
            .focusedAtStart()
            .focusable()
            .padding(start = 8.dp, top = 60.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Block(320, 52)
        Block(200, 20)
        Block(280, 20)
        Row(Modifier.padding(top = 120.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(5) { Block(144, 108) }
        }
    }
}

@Composable
private fun Block(width: Int, height: Int) = Box(
    Modifier
        .size(width.dp, height.dp)
        .background(colors.surfaceContainer, RoundedCornerShape(18.dp)),
)

/** A page with nothing on it yet. */
@Composable
internal fun EmptyPage(title: String) {
    Box(
        Modifier
            .fillMaxSize()
            .focusedAtStart()
            .focusable(),
    ) { PageHeader(title) }
}

@Composable
internal fun LoadFailed(onRetry: () -> Unit) {
    Row(
        Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 48.dp, top = 27.dp, bottom = 27.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(370.dp)) {
            Text(
                stringResource(R.string.load_failed),
                color = colors.primary,
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                stringResource(R.string.check_wifi),
                Modifier.padding(top = 10.dp, bottom = 28.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
            TvButton(stringResource(R.string.retry), onRetry, Modifier.focusedAtStart())
        }
        Box(
            Modifier
                .fillMaxHeight()
                .width(320.dp)
                .background(colors.secondaryContainer, RoundedCornerShape(56.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(DesignR.drawable.ic_cloud_off),
                contentDescription = null,
                Modifier.size(120.dp),
                tint = colors.onSecondaryContainer,
            )
        }
    }
}
