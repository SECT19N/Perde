package dev.section.ui.mobile.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.section.designsystem.PerdeRadius
import dev.section.domain.profile.Profile
import dev.section.ui.mobile.R
import dev.section.designsystem.R as DesignR

/**
 * A tab with its title and account button, plus a search button when [onSearch] is set.
 *
 * @param content the items below the title.
 */
@Composable
internal fun TabPage(
    title: String,
    profile: Profile,
    onAccount: () -> Unit,
    isBrand: Boolean = false,
    onSearch: (() -> Unit)? = null,
    spacing: Dp = 16.dp,
    content: LazyListScope.() -> Unit = { placeholder() },
) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 136.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 10.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Title(title, isBrand, Modifier.weight(1f))
                if (onSearch != null) {
                    IconButton(
                        onClick = onSearch,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isBrand) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                        ),
                    ) {
                        Icon(
                            painterResource(DesignR.drawable.ic_search),
                            contentDescription = stringResource(R.string.search),
                        )
                    }
                }
                IconButton(onClick = onAccount) {
                    ProfileBadge(profile, contentDescription = stringResource(R.string.account))
                }
            }
        }
        content()
    }
}

internal fun LazyListScope.placeholder() {
    item { EmptyBlock(340, PerdeRadius.Hero) }
    items(6) { EmptyBlock(160, PerdeRadius.Group) }
}

/** A page opened on top of a tab, with a back button. */
@Composable
internal fun DetailPage(title: String, onBack: () -> Unit, content: @Composable () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        PageHeader(title, onBack)
        content()
    }
}

@Composable
internal fun PageHeader(title: String, onBack: () -> Unit, action: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painterResource(DesignR.drawable.ic_back),
                contentDescription = stringResource(R.string.back)
            )
        }
        Title(title, isBrand = false, Modifier.weight(1f))
        action()
    }
}

@Composable
private fun Title(text: String, isBrand: Boolean, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier.semantics { heading() },
        color = if (isBrand) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
        style = if (isBrand) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun EmptyBlock(height: Int, radius: Dp) {
    Box(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(height.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(radius)),
    )
}
