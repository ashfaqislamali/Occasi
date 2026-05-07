package org.occasi.project.presentation.invitation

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
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.repository.InvitationCardsRepository
import org.occasi.project.domain.repository.TagRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.presentation.components.SortOption

@OptIn(FlowPreview::class)
class InvitationCardsViewModel(
    private val repository: InvitationCardsRepository,
    private val tagRepository: TagRepository,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow<InvitationCardsUiState>(InvitationCardsUiState.Loading)
    val uiState: StateFlow<InvitationCardsUiState> = _uiState.asStateFlow()

    private val _selectedTag = MutableStateFlow("ALL")
    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)

    private var cachedCards: List<InvitationCard> = emptyList()
    private var cachedTags: List<String> = emptyList()

    init {
        loadCardsAndTags()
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
                    loadCardsAndTags()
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
            if (currentState is InvitationCardsUiState.Success) {
                val filtered = filterItems(
                    allItems = cachedCards,
                    selectedTag = tag,
                    searchQuery = query,
                    getItemTags = { it.tags },
                    getItemName = { it.name }
                )
                val sorted = sortItems(filtered, sort, { it.price }, { it.numberOfOrders })
                _uiState.value = currentState.copy(
                    selectedTag = tag,
                    searchQuery = query,
                    sortOption = sort,
                    filteredCards = sorted
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun loadCardsAndTags() {
        viewModelScope.launch {
            if (cachedCards.isEmpty()) {
                _uiState.value = InvitationCardsUiState.Loading
            }

            val tagsDeferred = async { tagRepository.getTags(type = "invitation") }

            repository.getInvitationCards().collect { cardsResult ->
                val tagsResult = tagsDeferred.await()

                cardsResult
                    .onSuccess { cards ->
                        cachedCards = cards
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
                            allItems = cards,
                            selectedTag = tag,
                            searchQuery = query,
                            getItemTags = { it.tags },
                            getItemName = { it.name }
                        )
                        val sorted = sortItems(filtered, sort, { it.price }, { it.numberOfOrders })
                        _uiState.value = InvitationCardsUiState.Success(
                            cards = cards,
                            tags = cachedTags,
                            selectedTag = tag,
                            searchQuery = query,
                            sortOption = sort,
                            filteredCards = sorted
                        )
                    }
                    .onFailure { error ->
                        CrashlyticsReporter.log("Loading invitation cards failed")
                        _uiState.value = InvitationCardsUiState.Error(
                            error.message ?: "Failed to load invitation cards"
                        )
                    }
            }
        }
    }

    fun loadInvitationCards() {
        loadCardsAndTags()
    }

    fun retry() {
        loadInvitationCards()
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
}
