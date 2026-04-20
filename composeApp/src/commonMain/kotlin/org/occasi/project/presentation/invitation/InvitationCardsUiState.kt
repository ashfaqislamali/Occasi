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
