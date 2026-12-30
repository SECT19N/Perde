package dev.section.presentation.profile

import androidx.lifecycle.ViewModel
import dev.section.domain.profile.Profile
import dev.section.domain.profile.ProfileRepository
import dev.section.domain.profile.Profiles

/** The profiles with their settings and lists. */
class ProfilesViewModel(private val repository: ProfileRepository) : ViewModel() {
    val profiles = repository.profiles

    fun update(change: (Profiles) -> Profiles) = repository.update(change)

    /** Changes the profile in use. */
    fun updateSelected(change: (Profile) -> Profile) = update { it.updateSelected(change) }
}
