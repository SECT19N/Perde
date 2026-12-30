package dev.section.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.section.domain.catalog.CatalogRepository
import dev.section.domain.catalog.Title
import dev.section.domain.catalog.TitleList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** The titles of one list, growing a page at a time. */
class BrowseViewModel(private val catalog: CatalogRepository, private val language: String) :
    ViewModel() {
    private val state = MutableStateFlow<Load<List<Title>>>(Load.Loading)
    val titles = state.asStateFlow()

    private val refreshingState = MutableStateFlow(false)
    val refreshing = refreshingState.asStateFlow()

    private var list: TitleList? = null
    private var lastPage = 0
    private var isComplete = false
    private var job: Job? = null

    /** Loads [list] from its first page, unless it is already shown. */
    fun show(list: TitleList) {
        if (list == this.list) return
        job?.cancel()
        job = null
        refreshingState.value = false
        this.list = list
        lastPage = 0
        isComplete = false
        state.value = Load.Loading
        loadMore()
    }

    /** Loads the first page again, keeping the current titles until then. */
    fun refresh() {
        val list = list ?: return
        job?.cancel()
        refreshingState.value = true
        job = viewModelScope.launch {
            catalog.titles(list, 1, language)?.let { page ->
                lastPage = 1
                isComplete = page.isLast
                state.value = Load.Ready(page.titles.distinctBy { it.kind to it.id })
            }
            refreshingState.value = false
        }
    }

    fun loadMore() {
        val list = list ?: return
        if (isComplete || job?.isActive == true) return
        val loaded = (state.value as? Load.Ready)?.value.orEmpty()
        if (loaded.isEmpty()) state.value = Load.Loading
        job = viewModelScope.launch {
            var all = loaded
            var failed = false
            while (!failed && !isComplete && all.size == loaded.size) {
                val page = catalog.titles(list, lastPage + 1, language)
                if (page == null) {
                    failed = true
                } else {
                    lastPage++
                    isComplete = page.isLast
                    all = (loaded + page.titles).distinctBy { it.kind to it.id }
                }
            }
            state.value = if (failed && all.isEmpty()) Load.Failed else Load.Ready(all)
        }
    }
}
