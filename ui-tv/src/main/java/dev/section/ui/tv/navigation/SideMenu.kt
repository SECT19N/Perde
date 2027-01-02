package dev.section.ui.tv.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.profile.Profile
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.ProfileBadge
import dev.section.ui.tv.theme.colors

/** The menu at the start of the screen. It shows only icons until it has focus. */
@Composable
internal fun SideMenu(
    isOpen: Boolean,
    profile: Profile,
    selected: MenuItem?,
    onSelect: (MenuItem) -> Unit,
    onProfiles: () -> Unit,
) {
    val current = remember { FocusRequester() }
    Column(
        Modifier
            .padding(start = 48.dp, top = 27.dp, bottom = 27.dp)
            .width(if (isOpen) 224.dp else 60.dp)
            .fillMaxHeight()
            .background(colors.surfaceContainer, RoundedCornerShape(30.dp))
            .padding(10.dp)
            .focusProperties { onEnter = { if (selected != null) current.requestFocus() } }
            .focusGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MenuRow(
            profile.name,
            isOpen,
            isSelected = false,
            onProfiles,
            Modifier.padding(bottom = 6.dp)
        ) {
            ProfileBadge(profile, 36.dp)
        }
        MenuItem.entries.forEach { item ->
            val isSelected = item == selected
            if (item == MenuItem.Settings) Spacer(Modifier.weight(1f))
            MenuRow(
                stringResource(item.label),
                isOpen,
                isSelected,
                onClick = { onSelect(item) },
                if (isSelected) Modifier.focusRequester(current) else Modifier,
            ) {
                Icon(
                    painterResource(if (isSelected) item.selectedIcon else item.icon),
                    contentDescription = null,
                    Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun MenuRow(
    label: String,
    isOpen: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    FocusSurface(
        onClick,
        modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics {
                contentDescription = label
                this.selected = isSelected
            },
        radius = 20.dp,
        focusedRadius = 20.dp,
        color = if (isSelected && !isOpen) colors.primary else colors.surfaceContainer,
        contentColor = if (isSelected) {
            if (isOpen) colors.primary else colors.onPrimary
        } else {
            colors.onSurfaceVariant
        },
        focusedColor = colors.primary,
        focusedContentColor = colors.onPrimary,
        outlined = false,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { icon() }
            if (isOpen) {
                Text(
                    label,
                    Modifier.padding(start = 14.dp, end = 14.dp),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
