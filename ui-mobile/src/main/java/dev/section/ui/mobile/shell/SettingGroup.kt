package dev.section.ui.mobile.shell

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.designsystem.R as DesignR

private val ToggleSlide = CubicBezierEasing(0.3f, 1.7f, 0.5f, 1f)

/** A settings row. It shows a switch when [checked] is set, and [value] with an arrow otherwise. */
internal class Setting(
    @param:DrawableRes val icon: Int,
    val title: String,
    val value: String = "",
    val checked: Boolean? = null,
    val onClick: () -> Unit = {},
)

@Composable
internal fun SettingGroup(vararg settings: Setting) {
    Column(
        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        settings.forEachIndexed { i, setting ->
            SettingRow(setting, listShape(i, settings.size))
        }
    }
}

@Composable
private fun SettingRow(setting: Setting, shape: RoundedCornerShape) {
    val colors = MaterialTheme.colorScheme
    val click = if (setting.checked == null) {
        Modifier.clickable(role = Role.Button, onClick = setting.onClick)
    } else {
        Modifier.toggleable(setting.checked, role = Role.Switch) { setting.onClick() }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainer)
            .then(click)
            .heightIn(min = 64.dp)
            .padding(start = 18.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(setting.icon), contentDescription = null, tint = colors.secondary)
        Text(
            setting.title,
            Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, lineHeight = 21.sp),
        )
        if (setting.checked != null) {
            Toggle(setting.checked)
        } else {
            Text(
                setting.value,
                Modifier.widthIn(max = 130.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                painterResource(DesignR.drawable.ic_chevron),
                contentDescription = null,
                tint = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Toggle(checked: Boolean) {
    val colors = MaterialTheme.colorScheme
    val track by animateColorAsState(
        if (checked) colors.primary else colors.outline,
        tween(200),
        label = "track"
    )
    val x by animateDpAsState(
        if (checked) 22.dp else 0.dp,
        tween(300, easing = ToggleSlide),
        label = "thumb"
    )
    Box(
        Modifier
            .size(56.dp, 34.dp)
            .background(track, CircleShape)
            .padding(4.dp),
    ) {
        Box(
            Modifier
                .offset(x = x)
                .size(26.dp)
                .background(if (checked) colors.onPrimary else colors.surface, CircleShape),
        )
    }
}
