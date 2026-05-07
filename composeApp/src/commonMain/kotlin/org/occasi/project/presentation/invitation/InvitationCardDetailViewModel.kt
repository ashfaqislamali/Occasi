package org.occasi.project.presentation.invitation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.mapper.toCardReviews
import org.occasi.project.data.remote.CardOrderApiService
import org.occasi.project.data.remote.CardReviewApiService
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.repository.InvitationCardsRepository
import org.occasi.project.domain.usecase.GetInvitationCardByIdUseCase
import org.occasi.project.platform.CrashlyticsReporter

class InvitationCardDetailViewModel(
    private val cardId: Long,
    private val getCardByIdUseCase: GetInvitationCardByIdUseCase,
    private val invitationCardsRepository: InvitationCardsRepository,
    private val cardReviewApiService: CardReviewApiService,
    private val cardOrderApiService: CardOrderApiService,
    private val tokenStore: TokenStore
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
                        .firstOrNull()
                        ?.getOrDefault(emptyList())
                        ?: emptyList()

                    val similarCards = findSimilarCards(card, allCards)

                    _uiState.value = InvitationCardDetailUiState.Success(
                        card = card,
                        similarCards = similarCards,
                        reviewsLoading = true,
                        hasSampleOrder = false
                    )

                    // Load reviews and sample order status in parallel
                    loadReviews()
                    checkSampleOrderStatus()
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading card details failed")
                    _uiState.value = InvitationCardDetailUiState.Error(
                        error.message ?: "Failed to load card details. Please try again."
                    )
                }
        }
    }

    private fun loadReviews() {
        viewModelScope.launch {
            try {
                val reviewDtos = cardReviewApiService.getReviewsForCard(cardId)
                val reviews = reviewDtos.toCardReviews()
                val current = _uiState.value
                if (current is InvitationCardDetailUiState.Success) {
                    _uiState.value = current.copy(
                        reviews = reviews,
                        reviewsLoading = false
                    )
                }
            } catch (_: Exception) {
                CrashlyticsReporter.log("Loading card reviews failed")
                val current = _uiState.value
                if (current is InvitationCardDetailUiState.Success) {
                    _uiState.value = current.copy(reviewsLoading = false)
                }
            }
        }
    }

    private fun checkSampleOrderStatus() {
        viewModelScope.launch {
            try {
                val customerId = tokenStore.getUserId() ?: return@launch
                val hasSample = cardOrderApiService.hasSampleOrder(cardId, customerId)
                val current = _uiState.value
                if (current is InvitationCardDetailUiState.Success) {
                    _uiState.value = current.copy(hasSampleOrder = hasSample)
                }
            } catch (_: Exception) {
                CrashlyticsReporter.log("Checking sample order status failed")
                // If check fails, leave as false (allow ordering)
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
                .filter { it.id != currentCard.id && it.material == currentCard.material }
                .take(limit)
        }
    }
}
