package dev.section.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.section.domain.catalog.CastMember
import dev.section.domain.catalog.CatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** The people whose name matches a search. */
class PeopleViewModel(private val catalog: CatalogRepository, private val language: String) :
    ViewModel() {
    private val state = MutableStateFlow<List<CastMember>>(emptyList())
    val people = state.asStateFlow()

    private var query = ""
    private var job: Job? = null

    fun search(query: String) {
        if (query == this.query) return
        this.query = query
        state.value = emptyList()
        job?.cancel()
        job = viewModelScope.launch { state.value = catalog.people(query, language).orEmpty() }
    }
}
