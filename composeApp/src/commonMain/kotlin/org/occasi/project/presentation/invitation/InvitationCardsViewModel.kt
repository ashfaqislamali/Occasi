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
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.occasi.project.common.filterItems
import org.occasi.project.common.sortItems
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.model.OccasionCategory
import org.occasi.project.domain.model.PriceRange
import org.occasi.project.domain.repository.InvitationCardsRepository
import org.occasi.project.domain.repository.TagRepository
import org.occasi.project.presentation.components.SortOption

@OptIn(FlowPreview::class)
class InvitationCardsViewModel(
    private val repository: InvitationCardsRepository,
    private val tagRepository: TagRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InvitationCardsUiState>(InvitationCardsUiState.Loading)
    val uiState: StateFlow<InvitationCardsUiState> = _uiState.asStateFlow()

    private val _filterMode = MutableStateFlow(FilterMode.PRICE)
    val filterMode: StateFlow<FilterMode> = _filterMode.asStateFlow()

    private val _selectedTag = MutableStateFlow("ALL")
    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)

    private var cachedCards: List<InvitationCard> = emptyList()
    private var cachedTags: List<String> = emptyList()

    init {
        loadCardsAndTags()
        observeFilterChanges()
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

            val cardsDeferred = async { repository.getInvitationCards() }
            val tagsDeferred = async { tagRepository.getTags(type = "invitation") }

            val cardsResult = cardsDeferred.await()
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
                    _uiState.value = InvitationCardsUiState.Error(
                        error.message ?: "Failed to load invitation cards"
                    )
                }
        }
    }

    fun loadInvitationCards() {
        loadCardsAndTags()
    }

    fun setFilterMode(mode: FilterMode) {
        _filterMode.value = mode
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

    /**
     * Groups cards by price range.
     * Returns sections for Under ₹100, ₹100-₹200, and ₹200+ cards.
     */
    fun getCardsByPriceRange(cards: List<InvitationCard>): List<CardSection> {
        return listOf(
            CardSection(
                title = PriceRange.UNDER_100.displayName,
                cards = cards.filter { it.priceRange == PriceRange.UNDER_100 }
            ),
            CardSection(
                title = PriceRange.RANGE_100_200.displayName,
                cards = cards.filter { it.priceRange == PriceRange.RANGE_100_200 }
            ),
            CardSection(
                title = PriceRange.ABOVE_200.displayName,
                cards = cards.filter { it.priceRange == PriceRange.ABOVE_200 }
            )
        ).filter { it.cards.isNotEmpty() }
    }

    /**
     * Groups cards by occasion category.
     * Returns sections for Wedding, Engagement, Mehndi, and Reception cards.
     */
    fun getCardsByOccasion(cards: List<InvitationCard>): List<CardSection> {
        return listOf(
            CardSection(
                title = OccasionCategory.WEDDING.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.WEDDING }
            ),
            CardSection(
                title = OccasionCategory.ENGAGEMENT.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.ENGAGEMENT }
            ),
            CardSection(
                title = OccasionCategory.MEHNDI.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.MEHNDI }
            ),
            CardSection(
                title = OccasionCategory.RECEPTION.displayName,
                cards = cards.filter { it.occasionCategory == OccasionCategory.RECEPTION }
            )
        ).filter { it.cards.isNotEmpty() }
    }

    /**
     * Gets sections based on current filter mode.
     */
    fun getSections(cards: List<InvitationCard>): List<CardSection> {
        return when (_filterMode.value) {
            FilterMode.PRICE -> getCardsByPriceRange(cards)
            FilterMode.OCCASION -> getCardsByOccasion(cards)
        }
    }
}
