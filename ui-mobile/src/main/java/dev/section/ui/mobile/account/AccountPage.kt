package dev.section.ui.mobile.account

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.domain.profile.Profile
import dev.section.domain.profile.Profiles
import dev.section.ui.mobile.R
import dev.section.ui.mobile.profile.EditProfileSheet
import dev.section.ui.mobile.profile.NewProfileSheet
import dev.section.ui.mobile.shell.DetailPage
import dev.section.ui.mobile.shell.ProfileBadge
import dev.section.ui.mobile.shell.Setting
import dev.section.ui.mobile.shell.SettingGroup
import dev.section.ui.mobile.theme.PerdeMobileTheme
import dev.section.ui.mobile.theme.label
import dev.section.designsystem.R as DesignR

private val ProfileGrow = CubicBezierEasing(0.3f, 1.6f, 0.5f, 1f)

@Composable
internal fun AccountPage(
    profiles: Profiles,
    onUpdate: ((Profiles) -> Profiles) -> Unit,
    onLists: () -> Unit,
    onAppearance: () -> Unit,
    onPlayback: () -> Unit,
    onBack: () -> Unit,
) {
    val profile = profiles.selected ?: return
    var choosingLanguage by remember { mutableStateOf(false) }
    if (choosingLanguage) {
        LanguageSheet(
            onSelect = { code -> onUpdate { it.save(profile.copy(language = code)) } },
            onDismiss = { choosingLanguage = false },
        )
    }
    var editing by remember { mutableStateOf(false) }
    if (editing) {
        val delete = {
            editing = false
            onUpdate { it.remove(profile.id) }
        }
        EditProfileSheet(
            profile,
            onSave = { changed ->
                editing = false
                onUpdate { it.save(changed) }
            },
            onDelete = delete.takeIf { profiles.all.size > 1 },
            onDismiss = { editing = false },
        )
    }
    var adding by remember { mutableStateOf(false) }
    if (adding) {
        NewProfileSheet(
            profiles.all.size,
            onCreate = { new ->
                adding = false
                onUpdate { it.save(new) }
            },
            onDismiss = { adding = false },
        )
    }

    DetailPage(stringResource(R.string.account), onBack) {
        ProfileRow(
            profiles.all,
            profile,
            onSelect = { id -> onUpdate { it.select(id) } },
            onAdd = { adding = true })
        SettingGroup(
            Setting(
                DesignR.drawable.ic_edit,
                stringResource(R.string.edit_profile),
                onClick = { editing = true })
        )
        SettingGroup(
            Setting(
                DesignR.drawable.ic_bookmark,
                stringResource(R.string.my_lists),
                profile.lists.size.toString(),
                onClick = onLists,
            ),
            Setting(DesignR.drawable.ic_download, stringResource(R.string.downloads), "1"),
            Setting(DesignR.drawable.ic_bell, stringResource(R.string.reminders), "1"),
            Setting(DesignR.drawable.ic_history, stringResource(R.string.watch_history)),
        )
        SettingGroup(
            Setting(
                DesignR.drawable.ic_language,
                stringResource(R.string.language),
                stringResource(R.string.language_name),
                onClick = { choosingLanguage = true },
            ),
            Setting(
                DesignR.drawable.ic_palette,
                stringResource(R.string.appearance),
                stringResource(profile.appearance.palette.label),
                onClick = onAppearance,
            ),
            Setting(
                DesignR.drawable.ic_play,
                stringResource(R.string.playback),
                onClick = onPlayback
            ),
        )
        SettingGroup(
            Setting(DesignR.drawable.ic_chart, stringResource(R.string.your_watching)),
            Setting(DesignR.drawable.ic_data_usage, stringResource(R.string.data_usage)),
            Setting(
                DesignR.drawable.ic_kids,
                stringResource(R.string.kids_lock),
                stringResource(R.string.on)
            ),
        )
        SettingGroup(Setting(DesignR.drawable.ic_tv, stringResource(R.string.link_tv)))
        Column(
            Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(painterResource(DesignR.drawable.tmdb_logo), contentDescription = "TMDB")
            Text(
                stringResource(R.string.tmdb_notice),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            )
        }
    }
}

@Composable
private fun ProfileRow(
    profiles: List<Profile>,
    selected: Profile,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
) {
    Row(
        Modifier
            .horizontalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        profiles.forEach { profile ->
            ProfileItem(profile, profile == selected) { onSelect(profile.id) }
        }
        Column(
            Modifier.clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onAdd
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(72.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(DesignR.drawable.ic_add),
                    contentDescription = null,
                    Modifier.size(30.dp)
                )
            }
            Text(
                stringResource(R.string.add_profile),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun ProfileItem(profile: Profile, selected: Boolean, onClick: () -> Unit) {
    val growth by animateFloatAsState(
        if (selected) 1f else 0f,
        tween(350, easing = ProfileGrow),
        label = "profile"
    )
    Column(
        Modifier.selectable(
            selected,
            interactionSource = null,
            indication = null,
            role = Role.RadioButton,
            onClick = onClick
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ProfileBadge(
            profile,
            Modifier
                .padding(horizontal = (13 * growth).coerceAtLeast(0f).dp)
                .graphicsLayer {
                    scaleX = 1f + 0.35f * growth
                    scaleY = scaleX
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
            size = 72.dp,
        )
        Text(
            profile.name,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Preview(widthDp = 412, heightDp = 1150)
@Composable
private fun AccountPagePreview() {
    PerdeMobileTheme {
        AccountPage(
            Profiles(listOf(Profile("1", "Section", "en"), Profile("2", "Rojin", "ckb"))),
            onUpdate = {},
            onLists = {},
            onAppearance = {},
            onPlayback = {},
            onBack = {},
        )
    }
}
