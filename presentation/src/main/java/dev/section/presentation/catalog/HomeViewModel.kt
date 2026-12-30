package dev.section.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.catalog.HomeTitles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val catalog: CatalogRepository, private val language: String) :
    ViewModel() {
    private val state = MutableStateFlow<Load<HomeTitles>>(Load.Loading)
    val titles = state.asStateFlow()

    init {
        load()
    }

    fun load() {
        state.value = Load.Loading
        viewModelScope.launch { state.value = catalog.home(language).toLoad() }
    }
}
