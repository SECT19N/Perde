package dev.section.ui.common

import dev.section.domain.profile.Playback
import dev.section.domain.profile.Profile
import dev.section.domain.profile.ProfileColour
import dev.section.domain.profile.ProfileShape
import java.util.UUID

/**
 * Returns a profile without a name.
 *
 * @param count how many profiles there are already.
 */
fun newProfile(count: Int, language: String) = Profile(
    id = UUID.randomUUID().toString(),
    name = "",
    language = language,
    shape = ProfileShape.entries[count % ProfileShape.entries.size],
    colour = ProfileColour.entries[(count + 3) % ProfileColour.entries.size],
    playback = Playback(subtitles = language),
)
