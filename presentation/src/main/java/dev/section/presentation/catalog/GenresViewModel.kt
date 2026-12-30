package dev.section.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.catalog.GenreCard
import dev.section.domain.catalog.TitleKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GenresViewModel(
    private val catalog: CatalogRepository,
    private val kind: TitleKind,
    private val language: String,
) : ViewModel() {
    private val state = MutableStateFlow<Load<List<GenreCard>>>(Load.Loading)
    val genres = state.asStateFlow()

    init {
        load()
    }

    fun load() {
        state.value = Load.Loading
        viewModelScope.launch { state.value = catalog.genres(kind, language).toLoad() }
    }
}
