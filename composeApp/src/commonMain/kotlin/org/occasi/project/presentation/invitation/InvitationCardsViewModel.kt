package org.occasi.project.presentation.invitation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.model.OccasionCategory
import org.occasi.project.domain.model.PriceRange
import org.occasi.project.domain.repository.InvitationCardsRepository

class InvitationCardsViewModel(
    private val repository: InvitationCardsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InvitationCardsUiState>(InvitationCardsUiState.Loading)
    val uiState: StateFlow<InvitationCardsUiState> = _uiState.asStateFlow()

    private val _filterMode = MutableStateFlow(FilterMode.PRICE)
    val filterMode: StateFlow<FilterMode> = _filterMode.asStateFlow()

    private var cachedCards: List<InvitationCard> = emptyList()

    init {
        loadInvitationCards()
    }

    fun loadInvitationCards() {
        viewModelScope.launch {
            if (cachedCards.isEmpty()) {
                _uiState.value = InvitationCardsUiState.Loading
            }

            repository.getInvitationCards()
                .onSuccess { cards ->
                    cachedCards = cards
                    _uiState.value = InvitationCardsUiState.Success(cards)
                }
                .onFailure { error ->
                    _uiState.value = InvitationCardsUiState.Error(
                        error.message ?: "Failed to load invitation cards"
                    )
                }
        }
    }

    fun setFilterMode(mode: FilterMode) {
        _filterMode.value = mode
    }

    fun retry() {
        loadInvitationCards()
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
