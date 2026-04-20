package org.occasi.project.presentation.invitation

import org.occasi.project.domain.model.CardReview
import org.occasi.project.domain.model.InvitationCard

sealed interface InvitationCardDetailUiState {
    data object Loading : InvitationCardDetailUiState
    data class Success(
        val card: InvitationCard,
        val similarCards: List<InvitationCard> = emptyList(),
        val reviews: List<CardReview> = emptyList(),
        val reviewsLoading: Boolean = true,
        val hasSampleOrder: Boolean = false
    ) : InvitationCardDetailUiState
    data class Error(val message: String) : InvitationCardDetailUiState
}
