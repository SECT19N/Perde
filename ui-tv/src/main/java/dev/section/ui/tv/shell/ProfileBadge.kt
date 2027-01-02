package dev.section.ui.tv.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.profile.Profile
import dev.section.ui.common.background
import dev.section.ui.common.content
import dev.section.ui.common.drawable

/** The shape and first letter of [profile]. */
@Composable
internal fun ProfileBadge(profile: Profile, size: Dp, modifier: Modifier = Modifier) {
    val fontSize = with(LocalDensity.current) { (size / 2).toSp() }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(profile.shape.drawable),
            contentDescription = null,
            Modifier.size(size),
            tint = profile.colour.background,
        )
        Text(
            profile.name.take(1),
            Modifier
                .padding(top = size / 20)
                .clearAndSetSemantics {},
            color = profile.colour.content,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = fontSize,
                lineHeight = fontSize
            ),
        )
    }
}
