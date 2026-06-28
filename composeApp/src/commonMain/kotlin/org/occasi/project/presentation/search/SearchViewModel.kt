package org.occasi.project.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.usecase.GetHennaArtistsUseCase
import org.occasi.project.domain.usecase.GetHennaDesignsUseCase

enum class SearchFilter {
    ALL, ARTISTS, DESIGNS, PRICE_RANGE
}

data class SearchState(
    val query: String = "",
    val activeFilter: SearchFilter = SearchFilter.ALL,
    val isLoading: Boolean = false,
    val error: String? = null,
    val artists: List<HennaArtist> = emptyList(),
    val designs: List<HennaDesign> = emptyList(),
    val recentSearches: List<String> = listOf("Bridal Henna", "Arabic Design", "Minimalist Finger Patterns"),
    val suggestions: List<String> = listOf("Bridal", "Arabic", "Minimalist", "Indo-Western", "Group Booking"),
    val priceLimit: Int = 1000 
)

class SearchViewModel(
    private val getHennaArtistsUseCase: GetHennaArtistsUseCase,
    private val getHennaDesignsUseCase: GetHennaDesignsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    private var allArtists: List<HennaArtist> = emptyList()
    private var allDesigns: List<HennaDesign> = emptyList()

    init {
        loadInitialData()
    }

    fun retry() {
        loadInitialData()
    }

    private fun loadInitialData() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            // Fetch artists
            launch {
                getHennaArtistsUseCase().collect { result ->
                    result.onSuccess { list ->
                        allArtists = list
                        performSearch()
                    }.onFailure { err ->
                        _state.update { it.copy(error = err.message ?: "Failed to load artists", isLoading = false) }
                    }
                }
            }
            // Fetch designs
            launch {
                getHennaDesignsUseCase().collect { result ->
                    result.onSuccess { list ->
                        allDesigns = list
                        performSearch()
                    }.onFailure { err ->
                        _state.update { it.copy(error = err.message ?: "Failed to load designs", isLoading = false) }
                    }
                }
            }
        }
    }

    fun onQueryChanged(newQuery: String) {
        _state.update { it.copy(query = newQuery) }
        performSearch()
    }

    fun onFilterChanged(filter: SearchFilter) {
        _state.update { it.copy(activeFilter = filter) }
        performSearch()
    }

    fun addRecentSearch(search: String) {
        if (search.isBlank()) return
        val current = _state.value.recentSearches.toMutableList()
        current.remove(search)
        current.add(0, search)
        _state.update { it.copy(recentSearches = current.take(5)) }
    }

    fun removeRecentSearch(search: String) {
        val current = _state.value.recentSearches.toMutableList()
        current.remove(search)
        _state.update { it.copy(recentSearches = current) }
    }

    fun clearAllRecentSearches() {
        _state.update { it.copy(recentSearches = emptyList()) }
    }

    fun onPriceLimitChanged(limit: Int) {
        _state.update { it.copy(priceLimit = limit) }
        performSearch()
    }

    private fun performSearch() {
        val query = _state.value.query.trim().lowercase()
        val filter = _state.value.activeFilter
        val priceLimit = _state.value.priceLimit

        val filteredArtists = allArtists.filter { artist ->
            val matchesQuery = query.isEmpty() || 
                    artist.name.lowercase().contains(query) ||
                    artist.location.lowercase().contains(query) ||
                    artist.cityName.lowercase().contains(query)
            
            val matchesFilter = filter == SearchFilter.ALL || filter == SearchFilter.ARTISTS || filter == SearchFilter.PRICE_RANGE
            val matchesPrice = filter != SearchFilter.PRICE_RANGE || artist.startingPrice <= priceLimit

            matchesQuery && matchesFilter && matchesPrice
        }

        val filteredDesigns = allDesigns.filter { design ->
            val matchesQuery = query.isEmpty() || 
                    design.name.lowercase().contains(query) ||
                    design.complexity.displayName.lowercase().contains(query) ||
                    design.tags.any { it.lowercase().contains(query) }
            
            val matchesFilter = filter == SearchFilter.ALL || filter == SearchFilter.DESIGNS || filter == SearchFilter.PRICE_RANGE
            val matchesPrice = filter != SearchFilter.PRICE_RANGE || design.startingPrice <= priceLimit

            matchesQuery && matchesFilter && matchesPrice
        }

        _state.update { 
            it.copy(
                artists = filteredArtists,
                designs = filteredDesigns,
                isLoading = false
            )
        }
    }
}
