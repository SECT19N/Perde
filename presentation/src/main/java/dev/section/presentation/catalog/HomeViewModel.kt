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

    private val refreshingState = MutableStateFlow(false)
    val refreshing = refreshingState.asStateFlow()

    init {
        load()
    }

    fun load() {
        state.value = Load.Loading
        viewModelScope.launch { state.value = catalog.home(language).toLoad() }
    }

    /** Loads the titles again, keeping the current ones until then. */
    fun refresh() {
        if (refreshingState.value) return
        refreshingState.value = true
        viewModelScope.launch {
            catalog.home(language)?.let { state.value = Load.Ready(it) }
            refreshingState.value = false
        }
    }
}
