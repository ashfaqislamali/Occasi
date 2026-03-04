package org.occasi.project.presentation.invitation

import org.occasi.project.domain.model.InvitationCard

sealed interface InvitationCardDetailUiState {
    data object Loading : InvitationCardDetailUiState
    data class Success(
        val card: InvitationCard,
        val similarCards: List<InvitationCard> = emptyList()
    ) : InvitationCardDetailUiState
    data class Error(val message: String) : InvitationCardDetailUiState
}
