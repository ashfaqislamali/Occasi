package org.occasi.project.presentation.invitation

import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.presentation.components.SortOption

sealed interface InvitationCardsUiState {
    data object Loading : InvitationCardsUiState
    data class Success(
        val cards: List<InvitationCard>,
        val tags: List<String> = emptyList(),
        val selectedTag: String = "ALL",
        val searchQuery: String = "",
        val sortOption: SortOption = SortOption.DEFAULT,
        val isLoadingTags: Boolean = false,
        val filteredCards: List<InvitationCard> = cards
    ) : InvitationCardsUiState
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
