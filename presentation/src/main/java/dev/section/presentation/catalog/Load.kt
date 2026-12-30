package dev.section.presentation.catalog

/** Something that is loaded from the internet. */
sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data object Failed : Load<Nothing>
    data class Ready<T>(val value: T) : Load<T>
}

internal fun <T : Any> T?.toLoad(): Load<T> = if (this == null) Load.Failed else Load.Ready(this)
