package dev.section.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.catalog.Episode
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleDetails
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** The details of [title], and the episodes of one season at a time. */
class TitleViewModel(
    private val catalog: CatalogRepository,
    private val title: Title,
    private val language: String,
) : ViewModel() {
    private val detailsState = MutableStateFlow<Load<TitleDetails>>(Load.Loading)
    val details = detailsState.asStateFlow()

    private val seasonState = MutableStateFlow<Int?>(null)
    val season = seasonState.asStateFlow()

    private val episodesState = MutableStateFlow<Load<List<Episode>>>(Load.Loading)
    val episodes = episodesState.asStateFlow()

    private var episodesJob: Job? = null

    init {
        load()
    }

    fun load() {
        detailsState.value = Load.Loading
        viewModelScope.launch {
            val details = catalog.details(title, language)
            detailsState.value = details.toLoad()
            details?.seasons?.firstOrNull()?.let(::selectSeason)
        }
    }

    fun selectSeason(season: Int) {
        seasonState.value = season
        episodesState.value = Load.Loading
        episodesJob?.cancel()
        episodesJob = viewModelScope.launch {
            episodesState.value = catalog.episodes(title, season, language).toLoad()
        }
    }
}
