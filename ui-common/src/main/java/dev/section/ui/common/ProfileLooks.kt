package dev.section.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import dev.section.domain.profile.ProfileColour
import dev.section.domain.profile.ProfileShape
import dev.section.designsystem.R as DesignR

@get:DrawableRes
val ProfileShape.drawable
    get() = when (this) {
        ProfileShape.Gem -> DesignR.drawable.shape_gem
        ProfileShape.Flower -> DesignR.drawable.shape_flower
        ProfileShape.Clover -> DesignR.drawable.shape_clover
        ProfileShape.Cookie -> DesignR.drawable.shape_cookie
        ProfileShape.Burst -> DesignR.drawable.shape_burst
        ProfileShape.Sunny -> DesignR.drawable.shape_sunny
    }

val ProfileColour.background
    get() = when (this) {
        ProfileColour.Pink -> Color(0xFFFFB3C7)
        ProfileColour.Blue -> Color(0xFF9FD4FF)
        ProfileColour.Orange -> Color(0xFFFF8F5C)
        ProfileColour.Yellow -> Color(0xFFFFE08A)
        ProfileColour.Green -> Color(0xFFB7E0A5)
        ProfileColour.Purple -> Color(0xFFD7C2FF)
    }

val ProfileColour.content
    get() = when (this) {
        ProfileColour.Pink -> Color(0xFF5A0F2B)
        ProfileColour.Blue -> Color(0xFF00344F)
        ProfileColour.Orange -> Color(0xFF3F1200)
        ProfileColour.Yellow -> Color(0xFF3B2A00)
        ProfileColour.Green -> Color(0xFF12361A)
        ProfileColour.Purple -> Color(0xFF2E1760)
    }
