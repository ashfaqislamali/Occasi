package org.occasi.project.presentation.invitation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.repository.InvitationCardsRepository
import org.occasi.project.domain.usecase.GetInvitationCardByIdUseCase

class InvitationCardDetailViewModel(
    private val cardId: Long,
    private val getCardByIdUseCase: GetInvitationCardByIdUseCase,
    private val invitationCardsRepository: InvitationCardsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InvitationCardDetailUiState>(InvitationCardDetailUiState.Loading)
    val uiState: StateFlow<InvitationCardDetailUiState> = _uiState.asStateFlow()

    init {
        loadCardDetail()
    }

    private fun loadCardDetail() {
        viewModelScope.launch {
            _uiState.value = InvitationCardDetailUiState.Loading

            getCardByIdUseCase(cardId)
                .onSuccess { card ->
                    val allCards = invitationCardsRepository.getInvitationCards()
                        .getOrDefault(emptyList())

                    val similarCards = findSimilarCards(card, allCards)

                    _uiState.value = InvitationCardDetailUiState.Success(
                        card = card,
                        similarCards = similarCards
                    )
                }
                .onFailure { error ->
                    _uiState.value = InvitationCardDetailUiState.Error(
                        error.message ?: "Failed to load card details. Please try again."
                    )
                }
        }
    }

    fun retry() {
        loadCardDetail()
    }

    companion object {
        internal fun findSimilarCards(
            currentCard: InvitationCard,
            allCards: List<InvitationCard>,
            limit: Int = 10
        ): List<InvitationCard> {
            return allCards
                .filter { it.id != currentCard.id && it.priceRange == currentCard.priceRange }
                .take(limit)
        }
    }
}
