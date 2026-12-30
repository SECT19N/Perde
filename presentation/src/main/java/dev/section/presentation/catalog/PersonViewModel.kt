package dev.section.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.catalog.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonViewModel(
    private val catalog: CatalogRepository,
    private val id: Int,
    private val language: String,
) : ViewModel() {
    private val state = MutableStateFlow<Load<Person>>(Load.Loading)
    val person = state.asStateFlow()

    init {
        load()
    }

    fun load() {
        state.value = Load.Loading
        viewModelScope.launch { state.value = catalog.person(id, language).toLoad() }
    }
}
