package dev.section.ui.tv.profile

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.profile.Profile
import dev.section.domain.profile.Profiles
import dev.section.ui.common.R
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.ProfileBadge
import dev.section.ui.tv.shell.ScrollWithMargin
import dev.section.ui.tv.shell.focusedAtStart
import dev.section.ui.tv.theme.colors
import dev.section.designsystem.R as DesignR

/** Asks who is watching. */
@Composable
internal fun ProfilesPage(
    profiles: Profiles,
    onSelect: (String) -> Unit,
    onAdd: (Profile) -> Unit
) {
    var adding by remember { mutableStateOf(false) }
    if (adding) {
        NewProfileEditor(
            profiles.all.size,
            onCreate = { new ->
                adding = false
                onAdd(new)
            },
            onDismiss = { adding = false },
        )
    }
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(44.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.whos_watching), style = MaterialTheme.typography.displayMedium)
        ScrollWithMargin(60.dp) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(36.dp),
            ) {
                itemsIndexed(profiles.all) { _, profile ->
                    Person(
                        profile.name,
                        onClick = { onSelect(profile.id) },
                        if (profile.id == profiles.selected?.id) Modifier.focusedAtStart() else Modifier,
                    ) { ProfileBadge(profile, 120.dp) }
                }
                item {
                    Person(stringResource(R.string.add_profile), onClick = { adding = true }) {
                        Box(
                            Modifier
                                .size(120.dp)
                                .background(colors.surfaceContainerHigh, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painterResource(DesignR.drawable.ic_add),
                                contentDescription = null,
                                Modifier.size(48.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Person(
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.18f else 1f, label = "scale")
    Column(
        Modifier.width(170.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FocusSurface(
            onClick,
            modifier
                .size(170.dp)
                .semantics { contentDescription = name },
            outlined = false,
            interactionSource = source,
        ) {
            Box(
                Modifier
                    .align(Alignment.Center)
                    .scale(scale),
            ) { badge() }
        }
        Text(
            name,
            Modifier.fillMaxWidth(),
            color = if (focused) colors.primary else colors.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 20.sp),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
