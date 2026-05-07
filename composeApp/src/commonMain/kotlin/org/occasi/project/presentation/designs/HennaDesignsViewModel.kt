package org.occasi.project.presentation.designs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.occasi.project.common.filterItems
import org.occasi.project.common.sortItems
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.TagRepository
import org.occasi.project.domain.usecase.GetHennaDesignsUseCase
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.presentation.components.SortOption

@OptIn(FlowPreview::class)
class HennaDesignsViewModel(
    private val getHennaDesignsUseCase: GetHennaDesignsUseCase,
    private val tagRepository: TagRepository,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow<HennaDesignsUiState>(HennaDesignsUiState.Loading)
    val uiState: StateFlow<HennaDesignsUiState> = _uiState.asStateFlow()

    private val _selectedTag = MutableStateFlow("ALL")
    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)

    private var cachedDesigns: List<HennaDesign> = emptyList()
    private var cachedTags: List<String> = emptyList()

    init {
        loadDesignsAndTags()
        observeFilterChanges()
        observeConnectivityRestore()
    }

    private fun observeConnectivityRestore() {
        viewModelScope.launch {
            connectivityMonitor.isOnline
                .drop(1) // Skip initial value
                .distinctUntilChanged()
                .filter { it } // Only react to true (online)
                .collect {
                    loadDesignsAndTags()
                }
        }
    }

    private fun observeFilterChanges() {
        combine(
            _selectedTag,
            _searchQuery.debounce(300),
            _sortOption
        ) { tag, query, sort ->
            Triple(tag, query, sort)
        }.onEach { (tag, query, sort) ->
            val currentState = _uiState.value
            if (currentState is HennaDesignsUiState.Success) {
                val filtered = filterItems(
                    allItems = cachedDesigns,
                    selectedTag = tag,
                    searchQuery = query,
                    getItemTags = { it.tags },
                    getItemName = { it.name }
                )
                val sorted = sortItems(filtered, sort, { it.price }, { it.likes })
                _uiState.value = currentState.copy(
                    selectedTag = tag,
                    searchQuery = query,
                    sortOption = sort,
                    filteredDesigns = sorted
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun loadDesignsAndTags() {
        viewModelScope.launch {
            if (cachedDesigns.isEmpty()) {
                _uiState.value = HennaDesignsUiState.Loading
            }

            val tagsDeferred = async { tagRepository.getTags(type = "design") }

            getHennaDesignsUseCase()
                .collect { designsResult ->
                    val tagsResult = tagsDeferred.await()

                    designsResult
                        .onSuccess { designs ->
                            cachedDesigns = designs
                            val fetchedTags = tagsResult.getOrDefault(emptyList())
                            cachedTags = if (fetchedTags.isEmpty() || fetchedTags.first() != "ALL") {
                                listOf("ALL") + fetchedTags
                            } else {
                                fetchedTags
                            }
                            val tag = _selectedTag.value
                            val query = _searchQuery.value
                            val sort = _sortOption.value
                            val filtered = filterItems(
                                allItems = designs,
                                selectedTag = tag,
                                searchQuery = query,
                                getItemTags = { it.tags },
                                getItemName = { it.name }
                            )
                            val sorted = sortItems(filtered, sort, { it.price }, { it.likes })
                            _uiState.value = HennaDesignsUiState.Success(
                                designs = designs,
                                tags = cachedTags,
                                selectedTag = tag,
                                searchQuery = query,
                                sortOption = sort,
                                filteredDesigns = sorted
                            )
                        }
                        .onFailure { error ->
                            CrashlyticsReporter.log("Loading henna designs failed")
                            _uiState.value = HennaDesignsUiState.Error(
                                error.message ?: "Failed to load designs"
                            )
                        }
                }
        }
    }

    fun loadDesigns() {
        loadDesignsAndTags()
    }

    fun retry() {
        loadDesigns()
    }

    fun onTagSelected(tag: String) {
        _selectedTag.value = tag
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onSortSelected(sort: SortOption) {
        _sortOption.value = sort
    }

    /**
     * Groups designs by complexity level.
     * Returns sections for Simple, Mid, Complex, and Bridal designs.
     */
    fun getDesignsByComplexity(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Quick & Simple", designs.filter { it.complexity == Complexity.SIMPLE }),
            DesignSection("Detailed Artistry", designs.filter { it.complexity == Complexity.MID }),
            DesignSection("Intricate Masterpieces", designs.filter { it.complexity == Complexity.COMPLEX }),
            DesignSection("Bridal Collection", designs.filter { it.complexity == Complexity.BRIDAL })
        ).filter { it.designs.isNotEmpty() }
    }

    /**
     * Groups designs by price range.
     * Returns sections for Budget (<500), Premium (500-1500), and Luxury (>1500) designs.
     */
    fun getDesignsByPriceRange(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Budget Friendly", designs.filter { it.price < 500 }),
            DesignSection("Premium Picks", designs.filter { it.price in 500..1500 }),
            DesignSection("Luxury Collection", designs.filter { it.price > 1500 })
        ).filter { it.designs.isNotEmpty() }
    }
}
