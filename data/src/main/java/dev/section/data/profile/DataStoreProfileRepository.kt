package dev.section.data.profile

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import dev.section.domain.profile.ProfileRepository
import dev.section.domain.profile.Profiles
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** Creates the profiles saved on this device. Call it once per app. */
fun createProfileRepository(context: Context): ProfileRepository {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    return DataStoreProfileRepository(
        profilesStore(scope) { context.dataStoreFile("profiles.json") },
        scope
    )
}

internal fun profilesStore(scope: CoroutineScope, file: () -> File): DataStore<Profiles> =
    DataStoreFactory.create(
        serializer = ProfilesSerializer,
        corruptionHandler = ReplaceFileCorruptionHandler { Profiles() },
        scope = scope,
        produceFile = file,
    )

/** Keeps the profiles in memory and saves the latest ones to [store]. */
internal class DataStoreProfileRepository(
    private val store: DataStore<Profiles>,
    scope: CoroutineScope,
) : ProfileRepository {
    private val state = MutableStateFlow<Profiles?>(null)
    override val profiles = state.asStateFlow()

    init {
        scope.launch {
            var saved = store.data.first()
            state.value = saved
            state.filterNotNull().collect { new ->
                if (new == saved) return@collect
                try {
                    saved = store.updateData { new }
                } catch (e: IOException) {
                    Timber.e(e, "Couldn't save the profiles")
                }
            }
        }
    }

    override fun update(change: (Profiles) -> Profiles) = state.update { it?.let(change) }
}

private object ProfilesSerializer : Serializer<Profiles> {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    override val defaultValue = Profiles()

    override suspend fun readFrom(input: InputStream): Profiles = try {
        json.decodeFromString(input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("Can't read the profiles", e)
    }

    override suspend fun writeTo(t: Profiles, output: OutputStream) =
        output.write(json.encodeToString(t).encodeToByteArray())
}
