package dev.section.ui.mobile.shell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.section.designsystem.PerdeFonts
import dev.section.domain.profile.Profile
import dev.section.domain.profile.ProfileColour
import dev.section.domain.profile.ProfileShape
import dev.section.designsystem.R as DesignR

@get:DrawableRes
internal val ProfileShape.drawable
    get() = when (this) {
        ProfileShape.Gem -> DesignR.drawable.shape_gem
        ProfileShape.Flower -> DesignR.drawable.shape_flower
        ProfileShape.Clover -> DesignR.drawable.shape_clover
        ProfileShape.Cookie -> DesignR.drawable.shape_cookie
        ProfileShape.Burst -> DesignR.drawable.shape_burst
        ProfileShape.Sunny -> DesignR.drawable.shape_sunny
    }

internal val ProfileColour.background
    get() = when (this) {
        ProfileColour.Pink -> Color(0xFFFFB3C7)
        ProfileColour.Blue -> Color(0xFF9FD4FF)
        ProfileColour.Orange -> Color(0xFFFF8F5C)
        ProfileColour.Yellow -> Color(0xFFFFE08A)
        ProfileColour.Green -> Color(0xFFB7E0A5)
        ProfileColour.Purple -> Color(0xFFD7C2FF)
    }

internal val ProfileColour.content
    get() = when (this) {
        ProfileColour.Pink -> Color(0xFF5A0F2B)
        ProfileColour.Blue -> Color(0xFF00344F)
        ProfileColour.Orange -> Color(0xFF3F1200)
        ProfileColour.Yellow -> Color(0xFF3B2A00)
        ProfileColour.Green -> Color(0xFF12361A)
        ProfileColour.Purple -> Color(0xFF2E1760)
    }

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
