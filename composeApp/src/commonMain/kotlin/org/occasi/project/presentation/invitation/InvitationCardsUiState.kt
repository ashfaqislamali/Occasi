package org.occasi.project.presentation.invitation

import org.occasi.project.domain.model.InvitationCard

sealed interface InvitationCardsUiState {
    data object Loading : InvitationCardsUiState
    data class Success(val cards: List<InvitationCard>) : InvitationCardsUiState
    data class Error(val message: String) : InvitationCardsUiState
}

/**
 * Filter mode for organizing invitation cards.
 */
enum class FilterMode {
    PRICE,
    OCCASION
}

/**
 * Represents a section of cards grouped by a category.
 */
data class CardSection(
    val title: String,
    val cards: List<InvitationCard>
)
