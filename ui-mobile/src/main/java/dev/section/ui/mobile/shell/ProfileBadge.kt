package dev.section.ui.mobile.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.section.designsystem.PerdeFonts
import dev.section.domain.profile.Profile
import dev.section.ui.common.background
import dev.section.ui.common.content
import dev.section.ui.common.drawable

/** The shape and first letter of [profile]. */
@Composable
internal fun ProfileBadge(
    profile: Profile,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    contentDescription: String? = null,
) {
    val fontSize = with(LocalDensity.current) { (size / 2).toSp() }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(profile.shape.drawable),
            contentDescription,
            Modifier.size(size),
            tint = profile.colour.background
        )
        Text(
            profile.name.take(1),
            Modifier
                .padding(top = size / 20)
                .clearAndSetSemantics {},
            color = profile.colour.content,
            style = TextStyle(
                fontFamily = PerdeFonts.Display,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                lineHeight = fontSize,
            ),
        )
    }
}
