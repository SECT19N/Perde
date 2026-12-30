package dev.section.domain.profile

import kotlinx.coroutines.flow.StateFlow

interface ProfileRepository {
    /** Null until the saved profiles are loaded. */
    val profiles: StateFlow<Profiles?>

    /** Changes the profiles and saves them. Does nothing until they are loaded. */
    fun update(change: (Profiles) -> Profiles)
}
